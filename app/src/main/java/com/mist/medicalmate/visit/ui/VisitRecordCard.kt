package com.mist.medicalmate.visit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateBriefCard
import com.mist.medicalmate.core.designsystem.component.MedicalMateBriefCardMode
import com.mist.medicalmate.core.designsystem.component.MedicalMateBriefCardType
import com.mist.medicalmate.core.designsystem.component.MedicalMateDivider
import com.mist.medicalmate.core.designsystem.component.MedicalMateEditingKvRow
import com.mist.medicalmate.core.designsystem.component.MedicalMateKvRow
import com.mist.medicalmate.core.designsystem.component.MedicalMateKvRowType
import com.mist.medicalmate.core.designsystem.component.MedicalMateQuoteBlock
import com.mist.medicalmate.core.designsystem.component.MedicalMateRemovedKvRow
import com.mist.medicalmate.core.designsystem.component.MedicalMateRowDelete
import com.mist.medicalmate.core.designsystem.component.MedicalMateTooltip

/**
 * 분류 결과 카드. Figma `Brief Card`(`5313:15350`)의 `Type=Record`.
 *
 * 나눈 항목과 원문 메모를 한 장에 담는다. 파일을 나눈 이유는 화면 쪽의 함수 수다.
 */
@Composable
internal fun VisitRecordCard(state: VisitRecordUiState.Content, callbacks: VisitRecordCallbacks) {
    val clinicLine = if (state.record.clinic.isNullOrBlank()) {
        listOf(stringResource(R.string.brief_card_hospital_unset), state.record.clinicLine)
            .filter(String::isNotBlank)
            .joinToString(" · ")
    } else {
        state.record.clinicLine
    }
    // 마스터의 아래 6은 마지막 줄이 높이 48인 안내 줄일 때의 값이다. 안내 줄 없이 원문으로 끝나면(저장한
    // 기록을 다시 볼 때) 인용이 카드 바닥에 붙어, 안내 줄이 없는 편집 변이와 같은 16을 둔다.
    val endsWithMemo = state.record.memo.isNotBlank() && (state.editing || state.record.classifiedCount == null)
    MedicalMateBriefCard(
        title = stringResource(R.string.visit_record_card_title),
        meta = clinicLine,
        type = MedicalMateBriefCardType.RECORD,
        mode = if (state.editing) MedicalMateBriefCardMode.EDIT else MedicalMateBriefCardMode.VIEW,
        bottomPadding = MedicalMateSpace.insetCard.takeIf { endsWithMemo },
    ) {
        MedicalMateDivider()
        // 하나도 못 나눴으면 줄이 없다. 그때는 머리 아래가 바로 원문이라 구분선이 겹치지
        // 않게 줄과 함께 뒤쪽 구분선도 빠진다.
        state.rows.forEachIndexed { index, item ->
            if (index in state.removedRows) {
                MedicalMateRemovedKvRow(key = item.key, message = stringResource(R.string.visit_record_item_removed))
            } else if (state.editing) {
                MedicalMateEditingKvRow(
                    key = item.key,
                    value = item.value,
                    onValueChange = { value -> callbacks.edit.onItemValueChange(index, value) },
                    delete =
                    MedicalMateRowDelete(
                        contentDescription = stringResource(R.string.visit_record_item_delete, item.key),
                        onClick = { callbacks.edit.onItemDeleteClick(index) },
                    ),
                )
            } else {
                MedicalMateKvRow(
                    key = item.key,
                    value = item.value,
                    type = rowType(item = item, editing = false),
                )
            }
        }
        // 저장한 기록을 다시 볼 때 원문이 없을 수 있다(#256). 빈 인용을 세우면 적지 않은 말이
        // 있는 것으로 읽힌다.
        if (state.record.memo.isNotBlank()) {
            if (state.rows.isNotEmpty()) MedicalMateDivider()
            Memo(memo = state.record.memo)
        }
        state.record.classifiedCount?.takeIf { !state.editing }?.let { Caption(it) }
    }
}

/** 원문 메모. 나눈 값 아래에 그대로 남긴다. */
@Composable
private fun Memo(memo: String) {
    // 시안의 `진료 메모` 묶음. 구분선 아래 14를 띄우고 이름표와 인용 사이가 6이다.
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = MedicalMateSpace.s14),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s6),
    ) {
        Text(
            text = stringResource(R.string.visit_record_memo),
            style = MedicalMateTheme.typography.labelS,
            color = MedicalMateTheme.colors.fgSubtle,
        )
        MedicalMateQuoteBlock(
            label = stringResource(R.string.visit_record_memo_quote),
            text = memo,
        )
    }
}

/** AI가 몇 가지로 나눴는지. 옆의 툴팁이 무엇을 기준으로 나눴는지 알린다. */
@Composable
private fun Caption(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.visit_record_caption, count),
            style = MedicalMateTheme.typography.bodyS,
            color = MedicalMateTheme.colors.fgSubtle,
            modifier = Modifier.weight(1f),
        )
        MedicalMateTooltip(
            text = stringResource(R.string.visit_record_caption_tooltip),
            contentDescription = stringResource(R.string.visit_record_caption_tooltip_label),
        )
    }
}

/** 수정 중에는 모든 행이 입력이 된다. 재방문만 강조로 세운다. */
private fun rowType(item: VisitRecordItem, editing: Boolean): MedicalMateKvRowType = when {
    editing -> MedicalMateKvRowType.EDITING
    item.tone == VisitRecordItem.Tone.LINK -> MedicalMateKvRowType.EMPHASIS
    else -> MedicalMateKvRowType.DEFAULT
}

/** 시안 1q-1-E의 테두리 두께. */
