package com.chaoseye.lyrilayer

/** Audio timeline, inclusive start / exclusive end. */
internal data class LyricRange(val startMs:Long,val endMs:Long) {
    init { require(startMs>=0 && endMs>startMs && endMs<=720000L) }
    operator fun contains(ms:Long)=ms>=startMs && ms<endMs
    fun label()=time(startMs)+" – "+time(endMs)
    companion object { fun time(ms:Long)=java.lang.String.format(java.util.Locale.ROOT,"%02d:%02d.%03d",ms/60000,(ms/1000)%60,ms%1000) }
}

internal object RangeLyrics {
    private val draftLine=Regex("""^\[(\d{1,5}:[0-5]\d(?:[.:]\d{1,3})?)](.*)$""")
    private val anyStamp=Regex("""\[\d+:\d{2}(?:[.:]\d{1,3})?]""")
    private val metadataOffset=Regex("""\[offset:[+-]?\d+]""",RegexOption.IGNORE_CASE)

    fun eligible(track:Track, lyric:Lyric?):Boolean {
        if(lyric==null||track.excluded||track.uri.isBlank()||track.duration !in 1L..720000L||
            MusicRules.excluded("",track.fileName,track.title)||lyric.status!="FOUND")return false
        val lines=Lrc.parse(lyric.synced).filter{it.text.isNotBlank()}
        // A separately kept, divergent plain lyric cannot be spliced safely.
        return lines.isNotEmpty() && (lyric.plain.isBlank()||PlainSync.rows(lyric.plain)==lines.map{it.text})
            && lyric.offset in -720000L..720000L
    }

    fun candidate(raw:String, range:LyricRange):List<Line> {
        val lines=raw.lineSequence().filter{it.isNotBlank()}.map{row->
            val m=draftLine.matchEntire(row.trim())?:error("LRC 형식이 올바르지 않습니다.")
            val time=PlainSync.parseTime(m.groupValues[1])?:error("시간 형식이 올바르지 않습니다.")
            val text=m.groupValues[2].trim()
            require(time in range && text.isNotBlank() && !anyStamp.containsMatchIn(text) && !metadataOffset.containsMatchIn(text)) {
                "선택 구간 안의 유효한 가사만 입력하세요."
            }
            Line(time,text)
        }.toList()
        require(lines.isNotEmpty()){"빈 후보로 기존 가사를 삭제할 수 없습니다."}
        require(lines.zipWithNext().all{(x,y)->x.ms<y.ms}){"시간은 중복 없이 순서대로 입력하세요."}
        return lines
    }

    fun original(lyric:Lyric,range:LyricRange)=Lrc.parse(lyric.synced)
        .filter{it.ms+lyric.offset in range}
        .map{it.copy(ms=it.ms+lyric.offset)}

    /** Preserve effective timestamps/text outside range and the independent user offset.
     * Normalize LRC timestamp formatting and embedded offset; keep non-timestamp headers. */
    fun merge(lyric:Lyric,range:LyricRange,draft:String):Lyric {
        val inserted=candidate(draft,range).map{
            val stored=it.ms-lyric.offset
            require(stored>=0){"현재 싱크 보정값으로 저장할 수 없는 시간입니다."}
            it.copy(ms=stored)
        }
        val unchanged=Lrc.parse(lyric.synced).filterNot{it.ms+lyric.offset in range}
        val merged=(unchanged+inserted).sortedBy{it.ms}
        val headers=lyric.synced.lineSequence().map{metadataOffset.replace(it,"")}
            .filter{it.isNotBlank()&&!anyStamp.containsMatchIn(it)}.toList()
        val raw=(headers+PlainSync.lrc(merged)).joinToString("\n")
        check(Lrc.parse(raw)==merged.distinct()){"기존 가사를 안전하게 병합할 수 없습니다."}
        return lyric.copy(plain=merged.filter{it.text.isNotBlank()}.joinToString("\n"){it.text},
            synced=raw,edited=true,fetched=System.currentTimeMillis())
    }
}

internal data class RangeReview(val track:Track,val baseline:Lyric,val range:LyricRange,
    val draft:String,val qualityDetails:String)
