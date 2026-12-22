package com.nuvio.tv.ui.screens.stream

import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.domain.model.StreamBehaviorHints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BishStreamFactsTest {

    private fun stream(name: String?, title: String?, filename: String? = null, size: Long? = null) = Stream(
        name = name, title = title, description = null, url = "https://example.com/v.mkv", ytId = null,
        infoHash = null, fileIdx = null, externalUrl = null,
        behaviorHints = StreamBehaviorHints(
            notWebReady = null, bingeGroup = null, countryWhitelist = null, proxyHeaders = null,
            videoSize = size, filename = filename
        ),
        addonName = "Addon", addonLogo = null
    )

    @Test
    fun `reads a full release name`() {
        val facts = BishStreamFacts.of(
            stream("Addon\n4k DV | HDR", "Title.2160p.BluRay.REMUX.HEVC.DV.HDR.TrueHD.7.1.Atmos-GRP\n👤 214 💾 22.4 GB")
        )
        assertEquals("4K", facts.resolutionLabel)
        assertEquals("Blu-ray remux · HEVC", facts.headline)
        assertEquals(listOf("DOLBY VISION", "HDR", "ATMOS", "7.1"), facts.tags)
        assertEquals("22.4 GB", facts.sizeLabel)
        assertEquals(214, facts.seeds)
        assertFalse(facts.isCached)
        assertTrue(BishStreamFilter.UHD.matches(facts))
        assertTrue(BishStreamFilter.HDR.matches(facts))
        assertFalse(BishStreamFilter.FHD.matches(facts))
    }

    @Test
    fun `spots cached sources and exact sizes`() {
        val facts = BishStreamFacts.of(
            stream("[RD+] Addon\n1080p", "Title.1080p.WEB-DL.DDP5.1.H.264-GRP", size = 4L * 1024 * 1024 * 1024)
        )
        assertEquals("1080P", facts.resolutionLabel)
        assertEquals("WEB-DL · H.264", facts.headline)
        assertTrue(facts.isCached)
        assertEquals("4.0 GB", facts.sizeLabel)
        assertTrue(BishStreamFilter.FHD.matches(facts))
    }

    @Test
    fun `leaves unknown sources blank`() {
        val facts = BishStreamFacts.of(stream("Addon", "Watch here"))
        assertNull(facts.resolutionLabel)
        assertNull(facts.headline)
        assertNull(facts.sizeLabel)
        assertTrue(facts.tags.isEmpty())
        assertTrue(BishStreamFilter.ALL.matches(facts))
        assertFalse(BishStreamFilter.UHD.matches(facts))
    }

    @Test
    fun `labels the stream now playing`() {
        assertEquals("4K", bishResolutionLabel("Addon\n4k", null))
        assertEquals("1080P", bishResolutionLabel("Addon", "Title.1080p.WEB-DL"))
        assertNull(bishResolutionLabel(null, "Title"))
    }
}
