package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma `Date Chip`(`5226:14135`). 주색 면(`bg/primary`) 카드 위에 날짜 · D-day를 얹는 작은 표시다.
 *
 * 위아래 2 · 좌우 8 · 반경 8, `bg/surface` 면에 `Label/M` `fg/primary`. 일반 면 위의 상태는 [MedicalMateBadge]다.
 */
// figma: 5226:14135 Date Chip
@Composable
fun MedicalMateDateChip(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        style = MedicalMateTheme.typography.labelM,
        color = MedicalMateTheme.colors.fgPrimary,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        modifier =
        modifier
            .background(MedicalMateTheme.colors.bgSurface, MedicalMateRadius.badge)
            .padding(horizontal = MedicalMateSpace.s8, vertical = MedicalMateSpace.s2),
    )
}
