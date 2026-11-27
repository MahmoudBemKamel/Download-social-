package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.VideoRecordEntity
import com.example.data.model.LogoCorner
import com.example.data.model.LogoSettings
import com.example.data.model.LogoStyle
import com.example.data.preferences.LogoPreferencesRepository
import com.example.data.repository.VideoLibraryRepository
import com.example.media.BinKamelLogoRenderer
import com.example.media.LinkResolutionResult
import com.example.media.VideoLinkResolver
import com.example.media.VideoMedia3Processor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed class DownloadTaskState {
    data object Idle : DownloadTaskState()
    data class Resolving(val url: String) : DownloadTaskState()
    data class Downloading(val progress: Float, val title: String, val platform: String) : DownloadTaskState()
    data class MergingLogo(val progress: Float, val title: String) : DownloadTaskState()
    data class Completed(val record: VideoRecordEntity) : DownloadTaskState()
    data class PlatformNotice(val platform: String, val message: String) : DownloadTaskState()
    data class Error(val message: String) : DownloadTaskState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    val repository = VideoLibraryRepository(application, database.videoRecordDao())
    private val logoPrefsRepo = LogoPreferencesRepository(application)
    private val linkResolver = VideoLinkResolver()
    private val media3Processor = VideoMedia3Processor(application)

    val logoSettings: StateFlow<LogoSettings> = logoPrefsRepo.logoSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LogoSettings())

    val videos: StateFlow<List<VideoRecordEntity>> = repository.videosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _taskState = MutableStateFlow<DownloadTaskState>(DownloadTaskState.Idle)
    val taskState: StateFlow<DownloadTaskState> = _taskState.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    private var activeJob: Job? = null

    fun setUrlInput(value: String) {
        _urlInput.value = value
    }

    fun clearTaskState() {
        _taskState.value = DownloadTaskState.Idle
    }

    fun cancelActiveTask() {
        activeJob?.cancel()
        activeJob = null
        _taskState.value = DownloadTaskState.Idle
    }

    fun startDownloadFromUrl(rawUrl: String = _urlInput.value) {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            _taskState.value = DownloadTaskState.Error("الرجاء إدخال رابط الفيديو أولاً")
            return
        }

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            _taskState.value = DownloadTaskState.Resolving(trimmed)
            when (val resolved = linkResolver.resolveUrl(trimmed)) {
                is LinkResolutionResult.DirectStream -> {
                    val tempRawFile = File(
                        repository.getVideosDir(),
                        "raw_${System.currentTimeMillis()}.mp4"
                    )
                    _taskState.value = DownloadTaskState.Downloading(
                        progress = 0f,
                        title = resolved.title,
                        platform = resolved.platformName
                    )

                    val downloadResult = linkResolver.downloadStreamToFile(
                        streamUrl = resolved.streamUrl,
                        destFile = tempRawFile,
                        onProgress = { progress ->
                            _taskState.value = DownloadTaskState.Downloading(
                                progress = progress,
                                title = resolved.title,
                                platform = resolved.platformName
                            )
                        }
                    )

                    downloadResult.onFailure { err ->
                        runCatching { tempRawFile.delete() }
                        _taskState.value = DownloadTaskState.Error(
                            err.localizedMessage ?: "تعذر تنزيل الفيديو"
                        )
                        return@launch
                    }

                    val currentLogoSettings = logoSettings.value
                    var finalFile = tempRawFile
                    var logoMerged = false

                    if (currentLogoSettings.autoMergeOnDownload) {
                        _taskState.value = DownloadTaskState.MergingLogo(0f, resolved.title)
                        val mergedFile = File(
                            repository.getVideosDir(),
                            "binkamel_${System.currentTimeMillis()}.mp4"
                        )
                        val mergeResult = media3Processor.mergeLogoIntoVideo(
                            inputUri = Uri.fromFile(tempRawFile),
                            outputFile = mergedFile,
                            logoSettings = currentLogoSettings,
                            onProgress = { p ->
                                _taskState.value = DownloadTaskState.MergingLogo(p, resolved.title)
                            }
                        )
                        mergeResult.onSuccess { produced ->
                            runCatching { tempRawFile.delete() }
                            finalFile = produced
                            logoMerged = true
                        }.onFailure {
                            runCatching { mergedFile.delete() }
                            _toastMessage.tryEmit("تم حفظ الفيديو؛ تعذر دمج الشعار تلقائياً لهذا الترميز")
                        }
                    }

                    val durationMs = repository.extractDurationMs(Uri.fromFile(finalFile))
                    val record = VideoRecordEntity(
                        title = resolved.title,
                        filePath = finalFile.absolutePath,
                        sourceUrl = trimmed,
                        platformName = resolved.platformName,
                        durationMs = durationMs,
                        fileSizeBytes = finalFile.length(),
                        hasLogoMerged = logoMerged,
                        isEdited = false
                    )
                    val newId = repository.insertRecord(record)
                    val savedRecord = record.copy(id = newId)
                    _taskState.value = DownloadTaskState.Completed(savedRecord)
                }

                is LinkResolutionResult.PlatformRestricted -> {
                    _taskState.value = DownloadTaskState.PlatformNotice(
                        platform = resolved.platformName,
                        message = resolved.message
                    )
                }

                is LinkResolutionResult.Error -> {
                    _taskState.value = DownloadTaskState.Error(resolved.message)
                }
            }
        }
    }

    fun importVideoFromPicker(uri: Uri) {
        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            val title = "فيديو مستورد ${System.currentTimeMillis() % 10000}"
            _taskState.value = DownloadTaskState.Downloading(0.3f, title, "معرض الجهاز")
            try {
                val rawFile = repository.copyPickedVideoToInternal(uri)
                val currentLogoSettings = logoSettings.value
                var finalFile = rawFile
                var logoMerged = false

                if (currentLogoSettings.autoMergeOnDownload) {
                    _taskState.value = DownloadTaskState.MergingLogo(0f, title)
                    val mergedFile = File(
                        repository.getVideosDir(),
                        "binkamel_import_${System.currentTimeMillis()}.mp4"
                    )
                    val mergeResult = media3Processor.mergeLogoIntoVideo(
                        inputUri = Uri.fromFile(rawFile),
                        outputFile = mergedFile,
                        logoSettings = currentLogoSettings,
                        onProgress = { p ->
                            _taskState.value = DownloadTaskState.MergingLogo(p, title)
                        }
                    )
                    mergeResult.onSuccess { produced ->
                        runCatching { rawFile.delete() }
                        finalFile = produced
                        logoMerged = true
                    }.onFailure {
                        runCatching { mergedFile.delete() }
                    }
                }

                val durationMs = repository.extractDurationMs(Uri.fromFile(finalFile))
                val record = VideoRecordEntity(
                    title = title,
                    filePath = finalFile.absolutePath,
                    sourceUrl = uri.toString(),
                    platformName = "الاستوديو",
                    durationMs = durationMs,
                    fileSizeBytes = finalFile.length(),
                    hasLogoMerged = logoMerged,
                    isEdited = false
                )
                val insertedId = repository.insertRecord(record)
                _taskState.value = DownloadTaskState.Completed(record.copy(id = insertedId))
            } catch (e: Exception) {
                _taskState.value = DownloadTaskState.Error(
                    e.localizedMessage ?: "تعذر استيراد الفيديو"
                )
            }
        }
    }

    fun saveRecordToGallery(record: VideoRecordEntity) {
        viewModelScope.launch {
            repository.saveVideoToGallery(record)
                .onSuccess { path ->
                    _toastMessage.tryEmit("تم حفظ الفيديو في المعرض: $path")
                }
                .onFailure { err ->
                    _toastMessage.tryEmit(err.localizedMessage ?: "تعذر الحفظ في المعرض")
                }
        }
    }

    fun deleteRecord(record: VideoRecordEntity) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            _toastMessage.tryEmit("تم حذف الفيديو من المكتبة")
        }
    }

    fun toggleAutoMerge(enabled: Boolean) {
        viewModelScope.launch {
            logoPrefsRepo.updateSettings { it.copy(autoMergeOnDownload = enabled) }
        }
    }

    fun updateLogoStyle(style: LogoStyle) {
        viewModelScope.launch {
            logoPrefsRepo.updateSettings { it.copy(style = style) }
        }
    }

    fun updateLogoCorner(corner: LogoCorner) {
        viewModelScope.launch {
            logoPrefsRepo.updateSettings { it.copy(corner = corner) }
        }
    }

    fun updateLogoOpacity(opacity: Float) {
        viewModelScope.launch {
            logoPrefsRepo.updateSettings { it.copy(opacity = opacity) }
        }
    }

    fun updateLogoScale(scale: Float) {
        viewModelScope.launch {
            logoPrefsRepo.updateSettings { it.copy(scale = scale) }
        }
    }

    fun toggleTagline(show: Boolean) {
        viewModelScope.launch {
            logoPrefsRepo.updateSettings { it.copy(showTagline = show) }
        }
    }

    fun saveLogoPngToGallery() {
        viewModelScope.launch {
            val bitmap: Bitmap = BinKamelLogoRenderer.renderLogoBitmap(
                context = getApplication(),
                settings = logoSettings.value,
                width = 1280,
                height = 440
            )
            repository.saveLogoBitmapToGallery(bitmap)
                .onSuccess { path ->
                    _toastMessage.tryEmit("تم حفظ شعار بن كامل بصيغة PNG في: $path")
                }
                .onFailure { err ->
                    _toastMessage.tryEmit(err.localizedMessage ?: "تعذر حفظ صورة الشعار")
                }
        }
    }
}
