package com.mist.medicalmate.profile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.ChipBorderWidth
import com.mist.medicalmate.core.designsystem.component.ChipMinWidth
import com.mist.medicalmate.core.designsystem.component.MedicalMateChip

/**
 * "+ 직접 추가" 칩(사용자 결정).
 *
 * 누르면 그 칩이 그 자리에서 글을 받는다. 다 적고 다른 곳을 누르거나 자판의 완료를 누르면 적은 것이 골라진 칩으로
 * 붙고, 다시 "+ 직접 추가" 칩이 선다. 아무것도 적지 않았으면 그냥 돌아온다. 칩 안의 ×는 적던 것을 버리고 돌아간다.
 * 전에는 칩 아래에 입력 칸과 더하기 버튼이 따로 섰다.
 *
 * 시안(1s-2 `3663:15798`)에는 `Chip / Type=Select, State=Default` 하나뿐이고 적는 동안의 모양이 없다. 그래서 그
 * 칩의 모양(높이 · 최소 폭 · 여백 · 테두리 · `Label/M`)을 그대로 두고 글과 ×만 더한다.
 */
@Composable
internal fun HealthEditAddChip(
    editing: Boolean,
    draft: String,
    onClick: () -> Unit,
    onDraftChange: (String) -> Unit,
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    if (!editing) {
        MedicalMateChip(label = stringResource(R.string.health_edit_add), selected = false, onClick = onClick)
        return
    }
    val colors = MedicalMateTheme.colors
    Surface(
        shape = MedicalMateRadius.full,
        color = colors.bgSurface,
        contentColor = colors.fgDefault,
        border = BorderStroke(ChipBorderWidth, colors.borderDefault),
        modifier =
        Modifier
            .bringIntoViewRequester(rememberShownAboveKeyboard())
            .heightIn(min = MedicalMateSize.controlSm)
            .widthIn(min = ChipMinWidth),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MedicalMateSpace.s16),
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DraftField(draft = draft, onDraftChange = onDraftChange, onDone = onDone)
            Icon(
                painter = painterResource(MedicalMateIcons.Close),
                contentDescription = stringResource(R.string.health_edit_add_cancel),
                tint = colors.fgSubtle,
                modifier =
                Modifier
                    .size(MedicalMateSize.iconSm)
                    .clickable(role = Role.Button, onClick = onCancel),
            )
        }
    }
}

/**
 * 칩 안의 입력 칸. 열리자마자 자판을 띄운다.
 *
 * 폭은 글자 폭 + 커서 폭이다. 글자 폭에 딱 맞추면 커서 자리만큼 글이 밀려 첫 글자가 잘리고, 맞추지 않으면 기본 폭
 * 규칙이 글 뒤에 빈자리를 남긴다. 비어 있으면 안내 문구 폭이다.
 */
@Composable
private fun DraftField(draft: String, onDraftChange: (String) -> Unit, onDone: () -> Unit) {
    val colors = MedicalMateTheme.colors
    val style = MedicalMateTheme.typography.labelM
    val placeholder = stringResource(R.string.health_edit_add_placeholder)
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    BasicTextField(
        value = draft,
        onValueChange = onDraftChange,
        singleLine = true,
        textStyle = style.copy(color = colors.fgDefault),
        cursorBrush = SolidColor(colors.fgPrimary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        modifier =
        Modifier
            .width(textWidth(draft.ifEmpty { placeholder }) + CursorWidth)
            .focusRequester(focus)
            .onFocusChanged { state ->
                // 처음 잡기 전의 "포커스 없음"은 넘긴다. 잡았다가 놓을 때만 넣는다.
                if (focused && !state.isFocused) onDone()
                focused = state.isFocused
            },
        decorationBox = { field ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (draft.isEmpty()) Text(text = placeholder, style = style, color = colors.fgSubtle)
                field()
            }
        },
    )
}

@Composable
private fun textWidth(text: String): Dp {
    val measurer = rememberTextMeasurer()
    val style = MedicalMateTheme.typography.labelM
    return with(LocalDensity.current) { measurer.measure(text, style, maxLines = 1).size.width.toDp() }
}

/**
 * 자판이 올라오는 동안 칩을 화면 안에 둔다. 자판 높이가 바뀔 때마다 다시 올린다 — 올라오기 시작할 때 한 번만 올리면
 * 다 올라온 뒤 줄어든 화면에서 칩이 하단 버튼 뒤에 가린다.
 */
@Composable
private fun rememberShownAboveKeyboard(): BringIntoViewRequester {
    val requester = remember { BringIntoViewRequester() }
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(keyboard) {
        if (keyboard > 0) {
            withFrameNanos { }
            requester.bringIntoView()
        }
    }
    return requester
}

/** [BasicTextField]가 그리는 커서 두께. Compose 기본값과 같다. */
private val CursorWidth = 2.dp
