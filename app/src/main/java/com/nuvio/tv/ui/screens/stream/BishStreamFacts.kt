package com.nuvio.tv.ui.screens.stream

import com.nuvio.tv.core.streams.StreamRankingFacts
import com.nuvio.tv.core.streams.StreamReleaseQuality
import com.nuvio.tv.domain.model.Stream
import com.nuvio.tv.domain.model.StreamDebridCacheState
import java.util.Collections
import java.util.Locale

/** The quick filters beside the bishPLAY source list. */
enum class BishStreamFilter(val label: String?) {
    ALL(null),
    UHD("4K"),
    FHD("1080P"),
    HDR("HDR");

    internal fun matches(facts: BishStreamFacts): Boolean = when (this) {
        ALL -> true
        UHD -> facts.resolution == 2160
        FHD -> facts.resolution == 1080
        HDR -> facts.isHdr
    }
}

private fun labelFor(resolution: Int): String? = when {
    resolution >= 2160 -> "4K"
    resolution >= 1440 -> "1440P"
    resolution >= 1080 -> "1080P"
    resolution >= 720 -> "720P"
    resolution > 0 -> "SD"
    else -> null
}

/** "4K", "1080P"... for the stream now playing, from its own name and description. */
internal fun bishResolutionLabel(vararg texts: String?): String? = texts.asSequence()
    .filterNotNull()
    .map { StreamRankingFacts.parse(it.replace('\n', ' ')).resolution }
    .firstOrNull { it > 0 }
    ?.let(::labelFor)

/** What a source row shows, read from the addon's own free-text name and description. */
internal data class BishStreamFacts(
    val resolution: Int,
    /** "4K", "1080P", "SD"... or null when the source does not say. */
    val resolutionLabel: String?,
    /** "Blu-ray remux · HEVC", or null when nothing was recognised. */
    val headline: String?,
    val tags: List<String>,
    val isHdr: Boolean,
    val isCached: Boolean,
    val seeds: Int?,
    val sizeLabel: String?
) {
    companion object {
        /** Rows re-read their facts on every scroll, so keep the last few hundred. */
        private const val CACHE_SIZE = 800
        private val cache: MutableMap<String, BishStreamFacts> = Collections.synchronizedMap(
            object : LinkedHashMap<String, BishStreamFacts>(64, 0.75f, true) {
                override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, BishStreamFacts>): Boolean =
                    size > CACHE_SIZE
            }
        )
        private val seedsPattern = Regex("👤\\s*(\\d{1,6})")
        private val sizePattern = Regex("(\\d+(?:[.,]\\d+)?)\\s*(TB|GB|GiB|MB|MiB)\\b", RegexOption.IGNORE_CASE)
        private val cachedPattern = Regex("\\[[A-Z]{2,3}\\+]|⚡")
        private val surround = Regex("(?<!\\d)([57])[ .]1(?!\\d)")

        fun of(stream: Stream): BishStreamFacts {
            val filename = stream.behaviorHints?.filename.orEmpty()
            val key = listOf(
                stream.quality, stream.name, stream.title, stream.description, filename,
                stream.behaviorHints?.videoSize?.toString(), stream.debridCacheStatus?.state?.name
            ).joinToString("\u0000")
            cache[key]?.let { return it }
            return parse(stream, filename).also { cache[key] = it }
        }

        private fun parse(stream: Stream, filename: String): BishStreamFacts {
            val name = listOfNotNull(stream.quality, stream.name).joinToString(" ").flat()
            val body = listOfNotNull(stream.title, stream.description.takeIf { it != stream.title })
                .joinToString(" ").flat()
            val everything = "$name $filename $body"
            val facts = StreamRankingFacts.parse(everything)
            // The label and file name are the most reliable places to read the resolution from.
            val resolution = sequenceOf(name, filename, body)
                .map { StreamRankingFacts.parse(it).resolution }
                .firstOrNull { it > 0 } ?: 0
            val label = when {
                resolution >= 720 -> labelFor(resolution)
                resolution > 0 || facts.quality == StreamReleaseQuality.DVD -> "SD"
                facts.quality == StreamReleaseQuality.CAM -> "CAM"
                else -> null
            }
            val release = when (facts.quality) {
                StreamReleaseQuality.REMUX -> "Blu-ray remux"
                StreamReleaseQuality.BLURAY -> "Blu-ray"
                StreamReleaseQuality.WEB_DL -> "WEB-DL"
                StreamReleaseQuality.WEBRIP -> "WEBRip"
                StreamReleaseQuality.HDTV -> "HDTV"
                StreamReleaseQuality.DVD -> "DVD"
                StreamReleaseQuality.CAM -> "Cam recording"
                StreamReleaseQuality.UNKNOWN -> null
            }
            val codec = when (facts.codec) {
                "HEVC" -> "HEVC"
                "AV1" -> "AV1"
                "AVC" -> "H.264"
                else -> null
            }
            val hasDv = "DV" in facts.visual
            val hasHdr = "HDR" in facts.visual
            val tags = buildList {
                if (hasDv) add("DOLBY VISION")
                if ("HDR10_PLUS" in facts.visual) add("HDR10+") else if (hasHdr) add("HDR")
                when {
                    "ATMOS" in facts.audio -> add("ATMOS")
                    "TRUEHD" in facts.audio -> add("TRUEHD")
                    "DTS_HD" in facts.audio -> add("DTS-HD")
                    "DDP" in facts.audio -> add("DD+")
                }
                surround.find(everything)?.let { add("${it.groupValues[1]}.1") }
            }.take(4)
            return BishStreamFacts(
                resolution = resolution,
                resolutionLabel = label,
                headline = listOfNotNull(release, codec).joinToString(" · ").takeIf { it.isNotBlank() },
                tags = tags,
                isHdr = hasDv || hasHdr,
                isCached = stream.debridCacheStatus?.state == StreamDebridCacheState.CACHED ||
                    cachedPattern.containsMatchIn(name),
                seeds = seedsPattern.find(body)?.groupValues?.get(1)?.toIntOrNull(),
                sizeLabel = stream.behaviorHints?.videoSize?.takeIf { it > 0 }?.let(::formatSize)
                    ?: sizePattern.find(body)?.let {
                        "${it.groupValues[1].replace(',', '.')} ${it.groupValues[2].uppercase(Locale.US).replace("IB", "B")}"
                    }
            )
        }

        private fun String.flat(): String = replace('\n', ' ').replace('\r', ' ')

        private fun formatSize(bytes: Long): String {
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return if (gb >= 1.0) {
                String.format(Locale.US, "%.1f GB", gb)
            } else {
                String.format(Locale.US, "%.0f MB", bytes / (1024.0 * 1024.0))
            }
        }
    }
}
