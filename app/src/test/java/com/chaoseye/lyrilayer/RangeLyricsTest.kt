package com.chaoseye.lyrilayer

import org.junit.Assert.*
import org.junit.Test

class RangeLyricsTest {
    private val track=Track("Song","Artist","Album",5000,"content://music/1")
    private val old=Lyric(track.key,"before\nold\nafter","[ar:Artist]\n[00:01.00]before\n[00:02.00]old\n[00:03.00]after",offset=100)
    @Test fun preservesOutsideAndOffset() {
        val range=LyricRange(2100,3100)
        val merged=RangeLyrics.merge(old,range,"[00:02.150]replacement")
        assertEquals(listOf(Line(1000,"before"),Line(2050,"replacement"),Line(3000,"after")),Lrc.parse(merged.synced))
        assertEquals("before\nreplacement\nafter",merged.plain)
        assertEquals(100L,merged.offset)
        assertTrue(merged.synced.contains("[ar:Artist]"))
        assertTrue(merged.edited)
        assertEquals("before\nold\nafter",old.plain)
    }
    @Test fun excludesEndAndRejectsInvalidCandidates() {
        val range=LyricRange(2100,3100)
        for(raw in listOf("", "[00:03.10]end", "[00:02.09]before", "[00:02.20]a\n[00:02.20]b", "not LRC", "[00:02.20]a[00:02.30]b")){
            assertTrue(raw,runCatching{RangeLyrics.merge(old,range,raw)}.isFailure)
        }
    }
    @Test fun embeddedOffsetAndMultipleTimestampsPreserveEffectiveTimes() {
        val lyric=old.copy(offset=0,plain="",synced="[offset:100]\n[00:00.90][00:03.90]repeat\n[00:01.90]old")
        val merged=RangeLyrics.merge(lyric,LyricRange(2000,3000),"[00:02.50]new")
        assertEquals(listOf(Line(1000,"repeat"),Line(2500,"new"),Line(4000,"repeat")),Lrc.parse(merged.synced))
    }
    @Test fun divergentPlainIsIneligible() {
        assertTrue(RangeLyrics.eligible(track,old))
        assertFalse(RangeLyrics.eligible(track,old.copy(plain="different")))
        assertFalse(RangeLyrics.eligible(track.copy(excluded=true),old))
    }
}
