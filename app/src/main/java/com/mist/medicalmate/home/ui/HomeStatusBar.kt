package com.mist.medicalmate.home.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import com.mist.medicalmate.core.designsystem.component.MedicalMateHomeBannerHeight

/*
 * 홈 배너 사진을 상태바 뒤까지 잇는다(#312).
 *
 * 앱은 `enableEdgeToEdge()` 위에서 `Scaffold`가 `safeDrawing` 인셋만큼 모든 화면을 안쪽으로 민다. 홈만 그 위쪽
 * 여백을 되돌려 사진을 상태 바 뒤에 그린다. 400dp 배너 높이에 상태 바 영역이 포함된다.
 */

/** `Scaffold`가 위에 민 높이. 상태바(와 위쪽 컷아웃)다. */
@Composable
internal fun statusBarTop(): Dp = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

/**
 * [top]만큼 위로 늘려 그린다. 부모가 준 높이에 [top]을 더해 재고 그만큼 위에 놓는다. 그래서 아래 끝은 그대로이고
 * 위로만 상태바 뒤까지 나간다.
 */
internal fun Modifier.underStatusBar(top: Dp): Modifier = layout { measurable, constraints ->
    val extra = top.roundToPx()
    val grown =
        if (constraints.hasBoundedHeight) {
            constraints.copy(maxHeight = constraints.maxHeight + extra, minHeight = constraints.minHeight + extra)
        } else {
            constraints
        }
    val placeable = measurable.measure(grown)
    layout(placeable.width, (placeable.height - extra).coerceAtLeast(0)) { placeable.place(0, -extra) }
}

/** 사진이 상태바 뒤에 있는 동안의 스크롤 한계. 시트가 배너에 28 겹쳐 올라오므로 그만큼 먼저 바뀐다. */
internal val PhotoUnderStatusBarScroll: Dp = MedicalMateHomeBannerHeight - SheetOverlap
