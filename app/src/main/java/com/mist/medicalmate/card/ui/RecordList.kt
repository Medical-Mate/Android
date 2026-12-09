package com.mist.medicalmate.card.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.component.MedicalMateListRow
import com.mist.medicalmate.core.designsystem.component.MedicalMateListRowSummaryTone
import com.mist.medicalmate.core.designsystem.component.MedicalMateListRowType
import com.mist.medicalmate.core.designsystem.component.MedicalMateSectionHeader
import com.mist.medicalmate.core.voice.rememberVoiceLazyListState
import com.mist.medicalmate.core.voice.voicePanelInset

/**
 * 기록 목록의 묶음 머리와 줄. Figma 1j-1 `406:2569`, 1j-1-D `1121:4527`.
 *
 * `RecordScreen`에서 나눴다. 편집 상태가 들어오면서 한 파일에 함수가 열하나가 됐고
 * detekt의 파일당 상한에 닿았다. 화면 뼈대와 줄 그리기를 나누는 편이 읽기도 낫다.
 */

/**
 * 월별 묶음 목록.
 *
 * 묶음 머리에 개수를 함께 둔다. 몇 건인지가 먼저 보이면 그 달에 무슨 일이 있었는지
 * 가늠된다.
 */
/**
 * 월별 묶음 목록.
 *
 * 기록(1j-1)과 브리핑 카드 전체(1j-4)가 함께 쓴다. 두 화면의 줄이 제목·배지·메타·보조 한
 * 줄로 같고 편집 방식도 같다. 다른 것은 세는 단위뿐이라 [countRes]·[selectedRes]로 받는다.
 * 기록은 "건",
 * 카드는 "장"이다.
 *
 * [selectedIds]가 null이면 편집이 아니다. 그때 줄을 누르면 [onItemClick]이 이동을 맡고,
 * 편집 중이면 [onSelectChange]가 고르고 푼다.
 *
 * 편집 중에는 묶음 머리의 개수가 그 달에서 고른 수로 바뀐다. 시안 1j-4-D2가 그렇게 그린다.
 */
@Composable
internal fun ColumnScope.GroupList(
    groups: List<RecordGroup>,
    @StringRes countRes: Int,
    @StringRes selectedRes: Int,
    onItemClick: (RecordItem) -> Unit,
    selectedIds: Set<String>? = null,
    onSelectChange: (String, Boolean) -> Unit = { _, _ -> },
    toastClearance: Dp = 0.dp,
) {
    LazyColumn(
        state = rememberVoiceLazyListState(),
        modifier = Modifier.weight(1f),
        contentPadding =
        PaddingValues(
            start = MedicalMateSize.gutter,
            end = MedicalMateSize.gutter,
            top = MedicalMateSize.contentTop,
            bottom = MedicalMateSize.contentBottom + voicePanelInset() + toastClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
    ) {
        groups.forEachIndexed { index, group ->
            item(key = group.monthLabel) {
                GroupHeader(
                    group = group,
                    countRes = countRes,
                    selectedRes = selectedRes,
                    // 편집 중에는 그 달에서 고른 수를 적는다. 시안 1j-4-D2가 묶음 머리에
                    // "1장 선택됨"을 두고 하단 버튼이 전체 수("2장 삭제")를 든다.
                    selectedCount = selectedIds?.let { ids -> group.items.count { it.id in ids } }?.takeIf { it > 0 },
                    topSpacing = index > 0,
                )
            }
            items(items = group.items, key = { it.id }) { item ->
                val selected = selectedIds?.contains(item.id)
                RecordRow(
                    item = item,
                    selected = selected,
                    onClick = {
                        if (selected == null) onItemClick(item) else onSelectChange(item.id, !selected)
                    },
                )
            }
        }
    }
}

/** 묶음 머리. 개수는 누를 수 없는 표시라 `Section Header`의 캡션 자리에 둔다. */
@Composable
private fun GroupHeader(
    group: RecordGroup,
    @StringRes countRes: Int,
    @StringRes selectedRes: Int,
    selectedCount: Int? = null,
    topSpacing: Boolean,
) {
    MedicalMateSectionHeader(
        title = group.monthLabel,
        topSpacing = topSpacing,
        captionEmphasized = selectedCount != null,
        caption =
        if (selectedCount == null) {
            stringResource(countRes, group.items.size)
        } else {
            stringResource(selectedRes, selectedCount)
        },
    )
}

/**
 * 기록 한 줄. DS `List Row`(`335:1114`)의 `Type=Badge`다.
 *
 * 1j-1 · 1j-4는 `Show Summary`로 셋째 줄을 켠다 — 카드 요약이나 들은 내용은 `fg/subtle`,
 * 이어서 하라는 줄은 `fg/warning`이다. 둘이 한 줄에 함께 오는 기록은 없다.
 *
 * [selected]가 null이 아니면 편집 중이다(`Show Select`). 왼쪽에 체크가 붙고 셋째 줄을 감춘다.
 * 시안이 편집에서 줄 높이를 104에서 80으로 낮춘 것이 이 한 줄만큼이다. 고르는 동안에는 어느
 * 기록인지만 알아보면 되고, 목록이 짧아야 한 번에 더 많이 보인다.
 */
@Composable
private fun RecordRow(item: RecordItem, selected: Boolean?, onClick: () -> Unit) {
    val summary = if (selected != null) null else item.resumeLabel ?: item.detail
    MedicalMateListRow(
        title = item.title,
        meta = item.meta,
        badge = recordStatusLabel(item.status),
        badgeTone = recordStatusTone(item.status),
        type = MedicalMateListRowType.BADGE,
        summary = summary,
        summaryTone =
        if (item.resumeLabel != null) MedicalMateListRowSummaryTone.WARNING else MedicalMateListRowSummaryTone.DEFAULT,
        selected = selected,
        onClick = onClick,
    )
}
