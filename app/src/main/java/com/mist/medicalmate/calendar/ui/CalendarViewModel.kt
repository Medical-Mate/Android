package com.mist.medicalmate.calendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mist.medicalmate.calendar.data.Appointment
import com.mist.medicalmate.calendar.data.AppointmentRepository
import com.mist.medicalmate.calendar.data.AppointmentStatus
import com.mist.medicalmate.card.data.CardListItem
import com.mist.medicalmate.card.data.CardRepository
import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.visit.data.VisitListItem
import com.mist.medicalmate.visit.data.VisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 캘린더 상태 보유자.
 *
 * 달을 넘길 때마다 그 달을 다시 읽는다. 서버가 `year`·`month`로 잘라 준다.
 *
 * **D-day를 여기서 센다.** 문서가 "서버가 계산하면 사용자 시간대와 어긋날 때 하루
 * 틀립니다"라고 적었고 실제로 남은 날수가 오지 않는다. 화면이 열린 날 기준이어야 해서
 * 미리 만들어 두지도 않는다.
 *
 * 점 두 가지가 서로 다른 곳에서 온다. 빈 원(앞으로의 일정)은 일정에서, 채운 점(기록 있음)은
 * 그 날 쓴 카드에서 온다. 시안이 지난 기록과 앞으로의 일정을 다르게 찍고, 서버도 그 둘을
 * 다른 경로로 준다. 취소된 일정은 찍지 않는다.
 */
@HiltViewModel
class CalendarViewModel
@Inject
internal constructor(
    private val repository: AppointmentRepository,
    private val cardRepository: CardRepository,
    private val visitRepository: VisitRepository,
    private val clock: Clock,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(emptyState(LocalDate.now(clock)))
    val uiState: StateFlow<CalendarUiState> = mutableUiState.asStateFlow()

    fun load() {
        onMonthPick(mutableUiState.value.month)
    }

    fun dismissScheduleLoadFailure() {
        mutableUiState.update { it.copy(scheduleLoadFailed = false) }
    }

    fun onPreviousMonth() {
        onMonthPick(mutableUiState.value.month.minusMonths(1))
    }

    fun onNextMonth() {
        onMonthPick(mutableUiState.value.month.plusMonths(1))
    }

    /** 그 달로 넘겨 읽는다. 말한 달("12월", "다음 달", #286)도 이 길이다. */
    fun onMonthPick(month: YearMonth) {
        mutableUiState.update { it.copy(month = month, today = LocalDate.now(clock), scheduleLoadFailed = false) }
        viewModelScope.launch { fetchMonth(month) }
    }

    /**
     * 날을 골랐다. 그 날의 일정만 남긴다.
     *
     * 이미 그 달을 읽어 뒀으므로 다시 부르지 않는다. 일자 화면이 열릴 때 그 날짜로 한 번 더
     * 읽는다.
     */
    fun onDaySelect(date: LocalDate) {
        mutableUiState.update { state ->
            val schedules = state.appointments.filter { it.on == date }
            state.copy(
                selected = date,
                schedules = schedules.map { it.toSchedule(state.today, state.visitedIds) },
                // 일정이 없고 카드만 쓴 날은 갈 화면이 없다. 그 자리에서 시트로 보여준다.
                cardSheet = if (schedules.isEmpty()) state.cards.cardOn(date, state.appointments) else null,
            )
        }
        fillCardItemCount()
    }

    /**
     * 시트에 선 카드의 항목 수를 채운다.
     *
     * 목록 응답에 항목 수가 없어 상세를 한 번 더 읽는다. 달의 카드를 모두 읽지 않고 시트가
     * 열린 한 장만 읽는다 — 목록에 없는 값 하나 때문에 달마다 왕복을 카드 수만큼 늘릴 수는
     * 없다. 못 읽으면 날짜만 적는다.
     */
    private fun fillCardItemCount() {
        val cardId = mutableUiState.value.cardSheet?.takeIf { it.itemCount == null }?.id ?: return
        viewModelScope.launch {
            val detail = cardId.toLongOrNull()?.let { cardRepository.card(it) }.card() ?: return@launch
            mutableUiState.update { state ->
                val sheet = state.cardSheet?.takeIf { it.id == cardId } ?: return@update state
                state.copy(
                    cardSheet =
                    sheet.copy(itemCount = detail.items.size, writtenOn = sheet.writtenOn ?: detail.writtenOn),
                )
            }
        }
    }

    /** 시트를 닫았다. */
    fun onCardSheetDismiss() {
        mutableUiState.update { it.copy(cardSheet = null) }
    }

    /**
     * 말로 연 날에 볼 것이 무엇인지(#320). 그 달로 넘겨 다 읽은 뒤에 본다. 일정이 없는 날을 말로 열면 빈 일자
     * 화면이 떴다 — 볼 것이 없으면 열지 않고 없다고 답한다.
     */
    suspend fun voiceDay(date: LocalDate): VoiceDayContent {
        val month = YearMonth.from(date)
        mutableUiState.update { it.copy(month = month, today = LocalDate.now(clock)) }
        fetchMonth(month)
        val state = mutableUiState.value
        return when {
            state.appointments.any { it.on == date } -> VoiceDayContent.SCHEDULE
            date.dayOfMonth in state.recordDays && state.cards.none { it.writtenOn == date } -> VoiceDayContent.RECORD
            state.cards.any { it.writtenOn == date } -> VoiceDayContent.CARD_ONLY
            else -> VoiceDayContent.NONE
        }
    }

    private suspend fun fetchMonth(month: YearMonth) {
        val today = LocalDate.now(clock)
        val appointmentResult = repository.month(month) as? ApiResult.Success
        val cards = (cardRepository.cards() as? ApiResult.Success)?.value.orEmpty()
        // 확정하지 않은 재방문도 달력에 찍는다. 뽑아 두기만 한 날은 일정에 없다(#186).
        val visits = (visitRepository.visits() as? ApiResult.Success)?.value.orEmpty()
        val loaded = appointmentResult?.value?.let { it to visitRepository.visitedIds(it, visits) }
        mutableUiState.update { state ->
            if (state.month != month) return@update state
            // 일정을 못 읽으면 들고 있던 것을 그대로 쓴다. 어느 일정이 끝났는지도 함께 남긴다.
            val (appointments, visitedIds) =
                loaded ?: (state.appointments.filter { YearMonth.from(it.on) == month } to state.visitedIds)
            state.copy(visitedIds = visitedIds)
                .withMonth(appointments, cards, visits, month, today)
                .copy(scheduleLoadFailed = appointmentResult == null)
        }
        // 떠 있던 시트를 새 값으로 다시 세웠다. 그 항목 수도 다시 채운다.
        fillCardItemCount()
    }
}

