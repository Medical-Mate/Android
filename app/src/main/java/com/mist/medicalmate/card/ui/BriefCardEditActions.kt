package com.mist.medicalmate.card.ui

import com.mist.medicalmate.core.model.MAX_BRIEF_CARD_QUESTIONS
import com.mist.medicalmate.core.model.MAX_BRIEF_CARD_QUESTION_LENGTH

/**
 * 편집 모드에서 카드 사본을 고치는 조작.
 *
 * [BriefCardViewModel]에 얹지 않은 이유는 한 클래스가 화면 조작과 사본 조작을 다 들고 있게
 * 되기 때문이다. 사본 조작만 여섯 가지고, 편집 진입·취소·확인·삭제 확인이 이미 다섯이다.
 *
 * 상태는 [BriefCardUiState.Content] 안에 그대로 둔다. 사본을 따로 흘리면 카드와 사본이 두
 * 흐름으로 갈리고, 화면은 둘을 합쳐 그려야 한다. 그래서 이 클래스는 상태를 갖지 않고
 * [update]로 받은 창구를 통해 [BriefCardDraft]만 고친다.
 *
 * 값이 빈 항목을 지우지 않는다. 편집 중에 글자를 다 지우는 것과 항목을 없애는 것은 다른
 * 일이고, 없애는 조작은 ×로 따로 있다.
 */
class BriefCardEditActions(private val update: ((BriefCardDraft) -> BriefCardDraft) -> Unit) {
    fun onItemValueChange(index: Int, value: String) {
        update { draft ->
            if (index !in draft.items.indices) {
                draft
            } else {
                val items = draft.items.mapIndexed { at, item ->
                    if (at == index) item.copy(value = value) else item
                }
                draft.copy(items = items)
            }
        }
    }

    /**
     * 항목 줄의 ×. 확인을 붙이지 않는다. 개체가 아니라 안의 항목이고 취소가 되돌린다.
     *
     * 줄은 남기고 지웠다는 표시만 한다([BriefCardDraft.removedItems]).
     */
    fun onItemDeleteClick(index: Int) {
        update { draft ->
            if (index !in draft.items.indices) draft else draft.copy(removedItems = draft.removedItems + index)
        }
    }

    fun onQuestionChange(index: Int, value: String) {
        update { draft ->
            if (index !in draft.questions.indices) {
                draft
            } else {
                val question = value.take(MAX_BRIEF_CARD_QUESTION_LENGTH)
                draft.copy(
                    questions = draft.questions.mapIndexed { at, existing ->
                        if (at ==
                            index
                        ) {
                            question
                        } else {
                            existing
                        }
                    },
                )
            }
        }
    }

    fun onQuestionDeleteClick(index: Int) {
        update { draft ->
            when {
                index !in draft.questions.indices -> draft

                // 더한 질문을 지우면 더한 수도 줄인다. 끝의 [BriefCardDraft.addedQuestions]개가 더한 질문이다.
                index >= draft.questions.size - draft.addedQuestions ->
                    draft.copy(questions = draft.questions.withoutAt(index), addedQuestions = draft.addedQuestions - 1)

                else -> draft.copy(questions = draft.questions.withoutAt(index))
            }
        }
    }

    /**
     * `+ 질문 추가`. 입력 필드를 따로 띄우지 않고 목록 끝에 빈 질문을 하나 더한다.
     *
     * 문서의 항목 추가 규칙이다. 빈 항목이 생기고 적으면 그대로 항목이 된다. 번호는 목록
     * 순서가 정하므로 3개였으면 새 질문이 4번이 된다.
     *
     * 상한(#264)에 닿으면 더하지 않는다. 화면이 그 줄을 이미 감추지만 상태 쪽에서도 막아야
     * 서버가 거절할 목록이 만들어지지 않는다.
     */
    fun onQuestionAddClick() {
        update { draft ->
            if (draft.questions.size >=
                MAX_BRIEF_CARD_QUESTIONS
            ) {
                draft
            } else {
                draft.copy(questions = draft.questions + "", addedQuestions = draft.addedQuestions + 1)
            }
        }
    }
}

/** [index]만 빼고 새 목록을 만든다. */
private fun <T> List<T>.withoutAt(index: Int): List<T> = filterIndexed { at, _ -> at != index }
