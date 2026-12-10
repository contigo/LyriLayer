package com.chaoseye.lyrilayer

import org.junit.Assert.*
import org.junit.Test

class SyncBoundaryRegressionTest {
    @Test fun extremeOffsetsDoNotWrap(){
        assertEquals(Long.MAX_VALUE,Lrc.parse("[offset:9223372036854775807]\n[00:01.000]a").single().ms)
        assertEquals(0L,Lrc.parse("[offset:-9223372036854775808]\n[00:01.000]a").single().ms)
    }
    @Test fun identicalDuplicatesRemovedButDifferentTextPreserved(){
        assertEquals(listOf(Line(1000,"a"),Line(1000,"b")),Lrc.parse("[00:01]a\n[00:01]a\n[00:01]b"))
    }
    @Test fun millisecondRoundTrip(){
        val lines=listOf(Line(1,"a"),Line(1009,"b"),Line(1010,"c"))
        assertEquals(lines,Lrc.parse(PlainSync.lrc(lines)))
    }
    @Test fun boundaries(){
        assertFalse(PlainSync.valid(listOf(0L,1000L),1000))
        assertFalse(PlainSync.valid(listOf(1L,1L),1000))
        assertTrue(PlainSync.valid(listOf(0L,999L),1000))
        assertEquals(-1,Lrc.index(listOf(Line(1,"a")),0))
    }
}
