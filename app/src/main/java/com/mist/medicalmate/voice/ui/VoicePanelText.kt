package com.mist.medicalmate.voice.ui

/**
 * 막대가 묻는 말을 문장마다 줄을 바꾼다(#284). "어디가 아프세요? 이 중에서 말씀해 주세요"가 한 줄에
 * 이어지면 무엇을 묻고 무엇을 하라는지가 섞여 읽힌다. 마침표·물음표·느낌표 뒤의 띄어쓰기를 줄바꿈으로
 * 바꾼다. 폭을 넘는 문장은 글꼴의 어절 단위 줄바꿈이 맡는다.
 */
internal fun String.sentencePerLine(): String = replace(SENTENCE_GAP, "\n")

/** 막대가 고를 것. [note]는 오른쪽에 적는 말("담음")이다. */
internal data class VoiceChoice(val text: String, val note: String? = null)

/**
 * 물음에서 떼어 낸 고를 것. [title]은 목록 바로 위의 안내("이 중에서 말씀해 주세요")이고 [rest]는 남은 물음이다.
 */
internal data class VoiceChoices(val title: String?, val items: List<VoiceChoice>, val rest: String?)

/**
 * 물음을 고를 것과 남은 물음으로 나눈다(#320). 화면들이 고를 것을 "· 어깨"나 "1. 질문" 꼴로 한 줄에 하나씩 적는다.
 * 목록 바로 위 줄이 물음표로 끝나지 않으면 목록의 안내로 보고 머리에 올린다. "(담음)"은 오른쪽에 적는다.
 */
internal fun splitChoices(question: String): VoiceChoices {
    val lines = question.lines().filter { it.isNotBlank() }
    val first = lines.indexOfFirst { CHOICE_LINE.containsMatchIn(it) }
    if (first < 0) return VoiceChoices(title = null, items = emptyList(), rest = question)
    val titleIndex = (first - 1).takeIf { it >= 0 && !lines[it].trimEnd().endsWith("?") }
    val items =
        lines.filter { CHOICE_LINE.containsMatchIn(it) }.map { line ->
            val text = line.replace(CHOICE_LINE, "").trim()
            val marked = text.endsWith(MARKED)
            VoiceChoice(text = text.removeSuffix(MARKED).trim(), note = MARKED_NOTE.takeIf { marked })
        }
    val rest =
        lines.filterIndexed { index, line -> index != titleIndex && !CHOICE_LINE.containsMatchIn(line) }
            .joinToString("\n")
            .ifBlank { null }
    return VoiceChoices(title = titleIndex?.let { lines[it].trim() }, items = items, rest = rest)
}

/** 고를 것의 줄 머리. "· 어깨", "2. 약 먹어도 되나요?". */
private val CHOICE_LINE = Regex("""^\s*(?:·|\d{1,2}\.)\s+""")

private const val MARKED = "(담음)"

private const val MARKED_NOTE = "담음"

/** 문장 끝 뒤의 띄어쓰기. 닫는 따옴표가 붙어 있어도 본다. "…해 주세요." 다음 줄. "1. "의 번호 뒤는 아니다(#324). */
private val SENTENCE_GAP = Regex("""(?<![0-9]\.)(?<=[.?!]["”']?)[ \t]+""")
