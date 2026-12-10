package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/** `When Row`의 `State` variant. */
enum class MedicalMateWhenRowState {
    /** 지난 일. 점 `bg/primary` · 글자 `fg/subtle`. */
    DEFAULT,

    /** 지금 보는 기록. 글자 `fg/primary`. */
    CURRENT,

    /** 이전 방문. 글자 `fg/tertiary`. */
    PAST,

    /** 예정. 점 `border/strong`. */
    UPCOMING,
}

/**
 * Figma `When Row`(`5308:15025`). 기록 상세 타임라인의 시점 줄이다.
 *
 * 점 10 + 날짜 · 사건 `Label/M`, 간격 10. 왼쪽 세로선은 화면이 점 가운데에 맞춰 그린다([MedicalMateWhenRowDotSize]).
 */
// figma: 5308:15025 When Row
@Composable
fun MedicalMateWhenRow(
    label: String,
    modifier: Modifier = Modifier,
    state: MedicalMateWhenRowState = MedicalMateWhenRowState.DEFAULT,
) {
    val colors = MedicalMateTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
            Modifier
                .size(MedicalMateWhenRowDotSize)
                .background(
                    if (state == MedicalMateWhenRowState.UPCOMING) colors.borderStrong else colors.bgPrimary,
                    CircleShape,
                ),
        )
        Text(
            text = label,
            style = MedicalMateTheme.typography.labelM,
            color =
            when (state) {
                MedicalMateWhenRowState.CURRENT -> colors.fgPrimary
                MedicalMateWhenRowState.PAST -> colors.fgTertiary
                else -> colors.fgSubtle
            },
        )
    }
}

/** 마스터의 점 지름. 설명은 6이라 적었지만 그려진 점은 10이다. */
val MedicalMateWhenRowDotSize = 10.dp
