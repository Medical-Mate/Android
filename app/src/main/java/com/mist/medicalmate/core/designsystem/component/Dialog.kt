package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * 대화상자가 무슨 종류의 결정인지. 상단 아이콘 배지의 색과 아이콘을 정한다.
 *
 * 마스터가 이 배지를 "글을 읽기 전에 성격이 전달되는" 요소로 설명한다. 그래서 아이콘을
 * 호출자가 고르지 않고 결정의 성격만 고른다. 같은 성격의 대화상자가 화면마다 다른 아이콘을
 * 쓰면 그 전달이 깨진다.
 */
enum class MedicalMateDialogTone {
    /** 지우는 결정. 되돌릴 수 없다. */
    DANGER,

    /** 그 밖의 확인. */
    NEUTRAL,
}

/**
 * DESIGN.md의 `Dialog`.
 *
 * 되돌릴 수 없는 동작을 확인받는 자리다. 되돌릴 수 있는 동작은 [MedicalMateToast]의
 * action으로 충분하고, 확인 대화상자를 남발하면 사용자가 내용을 읽지 않고 누른다.
 *
 * 구성은 위에서부터 원형 아이콘 배지, 제목, 본문, 버튼 두 개다. 본문은 "무엇을 잃는지"를
 * 말한다. 이 앱에서 잃는 것은 진료실에서 보여줄 내용이다.
 *
 * 취소를 왼쪽, 실행을 오른쪽에 둔다. 둘은 같은 폭으로 나눠 가진다. `AlertDialog`의 기본
 * 버튼 배치를 쓰지 않는 이유가 이것이다. 그쪽은 버튼을 오른쪽에 글자 폭만큼 붙여 놓아서
 * 마스터의 좌우 균등 배치와 다르고, 누르는 면적도 작다.
 *
 * [onDismissRequest]는 바깥을 눌렀을 때도 불린다. 되돌릴 수 없는 선택 중에는 바깥 누름을
 * 막아야 하므로, 그런 자리에서는 호출자가 빈 람다를 주고 취소 버튼만 남긴다(문서의
 * Overlay Scrim 규칙과 같은 이유다).
 */
@Composable
fun MedicalMateDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    tone: MedicalMateDialogTone = MedicalMateDialogTone.DANGER,
) {
    val colors = MedicalMateTheme.colors
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            MedicalMateOverlayScrim(onDismiss = onDismissRequest)
            Box(modifier = Modifier.padding(horizontal = MedicalMateSize.gutter)) {
                Surface(
                    shape = MedicalMateRadius.xl,
                    color = colors.bgSurface,
                    contentColor = colors.fgDefault,
                    modifier =
                    modifier
                        .widthIn(max = MedicalMateSize.contentWidth)
                        .fillMaxWidth()
                        .dropShadow(MedicalMateRadius.xl, MedicalMateEffects.sheetWide)
                        .dropShadow(MedicalMateRadius.xl, MedicalMateEffects.sheetTight),
                ) {
                    Column(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                start = MedicalMateSpace.s20,
                                end = MedicalMateSpace.s20,
                                top = MedicalMateSpace.s24,
                                bottom = MedicalMateSpace.s16,
                            ),
                        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        IconBadge(tone = tone)
                        DialogCopy(title = title, message = message)
                        DialogActions(
                            confirmLabel = confirmLabel,
                            onConfirm = onConfirm,
                            dismissLabel = dismissLabel,
                            onDismiss = onDismissRequest,
                        )
                    }
                }
            }
        }
    }
}

/** 버튼 줄 위 여백. 마스터에서 글과 버튼 사이 간격 10에 이만큼 더 벌어진다. */
private val DialogActionsTop = MedicalMateSpace.s14

/** 취소와 실행. 같은 폭으로 나눠 가진다. */
@Composable
private fun DialogActions(confirmLabel: String, onConfirm: () -> Unit, dismissLabel: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = DialogActionsTop),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8),
    ) {
        MedicalMateButton(
            onClick = onDismiss,
            label = dismissLabel,
            type = MedicalMateButtonType.TONAL,
            size = MedicalMateButtonSize.M,
            modifier = Modifier.weight(1f),
        )
        MedicalMateButton(
            onClick = onConfirm,
            label = confirmLabel,
            type = MedicalMateButtonType.DANGER,
            size = MedicalMateButtonSize.M,
            modifier = Modifier.weight(1f),
        )
    }
}

/** 상단 원형 배지. 마스터의 48 상자에 24 아이콘이다. */
@Composable
private fun IconBadge(tone: MedicalMateDialogTone) {
    val colors = MedicalMateTheme.colors
    val container: Color
    val icon: Int
    when (tone) {
        MedicalMateDialogTone.DANGER -> {
            container = colors.bgDanger
            icon = MedicalMateIcons.Trash
        }

        MedicalMateDialogTone.NEUTRAL -> {
            container = colors.bgPrimaryFaint
            icon = MedicalMateIcons.AlertCircle
        }
    }
    Box(
        modifier = Modifier.size(MedicalMateSize.controlMd).background(container, MedicalMateRadius.full),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (tone == MedicalMateDialogTone.DANGER) colors.fgDanger else colors.fgPrimary,
            modifier = Modifier.size(MedicalMateSize.iconLg),
        )
    }
}

/**
 * 제목과 본문.
 *
 * 마스터에서 한 칸이고 둘 사이가 4다. 바깥 간격 10으로 벌리면 두 줄이 한 덩어리로 읽히지
 * 않고 대화상자가 그만큼 길어진다.
 */
@Composable
private fun DialogCopy(title: String, message: String) {
    val colors = MedicalMateTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MedicalMateTheme.typography.headingM,
            color = colors.fgDefault,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = message,
            style = MedicalMateTheme.typography.bodyS,
            color = colors.fgSubtle,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
