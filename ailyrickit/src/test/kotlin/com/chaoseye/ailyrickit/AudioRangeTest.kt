package com.chaoseye.ailyrickit

import com.chaoseye.ailyrickit.engine.AudioRange
import com.chaoseye.ailyrickit.engine.ExtractionResult
import com.chaoseye.ailyrickit.quality.LyricQualityPolicy.Segment
import org.junit.Assert.*
import org.junit.Test

class AudioRangeTest {
    @Test fun cropsOnlyRequestedFrames() {
        val pcm=FloatArray(1600){it.toFloat()}
        assertArrayEquals(pcm.copyOfRange(160,480),AudioRange.crop(pcm,10,30),0f)
        assertTrue(runCatching{AudioRange.crop(pcm,100,110)}.isFailure)
    }
    @Test fun offsetsAllResultTimelines() {
        val result=ExtractionResult("ko",listOf(Segment("a",10,30)),listOf(Segment("b",40,50)),listOf(60L..69L),1,2)
        val shifted=AudioRange.absolute(result,1000)
        assertEquals(1010L,shifted.lines.single().startMs)
        assertEquals(1050L,shifted.review.single().endMs)
        assertEquals(1060L..1069L,shifted.unresolvedWindows.single())
        assertEquals(10L,result.lines.single().startMs)
    }
}
