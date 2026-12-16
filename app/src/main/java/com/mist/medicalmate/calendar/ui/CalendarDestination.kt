package com.mist.medicalmate.calendar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.component.MedicalMateTab
import com.mist.medicalmate.core.designsystem.screenDestination
import com.mist.medicalmate.core.voice.LocalVoiceTargets
import com.mist.medicalmate.core.voice.VoiceDate
import com.mist.medicalmate.core.voice.VoiceReply
import com.mist.medicalmate.core.voice.VoiceTargetEffect
import com.mist.medicalmate.core.voice.VoiceText
import com.mist.medicalmate.core.voice.VoiceWords
import com.mist.medicalmate.core.voice.parseVoiceDate
import com.mist.medicalmate.navigation.ConsumeResult
import com.mist.medicalmate.navigation.NavResult
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 와이어프레임 1r-1. 하단 탭의 캘린더다. */
@Serializable
internal data object CalendarDestination

/**
 * 와이어프레임 1r-2. 하루를 여는 목적지다.
 *
 * 날짜를 문자열로 담는다. `LocalDate`는 직렬화 규칙이 없어서 라우트에 그대로 넣을 수 없고,
 * ISO 문자열이 사람이 읽을 수 있어 딥링크로도 쓸 수 있다.
 *
 * [appointmentId]는 월 화면에서 누른 일정이다. 하루에 일정이 둘 이상일 수 있어서 어느 것을
 * 눌렀는지를 들고 와야 한다 — 날짜만으로는 화면이 첫 건을 열고, 누른 것과 열린 것이 달랐다.
 * 없으면 그 날 첫 일정을 연다(#179).
 *
 * [focusRecord]면 "이 날 기록"이 보이게 내려서 연다. 진료 후 기록 알림(휴대폰 알림과 알림 목록의 행)이 그렇게 연다 —
 * 알림이 하라는 일이 그 자리의 "진료 후 기록하기"다(핸드오프 가이드의 알림 행 동작).
 */
@Serializable
internal data class CalendarDayDestination(
    val date: String,
    val appointmentId: Long? = null,
    val focusRecord: Boolean = false,
)

internal fun NavGraphBuilder.calendarDestination(
    onDayOpen: (date: LocalDate, appointmentId: Long?) -> Unit,
    onCardOpen: (String) -> Unit,
    onAddClick: (date: LocalDate?, cardId: String?) -> Unit,
    onTabSelect: (MedicalMateTab) -> Unit,
) {
    screenDestination<CalendarDestination> { entry ->
        CalendarMonthRoute(
            entry = entry,
            onDayOpen = onDayOpen,
            onCardOpen = onCardOpen,
            onAddClick = onAddClick,
            onTabSelect = onTabSelect,
        )
    }
}

internal fun NavGraphBuilder.calendarDayDestination(
    onCardOpen: (String) -> Unit,
    onRecordAdd: (cardId: String, cardTitle: String, visitedOn: LocalDate, clinic: String?, address: String?) -> Unit,
    onRecordOpen: (String) -> Unit,
    onScheduleConfirm: (
        clinic: String?,
        date: LocalDate,
        appointmentId: Long?,
        cardId: String?,
        followUp: Boolean,
    ) -> Unit,
    /** 화면을 떠난다. 일정을 지우고 떠나면 [deleted]가 참이다 — 캘린더가 지웠다는 토스트를 띄운다. */
    onExit: (deleted: Boolean) -> Unit,
) {
    screenDestination<CalendarDayDestination> { entry ->
        val route = entry.toRoute<CalendarDayDestination>()
        val date = LocalDate.parse(route.date)
        CalendarDayRoute(
            date = date,
            appointmentId = route.appointmentId,
            focusRecord = route.focusRecord,
            onCardOpen = onCardOpen,
            onScheduleConfirm = onScheduleConfirm,
            onScheduleEdit = { id -> onScheduleConfirm(null, date, id, null, false) },
            onRecordAdd = { cardId, cardTitle, clinic, address ->
                onRecordAdd(cardId, cardTitle, date, clinic, address)
            },
            onRecordOpen = onRecordOpen,
            onExit = { onExit(false) },
            onDeleted = { onExit(true) },
        )
    }
}

