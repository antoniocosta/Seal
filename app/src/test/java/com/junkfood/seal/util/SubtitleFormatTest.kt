package com.junkfood.seal.util

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Some extractors list subtitle entries without a url, for example lyrics on music.163.com, and that
 * made the whole video info fail to parse.
 *
 * See https://github.com/JunkFood02/Seal/issues/2303
 */
class SubtitleFormatTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun subtitleWithoutUrlParses() {
        val info =
            json.decodeFromString<VideoInfo>(
                """{"id":"1","title":"t","subtitles":{"lyrics_merged":[{"ext":"lrc","data":"x"}],"en":[{"ext":"vtt","url":"https://example.com/en.vtt"}]}}"""
            )
        assertEquals("", info.subtitles["lyrics_merged"]!!.single().url)
        assertEquals("https://example.com/en.vtt", info.subtitles["en"]!!.single().url)
    }
}
