package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.Amber500
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** `Calendar Day`의 `State`. 빈 칸(`Empty`)은 [MedicalMateCalendarGrid]가 자리만 비운다. */
enum class MedicalMateCalendarDayState {
    DEFAULT,

    /** 오늘은 원 테두리만 표시한다. */
    TODAY,

    /** 고른 날. 채움이다. 오늘이어도 이쪽이 이긴다. */
    SELECTED,

    /** 다른 달이나 고를 수 없는 지난 칸. */
    DISABLED,
}

/**
 * 12월 Figma의 날짜 칸. 48dp 높이 안에서 34dp 원과 6dp 점 영역을 분리한다.
 * 기록과 예정이 같은 날이면 점을 함께 표시한다.
 */
@Composable
fun MedicalMateCalendarDay(
    day: Int,
    weekday: DayOfWeek,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: MedicalMateCalendarDayState = MedicalMateCalendarDayState.DEFAULT,
    marker: MedicalMateDateMarker = MedicalMateDateMarker.NONE,
) {
    val colors = MedicalMateTheme.colors
    val selected = state == MedicalMateCalendarDayState.SELECTED
    val enabled = state != MedicalMateCalendarDayState.DISABLED
    val today = state == MedicalMateCalendarDayState.TODAY
    val spoken = dateCellDescription(day = day, isToday = today, marker = marker)
    val number =
        when {
            !enabled -> colors.fgDisabled
            selected -> colors.fgOnPrimary
            weekday == DayOfWeek.SATURDAY -> colors.fgLink
            weekday == DayOfWeek.SUNDAY -> colors.fgDanger
            else -> colors.fgDefault
        }
    Column(
        modifier = modifier
            .height(CalendarDayHeight)
            .selectable(selected = selected, enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = spoken }
            .padding(vertical = MedicalMateSpace.s2),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
    ) {
        val shape = MedicalMateRadius.full
        Box(
            modifier = Modifier
                .size(CalendarDayFace)
                .background(if (selected) colors.bgPrimary else Color.Transparent, shape)
                .then(
                    if (today) Modifier.border(MedicalMateSize.borderWidth1, colors.borderPrimary, shape) else Modifier,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day.toString(),
                style = MedicalMateTheme.typography.bodyMStrong,
                color = number,
                maxLines = 1,
                modifier = Modifier.wrapContentHeight(unbounded = true).clearAndSetSemantics { },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4)) {
            if (marker == MedicalMateDateMarker.RECORD || marker == MedicalMateDateMarker.BOTH) {
                DayDot(color = colors.bgPrimary, enabled = enabled)
            }
            if (marker == MedicalMateDateMarker.PLANNED || marker == MedicalMateDateMarker.BOTH) {
                DayDot(color = Amber500, enabled = enabled)
            }
        }
    }
}

@Composable
private fun DayDot(color: Color, enabled: Boolean) {
    Box(
        modifier = Modifier
            .size(CalendarDotSize)
            .background(if (enabled) color else color.copy(alpha = DISABLED_DOT_ALPHA), MedicalMateRadius.full),
    )
}

/**
 * 10-15의 `Calendar Grid`(`3778:1868`, #326). 한 달 캘린더다.
 *
 * 면은 `bg/surface` · 반경 20 · `Elevation/Card` 두 겹이고 안쪽 여백이 위아래 12 · 좌우 6, 줄 사이가 4다. 맨 위
 * 요일 줄(`Body/S`, 일 `fg/danger` · 토 `fg/link` · 나머지 `fg/subtle`, 아래 4) 아래로 주마다 일곱 칸이 서고, 맨
 * 아래 범례(기록 있음 · 예정)다. 한 주는 일요일에서 시작하고 그 달에 든 주만큼 줄이 선다 — 마스터의 `Show Week 6`이
 * 6주인 달에만 켜진다. 그 달이 아닌 칸은 비운다(`Empty`).
 *
 * [showLegend]는 마스터의 `Show Legend`다. [elevated]가 false면 그림자를 빼고 면만 둔다 — 날짜 선택 시트(1r-4-D,
 * `3982:16243`)의 인스턴스가 범례를 끄고 effects를 지워 시트 면 위에 그대로 놓는다(#340).
 */
