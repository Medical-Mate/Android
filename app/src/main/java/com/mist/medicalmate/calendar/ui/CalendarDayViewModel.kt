package com.mist.medicalmate.calendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mist.medicalmate.calendar.data.Appointment
import com.mist.medicalmate.calendar.data.AppointmentEdit
import com.mist.medicalmate.calendar.data.AppointmentOrigin
import com.mist.medicalmate.calendar.data.AppointmentRepository
import com.mist.medicalmate.calendar.data.AppointmentStatus
import com.mist.medicalmate.calendar.data.AppointmentTodo
import com.mist.medicalmate.card.data.CardRepository
import com.mist.medicalmate.core.designsystem.ddayLabel
import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.visit.data.AXIS_FINDINGS
import com.mist.medicalmate.visit.data.AXIS_FOLLOW_UP
import com.mist.medicalmate.visit.data.AXIS_MEDICATION
import com.mist.medicalmate.visit.data.VisitFollowUp
import com.mist.medicalmate.visit.data.VisitListItem
import com.mist.medicalmate.visit.data.VisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 캘린더 일자 화면 상태 보유자.
 *
 * 월 화면과 나눈다. 일자 화면이 편집 상태를 들면서 한 클래스가 두 화면의 조작을 다 갖게
 * 됐고, 픽스처는 [CalendarFixtures][VisitDate]에서 함께 본다.
 *
 * 편집은 문서의 CRUD 규칙을 따른다. 편집 중에는 사본을 고치고 취소하면 버린다. 확인은
 * 사본을 본값으로 옮긴다. 서버가 붙으면 그 자리에서 저장 호출이 나간다.
 */
