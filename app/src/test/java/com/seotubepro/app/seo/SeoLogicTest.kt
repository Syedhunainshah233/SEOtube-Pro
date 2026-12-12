package com.seotubepro.app.seo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SeoLogicTest {

    @Test
    fun extractsYouTubeIds() {
        assertEquals("dQw4w9WgXcQ", SeoText.extractYouTubeId("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=10s"))
        assertEquals("dQw4w9WgXcQ", SeoText.extractYouTubeId("https://youtu.be/dQw4w9WgXcQ?si=abc"))
        assertEquals("dQw4w9WgXcQ", SeoText.extractYouTubeId("https://youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", SeoText.extractYouTubeId("dQw4w9WgXcQ"))
        assertNull(SeoText.extractYouTubeId("https://www.tiktok.com/@a/video/123"))
    }

    @Test
    fun detectsPlatformFromUrl() {
        assertEquals(Platform.YOUTUBE_SHORTS, Platform.fromUrl("https://youtube.com/shorts/abc"))
        assertEquals(Platform.TIKTOK, Platform.fromUrl("https://www.tiktok.com/@x/video/1"))
        assertEquals(Platform.INSTAGRAM, Platform.fromUrl("https://www.instagram.com/reel/xyz/"))
        assertEquals(Platform.FACEBOOK, Platform.fromUrl("https://fb.watch/abc"))
    }

    @Test
    fun parsesDurations() {
        assertEquals(3723, SeoText.parseIsoDuration("PT1H2M3S"))
        assertEquals(45, SeoText.parseIsoDuration("PT45S"))
        assertEquals(95, SeoText.parseUserDuration("1:35"))
        assertEquals(95, SeoText.parseUserDuration("95"))
        assertNull(SeoText.parseUserDuration("abc"))
    }

    @Test
    fun validatesChapters() {
        assertTrue(SeoText.checkChapters("0:00 Intro\n0:30 Part one\n2:00 Part two").valid)
        assertFalse(SeoText.checkChapters("0:10 Intro\n0:30 A\n2:00 B").valid)
        assertFalse(SeoText.checkChapters("0:00 Intro\n0:05 A\n2:00 B").valid)
        assertEquals(0, SeoText.checkChapters("no chapters").found)
    }

    @Test
    fun hashtagsBecomeOneWord() {
        assertEquals("#Gta6Tips", SeoText.toHashtag("gta 6 tips"))
        assertEquals(listOf("#gta6", "#gaming"), SeoText.extractHashtags("Best #gta6 tips #gaming"))
    }

    @Test
    fun generatedYouTubeContentScoresHigh() {
        val g = ContentGenerator.generate(GenerateRequest(Platform.YOUTUBE, "GTA 6 gameplay", "gta 6 tips"))
        assertTrue(g.titles.isNotEmpty())
        assertTrue(g.titles.all { it.length <= 100 })
        assertTrue(g.hashtags.size in 1..5)
        assertTrue(g.tags.sumOf { it.length } + g.tags.size <= 500)
        val r = SeoScorer.score(
            VideoInput(
                platform = Platform.YOUTUBE,
                keyword = "gta 6 tips",
                title = g.titles.first(),
                description = g.description,
                tags = g.tags,
                durationSeconds = 600,
                hasCustomThumbnail = true,
                hasCaptions = true,
                isHd = true,
            ),
        )
        assertFalse(r.includesEngagement)
        assertTrue("score was ${r.score}: ${r.items}", r.score >= 85)
    }

    @Test
    fun instagramGeneratorRespectsFiveHashtags() {
        val g = ContentGenerator.generate(GenerateRequest(Platform.INSTAGRAM, "street food lahore", "lahore street food", listOf("desi food", "food vlog", "pakistan")))
        assertTrue(g.hashtags.size <= 5)
        assertTrue(SeoText.extractHashtags(g.description).size <= 5)
        assertTrue(g.description.length <= 2200)
    }

    @Test
    fun instagramOverFiveHashtagsGetsZero() {
        val r = SeoScorer.score(
            VideoInput(Platform.INSTAGRAM, keyword = "food", description = "Best food in town #a #b #c #d #e #f"),
        )
        assertEquals(0.0, r.items.first { it.name == "Hashtags" }.earned, 0.001)
    }

    @Test
    fun emptyInputScoresLow() {
        val r = SeoScorer.score(VideoInput(Platform.TIKTOK))
        assertTrue(r.score < 20)
        val y = SeoScorer.score(VideoInput(Platform.YOUTUBE))
        assertTrue(y.score < 20)
    }

    @Test
    fun engagementIncludedWhenViewsKnown() {
        val r = SeoScorer.score(
            VideoInput(Platform.YOUTUBE, title = "Some video title here", views = 1000, likes = 40, comments = 5),
        )
        assertTrue(r.includesEngagement)
        val e = r.items.first { it.name == SeoScorer.ENGAGEMENT }
        assertEquals(35.0, e.earned, 0.01)
    }

    @Test
    fun keepsAcronymsAndAvoidsDuplicateTips() {
        val g = ContentGenerator.generate(GenerateRequest(Platform.YOUTUBE, "GTA 6 gameplay secrets", "gta 6 tips"))
        assertTrue(g.titles.first(), g.titles.first().contains("GTA 6 Tips"))
        assertTrue(g.hashtags.toString(), "#GTA6Tips" in g.hashtags)
        assertFalse(g.hashtags.toString(), g.hashtags.any { it.contains("TipsTips") })
        assertFalse(g.hashtags.toString(), "#Tips" in g.hashtags)
    }
}
