package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma `Onboarding Top Bar`(`5306:14809`). 온보딩 V2 위쪽 바. 높이 56 · 좌우 20, 가운데 진행 표시와 오른쪽
 * 글자 행동(건너뛰기)이다.
 *
 * 시안이 건너뛰기 폭과 같은 빈 칸을 왼쪽에 둬서 진행 표시를 가운데에 세운다. 그 빈 칸을
 * 59로 박지 않고 양쪽에 같은 가중치를 준다. 결과는 시안과 같고, 글꼴 배율이 커져 건너뛰기가
 * 넓어져도 진행 표시가 한쪽으로 밀리지 않는다.
 *
 * 건너뛰기는 `Button`이 아니다. Ghost 버튼의 라벨이 15·13인데 시안은 `Body/L Strong` 17이다.
 * 대신 48 터치 영역과 버튼 역할을 얹는다 — 글자 높이가 26뿐이라 그냥 두면 접근성 기준에
 * 못 미친다.
 *
 * 마지막 장에도 둔다. 시안 네 장이 모두 그렇다.
 */
// figma: 5306:14809 Onboarding Top Bar
@Composable
fun MedicalMateOnboardingTopBar(
    step: Int,
    total: Int,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: String = stringResource(R.string.onboarding_skip),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MedicalMateSize.navBarHeight)
            .padding(horizontal = MedicalMateSize.gutter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.weight(1f))
        MedicalMateOnboardingProgress(current = step, total = total)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = MedicalMateSize.touchMin)
                    .clip(MedicalMateRadius.sm)
                    .clickable(role = Role.Button, onClick = onActionClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = action,
                    style = MedicalMateTheme.typography.bodyLStrong,
                    color = MedicalMateTheme.colors.fgSubtle,
                )
            }
        }
    }
}
