package com.example.media

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URI
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

sealed class LinkResolutionResult {
    data class DirectStream(
        val streamUrl: String,
        val title: String,
        val platformName: String,
        val expectedBytes: Long
    ) : LinkResolutionResult()

    data class PlatformRestricted(
        val platformName: String,
        val message: String
    ) : LinkResolutionResult()

    data class Error(val message: String) : LinkResolutionResult()
}

class VideoLinkResolver {

    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    fun detectPlatformName(url: String): String {
        val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
        return when {
            host.contains("youtube.com") || host.contains("youtu.be") -> "YouTube"
            host.contains("instagram.com") -> "Instagram"
            host.contains("facebook.com") || host.contains("fb.watch") || host.contains("fb.com") -> "Facebook"
            host.contains("tiktok.com") -> "TikTok"
            host.contains("x.com") || host.contains("twitter.com") -> "X"
            else -> "رابط مباشر"
        }
    }

    suspend fun resolveUrl(rawUrl: String): LinkResolutionResult = withContext(Dispatchers.IO) {
        val cleanUrl = rawUrl.trim()
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            return@withContext LinkResolutionResult.Error("يرجى إدخال رابط يبدأ بـ https:// أو http://")
        }

        val platform = detectPlatformName(cleanUrl)

        try {
            val request = Request.Builder()
                .url(cleanUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext LinkResolutionResult.Error("تعذر الوصول للرابط (رمز الاستجابة ${response.code})")
                }

                val contentType = response.header("Content-Type")?.lowercase().orEmpty()
                val contentLength = response.header("Content-Length")?.toLongOrNull() ?: -1L
                val finalUrl = response.request.url.toString()

                // 1) Direct video response
                if (contentType.startsWith("video/") ||
                    contentType.contains("application/octet-stream") && isLikelyVideoExtension(finalUrl) ||
                    isLikelyVideoExtension(finalUrl)
                ) {
                    val fileName = finalUrl.substringAfterLast('/').substringBefore('?')
                        .ifBlank { "فيديو_${System.currentTimeMillis()}" }
                    return@withContext LinkResolutionResult.DirectStream(
                        streamUrl = finalUrl,
                        title = fileName.removeSuffix(".mp4"),
                        platformName = platform,
                        expectedBytes = contentLength
                    )
                }

                // 2) HTML webpage: inspect OpenGraph / Twitter / <video> tags for public direct MP4 streams
                if (contentType.contains("text/html") || contentType.contains("application/xhtml")) {
                    val bodyBytes = response.body?.byteStream()?.use { stream ->
                        val buffer = ByteArray(256 * 1024)
                        val read = stream.read(buffer)
                        if (read > 0) String(buffer, 0, read) else ""
                    }.orEmpty()

                    val extractedVideoUrl = extractPublicVideoFromHtml(bodyBytes, finalUrl)
                    val extractedTitle = extractTitleFromHtml(bodyBytes)
                        ?: "$platform - ${System.currentTimeMillis() % 10000}"

                    if (extractedVideoUrl != null) {
                        return@withContext LinkResolutionResult.DirectStream(
                            streamUrl = extractedVideoUrl,
                            title = extractedTitle,
                            platformName = platform,
                            expectedBytes = -1L
                        )
                    }

                    return@withContext LinkResolutionResult.PlatformRestricted(
                        platformName = platform,
                        message = "رابط $platform لا يوفّر بث فيديو مباشر عام بدون تسجيل دخول أو حماية المنصة. يمكنك لصق رابط فيديو مباشر (.mp4) أو استيراد الفيديو من جهازك لدمج شعار بن كامل وتحريره فوراً."
                    )
                }

                LinkResolutionResult.Error("الرابط لا يشير إلى ملف فيديو مدعوم (نوع المحتوى: $contentType)")
            }
        } catch (e: Exception) {
            LinkResolutionResult.Error("حدث خطأ أثناء فحص الرابط: ${e.localizedMessage ?: "تحقق من اتصال الإنترنت"}")
        }
    }

    suspend fun downloadStreamToFile(
        streamUrl: String,
        destFile: File,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(streamUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("فشل التحميل برمز ${response.code}")
                }
                val body = response.body ?: error("استجابة التحميل فارغة")
                val totalBytes = body.contentLength()
                var downloaded = 0L

                body.byteStream().use { input ->
                    destFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                if (destFile.length() == 0L) error("الملف المحمّل فارغ")
                onProgress(1f)
                destFile
            }
        }
    }

    private fun isLikelyVideoExtension(url: String): Boolean {
        val clean = url.substringBefore('?').lowercase()
        return clean.endsWith(".mp4") || clean.endsWith(".mov") || clean.endsWith(".webm") || clean.endsWith(".m4v")
    }

    private fun extractPublicVideoFromHtml(html: String, baseUrl: String): String? {
        val patterns = listOf(
            """<meta[^>]+property=["']og:video:secure_url["'][^>]+content=["']([^"']+)["']""",
            """<meta[^>]+property=["']og:video:url["'][^>]+content=["']([^"']+)["']""",
            """<meta[^>]+property=["']og:video["'][^>]+content=["']([^"']+)["']""",
            """<meta[^>]+name=["']twitter:player:stream["'][^>]+content=["']([^"']+)["']""",
            """<video[^>]+src=["']([^"']+)["']""",
            """<source[^>]+src=["']([^"']+)["']"""
        )
        for (regex in patterns) {
            val matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(html)
            if (matcher.find()) {
                val candidate = matcher.group(1)?.replace("&amp;", "&")?.trim()
                if (!candidate.isNullOrBlank()) {
                    val resolved = resolveRelativeUrl(candidate, baseUrl)
                    if (resolved.startsWith("http") && !resolved.endsWith(".swf")) {
                        return resolved
                    }
                }
            }
        }
        return null
    }

    private fun extractTitleFromHtml(html: String): String? {
        val ogTitle = Pattern.compile(
            """<meta[^>]+property=["']og:title["'][^>]+content=["']([^"']+)["']""",
            Pattern.CASE_INSENSITIVE
        ).matcher(html)
        if (ogTitle.find()) {
            return ogTitle.group(1)?.trim()?.take(60)
        }
        val titleTag = Pattern.compile("<title>([^<]+)</title>", Pattern.CASE_INSENSITIVE).matcher(html)
        if (titleTag.find()) {
            return titleTag.group(1)?.trim()?.take(60)
        }
        return null
    }

    private fun resolveRelativeUrl(candidate: String, baseUrl: String): String {
        return runCatching {
            URI(baseUrl).resolve(candidate).toString()
        }.getOrDefault(candidate)
    }
}