@HiltViewModel
class CalendarDayViewModel
@Inject
internal constructor(
    private val repository: AppointmentRepository,
    private val visitRepository: VisitRepository,
    private val cardRepository: CardRepository,
    private val clock: Clock,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow<CalendarDayUiState?>(null)
    val uiState: StateFlow<CalendarDayUiState?> = mutableUiState.asStateFlow()

    /**
     * 그 날을 읽는다.
     *
     * 일정·카드·기록·다음 일정이 서버 값이다. **진료 전 할 일만 아직 픽스처다.** 서버에
     * 자리가 없다(#141).
     *
     * 서버에 없는 것은 픽스처의 것도 지운다. 없는 일정을 남겨 두면 삭제를 눌렀을 때 지울
     * 것이 없고, 없는 기록을 남겨 두면 눌렀을 때 빈 화면이 나온다.
     *
     * 세 호출을 하나씩 기다린다. 화면 하나를 그리는 데 셋이 다 있어야 하고, 일자 화면은
     * 캘린더에서 한 번 들어올 때만 읽는다.
     *
     * **[appointmentId]는 월 화면에서 누른 일정이다.** 하루에 일정이 둘 이상일 수 있는데
     * 날짜만으로 열면 첫 건이 나와서, 누른 것과 열린 것이 달랐다(#179). 없거나 그 날에서
     * 못 찾으면 첫 건을 연다 — 지운 일정으로 돌아오는 경우가 그렇다.
     *
     * **화면은 여전히 한 건만 그린다.** 둘 이상일 때 어떻게 보일지는 시안에 없어 디자인
     * 트랙에 물어 뒀다(#189).
     */
    fun load(date: LocalDate, appointmentId: Long? = null) {
        viewModelScope.launch {
            val live =
                (repository.day(date) as? ApiResult.Success)
                    ?.value
                    ?.filter { it.status != AppointmentStatus.CANCELED }
                    .orEmpty()
            val appointment = live.firstOrNull { it.id == appointmentId } ?: live.firstOrNull()
            val onDay = (visitRepository.visits() as? ApiResult.Success)?.value.orEmpty()
                .filter { it.visitedOn == date }
            // 일정이 있으면 그 일정의 카드로 남긴 기록만 이 날 기록이다. 일정 없이 기록만 있는 날이면 그 기록 전부다.
            val records = appointment?.let { ownRecords(it, onDay) } ?: onDay
            val today = LocalDate.now(clock)
            mutableUiState.value =
                dayState(date).copy(
                    upcoming = date > today,
                    schedule = appointment?.toDaySchedule(today),
                    card = appointment?.toDayCard()?.filled(),
                    records = records.map { it.toDayRecord().filled() },
                    // 진료가 끝난 날에는 진료 전 할 일을 두지 않는다. 시안 1r-2-A도 그렇다.
                    todos = if (records.isEmpty()) appointment?.todos.toDayTodos() else emptyList(),
                    // 다음 일정은 그 날의 첫 기록에서 찾는다. 같은 날 둘이면 재방문 날짜도
                    // 둘일 수 있는데, 이 자리는 "다음이 언제인지" 하나를 알리는 곳이다.
                    nextEvent = records.firstOrNull()?.let { nextEvent(date, it) },
                )
        }
    }

    /**
     * 그 날 기록 가운데 이 일정의 카드로 남긴 것(#302).
     *
     * **그 날 기록이 모두 이 일정의 것은 아니다.** 일정을 지우고 같은 날 다른 카드로 새 일정을 잡으면, 지운 일정의
     * 기록이 그 날에 남아 있다. 그 날 기록이 하나라도 있으면 다녀온 것으로 보던 때는 새 일정이 "진료 완료"로
     * 서고 그 카드로는 기록을 남길 수 없었다. 다른 카드의 기록은 이 일정의 진료가 아니라서 "이 날 기록"에도
     * 세우지 않는다 — 이 일정으로 아직 적지 않았으면 그 자리는 "아직 진료 전이에요"다.
     *
     * 카드를 고치면 id가 바뀌어(Backend#114) 일정이 든 옛 id와 기록 목록의 최신 id가 다를 수 있다. 버전을 묶어
     * 주는 `GET /api/cards/{cardId}/visits`의 기록과, id가 그대로 같은 기록을 함께 본다. 모아 주는 목록을 못
     * 읽으면 id가 같은 것만 남는다.
     *
     * **카드를 지운 일정이면 카드가 없는 기록 가운데 병원이 같은 것을 본다.** 카드를 지워도 기록은 남고 서버가 양쪽의 연결만 끊는다. 일정은
     * 카드가 있어야 만들 수 있어서(#312), 카드 없는 일정은 카드를 지운 것이다. 비워 두면 다녀온 진료가 "아직 진료
     * 전이에요"로 선다. 병원까지 보는 것은 일정을 지울 때 이 기록도 함께 지우기 때문이다 — 같은 날 다른 진료의
     * 기록을 지우면 안 된다.
     */
    private suspend fun ownRecords(appointment: Appointment, records: List<VisitListItem>): List<VisitListItem> {
        val cardId = appointment.cards.firstOrNull()?.id
            ?: return records.filter { it.cardId == null && it.clinic == appointment.clinic }
        val linked = (visitRepository.cardVisits(cardId) as? ApiResult.Success)?.value.orEmpty().map { it.id }.toSet()
        return records.filter { it.id in linked || it.cardId == cardId }
    }

    /**
     * 카드 줄의 작성일·항목 수·상태를 채운다.
     *
     * 일정 응답의 카드는 id와 제목뿐이라(`LinkedCard`) 나머지를 두 곳에서 가져온다. 작성일과
     * 항목 수는 상세에서, 진료 완료 여부는 목록에서 온다. 둘을 나란히 보낸다.
     *
     * **작성일을 목록이 아니라 상세에서 받는다.** 카드를 고치면 서버가 새 버전을 만들면서
     * id를 바꾸는데(Backend#114) 일정에 걸린 것은 고치기 전 id다. 목록은 최신 버전만 들고
     * 있어서 그 id로는 찾지 못하고, 날짜와 항목 수가 함께 비어 줄이 제목만 남았다.
     *
     * 못 읽은 값은 비운 채 그린다. 이 줄은 카드로 들어가는 길이라 보조 문구가 덜 차도 제
     * 일을 한다.
     */
    private suspend fun DayCard.filled(): DayCard = coroutineScope {
        val cardId = id.toLongOrNull() ?: return@coroutineScope this@filled
        val listCall = async { cardRepository.cards() }
        val detailCall = async { cardRepository.card(cardId) }
        val detail = detailCall.await().card()
        // 진료를 마쳤는지는 상세 응답에 없어 목록에서 본다(Backend#101). 고친 카드는 새 id를
        // 받아서 옛 id로는 목록에 없을 수 있고, 그때는 "진료 전"으로 남는다.
        val listed = (listCall.await() as? ApiResult.Success)?.value?.firstOrNull { it.id == id }
        copy(
            writtenOn = detail?.writtenOn ?: listed?.writtenOn,
            visited = listed?.visited == true,
            itemCount = detail?.items?.size,
            clinicAddress = detail?.hospital?.address,
        )
    }

    /**
     * 기록 줄의 메타를 항목으로 채운다. 시안의 `위염 초기 · 2주 약 · 09.26 재방문`.
     *
     * 카드 줄이 상세를 따로 읽어 작성일·항목 수를 채우는 것(#243)과 같은 길이다.
     *
     * **소견·약·재방문 셋만 그 차례로 잇는다**(#262). 시안이 그 셋이고, 이 줄이 답하는 물음은
     * "무엇을 들었고 언제 다시 가는지"다. 검사처럼 결과가 다음에 나오는 항목이나 AI가 늘린
     * 축까지 붙이면 한 줄 메타가 넘친다. 값의 첫 줄만 쓴다 — 두 줄로 적힌 값을 통째로 넣으면
     * 마찬가지다. 셋이 다 없으면 목록의 병원 이름이 그대로 남는다.
     */
    private suspend fun DayRecord.filled(): DayRecord = coroutineScope {
        val visitId = id.toLongOrNull() ?: return@coroutineScope this@filled
        val detail = (visitRepository.visit(visitId) as? ApiResult.Success)?.value ?: return@coroutineScope this@filled
        val summary =
            RECORD_META_AXES
                .mapNotNull { axis -> detail.items.firstOrNull { it.axis == axis } }
                .map { it.value.lineSequence().first().trim() }
                .filter { it.isNotBlank() }
        if (summary.isEmpty()) this@filled else copy(meta = summary.joinToString(" · "))
    }

    /**
     * 이 진료 다음에 올 일정.
     *
     * **기록이 있는 날에만 붙인다.** 진료를 다녀온 뒤 다음이 언제인지를 알리는 자리다(1r-2-A).
     * 아직 오지 않은 날에 붙이면 같은 화면에 "이 날 일정"과 "다음 일정"이 나란히 서서 어느
     * 쪽이 오늘 갈 곳인지 흐려진다.
     *
     * 그 날 자신의 일정은 뺀다. 위에 이미 "이 날 일정"으로 서 있다.
     *
     * **잡아 둔 일정이 없으면 뽑아 둔 재방문을 세운다**(#186). 진료 후 기록에서 AI가 꺼낸
     * 날짜이고 아직 일정이 아니다. 시각이 없는 그 상태가 시안 1r-2-A이고, 거기서 확정하면
     * 일정 추가(1r-4-B)가 열려 일정이 만들어진다.
     *
     * 잡아 둔 것이 있으면 그것이 이긴다. 확정한 것이 뽑아 둔 것보다 정확하다.
     */
    private suspend fun nextEvent(date: LocalDate, record: VisitListItem): DayNextEvent? {
        val today = LocalDate.now(clock)
        val booked = (repository.upcoming() as? ApiResult.Success)
            ?.value
            ?.firstOrNull { it.status != AppointmentStatus.CANCELED && it.on > date }
        if (booked != null) return booked.toNextEvent(today)
        return record.followUp?.takeIf { it.date > date }?.toRevisit(record.clinic, record.cardId?.toString())
    }

    /** 할 일 조작. 다섯 가지라 여기 얹으면 한 클래스가 너무 많은 일을 한다. */
    val todo =
        CalendarDayTodoActions(
            editing = { mutableUiState.value?.todoDraft != null },
            update = { change -> mutableUiState.update { it?.change() } },
            save = ::saveTodos,
        )

    /**
     * 할 일을 일정에 남긴다.
     *
     * **통째로 갈아끼운다.** 지운 줄이 남지 않으려면 화면에 있는 것을 전부 보내야 한다.
     *
     * 일정이 없으면 보낼 곳이 없다. 할 일은 일정에 매달린 값이라 그 날 일정이 없으면 화면에도
     * 할 일이 없다.
     */
    private fun saveTodos(onSaved: () -> Unit) {
        val state = mutableUiState.value ?: return
        val id = state.schedule?.id?.toLongOrNull() ?: return
        val todos = state.todos.map { AppointmentTodo(text = it.label, done = it.done) }
        viewModelScope.launch {
            if (repository.update(id = id, edit = AppointmentEdit(todos = todos)) is ApiResult.Success) onSaved()
        }
    }

    fun onScheduleDeleteClick() {
        mutableUiState.update { it?.copy(deleteRequested = true) }
    }

    fun onScheduleDeleteDismiss() {
        mutableUiState.update { it?.copy(deleteRequested = false) }
    }

    /**
     * 대화상자의 `삭제`. 서버에서 지우고 화면을 떠난다.
     *
     * [onDeleted]는 실패하면 부르지 않는다. 지워지지 않았는데 화면을 닫으면 캘린더로 돌아가
     * 그 일정이 그대로 있다.
     *
     * **이 일정의 진료 후 기록도 함께 지운다**(#302). 화면의 "이 날 기록"이 그것이다 — 그 날 일정의 카드로 남긴
     * 기록만 선다. 서버에서 기록은 일정이 아니라 카드에 붙어 일정을 지워도 남는데, 남겨 두면 캘린더가 그 날을
     * "기록 있음"으로 계속 찍는다. 일정을 먼저 지운다 — 기록부터 지웠는데 일정이 안 지워지면 진료 기록만 잃는다.
     * 기록 삭제는 한 건씩이고 일부가 실패해도 화면을 떠난다. 일정은 이미 지워졌다.
     */
    fun onScheduleDeleteConfirm(onDeleted: () -> Unit) {
        val state = mutableUiState.value ?: return
        val id = state.schedule?.id?.toLongOrNull() ?: return
        viewModelScope.launch {
            if (repository.delete(id) is ApiResult.Success) {
                visitRepository.deleteAll(state.records.map { it.id }.toSet())
                mutableUiState.update { it?.copy(deleteRequested = false) }
                onDeleted()
            }
        }
    }
}

