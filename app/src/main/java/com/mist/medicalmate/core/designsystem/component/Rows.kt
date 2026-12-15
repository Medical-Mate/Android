package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.medicalMateCardShadow

/** DESIGN.md의 `List Row`의 `Type` variant. */
enum class MedicalMateListRowType {
    DEFAULT,
    BADGE,
    PLAIN,
}

/**
 * `List Row`의 `Show Summary` 줄 색. 마스터의 `Summary`는 `Body/S` 한 줄이다.
 *
 * [WARNING]은 1j-1의 "이어서 정리하기"처럼 할 일이 남은 줄에 쓴다(`fg/warning`).
 */
enum class MedicalMateListRowSummaryTone {
    DEFAULT,
    WARNING,
}

/**
 * DESIGN.md의 `List Row`(`335:1114`).
 *
 * 면 · 반경 16 · `Elevation/Card`에 여백 위아래 16 · 왼쪽 16 · 오른쪽 14다(D02). 제목과 메타를
 * 2단으로 두고, [summary]가 있으면 셋째 줄(`Show Summary`)을 붙인다 — 1j-1 · 1j-4가 104 높이로
 * 그리는 줄이다.
 *
 * chevron은 들어갈 상세가 있을 때만 붙인다. 눌러도 아무 일이 없는데 chevron이 있으면 사용자가
 * 눌러본다.
 *
 * **[badge]는 제목 바로 옆에 붙는다**(#227). 마스터의 `Title Row`가 제목과 배지를 간격 6으로
 * 한 줄에 묶는다. 오른쪽 끝에 두면 chevron과 나란히 서서 누르는 것으로 보이고, 제목이 길어질
 * 때 제목과 배지 사이가 벌어져 어느 줄의 상태인지가 흐려진다.
 *
 * [MedicalMateListRowType.BADGE]는 그 배지를 켜고, [MedicalMateListRowType.PLAIN]은
 * chevron을 두지 않는다.
 *
 * [badgeTone]은 배지가 무엇을 뜻하는지에 따라 고른다. 완료는 Success, 남은 일수처럼
 * 브랜드 정보는 Brand다. 기본은 중립이다.
 *
 * [selected]가 null이 아니면 `Show Select`다(1j-1-D · 1j-4-D). 왼쪽에 체크 상자가 서고 chevron이
 * 빠지며, 줄 전체가 체크를 바꾼다. 고른 줄은 `bg/primary-subtle` 1.5 테두리로 두른다 — 체크
 * 표시 하나만으로는 목록을 훑을 때 눈에 들어오지 않는다. 이때 [onClick]이 고르고 푸는 일을 한다.
 */
@Composable
fun MedicalMateListRow(
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
    badge: String? = null,
    badgeTone: MedicalMateBadgeTone = MedicalMateBadgeTone.NEUTRAL,
    type: MedicalMateListRowType = MedicalMateListRowType.DEFAULT,
    summary: String? = null,
    summaryTone: MedicalMateListRowSummaryTone = MedicalMateListRowSummaryTone.DEFAULT,
    selected: Boolean? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = MedicalMateTheme.colors
    val typography = MedicalMateTheme.typography

    val row: @Composable () -> Unit = {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = RowHeightLg)
                .padding(
                    start = MedicalMateSpace.insetCard,
                    end = RowEndPadding,
                    top = MedicalMateSpace.s16,
                    bottom = MedicalMateSpace.s16,
                ),
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected != null) MedicalMateCheckboxBox(checked = selected)
            ListRowText(
                title = title,
                meta = meta,
                badge = badge.takeIf { type == MedicalMateListRowType.BADGE },
                badgeTone = badgeTone,
                summary = summary,
                summaryTone = summaryTone,
                modifier = Modifier.weight(1f),
            )
            if (selected == null && type != MedicalMateListRowType.PLAIN && onClick != null) {
                Icon(
                    painter = painterResource(MedicalMateIcons.ChevronRight),
                    contentDescription = null,
                    tint = colors.fgMuted,
                    modifier = Modifier.size(MedicalMateSize.iconMd),
                )
            }
        }
    }

    RowSurface(onClick = onClick, selected = selected, modifier = modifier, content = row)
}

