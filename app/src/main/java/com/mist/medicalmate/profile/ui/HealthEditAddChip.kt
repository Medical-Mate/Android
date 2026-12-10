package com.mist.medicalmate.profile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.mist.medicalmate.R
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
 * 붙고, 다시 "+ 직접 추가" 칩이 선다. 아무것도 적지 않았으면 그냥 돌아온다. 전에는 칩 아래에 입력 칸과 더하기 버튼이
 * 따로 섰다.
 *
 * 시안(1s-2 `3663:15798`)에는 `Chip / Type=Select, State=Default` 하나뿐이고 적는 동안의 모양이 없다. 그래서 그
 * 칩의 모양(높이 · 최소 폭 · 여백 · 테두리 · `Label/M`)을 그대로 두고 글만 받는다.
 */
@Composable
internal fun HealthEditAddChip(
    editing: Boolean,
    draft: String,
    onClick: () -> Unit,
    onDraftChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    if (!editing) {
        MedicalMateChip(label = stringResource(R.string.health_edit_add), selected = false, onClick = onClick)
        return
    }
    val colors = MedicalMateTheme.colors
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Surface(
        shape = MedicalMateRadius.full,
        color = colors.bgSurface,
        contentColor = colors.fgDefault,
        border = BorderStroke(ChipBorderWidth, colors.borderDefault),
        modifier = Modifier.heightIn(min = MedicalMateSize.controlSm).widthIn(min = ChipMinWidth),
    ) {
        Box(modifier = Modifier.padding(horizontal = MedicalMateSpace.s16), contentAlignment = Alignment.CenterStart) {
            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                singleLine = true,
                textStyle = MedicalMateTheme.typography.labelM.copy(color = colors.fgDefault),
                cursorBrush = SolidColor(colors.fgPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier =
                Modifier
                    .width(IntrinsicSize.Min)
                    .focusRequester(focus)
                    .onFocusChanged { state ->
                        // 처음 잡기 전의 "포커스 없음"은 넘긴다. 잡았다가 놓을 때만 넣는다.
                        if (focused && !state.isFocused) onDone()
                        focused = state.isFocused
                    },
                decorationBox = { field ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (draft.isEmpty()) {
                            Text(
                                text = stringResource(R.string.health_edit_add_placeholder),
                                style = MedicalMateTheme.typography.labelM,
                                color = colors.fgSubtle,
                            )
                        }
                        field()
                    }
                },
            )
        }
    }
}
