package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.Red500

/**
 * Figma `Notification Dot`(`4768:3759`). 홈 벨의 읽지 않음 점이다. 8 원형에 속 `red/500`, 안쪽 흰 테두리 1이다.
 *
 * 빨강 단색 시맨틱이 없어 원시 팔레트를 쓴다(토스트 아이콘과 같은 예외). 자리는 호출부가 정한다 — 종 아이콘(24)
 * 칸의 (18, 6)에 점 중심이 온다. 보조기술 이름은 점이 아니라 벨 버튼이 든다("알림, 읽지 않은 알림 있음").
 */
@Composable
fun MedicalMateNotificationDot(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(MedicalMateSpace.s8)
            .background(Red500, MedicalMateRadius.full)
            .border(MedicalMateSize.borderWidth1, MedicalMateTheme.colors.fgOnPrimary, MedicalMateRadius.full),
    )
}
