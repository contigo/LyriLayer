package com.chaoseye.lyrilayer

import kotlin.math.ceil

internal object OverlayTiming {
    const val SAFETY_MS=5000L
    const val FALLBACK_MS=500L

    fun position(base:Long,updated:Long,now:Long,speed:Float,playing:Boolean,duration:Long):Long {
        val start=base.coerceAtLeast(0L)
        val delta=if(playing&&base>=0&&updated>0&&now>=updated&&speed.isFinite()&&speed>0f)
            ((now-updated).toDouble()*speed.toDouble()).toLong() else 0L
        val value=if(delta>Long.MAX_VALUE-start)Long.MAX_VALUE else start+delta
        return value.coerceAtMost(if(duration>0)duration else Long.MAX_VALUE)
    }
    fun adjustedPosition(position:Long,offset:Long):Long =
        if(offset<0&&position>Long.MAX_VALUE+offset)Long.MAX_VALUE
        else if(offset>0&&position<Long.MIN_VALUE+offset)Long.MIN_VALUE
        else position-offset

    // A slow safety check covers missed media callbacks, display changes and static lyrics.
    // Timed lyrics wake at the exact next boundary, adjusted for offset and playback speed.
    fun nextDelay(lines:List<Line>,position:Long,offset:Long,speed:Float,hasClock:Boolean,duration:Long):Long {
        if(lines.isEmpty())return SAFETY_MS
        if(!hasClock||!speed.isFinite()||speed<=0f)return FALLBACK_MS
        val next=lines.getOrNull(Lrc.index(lines,adjustedPosition(position,offset))+1)?:return SAFETY_MS
        val target=next.ms.toDouble()+offset.toDouble()
        if(duration>0&&target>duration)return SAFETY_MS
        return ceil((target-position.toDouble())/speed.toDouble()).toLong().coerceIn(1L,SAFETY_MS)
    }
}
