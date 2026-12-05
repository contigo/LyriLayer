package com.chaoseye.lyrilayer

import android.os.Debug
import android.os.Process
import android.os.SystemClock

/** Event-driven measurements, no timer or polling. */
internal class StageDurations(private val now:()->Long) {
    private val start=now()
    private var last=start
    private var current:String?=null
    private val totals=linkedMapOf<String,Long>()
    fun stage(name:String) {
        if(name==current)return
        val t=now()
        current?.let{totals[it]=(totals[it]?:0L)+(t-last).coerceAtLeast(0)}
        current=name
        last=t
    }
    fun finish():Pair<Long,Map<String,Long>> {
        val t=now()
        current?.let{totals[it]=(totals[it]?:0L)+(t-last).coerceAtLeast(0)}
        current=null
        return (t-start).coerceAtLeast(0) to totals.toMap()
    }
}
internal class AiRunMeter {
    private val stages=StageDurations{SystemClock.elapsedRealtime()}
    private val cpuStart=Process.getElapsedCpuTime()
    fun stage(name:String)=stages.stage(name)
    fun finish():String {
        val (elapsed,parts)=stages.finish()
        val cpu=(Process.getElapsedCpuTime()-cpuStart).coerceAtLeast(0)
        val runtime=Runtime.getRuntime()
        val javaMiB=(runtime.totalMemory()-runtime.freeMemory())/1048576L
        val nativeMiB=Debug.getNativeHeapAllocatedSize()/1048576L
        return buildString {
            appendLine("AI 경과 ${elapsed} ms · 프로세스 CPU ${cpu} ms")
            appendLine(parts.entries.joinToString(" · "){ "${it.key} ${it.value} ms" })
            append("종료 시 Java heap ${javaMiB} MiB · native heap ${nativeMiB} MiB (프로세스 전체, 최대치/GPU/RSS 아님)")
        }
    }
}
