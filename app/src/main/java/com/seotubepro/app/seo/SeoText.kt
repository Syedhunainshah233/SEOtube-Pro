package com.seotubepro.app.seo

/** Small text helpers shared by the scorer, the generator and the YouTube client. Pure Kotlin. */
object SeoText {

    private val hashtagRegex = Regex("""#[\p{L}\p{N}_]+""")
    private val timestampRegex = Regex("""^\s*(?:[-*•]\s*)?\(?((?:\d{1,2}:)?\d{1,2}:\d{2})\)?\s+\S""")
    private val isoDurationRegex = Regex("""^P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?)?$""")
    private val videoIdRegex = Regex("""^[A-Za-z0-9_-]{11}$""")

    fun extractHashtags(text: String): List<String> =
        hashtagRegex.findAll(text).map { it.value }.toList()

    /** Normalises a keyword into lowercase words. */
    fun words(text: String): List<String> =
        text.lowercase().split(Regex("""[^\p{L}\p{N}]+""")).filter { it.isNotBlank() }

    /** True when every word of the keyword appears in the text (any order, case-insensitive). */
    fun containsKeyword(text: String, keyword: String): Boolean {
        val kw = words(keyword)
        if (kw.isEmpty()) return false
        val tw = words(text).toSet()
        return kw.all { it in tw }
    }

    /** True when the whole keyword appears inside the first [limit] characters. */
    fun keywordWithin(text: String, keyword: String, limit: Int): Boolean =
        containsKeyword(text.take(limit), keyword)

    /** Parses "1:02:03", "12:34" or "0:05" into seconds. */
    fun timestampToSeconds(ts: String): Int {
        val parts = ts.split(":").map { it.toInt() }
        return parts.fold(0) { acc, p -> acc * 60 + p }
    }

    /** Parses a user-typed duration such as "95", "1:35" or "1:02:03" into seconds. */
    fun parseUserDuration(input: String): Int? {
        val t = input.trim()
        if (t.isEmpty()) return null
        if (t.all { it.isDigit() }) return t.toIntOrNull()
        if (!Regex("""^(?:\d{1,2}:)?\d{1,2}:\d{2}$""").matches(t)) return null
        return timestampToSeconds(t)
    }

    /** Parses YouTube's ISO 8601 duration (e.g. PT1H2M3S) into seconds. */
    fun parseIsoDuration(iso: String): Int? {
        val m = isoDurationRegex.matchEntire(iso.trim()) ?: return null
        val (d, h, min, s) = m.destructured
        fun n(v: String) = if (v.isEmpty()) 0 else v.toInt()
        return n(d) * 86400 + n(h) * 3600 + n(min) * 60 + n(s)
    }

    data class ChapterCheck(val found: Int, val valid: Boolean, val problem: String?)

    /**
     * YouTube chapter rules: first timestamp 00:00, at least 3 timestamps in ascending order,
     * each chapter at least 10 seconds long.
     */
    fun checkChapters(description: String): ChapterCheck {
        val stamps = description.lines().mapNotNull { line ->
            timestampRegex.find(line)?.groupValues?.get(1)?.let { timestampToSeconds(it) }
        }
        if (stamps.isEmpty()) return ChapterCheck(0, false, "No chapter timestamps found")
        if (stamps.first() != 0) return ChapterCheck(stamps.size, false, "First timestamp must be 0:00")
        if (stamps.size < 3) return ChapterCheck(stamps.size, false, "Need at least 3 timestamps")
        for (i in 1 until stamps.size) {
            if (stamps[i] <= stamps[i - 1]) return ChapterCheck(stamps.size, false, "Timestamps must go up in order")
            if (stamps[i] - stamps[i - 1] < 10) return ChapterCheck(stamps.size, false, "Each chapter must be at least 10 seconds")
        }
        return ChapterCheck(stamps.size, true, null)
    }

    /** Extracts the 11-character video id from any common YouTube link, or returns null. */
    fun extractYouTubeId(input: String): String? {
        val t = input.trim()
        if (videoIdRegex.matches(t)) return t
        val patterns = listOf(
            Regex("""youtu\.be/([A-Za-z0-9_-]{11})"""),
            Regex("""[?&]v=([A-Za-z0-9_-]{11})"""),
            Regex("""youtube\.com/(?:shorts|live|embed|v)/([A-Za-z0-9_-]{11})"""),
        )
        for (p in patterns) {
            p.find(t)?.let { return it.groupValues[1] }
        }
        return null
    }

    /** Share of letters that are uppercase (used to flag ALL-CAPS titles). */
    fun upperRatio(text: String): Double {
        val letters = text.filter { it.isLetter() }
        if (letters.isEmpty()) return 0.0
        return letters.count { it.isUpperCase() }.toDouble() / letters.length
    }

    fun toTitleCase(text: String): String =
        text.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }.joinToString(" ") { w ->
            if (w.length <= 3 && w.all { it.isUpperCase() }) w
            else w.replaceFirstChar { c -> c.uppercaseChar() }
        }

    /** "gta 6 tips" -> "#Gta6Tips" */
    fun toHashtag(text: String): String? {
        val parts = words(text)
        if (parts.isEmpty()) return null
        val body = parts.joinToString("") { p -> p.replaceFirstChar { it.uppercaseChar() } }
        return if (body.length > 1) "#$body" else null
    }
}
