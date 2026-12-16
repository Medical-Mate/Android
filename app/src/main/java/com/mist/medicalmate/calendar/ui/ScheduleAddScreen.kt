package com.mist.medicalmate.calendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateScreenPreviews
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateButton
import com.mist.medicalmate.core.designsystem.component.MedicalMateButtonSize
import com.mist.medicalmate.core.designsystem.component.MedicalMateButtonType
import com.mist.medicalmate.core.designsystem.component.MedicalMateCardPick
import com.mist.medicalmate.core.designsystem.component.MedicalMateFieldLabel
import com.mist.medicalmate.core.designsystem.component.MedicalMateFooter
import com.mist.medicalmate.core.designsystem.component.MedicalMateNavBar
import com.mist.medicalmate.core.designsystem.component.MedicalMateNavLeading
import com.mist.medicalmate.core.designsystem.component.MedicalMateNotice
import com.mist.medicalmate.core.designsystem.component.MedicalMateNoticeTone
import com.mist.medicalmate.core.designsystem.component.MedicalMateRowDelete
import com.mist.medicalmate.core.designsystem.component.MedicalMateSectionHeader
import com.mist.medicalmate.core.designsystem.component.MedicalMateSelectField
import com.mist.medicalmate.core.designsystem.component.MedicalMateSelectFieldSize
import com.mist.medicalmate.core.designsystem.component.MedicalMateToast
import com.mist.medicalmate.core.designsystem.component.MedicalMateToastHost
import com.mist.medicalmate.core.designsystem.component.MedicalMateToastTone
import com.mist.medicalmate.core.designsystem.component.MedicalMateTodoRow
import com.mist.medicalmate.core.voice.VoiceFocusFrame
import com.mist.medicalmate.core.voice.rememberVoiceFocus
import com.mist.medicalmate.core.voice.rememberVoiceScrollState
import com.mist.medicalmate.core.voice.voicePanelSpace
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * 와이어프레임 1r-4. Figma `Wireframe 10-15`의 `3663:14772`(1r-4) · `3663:14869`(1r-4-B).
 *
 * 캘린더의 + 버튼과 카드만 있는 날 시트의 "이 카드로 일정 만들기"에서 들어온다. 진료 후
 * 기록에서 들어오면 병원이 이미 채워진 `1r-4-B` 상태다.
 *
 * 12월 전달본에서 필수 칸은 날짜 하나다. 병원 없는 등록이 배포 API에서 가능해질 때까지
 * 실제 저장에는 기존 [ScheduleAddUiState.canSave] 계약을 사용한다.
 *
 * 하단 Footer의 예약 문자 안내는 Text M으로 방법 안내 시트(1r-4-S)를 연다.
 *
 * 병원·날짜·시간은 [MedicalMateSelectField]다. 적는 것이 아니라 골라 채우는 값이라
 * 키보드를 띄우지 않는다. 병원은 검색 화면(1m-B)으로, 날짜와 시간은 시트로 간다.
 *
 * 상단 왼쪽은 닫기(X)다(디자인 답변 2026-12-15). 시안은 할 일을 적는 1r-4-C를 하위 단계로 보고 ‹로 그리지만, 앱에서는
 * 같은 화면을 아래로 굴린 자리라 함께 닫기다.
 */
