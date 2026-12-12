package com.seotubepro.app.data

import com.seotubepro.app.seo.SeoText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Context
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

    /** Cached results are reused for this long, so checking the same video again costs no quota. */
    private const val CACHE_TTL_MS = 6L * 60 * 60 * 1000
    private const val CACHE_MAX = 100
    private const val CACHE_FILE = "yt_video_cache"

    suspend fun fetchVideo(context: Context, videoId: String, apiKey: String): Result<YouTubeVideo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cache = context.getSharedPreferences(CACHE_FILE, Context.MODE_PRIVATE)
                val now = System.currentTimeMillis()
                val cached = cache.getString(videoId, null)?.let { raw ->
                    runCatching {
                        val o = JSONObject(raw)
                        if (now - o.getLong("t") in 0 until CACHE_TTL_MS) parse(o.getString("b")) else null
                    }.getOrNull()
                }
                if (cached != null) return@runCatching cached
                val packageName = context.packageName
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
                    val video = parse(body) ?: throw IOException("Video not found. It may be private or deleted.")
                    saveToCache(cache, videoId, body, now)
                    video
                } finally {
                    conn.disconnect()
                }
            }
        }

    private fun saveToCache(cache: android.content.SharedPreferences, videoId: String, body: String, now: Long) {
        val edit = cache.edit()
        // Drop expired entries, and the oldest ones if the cache is full.
        val entries = cache.all.mapNotNull { (k, v) ->
            runCatching { k to JSONObject(v as String).getLong("t") }.getOrNull()
        }
        entries.filter { now - it.second !in 0 until CACHE_TTL_MS }.forEach { edit.remove(it.first) }
        val fresh = entries.filter { now - it.second in 0 until CACHE_TTL_MS }.sortedBy { it.second }
        fresh.take((fresh.size - CACHE_MAX + 1).coerceAtLeast(0)).forEach { edit.remove(it.first) }
        edit.putString(videoId, JSONObject().put("t", now).put("b", body).toString())
        edit.apply()
    }

    private fun errorMessage(code: Int, body: String): String {
        val apiMsg = runCatching {
            JSONObject(body).getJSONObject("error").optString("message")
        }.getOrNull().orEmpty()
        return when {
            code == 400 && apiMsg.contains("API key", ignoreCase = true) -> "Link check is not available right now. Please try again later."
            code == 403 && apiMsg.contains("quota", ignoreCase = true) -> "Today's link-check limit is used up. Please try again tomorrow, or fill the details by hand."
            code == 403 -> "Link check is not available right now. Please try again later."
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
