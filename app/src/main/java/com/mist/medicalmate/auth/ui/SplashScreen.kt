package com.mist.medicalmate.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateScreenPreviews
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateStatusBarIcons
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateLogoLockup
import com.mist.medicalmate.core.designsystem.component.MedicalMateLogoLockupSize
import com.mist.medicalmate.core.designsystem.medicalMateBottomInset

/**
 * 와이어프레임 스플래시. Figma `V2 · 스플래시`(`3663:6845`).
 *
 * 저장된 토큰으로 세션을 복구하는 동안 보이는 화면이다. `auth`에 두는 이유는 이 화면이
 * 세션 복구 상태([SessionUiState.Checking])의 그림이기 때문이다. Figma는 진입 플로우의
 * 첫 장으로 그려 뒀고 다음이 로그인(1o)이다.
 *
 * **진행 표시를 넣지 않았다.** Figma에 없다. 복구는 보통 한 프레임 안에 끝나고, 그때
 * 스피너는 깜빡임으로만 남는다.
 *
 * 복구가 빨리 끝나면 이 화면도 잠깐 스쳤다 사라진다. 최소 노출 시간을 두는 문제는
 * 디자인 트랙에 물어야 해서 지금은 인위적인 지연을 넣지 않았다(#63).
 */
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    MedicalMateStatusBarIcons(light = true)
    Column(
        modifier =
        modifier
            .fillMaxSize()
            .background(MedicalMateTheme.colors.bgPrimary),
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    start = MedicalMateSize.gutter,
                    top = MedicalMateSize.contentTop,
                    end = MedicalMateSize.gutter,
                    bottom = MedicalMateSize.contentBottom,
                ),
            verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MedicalMateLogoLockup(size = MedicalMateLogoLockupSize.L)
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MedicalMateTheme.typography.bodyM,
                color = MedicalMateTheme.colors.fgOnPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Box(modifier = Modifier.medicalMateBottomInset())
    }
}

@MedicalMateScreenPreviews
@Composable
private fun SplashScreenPreview() {
    MedicalMateTheme {
        SplashScreen()
    }
}
