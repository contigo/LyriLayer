package com.chaoseye.lyrilayer

import com.chaoseye.ailyrickit.engine.ExtractionResult

/** Review flags are heuristic, not a measured lyric accuracy score. */
internal data class AiQualityReport(val candidateCount:Int,val windowCount:Int,val details:String,val mixedScript:Boolean=false) {
    val needsReview get()=candidateCount>0||windowCount>0||mixedScript
    val summary get()="의심 가사 ${candidateCount}줄 · 미해결 구간 ${windowCount}개"+if(mixedScript)" · 혼합 문자 검토" else ""
    companion object {
        fun from(result:ExtractionResult):AiQualityReport {
            val candidates=result.review
            val windows=result.unresolvedWindows
            val scripts=MixedLyricScripts.detect(result.lines.map{it.text})
            val mixed=scripts.size>1
            val details=if(candidates.isEmpty()&&windows.isEmpty()&&!mixed)"" else buildString {
                appendLine("의심 후보는 자동 삽입하지 않습니다. 미해결 구간은 실제 누락 확정이 아닙니다.")
                if(mixed){
                    appendLine("혼합 문자: "+scripts.joinToString(" / ")+" · 대표 언어: "+(result.language?:"미확인"))
                    appendLine("문자 종류는 언어 또는 인식 정확도를 확정하지 않습니다. 원문을 유지하고 수동 검토하세요.")
                }
                for(line in candidates)appendLine("[${LyricDisplay.timestamp(line.startMs)} – ${LyricDisplay.timestamp(line.endMs)}] ${line.text}")
                for(window in windows)appendLine("미해결 구간: ${LyricDisplay.timestamp(window.first)} – ${LyricDisplay.timestamp(window.last+1)}")
            }.trimEnd()
            return AiQualityReport(candidates.size,windows.size,details,mixed)
        }
    }
}
