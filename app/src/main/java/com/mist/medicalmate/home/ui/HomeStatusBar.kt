package com.mist.medicalmate.home.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.mist.medicalmate.core.designsystem.MedicalMateStatusBarIcons

/**
 * 홈 배너 사진이 상태바 뒤에 있는 동안만 상태바 아이콘이 흰색이다(#312). 시트가 올라와 흰 면이 상태바 뒤에 오면
 * 어두운 아이콘으로 돌아간다. 시트가 배너에 28 겹쳐 올라오므로 그만큼 먼저 바뀐다.
 */
@Composable
internal fun HomeStatusBarIcons(scroll: ScrollState, bannerHeight: Dp) {
    val photoLimit = with(LocalDensity.current) { (bannerHeight - SheetOverlap).roundToPx() }
    val onPhoto by remember(scroll, photoLimit) { derivedStateOf { scroll.value < photoLimit } }
    MedicalMateStatusBarIcons(light = onPhoto)
}
