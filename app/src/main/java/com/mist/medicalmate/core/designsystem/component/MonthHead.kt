package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/** `Month Head`의 `Size` variant. */
enum class MedicalMateMonthHeadSize {
    /** 화면용(1r-1). 제목 `Heading/M` 가운데, 간격 8. */
    L,

    /** 시트용(1r-4-D). 제목 `Body/L Strong`, 양 끝 정렬. */
    S,
}

/**
 * Figma `Month Head`(`5253:14449`). 이전 · 다음 [MedicalMateIconButton](Ghost L 48)과 달 제목이다. 높이 48.
 */
// figma: 5253:14449 Month Head
@Composable
fun MedicalMateMonthHead(
    month: String,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: MedicalMateMonthHeadSize = MedicalMateMonthHeadSize.L,
) {
    val large = size == MedicalMateMonthHeadSize.L
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (large) Arrangement.spacedBy(MedicalMateSpace.s8) else Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MedicalMateIconButton(
            onClick = onPreviousClick,
            icon = MedicalMateIcons.ChevronLeft,
            contentDescription = stringResource(R.string.calendar_previous_month),
        )
        Text(
            text = month,
            style = if (large) MedicalMateTheme.typography.headingM else MedicalMateTheme.typography.bodyLStrong,
            color = MedicalMateTheme.colors.fgDefault,
            textAlign = TextAlign.Center,
            modifier = if (large) Modifier.weight(1f) else Modifier,
        )
        MedicalMateIconButton(
            onClick = onNextClick,
            icon = MedicalMateIcons.ChevronRight,
            contentDescription = stringResource(R.string.calendar_next_month),
        )
    }
}
