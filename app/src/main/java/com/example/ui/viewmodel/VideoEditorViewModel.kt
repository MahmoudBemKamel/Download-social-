package com.example.ui.viewmodel

import android.app.Application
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
import com.example.media.AspectRatioPreset
import com.example.media.VideoEditConfig
import com.example.media.VideoMedia3Processor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

sealed class EditorExportState {
    data object Idle : EditorExportState()
    data class Exporting(val progress: Float) : EditorExportState()
    data class Success(val savedRecord: VideoRecordEntity) : EditorExportState()
    data class Error(val message: String) : EditorExportState()
}

data class VideoEditorUiState(
    val sourceUri: Uri? = null,
    val title: String = "تحرير الفيديو",
    val durationMs: Long = 0L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val rotationDegrees: Float = 0f,
    val aspectPreset: AspectRatioPreset = AspectRatioPreset.ORIGINAL,
    val muteAudio: Boolean = false,
    val applyLogoWatermark: Boolean = true,
    val logoSettings: LogoSettings = LogoSettings(),
    val isLoading: Boolean = true
)

class VideoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = VideoLibraryRepository(application, database.videoRecordDao())
    private val logoPrefsRepo = LogoPreferencesRepository(application)
    private val media3Processor = VideoMedia3Processor(application)

    private val _uiState = MutableStateFlow(VideoEditorUiState())
    val uiState: StateFlow<VideoEditorUiState> = _uiState.asStateFlow()

    private val _exportState = MutableStateFlow<EditorExportState>(EditorExportState.Idle)
    val exportState: StateFlow<EditorExportState> = _exportState.asStateFlow()

    private var exportJob: Job? = null

    fun loadFromRecordId(recordId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val record = repository.getById(recordId)
            val savedLogo = logoPrefsRepo.logoSettingsFlow.first()
            if (record != null) {
                val uri = Uri.fromFile(File(record.filePath))
                val duration = if (record.durationMs > 0L) {
                    record.durationMs
                } else {
                    repository.extractDurationMs(uri)
                }
                _uiState.value = VideoEditorUiState(
                    sourceUri = uri,
                    title = record.title,
                    durationMs = duration.coerceAtLeast(1000L),
                    trimStartMs = 0L,
                    trimEndMs = duration.coerceAtLeast(1000L),
                    logoSettings = savedLogo,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun loadFromPickedUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val savedLogo = logoPrefsRepo.logoSettingsFlow.first()
            val duration = repository.extractDurationMs(uri).coerceAtLeast(1000L)
            _uiState.value = VideoEditorUiState(
                sourceUri = uri,
                title = "مشروع تحرير جديد",
                durationMs = duration,
                trimStartMs = 0L,
                trimEndMs = duration,
                logoSettings = savedLogo,
                isLoading = false
            )
        }
    }

    fun updateTrimRange(startMs: Long, endMs: Long) {
        val safeStart = startMs.coerceAtLeast(0L)
        val safeEnd = endMs.coerceAtLeast(safeStart + 500L)
        _uiState.value = _uiState.value.copy(trimStartMs = safeStart, trimEndMs = safeEnd)
    }

    fun rotate90Degrees() {
        val next = (_uiState.value.rotationDegrees + 90f) % 360f
        _uiState.value = _uiState.value.copy(rotationDegrees = next)
    }

    fun setAspectPreset(preset: AspectRatioPreset) {
        _uiState.value = _uiState.value.copy(aspectPreset = preset)
    }

    fun toggleMuteAudio(muted: Boolean) {
        _uiState.value = _uiState.value.copy(muteAudio = muted)
    }

    fun toggleWatermark(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(applyLogoWatermark = enabled)
    }

    fun updateWatermarkStyle(style: LogoStyle) {
        _uiState.value = _uiState.value.copy(
            logoSettings = _uiState.value.logoSettings.copy(style = style)
        )
    }

    fun updateWatermarkCorner(corner: LogoCorner) {
        _uiState.value = _uiState.value.copy(
            logoSettings = _uiState.value.logoSettings.copy(corner = corner)
        )
    }

    fun updateWatermarkOpacity(opacity: Float) {
        _uiState.value = _uiState.value.copy(
            logoSettings = _uiState.value.logoSettings.copy(opacity = opacity)
        )
    }

    fun updateWatermarkScale(scale: Float) {
        _uiState.value = _uiState.value.copy(
            logoSettings = _uiState.value.logoSettings.copy(scale = scale)
        )
    }

    fun exportVideo() {
        val state = _uiState.value
        val uri = state.sourceUri ?: return

        exportJob?.cancel()
        exportJob = viewModelScope.launch {
            _exportState.value = EditorExportState.Exporting(0f)
            val outputFile = File(
                repository.getVideosDir(),
                "edited_binkamel_${System.currentTimeMillis()}.mp4"
            )
            val config = VideoEditConfig(
                startMs = state.trimStartMs,
                endMs = state.trimEndMs,
                rotationDegrees = state.rotationDegrees,
                aspectPreset = state.aspectPreset,
                muteAudio = state.muteAudio,
                applyLogoWatermark = state.applyLogoWatermark,
                logoSettings = state.logoSettings
            )

            val result = media3Processor.exportEditedVideo(
                inputUri = uri,
                outputFile = outputFile,
                config = config,
                onProgress = { progress ->
                    _exportState.value = EditorExportState.Exporting(progress)
                }
            )

            result.onSuccess { file ->
                val outDuration = repository.extractDurationMs(Uri.fromFile(file))
                val record = VideoRecordEntity(
                    title = "${state.title} (محرّر)",
                    filePath = file.absolutePath,
                    sourceUrl = uri.toString(),
                    platformName = "محرر بن كامل",
                    durationMs = outDuration,
                    fileSizeBytes = file.length(),
                    hasLogoMerged = state.applyLogoWatermark,
                    isEdited = true
                )
                val id = repository.insertRecord(record)
                _exportState.value = EditorExportState.Success(record.copy(id = id))
            }.onFailure { err ->
                _exportState.value = EditorExportState.Error(
                    err.localizedMessage ?: "تعذر تصدير الفيديو"
                )
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _exportState.value = EditorExportState.Idle
    }

    fun resetExportState() {
        _exportState.value = EditorExportState.Idle
    }
}
