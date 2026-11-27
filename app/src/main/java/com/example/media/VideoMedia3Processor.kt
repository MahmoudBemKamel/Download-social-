package com.example.media

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.data.model.LogoCorner
import com.example.data.model.LogoSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

enum class AspectRatioPreset(val arabicLabel: String, val ratio: Float?) {
    ORIGINAL("أصلي", null),
    VERTICAL_9_16("9:16 ريلز", 9f / 16f),
    SQUARE_1_1("1:1 مربع", 1f),
    WIDE_16_9("16:9 عريض", 16f / 9f)
}

data class VideoEditConfig(
    val startMs: Long = 0L,
    val endMs: Long = 0L,
    val rotationDegrees: Float = 0f,
    val aspectPreset: AspectRatioPreset = AspectRatioPreset.ORIGINAL,
    val muteAudio: Boolean = false,
    val applyLogoWatermark: Boolean = true,
    val logoSettings: LogoSettings = LogoSettings()
)

@UnstableApi
class VideoMedia3Processor(private val context: Context) {

    suspend fun mergeLogoIntoVideo(
        inputUri: Uri,
        outputFile: File,
        logoSettings: LogoSettings,
        onProgress: (Float) -> Unit
    ): Result<File> {
        return exportEditedVideo(
            inputUri = inputUri,
            outputFile = outputFile,
            config = VideoEditConfig(
                applyLogoWatermark = true,
                logoSettings = logoSettings
            ),
            onProgress = onProgress
        )
    }

    suspend fun exportEditedVideo(
        inputUri: Uri,
        outputFile: File,
        config: VideoEditConfig,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.Main) {
        if (outputFile.exists()) {
            outputFile.delete()
        }

        val mediaItemBuilder = MediaItem.Builder().setUri(inputUri)
        if (config.endMs > config.startMs && config.endMs > 0L) {
            mediaItemBuilder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(config.startMs.coerceAtLeast(0L))
                    .setEndPositionMs(config.endMs)
                    .build()
            )
        }
        val mediaItem = mediaItemBuilder.build()

        val videoEffects = mutableListOf<Effect>()

        if (config.rotationDegrees != 0f) {
            videoEffects.add(
                ScaleAndRotateTransformation.Builder()
                    .setRotationDegrees(config.rotationDegrees)
                    .build()
            )
        }

        config.aspectPreset.ratio?.let { targetRatio ->
            videoEffects.add(
                Presentation.createForAspectRatio(targetRatio, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP)
            )
        }

        if (config.applyLogoWatermark) {
            val overlayEffect = createLogoOverlayEffect(config.logoSettings)
            videoEffects.add(overlayEffect)
        }

        val editedMediaItem = EditedMediaItem.Builder(mediaItem)
            .setRemoveAudio(config.muteAudio)
            .setEffects(Effects(emptyList(), videoEffects))
            .build()

        suspendCancellableCoroutine { continuation ->
            val mainHandler = Handler(Looper.getMainLooper())
            val progressHolder = ProgressHolder()
            var transformerRef: Transformer? = null
            var isFinished = false

            val progressRunnable = object : Runnable {
                override fun run() {
                    if (isFinished) return
                    val t = transformerRef ?: return
                    val state = t.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgress((progressHolder.progress / 100f).coerceIn(0f, 1f))
                    }
                    if (!isFinished && state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                        mainHandler.postDelayed(this, 200L)
                    }
                }
            }

            val listener = object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    isFinished = true
                    mainHandler.removeCallbacks(progressRunnable)
                    onProgress(1f)
                    if (continuation.isActive) {
                        continuation.resume(Result.success(outputFile))
                    }
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    isFinished = true
                    mainHandler.removeCallbacks(progressRunnable)
                    if (continuation.isActive) {
                        continuation.resume(
                            Result.failure(
                                IllegalStateException(
                                    "تعذر معالجة الفيديو: ${exportException.localizedMessage ?: exportException.errorCodeName}",
                                    exportException
                                )
                            )
                        )
                    }
                }
            }

            val transformer = Transformer.Builder(context)
                .addListener(listener)
                .build()
            transformerRef = transformer

            continuation.invokeOnCancellation {
                isFinished = true
                mainHandler.removeCallbacks(progressRunnable)
                mainHandler.post {
                    runCatching { transformer.cancel() }
                    runCatching { if (outputFile.exists()) outputFile.delete() }
                }
            }

            transformer.start(editedMediaItem, outputFile.absolutePath)
            mainHandler.postDelayed(progressRunnable, 150L)
        }
    }

    fun createLogoOverlayEffect(settings: LogoSettings): OverlayEffect {
        val logoBitmap = BinKamelLogoRenderer.renderLogoBitmap(context, settings)
        val (anchorX, anchorY) = when (settings.corner) {
            LogoCorner.TOP_RIGHT -> 0.90f to 0.88f
            LogoCorner.TOP_LEFT -> -0.90f to 0.88f
            LogoCorner.BOTTOM_RIGHT -> 0.90f to -0.88f
            LogoCorner.BOTTOM_LEFT -> -0.90f to -0.88f
        }
        val (overlayAnchorX, overlayAnchorY) = when (settings.corner) {
            LogoCorner.TOP_RIGHT -> 1f to 1f
            LogoCorner.TOP_LEFT -> -1f to 1f
            LogoCorner.BOTTOM_RIGHT -> 1f to -1f
            LogoCorner.BOTTOM_LEFT -> -1f to -1f
        }
        // Keep proportional scale cleanly sized relative to 16:9 / 9:16 frames
        val normalizedScale = (settings.scale * 1.45f).coerceIn(0.18f, 0.65f)
        val overlaySettings = StaticOverlaySettings.Builder()
            .setAlphaScale(settings.opacity.coerceIn(0.2f, 1.0f))
            .setBackgroundFrameAnchor(anchorX, anchorY)
            .setOverlayFrameAnchor(overlayAnchorX, overlayAnchorY)
            .setScale(normalizedScale, normalizedScale)
            .build()

        val bitmapOverlay = BitmapOverlay.createStaticBitmapOverlay(logoBitmap, overlaySettings)
        return OverlayEffect(listOf(bitmapOverlay))
    }
}
