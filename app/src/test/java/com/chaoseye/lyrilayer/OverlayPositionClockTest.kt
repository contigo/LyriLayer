package com.chaoseye.lyrilayer
import org.junit.Assert.assertEquals
import org.junit.Test
class OverlayPositionClockTest {
    @Test fun seekAndPauseUseLatestSnapshot(){
        assertEquals(1200L,OverlayTiming.position(1000,100,200,2f,true,5000))
        assertEquals(300L,OverlayTiming.position(300,200,200,1f,true,5000))
        assertEquals(300L,OverlayTiming.position(300,200,900,1f,false,5000))
    }
    @Test fun invalidClockAndSpeedDoNotExtrapolate(){
        assertEquals(100L,OverlayTiming.position(100,200,100,1f,true,0))
        assertEquals(100L,OverlayTiming.position(100,100,200,Float.NaN,true,0))
        assertEquals(0L,OverlayTiming.position(-1,100,200,1f,true,0))
    }
    @Test fun saturatesAndClamps(){
        assertEquals(Long.MAX_VALUE,OverlayTiming.position(Long.MAX_VALUE-1,1,100,2f,true,0))
        assertEquals(500L,OverlayTiming.position(490,100,200,1f,true,500))
        assertEquals(Long.MAX_VALUE,OverlayTiming.adjustedPosition(1,Long.MIN_VALUE))
        assertEquals(-100L,OverlayTiming.adjustedPosition(0,100))
    }
}