/**
 * 월 화면의 진입점.
 *
 * 날을 고르는 것은 화면 안의 일이고, 일정을 누르는 것은 목적지 이동이다. 그래서 날 선택은
 * ViewModel이 받고 일정 클릭은 [onDayOpen]으로 넘긴다.
 *
 * 카드만 있는 날의 시트도 화면 안의 상태라 여닫는 것은 ViewModel이 받는다. 그 안에서 카드를
 * 누르면 브리핑 카드로 나가므로 [onCardOpen]만 목적지로 올린다.
 */
@Composable
private fun CalendarMonthRoute(
    entry: NavBackStackEntry,
    onDayOpen: (date: LocalDate, appointmentId: Long?) -> Unit,
    onCardOpen: (String) -> Unit,
    onAddClick: (date: LocalDate?, cardId: String?) -> Unit,
    onTabSelect: (MedicalMateTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deletedToast = rememberDeletedToast(entry)

    // 일정을 넣거나 지우고 돌아오면 달라져 있다. 화면으로 올 때마다 다시 읽는다.
    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.scheduleLoadFailed) {
        if (state.scheduleLoadFailed) {
            delay(5_000L)
            viewModel.dismissScheduleLoadFailure()
        }
    }

    // "20일", "내일", "다음 주 화요일"이면 그 날을, "12월", "다음 달"이면 그 달로(#286). 다른 화면에서
    // "10월 20일 일정 보여줘"로 들어오면 그 말도 여기서 받는다.
    val targets = LocalVoiceTargets.current
    val monthRoutes =
        CalendarMonthVoiceRoutes(
            onCardOpen = onCardOpen,
            onDayOpen = onDayOpen,
            onAdd = onAddClick,
            dismissSheet = viewModel::onCardSheetDismiss,
        )
    VoiceTargetEffect(CALENDAR_MONTH_SUGGESTIONS) { text ->
        val voice = parseVoiceDate(text, state.today, state.month)
        val record = parseDayVoice(text) == DayVoice.RECORD_ADD
        val extra = state.monthVoice(text, voice, monthRoutes)
        when {
            // 시트의 버튼 · 고른 날의 일정 추가 · 몇 번째 일정(#336). 날짜 말보다 먼저 본다.
            extra != null -> extra

            // 시트가 떠 있으면 "뒤로"·"취소"는 시트만 닫는다(#334). 캘린더는 탭의 첫 화면이라 안 보면 "더 돌아갈 화면이
            // 없어요"가 됐다.
            state.cardSheet != null && VoiceWords.isClose(text) -> {
                viewModel.onCardSheetDismiss()
                VoiceReply.Done(R.string.voice_sheet_closed)
            }

            // "진료 후 기록할래", "어제 진료 끝났어". 그 날 진료가 있을 때만 일자 화면을 열고 그 말을 넘긴다(#320).
            record -> {
                val date = (voice as? VoiceDate.Day)?.date ?: state.today
                openSpokenRecord(date, viewModel) { day ->
                    targets?.handOff(text)
                    onDayOpen(day, null)
                }
            }

            voice is VoiceDate.Day -> openSpokenDay(voice.date, viewModel, onDayOpen)

            voice is VoiceDate.Month -> openSpokenMonth(voice.month, viewModel)

            else -> VoiceReply.NotMine
        }
    }

    CalendarMonthScreen(
        state = state,
        onPreviousMonthClick = viewModel::onPreviousMonth,
        onNextMonthClick = viewModel::onNextMonth,
        onDayClick = viewModel::onDaySelect,
        onScheduleClick = { id -> onDayOpen(state.selected, id.toLongOrNull()) },
        onCardOpenClick = onCardOpen,
        onCardScheduleOpen = { date -> onDayOpen(date, null) },
        onCardScheduleAdd = { cardId -> onAddClick(state.selected, cardId) },
        onCardSheetDismiss = viewModel::onCardSheetDismiss,
        onRetrySchedules = viewModel::load,
        showDeletedToast = deletedToast,
        // 보고 있는 달의 날을 고른 상태에서만 그 날을 들고 간다. 다른 달로 넘기면 고른 날이
        // 격자 밖이라 화면에 표시가 없고, 그 날로 열리면 어디서 온 값인지 알 수 없다.
        onAddClick = { onAddClick(state.selected.takeIf { YearMonth.from(it) == state.month }, null) },
        onTabSelect = onTabSelect,
        modifier = modifier,
    )
}

