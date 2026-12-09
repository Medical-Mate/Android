package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * 사진 위의 텍스트 링크와 장 수 표시. Figma `Link / On Image` (`3313:4925`).
 */
@Composable
fun MedicalMateLinkOnImage(label: String, page: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val line = MedicalMateTheme.colors.borderOnDark
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .heightIn(min = MedicalMateSize.touchMin)
            .drawBehind {
                drawLine(line, Offset.Zero, Offset(size.width, 0f), strokeWidth = MedicalMateSize.borderWidth1.toPx())
            }
            .padding(top = MedicalMateSpace.s4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = MedicalMateSize.touchMin - MedicalMateSpace.s4)
                .clickable(role = Role.Button, onClick = onClick),
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MedicalMateTheme.typography.bodyMStrong,
                color = MedicalMateTheme.colors.fgOnPrimary,
            )
            Icon(
                painter = painterResource(MedicalMateIcons.ChevronRight),
                contentDescription = null,
                tint = MedicalMateTheme.colors.fgOnPrimary,
                modifier = Modifier.size(MedicalMateSize.iconMd),
            )
        }
        Text(text = page, style = MedicalMateTheme.typography.labelM, color = MedicalMateTheme.colors.fgOnInverse)
    }
}