/** 일자 화면의 일정 줄. 월 화면과 같은 모양이라 값만 옮긴다. */
/**
 * 일정에 걸린 카드.
 *
 * 픽스처 카드를 쓰지 않는다. 그 id로는 카드를 열 수 없어서 눌러도 빈 화면이 나왔다.
 *
 * 작성일·항목 수·상태는 일정 응답에 없다. 카드를 따로 읽어야 나오는데, 이 줄은 카드로
 * 들어가는 길이라 그 값들이 없어도 제 일을 한다.
 */
private fun Appointment.toDayCard(): DayCard? {
    // 서버가 카드를 목록으로 준다(#202). 이 줄은 한 장을 그리므로 첫 장만 쓴다.
    val card = cards.firstOrNull() ?: return null
    return DayCard(id = card.id.toString(), title = card.title.orEmpty())
}

/**
 * 그 날 남긴 진료 후 기록. 시안(`1060:2968`)의 제목은 `진료 후 기록`이다(#256).
 *
 * 무엇을 들었는지는 목록 응답에 없어 여기서는 병원만 적고, [filled]가 상세를 읽어 항목으로
 * 바꾼다. 못 읽어도 이 줄은 상세로 들어가는 길이라 병원 이름으로 제 일을 한다.
 */
private fun VisitListItem.toDayRecord() = DayRecord(
    id = id,
    title = "진료 후 기록",
    meta = clinic.orEmpty(),
)

