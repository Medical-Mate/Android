package com.mist.medicalmate.core.designsystem

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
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
 */
@Composable
internal fun MedicalMateStatusBarIcons(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = view.context.findActivity()?.window ?: return
    SideEffect { WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !light }
    DisposableEffect(window) {
        onDispose { WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
