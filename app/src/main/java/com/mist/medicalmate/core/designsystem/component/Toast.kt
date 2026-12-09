package com.mist.medicalmate.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.mist.medicalmate.core.designsystem.Amber100
import com.mist.medicalmate.core.designsystem.Green100
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.Primary300
import com.mist.medicalmate.core.designsystem.Red100

/** DESIGN.md의 `Toast`의 `Tone` variant. */
enum class MedicalMateToastTone {
    INFO,
    SUCCESS,
    WARNING,
    DANGER,
}

/**
 * 12월 전달본의 화면 하단 토스트.
 *
 * 행동 직후 사라지는 피드백이다. 화면에 남아야 하는 안내는 [MedicalMateNotice]다.
 *
 * 호출부에서 하단 고정 영역 또는 안전 여백 위 16dp에 띄운다. 기본 노출은 3초이며
 * 다시 시도나 기기 설정 열기 같은 행동이 있으면 5초 이상 보여 준다.
 *
 * 최대 2줄이다. 두 줄에 담기지 않는 내용은 Toast가 아니라 화면에 남을 안내다.
 *
 * 아이콘 색은 원시 팔레트에서 가져온다. inverse 면 위에서 쓸 상태색이 시맨틱 40개에
 * 없다. 문서의 원시 팔레트가 이 경우 각 계열의 100 단계나 `primary/300`을 쓰라고 지정했고, 시맨틱
 * 컬렉션을 Figma와 어긋나게 늘리는 대신 문서가 지목한 팔레트 값을 직접 쓴다.
 */
@Composable
fun MedicalMateToast(
    message: String,
    modifier: Modifier = Modifier,
    tone: MedicalMateToastTone = MedicalMateToastTone.INFO,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val accent: Color

    @DrawableRes val icon: Int
    when (tone) {
        MedicalMateToastTone.INFO -> {
            accent = Primary300
            icon = MedicalMateIcons.Info
        }

        MedicalMateToastTone.SUCCESS -> {
            accent = Green100
            icon = MedicalMateIcons.CheckCircle
        }

        MedicalMateToastTone.WARNING -> {
            accent = Amber100
            icon = MedicalMateIcons.AlertTriangle
        }

        MedicalMateToastTone.DANGER -> {
            accent = Red100
            icon = MedicalMateIcons.AlertCircle
        }
    }

    Surface(
        shape = MedicalMateRadius.buttonM,
        color = MedicalMateTheme.colors.bgInverseSoft,
        contentColor = MedicalMateTheme.colors.fgOnInverse,
        modifier = modifier.fillMaxWidth()
            .dropShadow(MedicalMateRadius.buttonM, MedicalMateEffects.floatWide)
            .dropShadow(MedicalMateRadius.buttonM, MedicalMateEffects.floatTight)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            modifier =
            Modifier
                .heightIn(min = MedicalMateSize.touchMin)
                .padding(horizontal = MedicalMateSpace.s16),
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(MedicalMateSize.iconMd),
            )
            Text(
                text = message,
                style = MedicalMateTheme.typography.bodyM,
                maxLines = TOAST_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(vertical = MedicalMateSpace.s12),
            )
            if (actionLabel != null && onActionClick != null) {
                ToastAction(label = actionLabel, onClick = onActionClick)
            }
        }
    }
}

/**
 * Toast 안의 행동.
 *
 * 톤과 관계없이 반전 면에서 읽히는 primary/300을 사용한다. 터치 목표는 48dp다.
 */
@Composable
private fun ToastAction(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MedicalMateRadius.sm,
        color = Color.Transparent,
        contentColor = Primary300,
    ) {
        Box(
            modifier =
            Modifier
                .defaultMinSize(
                    minWidth = MedicalMateSize.touchMin,
                    minHeight = MedicalMateSize.touchMin,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label, style = MedicalMateTheme.typography.labelL)
        }
    }
}

private const val TOAST_MAX_LINES = 2
