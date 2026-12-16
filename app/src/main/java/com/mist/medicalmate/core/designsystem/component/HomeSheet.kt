package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma `Home Sheet`(`5310:15034`). 홈 배너 아래 흰 시트다. 배너 위로 28 겹쳐 올라오고(1n-1의 프레임 간격 −28) 위 모서리가 28이다. `Elevation/Sheet`를
 * 두 겹 그대로 걸되 밑면 아래로는 그리지 않는다([cutBelow]). 안쪽 여백은 위 24 · 좌우 20 · 아래 20이고 블록 간격은 12다.
 */
// figma: 5310:15034 Home Sheet
@Composable
fun MedicalMateHomeSheet(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(MedicalMateSpace.s12),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MedicalMateRadius.sheetTop
    Column(
        modifier =
        modifier
            .overlapUp(-MedicalMateSize.sheetOverlap)
            .fillMaxWidth()
            .cutBelow()
            .dropShadow(shape, MedicalMateEffects.sheetWide)
            .dropShadow(shape, MedicalMateEffects.sheetTight)
            .clip(shape)
            .background(MedicalMateTheme.colors.bgSurface)
            .padding(
                start = MedicalMateSize.gutter,
                end = MedicalMateSize.gutter,
                top = MedicalMateSize.sheetTop,
                bottom = MedicalMateSize.gutter,
            ),
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

/**
 * 위로 [by]만큼 겹쳐 올린다. 차지하는 높이도 그만큼 줄여 아래가 비지 않는다. 높이가 정해진 자리(처음 홈의
 * 남은 높이)에서는 그만큼 더 크게 그려 바닥까지 채운다.
 */
private fun Modifier.overlapUp(by: Dp): Modifier = layout { measurable, constraints ->
    val extra = by.roundToPx()
    // 스크롤 안이라 높이가 열려 있어도 최소 높이는 늘린다. 그대로 두면 줄인 만큼 바닥이 빈다.
    val grown =
        Constraints(
            minWidth = constraints.minWidth,
            maxWidth = constraints.maxWidth,
            minHeight = constraints.minHeight + extra,
            maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + extra else Constraints.Infinity,
        )
    val placeable = measurable.measure(grown)
    layout(placeable.width, (placeable.height - extra).coerceAtLeast(0)) { placeable.place(0, -extra) }
}

/**
 * 밑면 아래를 잘라 낸다. 시트 아래도 같은 흰 면이라, 내용이 짧아 시트가 화면 중간에서 끝나면 밑면 그림자만 가로선처럼
 * 보인다. 위와 옆은 자르지 않는다.
 */
private fun Modifier.cutBelow(): Modifier = drawWithContent {
    clipRect(left = -size.width, top = -size.height, right = size.width * 2, bottom = size.height) {
        this@drawWithContent.drawContent()
    }
}