/**
 * 다음 일정 카드.
 *
 * **시각이 없을 수 있다**(#202). 서버가 시간 미정을 담을 자리를 열면서 1r-2-A가 실제로
 * 온다. 그때 [DayNextEvent.at]이 없고 화면이 "시간 정하고 확정하기"를 둔다. 전에는 일정에
 * 시각이 필수라 늘 정해진 쪽(1r-2-A2)이었고 그 상태는 Preview에만 있었다.
 */
private fun Appointment.toNextEvent(today: LocalDate) = DayNextEvent(
    chip = ddayLabel(on.toEpochDay() - today.toEpochDay()),
    title = title,
    on = on,
    at = time?.let { on.atTime(it).format(NEXT_EVENT_FORMAT) },
    appointmentId = id,
    clinic = title,
)

/**
 * 서버의 할 일을 화면 줄로.
 *
 * 서버가 id를 매기지 않아 차례로 만든다. 같은 글이 두 줄 있을 수 있어 글을 key로 쓸 수 없다.
 */
private fun List<AppointmentTodo>?.toDayTodos(): List<DayTodo> =
    orEmpty().mapIndexed { index, todo -> DayTodo(id = "todo-${index + 1}", label = todo.text, done = todo.done) }

/**
 * 확정 전 재방문.
 *
 * 시각이 없다. 칩에 D-day 대신 날짜를 적는다 — 아직 일정이 아니라서 "며칠 남았다"가 아니라
 * "이 날쯤"이 맞는 말이다. 화면은 [DayNextEvent.at]이 없으면 "시간 정하고 확정하기"를 둔다.
 *
 * **대략이면 "전후"를 붙인다**(Backend#101). "2주 뒤"에서 나온 날짜를 정확한 날짜처럼 적으면
 * 그날이 아니면 안 되는 것으로 읽힌다. 서버 문서도 달력에 그 말을 붙여 달라고 적었다.
 */
