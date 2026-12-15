package com.mist.medicalmate.calendar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateBottomSheet
import com.mist.medicalmate.core.designsystem.component.MedicalMateButton
import com.mist.medicalmate.core.designsystem.component.MedicalMateCalendarDayState
import com.mist.medicalmate.core.designsystem.component.MedicalMateCalendarGrid
import com.mist.medicalmate.core.designsystem.component.MedicalMateMonthHead
import com.mist.medicalmate.core.designsystem.component.MedicalMateMonthHeadSize
import com.mist.medicalmate.core.designsystem.component.MedicalMateSheetTitle
import com.mist.medicalmate.core.designsystem.component.MedicalMateSheetTitleSize
import com.mist.medicalmate.core.designsystem.component.MedicalMateTimeWheel
import com.mist.medicalmate.core.designsystem.component.MedicalMateTimeWheelRows
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

/**
 * 일정 추가 화면에 뜨는 시트. Figma 1r-4-D `1063:3131`, 1r-4-T `1063:3372`, 1r-4-S `3663:14813`.
 *
 * 고른 값은 시트 안에 둔다. 두 시트 모두 아래에 `확인`이 있어서 닫기 전까지는 정해진 값이
 * 아니다. 화면 상태로 올리면 끌어내려 닫은 것과 확인한 것이 구별되지 않는다.
 */
@Composable
internal fun ScheduleAddSheets(state: ScheduleAddUiState, callbacks: ScheduleAddCallbacks) {
    when (state.sheet) {
        ScheduleAddSheet.NONE -> Unit
        ScheduleAddSheet.DATE ->
            DateSheet(
                initial = state.date,
                onConfirm = callbacks.onDateConfirm,
                onDismissRequest = callbacks.onSheetDismiss,
            )

        ScheduleAddSheet.TIME ->
            TimeSheet(
                initial = state.time,
                onConfirm = callbacks.onTimeConfirm,
                onDismissRequest = callbacks.onSheetDismiss,
            )

        ScheduleAddSheet.GUIDE -> ScheduleAddGuideSheet(onDismissRequest = callbacks.onSheetDismiss)
    }
}

/**
 * 날짜 선택 시트. Figma 1r-4-D(`3663:14950`, #340).
 *
 * 격자는 월 화면과 같은 `Calendar Grid`다. 시안의 인스턴스(`3982:16243`)가 범례를 끄고 그림자를 지운 채 시트 면에
 * 그대로 놓여 있다. 칸은 마스터 크기(줄 46)이고 **시트 높이를 시안(482)에 맞추지 않는다**(사용자 결정) — 6주인 달은
 * 한 줄만큼 길어진다. 전에는 예전 `Date Cell` 34 칸으로 따로 그렸다.
 *
 * 그래버 `border/subtle` 아래 14, 제목 `Heading/S`, 10, 월 머리 32, 격자, 12, 버튼이다. 바닥 24는 시트가 둔다.
 *
 * 기록·예정 점은 찍지 않는다. 여기서는 앞으로의 날을 고르는 것이고, 지난 기록이 있는지는
 * 이 판단에 쓰이지 않는다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateSheet(initial: LocalDate?, onConfirm: (LocalDate) -> Unit, onDismissRequest: () -> Unit) {
    val today = remember { LocalDate.now() }
    var picked by remember { mutableStateOf(initial ?: today) }
    var month by remember { mutableStateOf(YearMonth.from(picked)) }

    MedicalMateBottomSheet(
        onDismissRequest = onDismissRequest,
        grabberColor = MedicalMateTheme.colors.borderSubtle,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SheetTitle(stringResource(R.string.schedule_add_date_sheet))
            Spacer(modifier = Modifier.height(MedicalMateSpace.s10))
            MonthHead(
                month = month,
                onPreviousClick = { month = month.minusMonths(1) },
                onNextClick = { month = month.plusMonths(1) },
            )
            MedicalMateCalendarGrid(
                month = month,
                onDayClick = { picked = it },
                stateOf = { date ->
                    when (date) {
                        picked -> MedicalMateCalendarDayState.SELECTED
                        today -> MedicalMateCalendarDayState.TODAY
                        else -> MedicalMateCalendarDayState.DEFAULT
                    }
                },
                showLegend = false,
                elevated = false,
            )
            Spacer(modifier = Modifier.height(MedicalMateSpace.s12))
            MedicalMateButton(
                label = stringResource(R.string.schedule_add_sheet_confirm),
                onClick = { onConfirm(picked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** 월 이동. Figma `Month Head`의 `Size=S`다(1r-4-D). 누르는 영역이 48이다. */
@Composable
private fun MonthHead(month: YearMonth, onPreviousClick: () -> Unit, onNextClick: () -> Unit) {
    MedicalMateMonthHead(
        month = stringResource(R.string.calendar_month, month.year, month.monthValue),
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        size = MedicalMateMonthHeadSize.S,
    )
}

/**
 * 시간 선택 시트. 휠은 디자인 시스템 `Time Wheel`의 `Rows=3`이다(1r-4-T).
 *
 * 분은 10분 단위다. 시안의 휠에는 00과 30만 그려져 있는데, 예약이 10분 단위로 잡히는 병원이 있어 그 눈금으로 연다.
 * 휠이 시트 안에 있어 남은 스크롤을 [WheelScrollSink]가 삼킨다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeSheet(initial: LocalTime?, onConfirm: (LocalTime) -> Unit, onDismissRequest: () -> Unit) {
    var time by remember { mutableStateOf(initial ?: DefaultTime) }

    MedicalMateBottomSheet(
        onDismissRequest = onDismissRequest,
        grabberColor = MedicalMateTheme.colors.borderSubtle,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SheetTitle(stringResource(R.string.schedule_add_time_sheet))
            Spacer(modifier = Modifier.height(MedicalMateSpace.s12))
            MedicalMateTimeWheel(
                time = time,
                onTimeChange = { time = it },
                meridiemLabels =
                listOf(stringResource(R.string.schedule_add_time_am), stringResource(R.string.schedule_add_time_pm)),
                rows = MedicalMateTimeWheelRows.THREE,
                modifier = Modifier.nestedScroll(WheelScrollSink),
            )
            Spacer(modifier = Modifier.height(MedicalMateSpace.s10))
            MedicalMateButton(
                label = stringResource(R.string.schedule_add_sheet_confirm),
                onClick = { onConfirm(time) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * 휠이 시트에게 스크롤을 빼앗기지 않게 막는다.
 *
 * `ModalBottomSheet`는 안쪽 스크롤이 더 갈 데가 없으면 남은 양을 받아 시트를 내린다. 휠은
 * 처음에 맨 위 값에 서 있어서, 아래로 끌어 앞 값을 고르려 하면 목록이 아니라 시트가 내려가
 * 닫힌다. 고르려던 동작이 취소로 읽히는 것이다.
 *
 * 남은 양을 여기서 삼켜 시트까지 올려보내지 않는다. 시트는 손잡이와 스크림으로 닫으면 된다.
 */
private val WheelScrollSink =
    object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            Offset(x = 0f, y = available.y)

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
            Velocity(x = 0f, y = available.y)
    }

/** 시트 제목. Figma `Sheet Title`의 `Size=S`다(1r-4-D · 1r-4-T). */
@Composable
private fun ColumnScope.SheetTitle(text: String) {
    MedicalMateSheetTitle(title = text, size = MedicalMateSheetTitleSize.S)
}

private val DefaultTime: LocalTime = LocalTime.of(10, 0)
