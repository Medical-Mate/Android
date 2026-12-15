package com.mist.medicalmate.card.ui

import com.mist.medicalmate.card.data.AxisEdit
import com.mist.medicalmate.core.designsystem.MedicalMateSeverity
import java.time.LocalDate

/**
 * 브리핑 카드 한 장.
 *
 * **내용은 AI가 정한다.** 문답에서 주고받은 말을 AI가 카드 모양으로 정리해서 넘겨주고
 * 화면은 그것을 그린다. 그래서 [items]가 목록이다. 부위·시작·느낌처럼 항목을 고정으로
 * 박아 두면 AI가 다른 항목을 보내거나 어떤 항목을 빼는 순간 화면이 못 그린다.
 *
 * [severity]와 [questions], [allergies]는 자리와 모양이 정해진 것들이라 따로 받는다.
 * 강도는 색과 NRS 등가가 붙고, 질문은 번호 pill이 붙고, 알러지는 경고 면에 얹힌다.
 * 이것들을 [items]에 섞으면 그 모양을 잃는다.
 *
 * **[health]와 [allergies]는 AI가 만든 것이 아니다.** 신상정보 등록(1b-3)에서 환자가 고른
 * 값이고 화면이 `GET /api/me/health-profile`에서 읽어 얹는다. 문답에서 말한 것이 아니라
 * 프로필에 있는 사실이라 AI가 다시 정리할 대상이 아니고 편집에서도 열리지 않는다.
 *
 * 복용약과 기저질환은 카드 안에 줄로 들어가고 알러지만 카드 밖 경고로 나온다. 처방을 바꾸는
 * 값이라 다른 정보와 같은 무게로 두지 않는다.
 *
 * **카드를 만든 시점이 아니라 보는 시점의 프로필이다.** 서버 카드 응답에 건강 정보가 없어서
 * 생기는 한계다. 카드에 실어 달라고 백엔드에 올려 뒀다.
 *
 * [hospital]은 진료받을 병원이다. 증상 정리를 마치고 병원을 먼저 찾은 경우에만 있다.
 * 그래서 null이 될 수 있다.
 */
data class BriefCard(
    val id: String,
    val title: String,
    val patientLine: String,
    /**
     * 이름·나이를 가린 환자 줄(#306). 이미지로 내보낼 때 가리기를 켜면 [patientLine] 대신 이것이 찍힌다.
     * 이름은 성만 남기고, 나이는 뺀다. 성별과 작성일은 남긴다.
     */
    val maskedPatientLine: String = patientLine,
    val items: List<BriefCardItem>,
    val severity: MedicalMateSeverity?,
    val health: List<BriefCardItem> = emptyList(),
    val allergies: List<String>,
    val questions: List<String>,
    val hospital: BriefCardHospital? = null,
    /**
     * 이 카드로 진료를 마쳤는지. 카드 머리의 뱃지가 읽는 값이다.
     *
     * 서버 문서가 "진료 완료 뱃지는 `visited`로 판단하세요"라고 적는다. 카드는 만들 때부터 확정돼
     * 있어서(Backend#181) 확정 여부로는 진료 전과 진료 완료를 가를 수 없다.
     *
     * **상세 응답에 이 값이 없어 늘 false다.** `CardSummary`에만 있다(Backend#101). 그래서
     * 1e-1의 뱃지는 지금 언제나 `진료 전`이고, 진료를 마쳤는지는 목록(1j-4)에서만 갈린다.
     */
    val visited: Boolean = false,
    /**
     * 카드를 쓴 날.
     *
     * 캘린더의 카드 줄이 "2026.09.04 · 5항목"으로 적는다. 목록에도 같은 값이 있지만 고친
     * 카드는 새 id를 받아서(Backend#114) 일정에 걸린 옛 id로는 목록에서 찾지 못한다. 상세는
     * 그 id로 그대로 열리므로 여기서 받는 것이 어긋나지 않는다.
     */
    val writtenOn: LocalDate? = null,
    /** 이 카드로 잡은 일정(#314). 하단 버튼이 이 값으로 갈린다. 없으면 일정을 잡지 않은 카드다. */
    val appointment: BriefCardAppointment? = null,
)

/**
 * 카드에 붙은 진료받을 병원. Figma 1e-1의 `진료받을 병원` 섹션이다.
 *
 * 날짜는 들고 있지 않다. 시안의 이 섹션은 `Hospital Card`에서 날짜 칩을 끄고 이름과 주소만
 * 보여준다. 진료 날짜는 캘린더 일정이 들고 있고 카드가 정하는 값이 아니다.
 */