private fun VisitFollowUp.toRevisit(clinic: String?, cardId: String?) = DayNextEvent(
    chip = date.format(REVISIT_CHIP) + if (approximate) " 전후" else "",
    title = clinic?.let { "$it 재방문" } ?: "재방문 예정",
    on = date,
    clinic = clinic,
    cardId = cardId,
    followUp = true,
)

private fun Appointment.toDaySchedule(today: LocalDate) = CalendarSchedule(
    id = id.toString(),
    title = title,
    time = time?.format(DAY_TIME_FORMAT),
    detail = cards.firstOrNull()?.title.orEmpty(),
    dday = on.toEpochDay() - today.toEpochDay(),
    followUp = origin == AppointmentOrigin.VISIT_FOLLOW_UP,
)

/** 기록 줄 메타에 잇는 축과 그 차례. 시안(`1060:2968`)의 `위염 초기 · 2주 약 · 09.26 재방문`이다. */
private val RECORD_META_AXES = listOf(AXIS_FINDINGS, AXIS_MEDICATION, AXIS_FOLLOW_UP)

/** 시안 1r-2-A의 "9월 26일 (토)". */
private val REVISIT_CHIP: DateTimeFormatter = DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN)

private val DAY_TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

/** 다음 일정의 "9월 26일 (토) 오전 10:30". */
private val NEXT_EVENT_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("M월 d일 (E) a h:mm", Locale.KOREAN)
