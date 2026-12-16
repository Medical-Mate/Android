package com.mist.medicalmate.core.designsystem

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.core.view.WindowCompat

/** 하단은 시스템 내비게이션 영역과 [minBottom](기본 24dp) 중 큰 값이다. 상위에서 적용한 인셋은 다시 더하지 않는다. */
@Composable
internal fun Modifier.medicalMateBottomInset(minBottom: Dp = MedicalMateSize.safeBottom): Modifier =
    windowInsetsPadding(
        WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
            .union(WindowInsets(bottom = minBottom)),
    )

/**
 * 사진이나 브랜드 면 위에는 흰 상태 바 아이콘을 표시한다. 화면을 나가면 밝은 면의 기본값으로 복원한다.
 *
 * 겹쳐 바뀌는 전환에서는 떠나는 화면이 새 화면보다 늦게 사라진다. 그사이 새 화면이 색을 정했으면 건드리지 않는다.
 */
@Composable
internal fun MedicalMateStatusBarIcons(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = view.context.findActivity()?.window ?: return
    val owner = remember { Any() }
    DisposableEffect(window) {
        statusBarOwner = owner
        onDispose {
            if (statusBarOwner === owner) {
                statusBarOwner = null
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
            }
        }
    }
    SideEffect {
        if (statusBarOwner === owner) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !light
        }
    }
}

/** 지금 상태 바 아이콘 색을 정한 화면. 마지막에 열린 화면이다. */
private var statusBarOwner: Any? = null

/** [ScreenSurface]가 위에 민 높이. 상태바(와 위쪽 컷아웃)다. */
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** 화면 전체를 한 색으로 채운다. [ScreenSurface]가 민 위아래 여백까지 칠해 상태바와 내비게이션 바 뒤에도 이어진다. */
@Composable
internal fun Modifier.backgroundBehindSystemBars(color: Color): Modifier {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    return drawBehind {
        val top = insets.calculateTopPadding().toPx()
        val bottom = insets.calculateBottomPadding().toPx()
        drawRect(color, topLeft = Offset(0f, -top), size = Size(size.width, size.height + top + bottom))
    }
}
