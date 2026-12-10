package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.medicalMateCardShadow

/** `Surface`의 `Tone` variant. */
enum class MedicalMateSurfaceTone {
    /** `bg/subtle` 면, 선 없음. 1p 진료 병원 요약. */
    SUBTLE,

    /** `bg/surface` 면 + `border/subtle` 1. 1e-1-X 내보내기 시트의 카드 미리보기. */
    OUTLINE,

    /** `bg/surface` 면 + `Elevation/Card`. 1j-3 기록 상세의 단계 블록. */
    RAISED,
}

/**
 * Figma `Surface`(`5226:14158`). 내용이 화면마다 다른 일반 면이다.
 *
 * 반경 16 · 안쪽 16(`space/inset-card`). `Raised`의 Content 슬롯은 간격 8이고 나머지는 0이다. 라벨 · 제목 ·
 * 본문이 정해진 카드는 [MedicalMateCard]를 쓴다.
 */
// figma: 5226:14158 Surface
@Composable
fun MedicalMateSurface(
    modifier: Modifier = Modifier,
    tone: MedicalMateSurfaceTone = MedicalMateSurfaceTone.SUBTLE,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MedicalMateTheme.colors
    val shape = MedicalMateRadius.md
    val surface =
        when (tone) {
            MedicalMateSurfaceTone.SUBTLE -> Modifier.background(colors.bgSubtle, shape)
            MedicalMateSurfaceTone.OUTLINE ->
                Modifier
                    .clip(shape)
                    .background(colors.bgSurface)
                    .border(MedicalMateSize.borderWidth1, colors.borderSubtle, shape)
            MedicalMateSurfaceTone.RAISED ->
                Modifier
                    .medicalMateCardShadow(shape)
                    .background(colors.bgSurface, shape)
        }
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .then(surface)
            .padding(MedicalMateSpace.insetCard),
        verticalArrangement =
        if (tone == MedicalMateSurfaceTone.RAISED) Arrangement.spacedBy(MedicalMateSpace.s8) else Arrangement.Top,
        content = content,
    )
}
