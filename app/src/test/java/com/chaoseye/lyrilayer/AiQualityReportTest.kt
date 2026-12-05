package com.chaoseye.lyrilayer

import com.chaoseye.ailyrickit.engine.ExtractionResult
import com.chaoseye.ailyrickit.quality.LyricQualityPolicy as P
import org.junit.Assert.*
import org.junit.Test

class AiQualityReportTest {
    @Test fun findingsRemainSeparateFromLrc(){
        val clean=P.Segment("hello",1000,2000,.9)
        val suspect=P.Segment("구독과 좋아요",3000,4000,.95)
        val result=ExtractionResult("ko",listOf(clean),listOf(suspect),listOf(3000L until 6000L),1,2)
        val quality=AiQualityReport.from(result)
        assertTrue(quality.needsReview)
        assertEquals(1,quality.candidateCount)
        assertEquals(1,quality.windowCount)
        assertTrue(quality.details.contains(suspect.text))
        assertFalse(result.lrc.contains(suspect.text))
        assertFalse(AiAutoSave.allowed(AiQueueRules.EXTRACT,true,true,true,1,0,quality.needsReview))
    }
    @Test fun mixedScriptsRequireReviewWithoutChangingLyrics(){
        val lines=listOf(P.Segment("사랑 love",1000,2000,.9),P.Segment("君が好き",3000,4000,.9))
        val result=ExtractionResult("ko",lines,emptyList(),emptyList(),1,2)
        val quality=AiQualityReport.from(result)
        assertTrue(quality.mixedScript)
        assertTrue(quality.needsReview)
        assertTrue(quality.details.contains("가나"))
        assertTrue(result.lrc.contains("사랑 love"))
        assertTrue(result.lrc.contains("君が好き"))
        assertFalse(AiAutoSave.allowed(AiQueueRules.EXTRACT,true,true,true,2,0,quality.needsReview))
    }
    @Test fun scriptHintsDoNotGuessLanguageFromHanOrPunctuation(){
        assertEquals(listOf("가나"),MixedLyricScripts.detect(listOf("君が好き！123")))
        assertEquals(listOf("한글"),MixedLyricScripts.detect(listOf("사랑 漢字 123")))
        assertEquals(listOf("라틴 문자"),MixedLyricScripts.detect(listOf("café Ａ")))
        assertTrue(MixedLyricScripts.detect(listOf("漢字 123 !")).isEmpty())
        assertEquals(listOf("한글","라틴 문자","가나"),MixedLyricScripts.detect(listOf("한글","Hello","カナ")))
    }
    @Test fun cleanResultAndGapOnly(){
        val clean=ExtractionResult("en",emptyList(),emptyList(),emptyList(),1,1)
        assertFalse(AiQualityReport.from(clean).needsReview)
        assertTrue(AiQualityReport.from(clean.copy(unresolvedWindows=listOf(0L until 1000L))).needsReview)
    }
}
