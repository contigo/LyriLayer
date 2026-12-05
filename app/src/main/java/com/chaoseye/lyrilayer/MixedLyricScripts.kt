package com.chaoseye.lyrilayer

/** Script hints only. Han characters alone cannot identify Japanese. */
internal object MixedLyricScripts {
    fun detect(lines:List<String>):List<String>{
        var hangul=false
        var latin=false
        var kana=false
        for(line in lines){
            var i=0
            while(i<line.length){
                val cp=line.codePointAt(i)
                i+=Character.charCount(cp)
                if(!Character.isLetter(cp))continue
                when(Character.UnicodeScript.of(cp)){
                    Character.UnicodeScript.HANGUL->hangul=true
                    Character.UnicodeScript.LATIN->latin=true
                    Character.UnicodeScript.HIRAGANA,Character.UnicodeScript.KATAKANA->kana=true
                    else->Unit
                }
            }
        }
        return buildList{
            if(hangul)add("한글")
            if(latin)add("라틴 문자")
            if(kana)add("가나")
        }
    }
}