/**
 * 진료받을 병원.
 *
 * **주소는 병원 찾기(1m-B)에서 고른 경우에만 있다.** 한동안 서버가 이름만 줘서 비어
 * 있었는데(#155) 우리가 요청해 자리가 생겼다(#187). 홈·목록에서 누른 줄을 타고 들어온
 * 카드는 여전히 이름뿐이다 — `CardSummary`에 주소가 없다(Backend#101). 값이 없으면 줄을
 * 그리지 않는다.
 */
data class BriefCardHospital(val name: String, val address: String? = null)

/** 카드에 잡힌 일정. [clinic]은 일정에 적은 병원이고 없을 수 있다. */
data class BriefCardAppointment(val id: String, val date: LocalDate, val clinic: String? = null)

/**
 * 읽는 중 하단 버튼(#314). 시안 1e-1 네 장이다.
 *
 * 그 카드로 잡은 일정으로 갈린다. 일정이 없으면 [SCHEDULE], 앞날이면 [VIEW_SCHEDULE], 당일이거나 지났으면
 * [RECORD_VISIT]다. 시안의 "저장하기"는 걷어냈다(#338) — 카드가 만들 때부터 확정돼 있다(Backend#181).
 */
enum class BriefCardFooterAction {
    /** Primary "진료 일정 잡기". 이 카드가 골라진 일정 추가로 간다. */
    SCHEDULE,

    /** Outline "진료 일정 보기". 그 일정의 일자 화면으로 간다. */
    VIEW_SCHEDULE,

    /** Primary "진료 후 기록하기". 그 일정의 병원 확인(1m-12)부터 간다. */
    RECORD_VISIT,
}

/** [today]를 기준으로 하단 버튼을 고른다. 당일은 진료를 다녀왔을 수 있어 기록하기다. */
fun BriefCard.footerAction(today: LocalDate): BriefCardFooterAction {
    val on = appointment?.date
    return when {
        on == null -> BriefCardFooterAction.SCHEDULE
        on.isAfter(today) -> BriefCardFooterAction.VIEW_SCHEDULE
        else -> BriefCardFooterAction.RECORD_VISIT
    }
}

/**
 * 카드의 항목 한 줄. Figma `KV Row`.
 *
 * [emphasized]는 그 진료에서 가장 중요한 한 항목이다. 문서의 컴포넌트 규격이 카드마다 하나를 넘기지
 * 말라고 한다. 전부 강조하면 아무것도 강조되지 않는다. 지금은 시작(`onset`) 한 줄을 세운다(`CardMapping`).
 */
data class BriefCardItem(
    val key: String,
    val value: String,
    val emphasized: Boolean = false,
    /**
     * 서버의 축 id(`onset`·`site` 같은 것).
     *
     * 고친 값을 보낼 때 어느 축인지 알아야 한다. 서버가 `{"axes":[{"axis":"onset",
     * "value":"3주 전"}]}` 모양으로 받고, 줄 이름("시작")은 우리가 붙인 표시용이라 그것으로는
     * 못 찾는다.
     *
     * 축에서 오지 않은 줄은 `null`이다. 그런 줄은 고쳐도 보낼 곳이 없다.
     */
    val axis: String? = null,
)

/**
 * 편집 중인 사본.
 *
 * 원본을 그대로 고치지 않는 이유는 취소가 있기 때문이다. 편집 중에 취소를 누르면 카드가
 * 그대로 남아 있어야 한다.
 *
 * 값만 담지 않고 목록째로 담는다. 항목과 질문을 지우고 더할 수 있게 되면서 순번을 열쇠로
 * 쓰는 방식이 깨졌다. 두 번째 항목을 지우면 그 뒤 항목의 순번이 하나씩 밀린다.
 */
data class BriefCardDraft(
    val items: List<BriefCardItem>,
    val questions: List<String>,
    /**
     * 이번 편집에서 `질문 추가`로 더한 질문 수. 더한 질문은 늘 목록 끝에 붙으므로 끝에서 이만큼이
     * 새 질문이다. 시안 1e-1-A · A2가 그 줄을 `New Question`(테두리 · 회색 번호)으로 그린다.
     */
    val addedQuestions: Int = 0,
    /**
     * 이번 편집에서 지운 항목의 자리. 줄은 [items]에 남겨 "카드에 표시되지 않아요"로 보이고(1e-1-E2) 저장할 때
     * 뺀다. 줄을 바로 걷지 않으므로 자리가 밀리지 않는다.
     */
    val removedItems: Set<Int> = emptySet(),
) {
    /** 지운 줄을 뺀 항목. 확인하면 카드에 이것만 남는다. */
    val keptItems: List<BriefCardItem> get() = items.filterIndexed { at, _ -> at !in removedItems }

    internal companion object {
        fun of(card: BriefCard) = BriefCardDraft(items = card.items, questions = card.questions)
    }
}

