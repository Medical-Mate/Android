package com.mist.medicalmate.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/** `Select Field`의 `Size` variant. */
enum class MedicalMateSelectFieldSize {
    /** 한 줄 전체. 왼 20 · 오 16 · 간격 10. */
    L,

    /** 반 칸. 왼 16 · 오 12 · 간격 6. */
    M,
}

/**
 * Figma `Select Field`(`5226:14206`). 누르면 고르는 화면(병원 찾기 · 날짜 · 시간 시트)이 열리는 칸이다.
 *
 * 높이 56 · 반경 16 · 선 1. `State`는 받지 않고 값으로 가른다 — [value]가 있으면 `Filled`(선 · 글자 · 아이콘
 * `fg/default`), 비었고 [next]면 `Next`(선 · 아이콘 `border/strong`), 아니면 `Empty`(선 `border/default` ·
 * 아이콘 `fg/muted`). 빈 칸의 글자는 `fg/tertiary`다. `Next`는 앞 칸을 채운 뒤 다음으로 고를 칸이다.
 *
 * [errorText]는 마스터에 없다. 필수 칸을 비운 채 저장하려 할 때 `Text Field`의 오류 줄과 같은 모양으로 적는다.
 */
// figma: 5226:14206 Select Field
@Composable
fun MedicalMateSelectField(
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: MedicalMateSelectFieldSize = MedicalMateSelectFieldSize.L,
    @DrawableRes icon: Int = MedicalMateIcons.ChevronRight,
    next: Boolean = false,
    errorText: String? = null,
) {
    val colors = MedicalMateTheme.colors
    val filled = !value.isNullOrBlank()
    val border =
        when {
            errorText != null -> colors.fgDanger
            filled -> colors.fgDefault
            next -> colors.borderStrong
            else -> colors.borderDefault
        }
    val iconTint =
        when {
            filled -> colors.fgDefault
            next -> colors.borderStrong
            else -> colors.fgMuted
        }
    val large = size == MedicalMateSelectFieldSize.L
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8)) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MedicalMateSize.controlLg)
                .clip(MedicalMateRadius.md)
                .border(MedicalMateSize.borderWidth1, border, MedicalMateRadius.md)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(
                    start = if (large) MedicalMateSpace.s20 else MedicalMateSpace.s16,
                    end = if (large) MedicalMateSpace.s16 else MedicalMateSpace.s12,
                ),
            horizontalArrangement = Arrangement.spacedBy(if (large) MedicalMateSpace.s10 else MedicalMateSpace.s6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value?.takeIf { filled } ?: placeholder,
                style = MedicalMateTheme.typography.bodyL,
                color = if (filled) colors.fgDefault else colors.fgTertiary,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(MedicalMateSize.iconMd),
            )
        }
        if (errorText != null) {
            Text(text = errorText, style = MedicalMateTheme.typography.bodyS, color = colors.fgDanger)
        }
    }
}
