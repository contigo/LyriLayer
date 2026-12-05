package com.chaoseye.lyrilayer
import org.junit.Assert.*
import org.junit.Test
class StageDurationsTest {
    @Test fun repeatedEventsDoNotResetStage(){
        var t=0L
        val meter=StageDurations{t}
        meter.stage("prepare");t=10;meter.stage("prepare");t=20;meter.stage("decode");t=50
        val (total,parts)=meter.finish()
        assertEquals(50L,total)
        assertEquals(mapOf("prepare" to 20L,"decode" to 30L),parts)
    }
    @Test fun recurringStageAccumulates(){
        var t=0L
        val meter=StageDurations{t}
        meter.stage("a");t=10;meter.stage("b");t=20;meter.stage("a");t=40
        assertEquals(mapOf("a" to 30L,"b" to 10L),meter.finish().second)
    }
}
