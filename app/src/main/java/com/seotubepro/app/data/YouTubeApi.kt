package com.seotubepro.app.data

import com.seotubepro.app.seo.SeoText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class YouTubeVideo(
    val id: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    val channelTitle: String,
    val durationSeconds: Int?,
    val hasCustomThumbnail: Boolean,
    val hasCaptions: Boolean,
    val isHd: Boolean,
    val views: Long?,
    val likes: Long?,
    val comments: Long?,
)

/** Minimal YouTube Data API v3 client: one `videos.list` call (1 quota unit) per check. */
object YouTubeApi {

    suspend fun fetchVideo(videoId: String, apiKey: String, packageName: String): Result<YouTubeVideo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(
                    "https://www.googleapis.com/youtube/v3/videos" +
                        "?part=snippet,contentDetails,statistics" +
                        "&id=" + URLEncoder.encode(videoId, "UTF-8") +
                        "&key=" + URLEncoder.encode(apiKey, "UTF-8"),
                )
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("X-Android-Package", packageName)
                }
                try {
                    val code = conn.responseCode
                    val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.use { it.readText() } ?: ""
                    if (code !in 200..299) throw IOException(errorMessage(code, body))
                    parse(body) ?: throw IOException("Video not found. It may be private or deleted.")
                } finally {
                    conn.disconnect()
                }
            }
        }

    private fun errorMessage(code: Int, body: String): String {
        val apiMsg = runCatching {
            JSONObject(body).getJSONObject("error").optString("message")
        }.getOrNull().orEmpty()
        return when {
            code == 400 && apiMsg.contains("API key", ignoreCase = true) -> "Invalid API key. Check it in Settings."
            code == 403 && apiMsg.contains("quota", ignoreCase = true) -> "Daily YouTube API quota used up. Try again tomorrow."
            code == 403 -> "Access denied by YouTube API: ${apiMsg.ifBlank { "check your key restrictions" }}"
            else -> "YouTube API error $code${if (apiMsg.isNotBlank()) ": $apiMsg" else ""}"
        }
    }

    private fun parse(body: String): YouTubeVideo? {
        val items = JSONObject(body).optJSONArray("items") ?: return null
        if (items.length() == 0) return null
        val item = items.getJSONObject(0)
        val snippet = item.optJSONObject("snippet") ?: JSONObject()
        val details = item.optJSONObject("contentDetails") ?: JSONObject()
        val stats = item.optJSONObject("statistics") ?: JSONObject()
        val thumbs = snippet.optJSONObject("thumbnails")
        val tagsJson = snippet.optJSONArray("tags")
        val tags = if (tagsJson == null) emptyList() else List(tagsJson.length()) { tagsJson.optString(it) }
        fun longOrNull(key: String): Long? = if (stats.has(key)) stats.optString(key).toLongOrNull() else null
        return YouTubeVideo(
            id = item.optString("id"),
            title = snippet.optString("title"),
            description = snippet.optString("description"),
            tags = tags,
            channelTitle = snippet.optString("channelTitle"),
            durationSeconds = SeoText.parseIsoDuration(details.optString("duration")),
            // YouTube only creates a "maxres" thumbnail for HD uploads or custom thumbnails.
            hasCustomThumbnail = thumbs?.has("maxres") == true || thumbs?.has("standard") == true,
            hasCaptions = details.optString("caption") == "true",
            isHd = details.optString("definition") == "hd",
            views = longOrNull("viewCount"),
            likes = longOrNull("likeCount"),
            comments = longOrNull("commentCount"),
        )
    }
}