/**
 * 일자 화면의 진입점.
 *
 * 할 일 체크와 편집은 아직 저장되지 않는다. 화면 안에서 고치는 것까지가 지금 범위이고,
 * 서버에 남기려면 그 API가 필요하다(#75).
 *
 * 일정을 지우면 이 날의 화면이 있을 이유가 없어져 캘린더로 돌아간다.
 */
@Composable
private fun CalendarDayRoute(
    date: LocalDate,
    appointmentId: Long?,
    focusRecord: Boolean,
    onCardOpen: (String) -> Unit,
    onScheduleConfirm: (
        clinic: String?,
        date: LocalDate,
        appointmentId: Long?,
        cardId: String?,
        followUp: Boolean,
    ) -> Unit,
    onScheduleEdit: (Long) -> Unit,
    onRecordAdd: (cardId: String, cardTitle: String, clinic: String?, address: String?) -> Unit,
    onRecordOpen: (String) -> Unit,
    onExit: () -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarDayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(date, appointmentId) { viewModel.load(date, appointmentId) }
    var savedToast by remember { mutableIntStateOf(0) }
    LaunchedEffect(savedToast) {
        if (savedToast > 0) {
            delay(3_000L)
            savedToast = 0
        }
    }

    // "기록할래", "카드 보여 줘"(#288). 다른 화면에서 "진료 후 기록할래"로 들어온 말도 받는다.
    CalendarDayVoice(
        uiState = viewModel.uiState,
        onRecordAdd = onRecordAdd,
        onRecordOpen = onRecordOpen,
        onCardOpen = onCardOpen,
        more =
        CalendarDayVoiceRoutes(
            onTodoToggle = viewModel.todo::onToggle,
            onNextConfirm = {
                viewModel.uiState.value?.nextEvent?.let { next ->
                    onScheduleConfirm(next.clinic, next.on, next.appointmentId, next.cardId, next.followUp)
                }
            },
            // 이 날을 들고 일정 추가를 연다. 다음 일정 확정과 같은 길이고 병원 · 일정 · 카드는 비운다.
            onScheduleAdd = { day -> onScheduleConfirm(null, day, null, null, false) },
        ),
    )

    val day = state
    if (day == null) {
        CalendarDayLoading(date = date, onBackClick = onExit, modifier = modifier)
        return
    }
    CalendarDayScreen(
        state = day,
        callbacks =
        CalendarDayCallbacks(
            onBackClick = onExit,
            onCardOpenClick = onCardOpen,
            onTodoToggle = viewModel.todo::onToggle,
            onRecordAddClick = onRecordAdd,
            onRecordOpenClick = onRecordOpen,
            onEditClick = viewModel.todo::onEditStart,
            onEditCancelClick = viewModel.todo::onEditCancel,
            onEditDoneClick = { viewModel.todo.onEditDone { savedToast++ } },
            onTodoDeleteClick = viewModel.todo::onDelete,
            onScheduleDeleteClick = viewModel::onScheduleDeleteClick,
            onScheduleDeleteConfirm = { viewModel.onScheduleDeleteConfirm(onDeleted) },
            onScheduleDeleteDismiss = viewModel::onScheduleDeleteDismiss,
            // 1r-2-A의 "시간 정하고 확정하기". 병원이 채워진 일정 추가(1r-4-B)로 간다.
            // **그 일정의 날짜를 들고 간다.** 다음 진료는 이 화면의 날이 아니라 다른 날이다.
            // 이미 만들어진 일정이면 그것을 고치러 간다 — 새로 만들면 같은 재방문이 둘이 된다.
            // 재방문에서 나온 것이면 카드와 출처까지 들고 가서 만들어진 일정이 무엇 하러 가는
            // 날인지 남게 한다(#245).
            onNextEventConfirmClick = {
                state?.nextEvent?.let { next ->
                    onScheduleConfirm(next.clinic, next.on, next.appointmentId, next.cardId, next.followUp)
                }
            },
            onScheduleEditClick = onScheduleEdit,
        ),
        modifier = modifier,
        showSavedToast = savedToast > 0,
        focusRecord = focusRecord,
    )
}

