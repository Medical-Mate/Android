package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/** `Sheet Title`의 `Size` variant. */
enum class MedicalMateSheetTitleSize {
    /** 제목 `Heading/M` + 설명 `Body/M` `fg/subtle`, 간격 4(1r-4-S). */
    M,

    /** 제목 `Heading/S`만(1r-4-D · 1r-4-T). */
    S,
}

/**
 * Figma `Sheet Title`(`5253:14486`). [MedicalMateBottomSheet] 슬롯 맨 위 제목 묶음이다.
 *
 * 닫기 버튼이 없다. 손잡이를 끌어 내려 닫는다. 아래 간격은 화면이 둔다. `S`는 [description]을 그리지 않는다.
 */
// figma: 5253:14486 Sheet Title
@Composable
fun MedicalMateSheetTitle(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    size: MedicalMateSheetTitleSize = MedicalMateSheetTitleSize.M,
) {
    val typography = MedicalMateTheme.typography
    val colors = MedicalMateTheme.colors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4)) {
        Text(
            text = title,
            style = if (size == MedicalMateSheetTitleSize.M) typography.headingM else typography.headingS,
            color = colors.fgDefault,
            // `S`는 가운데 맞춤이다(1r-4-D · 1r-4-T).
            textAlign = if (size == MedicalMateSheetTitleSize.S) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
        if (size == MedicalMateSheetTitleSize.M && description != null) {
            Text(text = description, style = typography.bodyM, color = colors.fgSubtle)
        }
    }
}
