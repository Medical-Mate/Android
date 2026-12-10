package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateFontFamily
import com.mist.medicalmate.core.designsystem.MedicalMateLogo
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

// figma: 351:1303 Logo Lockup

/**
 * `Logo Lockup`의 `Size`(`351:1303`).
 *
 * 심볼 · 간격 · 워드마크(Pretendard Bold, 자간 -3%)가 크기마다 정해져 있다. S는 홈 배너 머리,
 * M은 로그인, L은 스플래시다.
 */
enum class MedicalMateLogoLockupSize(val symbol: Dp, val gap: Dp, val wordmark: Dp, val wordmarkLine: Dp) {
    S(symbol = 30.dp, gap = MedicalMateSpace.s8, wordmark = 18.dp, wordmarkLine = 24.dp),
    M(symbol = 36.dp, gap = MedicalMateSpace.s10, wordmark = 22.dp, wordmarkLine = 28.dp),
    L(symbol = 48.dp, gap = MedicalMateSpace.s12, wordmark = 30.dp, wordmarkLine = 40.dp),
}

/**
 * `Logo Lockup`의 `Style=Mono Light`. 어두운 면 · 사진 위에 놓는 흰 락업이다.
 *
 * `Style=Flat`은 Figma에서 내보낸 [MedicalMateLogo.Lockup] 그림을 쓴다. 높이는
 * [MedicalMateLogoLockupSize.symbol]과 같다.
 *
 * 워드마크는 글꼴 배율을 따라가지 않는다([medicalMateLogoWordmarkStyle]).
 */
@Composable
fun MedicalMateLogoLockup(
    modifier: Modifier = Modifier,
    size: MedicalMateLogoLockupSize = MedicalMateLogoLockupSize.M,
) {
    val color = MedicalMateTheme.colors.fgOnPrimary
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(size.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(MedicalMateLogo.Mark),
            contentDescription = null,
            colorFilter = ColorFilter.tint(color),
            modifier = Modifier.size(size.symbol),
        )
        Text(
            text = stringResource(R.string.app_name),
            style = medicalMateLogoWordmarkStyle(size),
            color = color,
        )
    }
}

/**
 * 락업 워드마크의 글자 스타일.
 *
 * 심볼은 `dp`라 그대로인데 글자만 커지면 락업 비율이 깨진다. 로고는 읽는 문장이 아니라 그림이고
 * 락업 규정도 비율을 고정하라고 해서, `dp`를 그 시점 밀도로 `sp`로 바꿔 글꼴 배율에서 떼어낸다.
 * 사진 위 그림자처럼 락업을 다르게 그려야 하는 곳(홈 배너)도 이 스타일을 쓴다.
 */
@Composable
fun medicalMateLogoWordmarkStyle(size: MedicalMateLogoLockupSize): TextStyle {
    val density = LocalDensity.current
    return TextStyle(
        fontFamily = MedicalMateFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = with(density) { size.wordmark.toSp() },
        lineHeight = with(density) { size.wordmarkLine.toSp() },
        letterSpacing = WORDMARK_TRACKING.em,
    )
}

private const val WORDMARK_TRACKING = -0.03f
