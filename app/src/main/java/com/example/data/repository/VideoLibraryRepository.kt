package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.VideoRecordDao
import com.example.data.local.VideoRecordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

class VideoLibraryRepository(
    private val context: Context,
    private val dao: VideoRecordDao
) {
    val videosFlow: Flow<List<VideoRecordEntity>> = dao.observeAll()

    fun getVideosDir(): File = File(context.filesDir, "videos").apply { mkdirs() }

    fun getExportsDir(): File = File(context.filesDir, "exports").apply { mkdirs() }

    suspend fun getById(id: Long): VideoRecordEntity? = dao.getById(id)

    suspend fun insertRecord(record: VideoRecordEntity): Long = dao.insert(record)

    suspend fun deleteRecord(record: VideoRecordEntity) = withContext(Dispatchers.IO) {
        runCatching { File(record.filePath).delete() }
        dao.deleteById(record.id)
    }

    suspend fun extractDurationMs(uri: Uri): Long = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationStr?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun extractThumbnail(filePath: String): Bitmap? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)
            retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun copyPickedVideoToInternal(uri: Uri): File = withContext(Dispatchers.IO) {
        val dest = File(getVideosDir(), "imported_${System.currentTimeMillis()}.mp4")
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("تعذر فتح ملف الفيديو المختار")
        dest
    }

    fun getShareUri(file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun saveVideoToGallery(record: VideoRecordEntity): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceFile = File(record.filePath)
            if (!sourceFile.exists()) error("ملف الفيديو غير موجود")

            val fileName = "BinKamel_${System.currentTimeMillis()}.mp4"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/BinKamel")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("تعذر إنشاء ملف في معرض الفيديو")

                resolver.openOutputStream(itemUri)?.use { out ->
                    FileInputStream(sourceFile).use { input ->
                        input.copyTo(out)
                    }
                } ?: error("تعذر الكتابة إلى معرض الفيديو")

                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(itemUri, values, null, null)
                "Movies/BinKamel/$fileName"
            } else {
                // On API < 29 without requesting legacy WRITE_EXTERNAL_STORAGE, keep in app exports and share
                val exportCopy = File(getExportsDir(), fileName)
                sourceFile.copyTo(exportCopy, overwrite = true)
                exportCopy.absolutePath
            }
        }
    }

    suspend fun saveLogoBitmapToGallery(bitmap: Bitmap): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "BinKamel_Logo_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/BinKamel")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("تعذر حفظ صورة الشعار")
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Pictures/BinKamel/$fileName"
            } else {
                val outFile = File(getExportsDir(), fileName)
                outFile.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                outFile.absolutePath
            }
        }
    }
}
