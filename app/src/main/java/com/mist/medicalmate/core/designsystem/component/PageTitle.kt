package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/** `Page Title`의 `Type` variant. */
enum class MedicalMatePageTitleType {
    /** 질문 화면(1b · 1d · 1m). 제목 `Heading/L` + 설명 `Body/M`, 위 8 · 간격 8. */
    QUESTION,

    /** 기록 시작 화면(1p). 제목 `Heading/L` + 설명 `Body/M`, 위 0 · 간격 6. */
    INTRO,

    /** 온보딩 V2. 제목 `Display/M` + 설명 `Body/M Strong`, 간격 12. */
    DISPLAY,
}

/**
 * Figma `Page Title`(`5309:14944`). 화면 맨 위 제목 묶음이다.
 *
 * [tooltip]은 마스터의 `Show Tooltip`이다. 제목 오른쪽에 간격 8로 선다(1b-3 알러지). 설명은 `fg/subtle`이다.
 */
// figma: 5309:14944 Page Title
@Composable
fun MedicalMatePageTitle(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    type: MedicalMatePageTitleType = MedicalMatePageTitleType.QUESTION,
    tooltip: (@Composable () -> Unit)? = null,
) {
    val typography = MedicalMateTheme.typography
    val colors = MedicalMateTheme.colors
    val (titleStyle, descriptionStyle) =
        when (type) {
            MedicalMatePageTitleType.DISPLAY -> typography.displayM to typography.bodyMStrong
            else -> typography.headingL to typography.bodyM
        }
    // `Display`만 가운데 맞춤이다(온보딩).
    val align = if (type == MedicalMatePageTitleType.DISPLAY) TextAlign.Center else TextAlign.Start
    val gap =
        when (type) {
            MedicalMatePageTitleType.QUESTION -> MedicalMateSpace.s8
            MedicalMatePageTitleType.INTRO -> MedicalMateSpace.s6
            MedicalMatePageTitleType.DISPLAY -> MedicalMateSpace.s12
        }
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .then(
                if (type ==
                    MedicalMatePageTitleType.QUESTION
                ) {
                    Modifier.padding(top = MedicalMateSpace.s8)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = titleStyle,
                color = colors.fgDefault,
                textAlign = align,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            tooltip?.invoke()
        }
        if (description != null) {
            Text(
                text = description,
                style = descriptionStyle,
                color = colors.fgSubtle,
                textAlign = align,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