/** `List Row`의 글 묶음 — `Title Row`(제목 · 배지 6) · `Meta` · `Summary`를 4 간격으로 쌓는다. */
@Composable
private fun ListRowText(
    title: String,
    meta: String?,
    badge: String?,
    badgeTone: MedicalMateBadgeTone,
    summary: String?,
    summaryTone: MedicalMateListRowSummaryTone,
    modifier: Modifier = Modifier,
) {
    val colors = MedicalMateTheme.colors
    val typography = MedicalMateTheme.typography
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 마스터가 `Heading/S`다. `Body/L`은 같은 17이지만 Regular라 제목이 메타와
            // 같은 무게로 읽힌다.
            // 제목은 한 줄까지이고 넘치면 줄인다(#294). 배지는 늘 제 크기로 제목 바로 옆에 선다 —
            // 제목이 폭을 먼저 가져가면 긴 병원 이름에 배지가 눌려 글자가 꺾였다. `fill = false`라
            // 짧은 제목은 제 폭만 쓰고 배지가 바로 붙는다.
            Text(
                text = title,
                style = typography.headingS,
                color = colors.fgDefault,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (badge != null) {
                MedicalMateBadge(label = badge, tone = badgeTone)
            }
        }
        meta?.let {
            Text(text = it, style = typography.bodyS, color = colors.fgSubtle)
        }
        summary?.let {
            Text(
                text = it,
                style = typography.bodyS,
                color =
                when (summaryTone) {
                    MedicalMateListRowSummaryTone.DEFAULT -> colors.fgSubtle
                    MedicalMateListRowSummaryTone.WARNING -> colors.fgWarning
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 줄의 면. 마스터가 카드 모양으로 띄운다 — 반경 16에 `Elevation/Card`다. */
@Composable
private fun RowSurface(
    onClick: (() -> Unit)?,
    selected: Boolean?,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MedicalMateTheme.colors
    val shape = MedicalMateRadius.md
    val surface =
        modifier
            .fillMaxWidth()
            .medicalMateCardShadow(shape)
    val border = if (selected == true) BorderStroke(SelectedBorderWidth, colors.bgPrimarySubtle) else null

    when {
        selected != null ->
            Surface(
                color = colors.bgSurface,
                contentColor = colors.fgDefault,
                shape = shape,
                border = border,
                modifier =
                surface
                    .clip(shape)
                    .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick?.invoke() }),
                content = content,
            )

        onClick == null ->
            Surface(
                color = colors.bgSurface,
                contentColor = colors.fgDefault,
                shape = shape,
                modifier = surface,
                content = content,
            )

        else ->
            Surface(
                onClick = onClick,
                color = colors.bgSurface,
                contentColor = colors.fgDefault,
                shape = shape,
                modifier = surface,
                content = content,
            )
    }
}

/**
 * DESIGN.md의 `Section Header`.
 *
 * 목록 제목과 오른쪽 슬롯을 한 줄에 둔다. 위 여백 24, 아래 10이다.
 *
 * 오른쪽은 두 갈래다. [actionLabel]은 누르는 링크이고 [caption]은 읽기만 하는 표시다.
 * 마스터(`334:1156`)의 `Action` 슬롯이 `fg/link`인데 1r-4가 그것을 `fg/subtle`로 덮어
 * "선택 안 함"·"1개"를 적는다. 누를 수 없는 글자를 링크 색으로 두면 눌러 보게 된다.
 * 둘을 함께 주지 않는다. 한 자리라 뒤에 오는 것이 앞을 덮는다.
 */
@Composable
fun MedicalMateSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    caption: String? = null,
    topSpacing: Boolean = true,
    captionEmphasized: Boolean = false,
) {
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .padding(top = if (topSpacing) MedicalMateSpace.s24 else 0.dp, bottom = MedicalMateSpace.s10),
        horizontalArrangement = Arrangement.SpaceBetween,
        // 마스터가 가운데 맞춤이다(#235). 아래 맞춤으로 두면 제목이 `Heading/M` 28이고
        // 액션이 `Body/M Strong` 24라 액션이 위로 떠 보인다.
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MedicalMateTheme.typography.headingM,
            color = MedicalMateTheme.colors.fgDefault,
        )
        when {
            actionLabel != null && onActionClick != null ->
                Text(
                    text = actionLabel,
                    style = MedicalMateTheme.typography.bodyMStrong,
                    color = MedicalMateTheme.colors.fgLink,
                    modifier =
                    Modifier
                        // 마스터의 액션은 버튼이 아니라 글자다. `Ghost` 버튼을 쓰면 좌우
                        // 여백이 붙어 오른쪽 끝이 콘텐츠 가장자리에서 안으로 들어간다 —
                        // 시안은 거기가 콘텐츠 가장자리이고 화면에서 20이다.
                        //
                        // 위아래 8은 터치 높이를 40으로 만든다. 걷어낸 `Ghost` S 버튼과
                        // 같은 높이라 구역 머리의 높이가 그대로다.
                        .clickable(role = Role.Button, onClick = onActionClick)
                        .padding(vertical = MedicalMateSpace.s8),
                )

            caption != null ->
                Text(
                    text = caption,
                    style = MedicalMateTheme.typography.bodyMStrong,
                    color = if (captionEmphasized) {
                        MedicalMateTheme.colors.fgPrimary
                    } else {
                        MedicalMateTheme.colors.fgSubtle
                    },
                )
        }
    }
}

/**
 * DESIGN.md의 `Divider`.
 *
 * 고밀도 목록 사이에만 쓴다. 목록 구분은 우선 여백으로 해결하고, 인터랙션 행의 경계에는
 * 쓰지 않는다. 모든 행에 선을 두르면 화면이 선으로 가득 찬다(문서의 고도 규칙).
 */
@Composable
fun MedicalMateDivider(modifier: Modifier = Modifier) {
    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .height(MedicalMateSize.borderWidth1),
    ) {
        Surface(
            color = MedicalMateTheme.colors.borderSubtle,
            modifier = Modifier.fillMaxWidth().height(MedicalMateSize.borderWidth1),
            content = {},
        )
    }
}

/** 문서의 List Row 높이. */
private val RowHeightLg = 79.dp

/** 마스터 `List Row`의 오른쪽 여백 14. 오른쪽 끝 chevron 자리라 카드 안쪽 16보다 좁다(D02). */
private val RowEndPadding = MedicalMateSpace.s14

/** 고른 줄의 테두리. 마스터 `List Row`(`335:1114`, `Type=Pick` · `State=Selected`)의 선 2 `bg/primary-subtle`이다(D13). */
private val SelectedBorderWidth = MedicalMateSize.borderWidth2