@Composable
fun ScheduleAddScreen(
    state: ScheduleAddUiState,
    callbacks: ScheduleAddCallbacks,
    modifier: Modifier = Modifier,
    showSaveFailure: Boolean = false,
) {
    Column(
        modifier =
        modifier
            .fillMaxSize()
            .background(MedicalMateTheme.colors.bgSurface),
    ) {
        MedicalMateNavBar(
            title = stringResource(R.string.schedule_add_title),
            leading = MedicalMateNavLeading.CLOSE,
            onLeadingClick = callbacks.onCloseClick,
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxSize()) {
                FormContent(state = state, callbacks = callbacks)
            }
            MedicalMateToastHost(visible = showSaveFailure, modifier = Modifier.align(Alignment.BottomCenter)) {
                MedicalMateToast(
                    message = stringResource(R.string.toast_schedule_save_failed),
                    modifier = Modifier.padding(horizontal = MedicalMateSize.gutter, vertical = MedicalMateSpace.s16),
                    tone = MedicalMateToastTone.DANGER,
                    actionLabel = stringResource(R.string.calendar_retry),
                    onActionClick = callbacks.onSaveClick,
                )
            }
        }
        MedicalMateFooter {
            if (state.showShareHint) {
                MedicalMateButton(
                    leadingIcon = MedicalMateIcons.Share,
                    label = stringResource(R.string.schedule_add_hint),
                    onClick = { callbacks.onSheetOpen(ScheduleAddSheet.GUIDE) },
                    type = MedicalMateButtonType.TEXT,
                    size = MedicalMateButtonSize.M,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            MedicalMateButton(
                label = stringResource(R.string.schedule_add_save),
                onClick = callbacks.onSaveClick,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    ScheduleAddSheets(state = state, callbacks = callbacks)
}

/** 일정 추가 화면에서 나가는 길과 화면 안의 조작. */
data class ScheduleAddCallbacks(
    val todo: ScheduleAddTodoActions,
    val onCloseClick: () -> Unit = {},
    val onHospitalClick: () -> Unit = {},
    val onSheetOpen: (ScheduleAddSheet) -> Unit = {},
    val onSheetDismiss: () -> Unit = {},
    val onDateConfirm: (LocalDate) -> Unit = {},
    val onTimeConfirm: (LocalTime) -> Unit = {},
    val onCardPickChange: (String, Boolean) -> Unit = { _, _ -> },
    val onCardNewClick: () -> Unit = {},
    val onSaveClick: () -> Unit = {},
)

@Composable
private fun ColumnScope.FormContent(state: ScheduleAddUiState, callbacks: ScheduleAddCallbacks) {
    // 말로 바뀐 자리(#282). 그 칸으로 화면을 옮기고 잠깐 테를 두른다.
    val focus = rememberVoiceFocus(state.voiceFocus)
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .weight(1f)
            .verticalScroll(rememberVoiceScrollState()).voicePanelSpace()
            .padding(
                start = MedicalMateSize.gutter,
                end = MedicalMateSize.gutter,
                top = MedicalMateSize.contentTop,
                bottom = MedicalMateSpace.s24,
            ),
    ) {
        ShareReadNotice(state.shareRead)
        // 안내가 위에 서면 다른 묶음처럼 띄운다.
        FieldLabel(
            stringResource(R.string.schedule_add_hospital),
            topSpacing = state.shareRead != ScheduleAddShareRead.NONE,
        )
        VoiceFocusFrame(focus, ScheduleAddFocusTarget.Hospital, MedicalMateRadius.md) {
            MedicalMateSelectField(
                value = state.hospital,
                placeholder = stringResource(R.string.schedule_add_hospital_placeholder),
                onClick = callbacks.onHospitalClick,
                errorText = stringResource(R.string.schedule_add_hospital_required).takeIf { state.hospitalMissing },
            )
        }
        FieldLabel(stringResource(R.string.schedule_add_datetime))
        DateTimeFields(state = state, focus = focus, onSheetOpen = callbacks.onSheetOpen)
        CardSection(state = state, focus = focus, callbacks = callbacks)
        TodoSection(state = state, focus = focus, todo = callbacks.todo)
    }
}

/**
 * 공유받은 예약 문자를 읽은 결과(#270).
 *
 * 시안에 없는 자리다. 문자에서 읽은 값은 틀릴 수 있어서, 채웠다는 사실을 칸 위에 남겨 확인하고
 * 저장하게 한다. 날짜를 못 찾았으면 그것도 적는다.
 */
@Composable
private fun ShareReadNotice(read: ScheduleAddShareRead) {
    val (title, body) =
        when (read) {
            ScheduleAddShareRead.NONE -> return
            ScheduleAddShareRead.READING -> R.string.schedule_add_share_reading to null
            ScheduleAddShareRead.FILLED ->
                R.string.schedule_add_share_filled to R.string.schedule_add_share_filled_body
            ScheduleAddShareRead.MISSED ->
                R.string.schedule_add_share_missed to R.string.schedule_add_share_missed_body
        }
    MedicalMateNotice(
        title = stringResource(title),
        body = body?.let { stringResource(it) },
        tone = if (read == ScheduleAddShareRead.MISSED) MedicalMateNoticeTone.WARNING else MedicalMateNoticeTone.INFO,
        modifier = Modifier.padding(top = MedicalMateSpace.s8),
    )
}

/** Figma `Field Label`. 아래 입력과 8을 띄우고, 앞 묶음과는 16을 띄운다. */
@Composable
private fun FieldLabel(text: String, topSpacing: Boolean = true) {
    MedicalMateFieldLabel(
        label = text,
        modifier = Modifier.padding(
            top = if (topSpacing) MedicalMateSpace.s16 else 0.dp,
            bottom = MedicalMateSpace.s8,
        ),
    )
}

/**
 * 날짜와 시간을 좌우로 둔다.
 *
 * 아이콘이 다르다. 날짜는 달력, 시간은 시계다. 둘이 나란히 있어서 글자가 비었을 때
 * 어느 쪽이 무엇인지 아이콘으로 먼저 읽힌다.
 */
@Composable
private fun DateTimeFields(
    state: ScheduleAddUiState,
    focus: ScheduleAddFocus?,
    onSheetOpen: (ScheduleAddSheet) -> Unit,
) {
    // 병원을 고르면 날짜 · 시간이 다음에 고를 칸(`State=Next`)이 된다(1r-4-B).
    val nextAfterHospital = !state.hospital.isNullOrBlank()
    Row(horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10)) {
        VoiceFocusFrame(focus, ScheduleAddFocusTarget.Date, MedicalMateRadius.md, Modifier.weight(1f)) {
            MedicalMateSelectField(
                value = state.date?.format(dateFormat),
                placeholder = stringResource(R.string.schedule_add_date_placeholder),
                onClick = { onSheetOpen(ScheduleAddSheet.DATE) },
                size = MedicalMateSelectFieldSize.M,
                icon = MedicalMateIcons.Calendar,
                next = nextAfterHospital,
                errorText = stringResource(R.string.schedule_add_date_required).takeIf { state.dateMissing },
            )
        }
        VoiceFocusFrame(focus, ScheduleAddFocusTarget.Time, MedicalMateRadius.md, Modifier.weight(1f)) {
            MedicalMateSelectField(
                value = state.time?.let { timeLabel(it) },
                placeholder = stringResource(R.string.schedule_add_time_placeholder),
                onClick = { onSheetOpen(ScheduleAddSheet.TIME) },
                size = MedicalMateSelectFieldSize.M,
                icon = MedicalMateIcons.Clock,
                next = nextAfterHospital,
            )
        }
    }
}

/**
 * 가져갈 브리핑 카드.
 *
 * 머리 오른쪽은 고른 수다. 누르는 링크가 아니라 읽기만 하는 표시라 `caption`으로 준다.
 */
@Composable
private fun ColumnScope.CardSection(
    state: ScheduleAddUiState,
    focus: ScheduleAddFocus?,
    callbacks: ScheduleAddCallbacks,
) {
    val picked = state.pickedCardCount
    MedicalMateSectionHeader(
        title = stringResource(R.string.schedule_add_cards),
        caption =
        if (picked == 0) {
            stringResource(R.string.schedule_add_cards_none)
        } else {
            stringResource(R.string.schedule_add_cards_count, picked)
        },
    )
    Column(verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10)) {
        state.cards.forEach { card ->
            VoiceFocusFrame(focus, ScheduleAddFocusTarget.Card(card.id), MedicalMateRadius.lg) {
                MedicalMateCardPick(
                    selected = card.picked,
                    onSelectedChange = { callbacks.onCardPickChange(card.id, it) },
                    title = card.title,
                    meta = card.meta,
                )
            }
        }
        MedicalMateButton(
            leadingIcon = MedicalMateIcons.Plus,
            label = stringResource(R.string.schedule_add_card_new),
            type = MedicalMateButtonType.TEXT,
            onClick = callbacks.onCardNewClick,
        )
    }
}

/**
 * 진료 전 할 일.
 *
 * 추가를 누르면 목록 끝에 빈 줄이 하나 생기고 그 자리에서 받는다. 입력 필드를 따로 띄우지
 * 않는 것이 문서의 추가 방식이다.
 *
 * **줄이 붙으면 "할 일 추가"까지 화면에 들여놓는다**(#243). 이 구역이 폼의 맨 아래라 줄
 * 하나가 늘어나는 것만으로 다음에 누를 자리가 접힌 화면 밖으로 나간다. 여러 개를 잇달아
 * 적는 자리인데 한 줄마다 손으로 스크롤하게 된다.
 *
 * **키보드가 다 올라온 뒤에 옮긴다**(#249). 새 줄이 포커스를 받아 키보드가 올라오는데, 줄이
 * 붙는 순간 한 번만 옮기면 그 뒤에 올라온 키보드가 "할 일 추가"를 다시 가렸다. 키보드 높이가
 * 바뀌는 동안은 기다리고 멎은 뒤에 옮긴다.
 */
@Composable
private fun ColumnScope.TodoSection(state: ScheduleAddUiState, focus: ScheduleAddFocus?, todo: ScheduleAddTodoActions) {
    val addRow = remember { BringIntoViewRequester() }
    var shown by remember { mutableIntStateOf(state.todos.size) }
    var pending by remember { mutableStateOf(false) }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    LaunchedEffect(state.todos.size) {
        // 처음 불러온 것과 지운 것에는 움직이지 않는다. 늘어난 때만 따라간다.
        if (state.todos.size > shown) pending = true
        shown = state.todos.size
    }
    LaunchedEffect(pending, imeBottom) {
        if (!pending) return@LaunchedEffect
        // 키보드 높이가 바뀌는 동안은 이 효과가 매 프레임 다시 시작된다. 잠깐 기다리는 것이
        // "멎은 뒤"를 가리는 방법이고, 키보드가 서 있을 때 옮긴 뒤에야 끝낸다.
        delay(IME_SETTLE_MS)
        addRow.bringIntoView()
        if (imeBottom > 0) pending = false
    }

    VoiceFocusFrame(focus, ScheduleAddFocusTarget.Todos, MedicalMateRadius.sm) {
        MedicalMateSectionHeader(title = stringResource(R.string.schedule_add_todo))
    }
    state.todos.forEach { item ->
        VoiceFocusFrame(focus, ScheduleAddFocusTarget.Todo(item.id), MedicalMateRadius.sm) {
            TodoRow(item = item, todo = todo)
        }
    }
    MedicalMateButton(
        leadingIcon = MedicalMateIcons.Plus,
        label = stringResource(R.string.schedule_add_todo_add),
        type = MedicalMateButtonType.TEXT,
        onClick = todo::onAddClick,
        modifier = Modifier.bringIntoViewRequester(addRow),
    )
}

@Composable
private fun TodoRow(item: ScheduleAddTodo, todo: ScheduleAddTodoActions) {
    val label = item.label.ifBlank { stringResource(R.string.schedule_add_todo_placeholder) }
    MedicalMateTodoRow(
        checked = item.done,
        onCheckedChange = { todo.onToggle(item.id, it) },
        label = item.label,
        delete =
        MedicalMateRowDelete(
            contentDescription = stringResource(R.string.schedule_add_todo_delete, label),
            onClick = { todo.onDeleteClick(item.id) },
        ),
        onLabelChange = if (item.editing) ({ value: String -> todo.onLabelChange(item.id, value) }) else null,
        onEditDone = { todo.onEditDone(item.id) },
        labelPlaceholder = stringResource(R.string.schedule_add_todo_placeholder),
    )
}

/** 키보드 높이가 멎었다고 보는 시간. 한 프레임 단위로 바뀌는 값을 그대로 따라가면 옮기는 도중에 또 옮긴다. */
private const val IME_SETTLE_MS = 120L

/** 필드에 적는 "9월 26일 (토)". 컴포저블 밖에 둬서 기기 로케일을 직접 읽지 않는다. */
private val dateFormat = DateTimeFormatter.ofPattern("M월 d일 (E)")

/**
 * 필드에 적는 "오전 10:30".
 *
 * `DateTimeFormatter`의 `a`를 쓰지 않는다. 오전·오후가 기기 로케일에서 오고 리소스로
 * 번역할 수 없다.
 */
@Composable
private fun timeLabel(time: LocalTime): String {
    val meridiem =
        stringResource(
            if (time.hour < NOON_HOUR) R.string.schedule_add_time_am else R.string.schedule_add_time_pm,
        )
    val hour = time.hour % NOON_HOUR
    return stringResource(
        R.string.schedule_add_time_value,
        meridiem,
        if (hour == 0) NOON_HOUR else hour,
        time.minute,
    )
}

private const val NOON_HOUR = 12

@MedicalMateScreenPreviews
@Composable
private fun ScheduleAddScreenPreview() {
    MedicalMateTheme {
        ScheduleAddScreen(
            state = previewScheduleAddState,
            callbacks = ScheduleAddCallbacks(todo = ScheduleAddTodoActions(nextId = { "" }, update = {})),
        )
    }
}