/**
 * 브리핑 카드 화면의 상태.
 *
 * 읽기와 편집을 한 화면의 두 모드로 둔다. Figma 1e-1과 1e-1-E가 같은 카드의 두 모습이다.
 */
sealed interface BriefCardUiState {
    data object Loading : BriefCardUiState

    data object Failed : BriefCardUiState

    /**
     * [draft]가 있으면 편집 모드다. 모드를 따로 두지 않는 이유는 둘이 어긋날 수 있기
     * 때문이다. 편집 중이라면서 사본이 없거나 그 반대인 상태를 만들 수 없어야 한다.
     *
     * **항목별로 편집하지 않고 카드 전체를 한 번에 연다.** Nav 우측 `편집`을 누르면 카드
     * 안의 모든 값이 입력 상태가 된다. Figma가 항목별 편집을 버리고 일괄 편집으로 정리했고,
     * 그래야 "내가 직접 고칠 수 있다"가 전달된다.
     *
     * [deleteRequested]는 삭제 확인 대화상자(1e-1-DC)가 떠 있는지다. 편집 상태와 분리한다.
     * 삭제를 취소하면 편집 모드는 그대로 남아 있어야 한다.
     *
     * [saveFailed]는 확인을 눌렀는데 서버가 받지 못한 경우다. 편집 모드를 그대로 두고
     * 알리기만 한다. 닫아 버리면 방금 고친 것이 사라진다.
     */
    data class Content(
        val card: BriefCard,
        val draft: BriefCardDraft? = null,
        val deleteRequested: Boolean = false,
        val saveFailed: Boolean = false,
        /** 일정 시트(1e-1-S, #314)가 떠 있는지. 문답에서 막 만든 카드이고 그 카드로 잡은 일정이 없을 때만 뜬다(#338). */
        val scheduleSheet: Boolean = false,
    ) : BriefCardUiState {
        val editing: Boolean get() = draft != null

        /** 카드에 남는 항목. 편집 중이면 지운 것을 뺀 사본, 아니면 원본이다. */
        val items: List<BriefCardItem> get() = draft?.keptItems ?: card.items

        /** 화면에 그릴 줄. 편집 중에 지운 줄([removedRows])도 들어 있다. */
        val rows: List<BriefCardItem> get() = draft?.items ?: card.items

        /** [rows]에서 지운 줄의 자리. */
        val removedRows: Set<Int> get() = draft?.removedItems.orEmpty()

        val questions: List<String> get() = draft?.questions ?: card.questions

        /** 이번 편집에서 더한 질문이 시작하는 자리. 편집 중이 아니면 [questions]의 크기다. */
        val newQuestionFrom: Int get() = questions.size - (draft?.addedQuestions ?: 0)

        /**
         * 편집 중에 무엇이든 바뀌었는지. Nav 우측이 `취소`에서 `확인`으로 바뀌는 기준이다.
         *
         * 아무것도 안 건드렸는데 `확인`이 떠 있으면 뭘 확인하라는 건지 알 수 없다. 문서의
         * CRUD 규칙이 그래서 바꾼 게 있을 때만 확인을 띄우라고 한다.
         */
        val changed: Boolean get() = draft != null && draft != BriefCardDraft.of(card)

        /**
         * 값이 달라진 축만.
         *
         * 안 바뀐 축을 함께 보내면 서버가 그것도 환자가 고친 값으로 남긴다. 원본과 사본을
         * 축 id로 맞춰 비교한다. 차례가 같더라도 줄이 지워질 수 있어 자리로 맞추지 않는다.
         */
        fun changedAxes(): List<AxisEdit> {
            val before = card.items.mapNotNull { item -> item.axis?.let { it to item.value } }.toMap()
            return draft?.keptItems.orEmpty()
                .mapNotNull { item ->
                    val axis = item.axis ?: return@mapNotNull null
                    AxisEdit(axis = axis, value = item.value).takeIf { before[axis] != item.value }
                }
        }
    }
}
