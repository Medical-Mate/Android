package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/** 병원 검색처럼 하나만 고르는 목록의 행. 행 전체에 눌림 면과 선택 의미를 적용한다. */
@Composable
fun MedicalMateOptionRow(
    title: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    meta: String? = null,
    showDivider: Boolean = true,
    horizontalPadding: Dp = MedicalMateSize.gutter,
) {
    val colors = MedicalMateTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val selection = if (onClick == null) {
        Modifier
    } else {
        Modifier
            .background(if (pressed) colors.bgSubtle else Color.Transparent)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
    }
    Box(modifier = modifier.fillMaxWidth().then(selection)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MedicalMateSize.touchMin)
                .padding(horizontal = horizontalPadding, vertical = MedicalMateSpace.s16),
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
            ) {
                Text(
                    text = title,
                    style = MedicalMateTheme.typography.headingS,
                    color = if (selected) colors.fgPrimary else colors.fgDefault,
                )
                if (!meta.isNullOrBlank()) {
                    Text(text = meta, style = MedicalMateTheme.typography.bodyS, color = colors.fgSubtle)
                }
            }
            if (selected) {
                Icon(
                    painter = painterResource(MedicalMateIcons.Check),
                    contentDescription = null,
                    modifier = Modifier.size(MedicalMateSize.iconLg),
                    tint = colors.fgPrimary,
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = horizontalPadding),
                thickness = MedicalMateSize.borderWidth1,
                color = colors.borderSubtle,
            )
        }
    }
}
