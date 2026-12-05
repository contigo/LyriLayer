package com.chaoseye.lyrilayer

import com.chaoseye.ailyrickit.engine.ExtractionResult

/** Review flags are heuristic, not a measured lyric accuracy score. */
internal data class AiQualityReport(val candidateCount:Int,val windowCount:Int,val details:String) {
    val needsReview get()=candidateCount>0||windowCount>0
    val summary get()="의심 가사 ${candidateCount}줄 · 미해결 구간 ${windowCount}개"
    companion object {
        fun from(result:ExtractionResult):AiQualityReport {
            val candidates=result.review
            val windows=result.unresolvedWindows
            val details=if(candidates.isEmpty()&&windows.isEmpty())"" else buildString {
                appendLine("의심 후보는 자동 삽입하지 않습니다. 미해결 구간은 실제 누락 확정이 아닙니다.")
                for(line in candidates)appendLine("[${LyricDisplay.timestamp(line.startMs)} – ${LyricDisplay.timestamp(line.endMs)}] ${line.text}")
                for(window in windows)appendLine("미해결 구간: ${LyricDisplay.timestamp(window.first)} – ${LyricDisplay.timestamp(window.last+1)}")
            }.trimEnd()
            return AiQualityReport(candidates.size,windows.size,details)
        }
    }
}