/** 일정을 지우고 돌아왔다는 결과가 오면 3초 동안 참이다. */
@Composable
private fun rememberDeletedToast(entry: NavBackStackEntry): Boolean {
    var shown by remember { mutableIntStateOf(0) }
    entry.ConsumeResult(NavResult.SCHEDULE_DELETED) { if (it != null) shown++ }
    LaunchedEffect(shown) {
        if (shown > 0) {
            delay(3_000L)
            shown = 0
        }
    }
    return shown > 0
}

/** "12월", "다음 달"(#286). 그 달로 넘기고 어느 날을 볼지 묻는다. */
private fun openSpokenMonth(month: YearMonth, viewModel: CalendarViewModel): VoiceReply {
    viewModel.onMonthPick(month)
    return VoiceReply.Done(
        R.string.voice_calendar_month,
        listOf(month.format(VOICE_MONTH)),
        question = VoiceText(R.string.voice_calendar_ask),
    )
}

/** "진료 후 기록할래"(#320). 그 날 진료가 있을 때만 일자 화면을 연다. */
private suspend fun openSpokenRecord(
    date: LocalDate,
    viewModel: CalendarViewModel,
    open: (LocalDate) -> Unit,
): VoiceReply {
    val day = date.format(VOICE_DATE)
    return when (viewModel.voiceDay(date)) {
        VoiceDayContent.SCHEDULE, VoiceDayContent.RECORD -> {
            open(date)
            VoiceReply.Done(R.string.voice_calendar_day, listOf(day))
        }

        else -> VoiceReply.Done(R.string.voice_calendar_no_visit, listOf(day))
    }
}

/** 막대에 적는 달. "2026년 12월". */
/**
 * 말한 날을 연다(#320). 볼 것이 없는 날은 열지 않고 없다고 답한다 — 빈 일자 화면을 보이지 않는다. 카드만 쓴
 * 날은 날을 눌렀을 때처럼 그 자리에 카드 시트를 띄운다.
 */
private suspend fun openSpokenDay(
    date: LocalDate,
    viewModel: CalendarViewModel,
    onDayOpen: (date: LocalDate, appointmentId: Long?) -> Unit,
): VoiceReply {
    val day = date.format(VOICE_DATE)
    return when (viewModel.voiceDay(date)) {
        VoiceDayContent.SCHEDULE, VoiceDayContent.RECORD -> {
            onDayOpen(date, null)
            VoiceReply.Done(R.string.voice_calendar_day, listOf(day))
        }

        VoiceDayContent.CARD_ONLY -> {
            viewModel.onDaySelect(date)
            VoiceReply.Done(R.string.voice_calendar_card_only, listOf(day))
        }

        VoiceDayContent.NONE -> VoiceReply.Done(R.string.voice_calendar_empty_day, listOf(day))
    }
}

private val VOICE_MONTH: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN)
