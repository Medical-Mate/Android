package com.mist.medicalmate.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma `Notification Row`(`4768:3683`). 알림 목록의 한 줄이고 화면 폭을 채우는 평평한 행이다(카드 · 그림자 없음).
 *
 * 윗줄 Meta는 분류 · 받은 시각 · 읽지 않음 점(`Body/S` `fg/subtle`, 간격 6), 아랫줄 Message는 그 알림만의
 * 한 문장(`Body/L` `fg/default`)이다. 제목 줄은 두지 않는다. Unread는 `bg/primary-faint` 면에 점 8 `bg/primary`와
 * 흰 아이콘 칸, Read는 `bg/surface` 면에 `bg/primary-faint` 아이콘 칸이다. 위아래 16 · 좌우 20, 아이콘 칸 40 ·
 * 반경 12, 아이콘 24 `fg/primary`다.
 */
@Composable
fun MedicalMateNotificationRow(
    @DrawableRes icon: Int,
    category: String,
    receivedAt: String,
    message: String,
    unread: Boolean,
    unreadLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MedicalMateTheme.colors
    val typography = MedicalMateTheme.typography
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val surface = when {
        pressed -> colors.bgSubtle
        unread -> colors.bgPrimaryFaint
        else -> colors.bgSurface
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MedicalMateSize.touchMin)
            .background(surface)
            .then(if (focused) Modifier.border(MedicalMateSize.borderWidth2, colors.borderFocus) else Modifier)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .semantics { if (unread) stateDescription = unreadLabel }
            .padding(horizontal = MedicalMateSize.gutter, vertical = MedicalMateSpace.s16),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
    ) {
        Box(
            modifier = Modifier.size(MedicalMateSize.controlSm).background(
                color = if (unread) colors.bgSurface else colors.bgPrimaryFaint,
                shape = MedicalMateRadius.sm,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colors.fgPrimary,
                modifier = Modifier.size(MedicalMateSize.iconLg),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s6),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(category, style = typography.bodyS, color = colors.fgSubtle, modifier = Modifier.weight(1f))
                Text(receivedAt, style = typography.bodyS, color = colors.fgSubtle)
                if (unread) {
                    Box(Modifier.size(MedicalMateSpace.s8).background(colors.bgPrimary, MedicalMateRadius.full))
                }
            }
            Text(message, style = typography.bodyL, color = colors.fgDefault)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MedicalMateNotificationRowPreview() {
    MedicalMateTheme {
        Column {
            MedicalMateNotificationRow(
                icon = MedicalMateIcons.Calendar,
                category = "진료 일정",
                receivedAt = "오전 10:30",
                message = "9월 18일 (금) 오전 10:30 서울OO병원 내과 진료가 있어요.",
                unread = true,
                unreadLabel = "읽지 않음",
                onClick = {},
            )
            MedicalMateNotificationRow(
                icon = MedicalMateIcons.Calendar,
                category = "진료 일정",
                receivedAt = "9월 11일 오전 10:30",
                message = "9월 12일 (토) 오전 10:30 서울OO병원 내과 진료가 있어요.",
                unread = false,
                unreadLabel = "읽지 않음",
                onClick = {},
            )
        }
    }
}
