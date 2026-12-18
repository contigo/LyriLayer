package com.chaoseye.ailyrickit.engine

/** Half-open interval in 16 kHz PCM. Source audio is never modified. */
internal object AudioRange {
    fun crop(pcm: FloatArray, startMs: Long, endMs: Long): FloatArray {
        require(startMs >= 0 && endMs > startMs && endMs <= 720000L)
        val first = startMs * 16
        val last = endMs * 16
        // Container duration can differ slightly from decoded frame count.
        require(first < pcm.size && last <= pcm.size.toLong() + 1600) {
            "Selected interval exceeds decoded audio"
        }
        return pcm.copyOfRange(first.toInt(), minOf(last, pcm.size.toLong()).toInt())
    }
    fun absolute(result: ExtractionResult, startMs: Long): ExtractionResult = result.copy(
        lines = result.lines.map { it.copy(startMs = it.startMs + startMs, endMs = it.endMs + startMs) },
        review = result.review.map { it.copy(startMs = it.startMs + startMs, endMs = it.endMs + startMs) },
        unresolvedWindows = result.unresolvedWindows.map { (it.first + startMs)..(it.last + startMs) }
    )
}
