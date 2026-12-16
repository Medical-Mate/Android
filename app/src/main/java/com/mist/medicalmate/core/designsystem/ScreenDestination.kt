package com.mist.medicalmate.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

/**
 * 화면 목적지. `composable` 대신 이것으로 등록한다.
 *
 * 화면마다 시스템 바 뒤까지 닿는 흰 면을 갖고, 내용은 안전 영역 안에 둔다. 안전 영역을 그래프 바깥에서 밀면 화면의
 * 크기가 그만큼 작아진다. 겹쳐 바뀌는 동안에는 화면이 제 크기로 잘려 그려져서, 홈 사진처럼 상태 바 뒤에 그린 부분이
 * 전환이 끝난 뒤에야 나타났다.
 */
internal inline fun <reified T : Any> NavGraphBuilder.screenDestination(
    noinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { entry -> ScreenSurface { content(entry) } }
}

@Composable
internal fun ScreenSurface(content: @Composable () -> Unit) {
    Box(
        modifier =
        Modifier
            .fillMaxSize()
            .background(MedicalMateTheme.colors.bgSurface)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        content()
    }
}