@Composable
fun MedicalMateCalendarGrid(
    month: YearMonth,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    stateOf: (LocalDate) -> MedicalMateCalendarDayState = { MedicalMateCalendarDayState.DEFAULT },
    markerOf: (LocalDate) -> MedicalMateDateMarker = { MedicalMateDateMarker.NONE },
    showLegend: Boolean = true,
    elevated: Boolean = true,
) {
    val colors = MedicalMateTheme.colors
    val shape = MedicalMateRadius.lg
    val offset = month.atDay(1).dayOfWeek.value % DAYS_IN_WEEK
    val last = month.lengthOfMonth()
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .then(
                if (elevated) {
                    Modifier
                        .dropShadow(shape, MedicalMateEffects.cardWide)
                        .dropShadow(shape, MedicalMateEffects.cardTight)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(colors.bgSurface)
            .padding(horizontal = MedicalMateSpace.s6, vertical = MedicalMateSpace.s12),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
    ) {
        CalendarWeekdays()
        var first = 1 - offset
        while (first <= last) {
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(DAYS_IN_WEEK) { index ->
                    val day = first + index
                    if (day in 1..last) {
                        val date = month.atDay(day)
                        MedicalMateCalendarDay(
                            day = day,
                            weekday = date.dayOfWeek,
                            state = stateOf(date),
                            marker = markerOf(date),
                            onClick = { onDayClick(date) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f).height(CalendarDayHeight))
                    }
                }
            }
            first += DAYS_IN_WEEK
        }
        if (showLegend) CalendarLegend()
    }
}

/** 요일 줄. `Label/S`이고 일요일은 `fg/danger`, 토요일은 `fg/link`, 나머지는 `fg/subtle`이다. 아래 4를 띄운다. */
@Composable
private fun CalendarWeekdays() {
    val colors = MedicalMateTheme.colors
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = MedicalMateSpace.s4)) {
        stringArrayResource(R.array.calendar_weekdays).forEachIndexed { index, label ->
            Text(
                text = label,
                style = MedicalMateTheme.typography.labelS,
                color =
                when (index) {
                    0 -> colors.fgDanger
                    DAYS_IN_WEEK - 1 -> colors.fgLink
                    else -> colors.fgSubtle
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** 범례. 위 10 · 아래 2 · 좌우 10, 항목 사이 14, 점과 글자 사이 4다. 점은 6이다. */
@Composable
private fun CalendarLegend() {
    Row(
        modifier =
        Modifier.padding(
            start = MedicalMateSpace.s10,
            end = MedicalMateSpace.s10,
            top = MedicalMateSpace.s10,
            bottom = MedicalMateSpace.s2,
        ),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s14),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendItem(color = MedicalMateTheme.colors.bgPrimary, label = stringResource(R.string.calendar_legend_record))
        LegendItem(color = Amber500, label = stringResource(R.string.calendar_legend_planned))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(LegendGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(LegendDotSize).background(color, MedicalMateRadius.full))
        Text(text = label, style = MedicalMateTheme.typography.labelS, color = MedicalMateTheme.colors.fgSubtle)
    }
}

private const val DAYS_IN_WEEK = 7

/** 고를 수 없는 칸의 점. 마스터가 40%로 묶었다. */
private const val DISABLED_DOT_ALPHA = 0.4f

private val CalendarDayHeight = MedicalMateSize.touchMin
private val CalendarDayFace = 34.dp
private val CalendarDotSize = MedicalMateSpace.s6
private val LegendDotSize = 6.dp
private val LegendGap = MedicalMateSpace.s4