private fun CalendarUiState.withMonth(
    appointments: List<Appointment>,
    cards: List<CardListItem>,
    visits: List<VisitListItem>,
    month: YearMonth,
    today: LocalDate,
): CalendarUiState {
    val live = appointments.filter { it.status != AppointmentStatus.CANCELED }
    val monthCards = cards.filter { YearMonth.from(it.writtenOn) == month }
    val onSelected = live.filter { it.on == selected }
    return copy(
        appointments = live,
        cards = monthCards,
        // 카드를 쓴 날과 진료 후 기록을 남긴 날이 "기록 있음"이다(#251). 기록을 남긴 날을 빼면
        // 재방문하고 기록까지 남긴 날이 여전히 "예정"으로 남는다 — 그 날 일정이 있어서다.
        recordDays =
        (monthCards.map { it.writtenOn } + visits.map { it.visitedOn })
            .filter { YearMonth.from(it) == month }
            .map { it.dayOfMonth }
            .toSet(),
        plannedDays = plannedDays(live.filterNot { it.id in visitedIds }, visits, month, today),
        schedules = onSelected.map { it.toSchedule(today, visitedIds) },
        // **시트는 날을 눌렀을 때만 뜬다**(#302). 달을 다시 읽을 때 새로 띄우면, 시트에서 카드나 일정으로
        // 갔다가 돌아올 때마다 다시 떠서 지나온 화면으로 또 보내려는 것처럼 보였다. 떠 있던 시트만 새 값으로
        // 맞춘다 — 그 사이 일정이 생겼으면 닫힌다.
        cardSheet = cardSheet?.let { if (onSelected.isEmpty()) monthCards.cardOn(selected, live) else null },
    )
}

/**
 * 예정 표시를 찍을 날.
 *
 * 잡아 둔 일정과 **아직 확정하지 않은 재방문**을 합친다(#186). 재방문은 진료 후 기록에서 AI가
 * 뽑아 둔 날이고 일정으로는 아직 없다. 그 날이 달력에 안 보이면 환자가 확정하러 갈 길이 없다.
 *
 * 지난 날과 기록까지 마친 일정은 빼고 그 달의 것만 남긴다.
 */
private fun plannedDays(
    appointments: List<Appointment>,
    visits: List<VisitListItem>,
    month: YearMonth,
    today: LocalDate,
): Set<Int> {
    val scheduled = appointments.map { it.on }
    val revisits = visits.mapNotNull { it.followUp?.date }
    return (scheduled + revisits)
        .filter { it >= today && YearMonth.from(it) == month }
        .map { it.dayOfMonth }
        .toSet()
}

/** 그 날 쓴 카드. 여럿이면 첫 장이다. 시안의 시트도 한 장을 보여준다. */
private fun List<CardListItem>.cardOn(date: LocalDate, appointments: List<Appointment>): DayCard? =
    firstOrNull { it.writtenOn == date }?.let { card ->
        DayCard(
            id = card.id,
            title = card.title,
            writtenOn = card.writtenOn,
            visited = card.visited,
            // 이 카드로 이미 만든 일정. 있으면 시트가 그리로 보낸다.
            scheduledOn =
            card.id.toLongOrNull()?.let { cardId ->
                appointments.firstOrNull { appointment -> appointment.cards.any { it.id == cardId } }?.on
            },
        )
    }

private fun emptyState(today: LocalDate) = CalendarUiState(
    month = YearMonth.from(today),
    today = today,
    selected = today,
)

/**
 * 일정 한 줄.
 *
 * 보조 문구는 가져갈 카드다. 없으면 비운다. 서버가 그 줄을 만들어 주지 않고, 카드 제목이
 * 그 자리에 들어가는 유일한 값이다.
 */
private fun Appointment.toSchedule(today: LocalDate, visitedIds: Set<Long>) = CalendarSchedule(
    id = id.toString(),
    title = title,
    time = time?.format(TIME_FORMAT),
    detail = cards.firstOrNull()?.title.orEmpty(),
    dday = on.toEpochDay() - today.toEpochDay(),
    visited = id in visitedIds,
)

/** 시안의 "오전 10:30". 기기 언어가 한국어가 아니어도 한 줄 안에서 언어가 갈리지 않게 한다. */
private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

/** 말로 연 날에 있는 것(#320). */
enum class VoiceDayContent {
    /** 잡아 둔 일정이 있다. 일자 화면을 연다. */
    SCHEDULE,

    /** 일정 없이 진료 후 기록만 있다. 일자 화면이 그 기록을 세운다. */
    RECORD,

    /** 그 날 쓴 카드만 있다. 날을 눌렀을 때처럼 카드 시트를 띄운다. */
    CARD_ONLY,

    /** 아무것도 없다. 열지 않는다. */
    NONE,
}
