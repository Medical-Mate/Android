package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.medicalMateCardShadow

/**
 * DESIGN.md의 `Text Field`.
 *
 * Figma의 `State=Default/Focus/Filled/Error/Disabled`를 파라미터로 받지 않는다. Focus는
 * `interactionSource`가, Filled는 [value]가, Disabled는 [enabled]가, Error는 [errorText]가
 * 각각 결정한다. 상태를 따로 받으면 실제 값과 어긋날 수 있다.
 *
 * 활성 상태는 흰 면과 카드 그림자를 쓴다. 포커스와 오류일 때만 2dp 테두리를 보인다.
 *
 * [trailing]은 Figma의 `Actions` 슬롯이다. 지우기·보내기·추가처럼 그 필드에 딸린 동작을
 * 필드 안쪽 끝에 붙인다. 옆에 따로 두면 무엇에 딸린 버튼인지가 흐려진다.
 *
 * [errorText]는 무엇이 잘못됐는지가 아니라 어떻게 고치는지를 적는다. 문서의 컴포넌트 규격이 "행동
 * 지침을 함께 표시"하라고 하고, 9절은 비활성만으로 필수 행동을 숨기지 말라고 한다.
 *
 * [onSend]를 주면 키보드의 엔터가 보내기가 된다(#176). 한 줄 필드라 엔터로 줄을 바꿀 일이
 * 없고, 적고 나서 손을 옮겨 버튼을 누르는 왕복이 사라진다. **적을 것이 없을 때도 그 자리를
 * 지킨다** — 적는 동안 IME 동작이 바뀌면 키보드가 다시 뜨고 한글 조합이 끊긴다. 보낼 수
 * 있는지는 받는 쪽이 판단한다.
 */
@Composable
fun MedicalMateTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    onSend: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MedicalMateTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val style =
        fieldStyle(
            enabled = enabled,
            hasError = errorText != null,
            focused = focused,
        )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8),
    ) {
        label?.let {
            Text(
                text = it,
                style = MedicalMateTheme.typography.bodyS,
                color = if (enabled) colors.fgSubtle else colors.fgDisabled,
            )
        }
        FieldSurface(
            style = style,
            minHeight = MedicalMateSize.controlLg,
            contentPadding =
            PaddingValues(
                start = MedicalMateSpace.s20,
                // 오른쪽에 버튼이 붙으면 그 자리를 여백으로 두지 않는다. Actions 슬롯이 필드
                // 안쪽 끝에 4만 남기고 붙어 있다. 버튼이 없으면 좌우를 같게 둔다.
                end = if (trailing == null) MedicalMateSpace.s20 else MedicalMateSpace.s4,
                // 위아래 4는 48 버튼이 56 필드 안에 들어가고 남는 자리다.
                top = MedicalMateSpace.s4,
                bottom = MedicalMateSpace.s4,
            ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
            ) {
                FieldText(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = placeholder,
                    enabled = enabled,
                    singleLine = true,
                    interactionSource = interactionSource,
                    keyboardType = keyboardType,
                    onSend = onSend,
                    modifier = Modifier.weight(1f),
                )
                trailing?.invoke()
            }
        }
        SupportText(errorText = errorText, helperText = helperText)
    }
}

/**
 * DESIGN.md의 `Text Area`.
 *
 * 자유 서술이다. 본문은 `Body/L`이고 내용에 따라 높이가 늘어난다. 최소 120이다.
 *
 * 활성 입력 칸의 플레이스홀더는 `fg/tertiary`를 쓴다.
 *
 * 글자 크기 확대에서 잘리지 않도록 고정 높이를 주지 않는다(문서의 타이포 규칙).
 *
 * [maxLength]를 주면 아래에 글자 수가 붙는다. Text Area v2가 더한 Footer Row이고, 같은
 * 줄의 오른쪽에 마이크가 들어가는 변이는 기본값이 꺼짐이라 아직 두지 않았다. 넘겨도
 * 입력을 막지는 않는다. 적다가 잘리면 무엇이 사라졌는지 알 수 없어서, 남은 양만 알린다.
 */
@Composable
fun MedicalMateTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    maxLength: Int? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val style = textAreaStyle(enabled = enabled, focused = focused, empty = value.isEmpty())

    FieldSurface(
        style = style,
        minHeight = TextAreaMinHeight,
        contentPadding = TextAreaPadding,
        modifier = modifier,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s10)) {
            FieldText(
                value = value,
                onValueChange = onValueChange,
                placeholder = placeholder,
                enabled = enabled,
                singleLine = false,
                interactionSource = interactionSource,
                keyboardType = KeyboardType.Text,
            )
            maxLength?.let { Counter(length = value.length, maxLength = it, enabled = enabled) }
        }
    }
}

/**
 * 글자 수.
 *
 * 오른쪽에 둔다. 마이크가 함께 들어오면 카운터가 왼쪽으로 가고 마이크가 그 자리에 붙는다.
 * 한도를 넘으면 경고색으로 바뀐다. 막지 않으므로 색이 유일한 신호다.
 */
@Composable
private fun Counter(length: Int, maxLength: Int, enabled: Boolean) {
    val colors = MedicalMateTheme.colors
    Text(
        text = stringResource(R.string.text_area_counter, length, maxLength),
        style = MedicalMateTheme.typography.bodyS,
        color =
        when {
            !enabled -> colors.fgDisabled
            length > maxLength -> colors.fgDanger
            else -> colors.fgSubtle
        },
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
    )
}

private class FieldStyle(val container: Color, val border: BorderStroke?, val elevated: Boolean = true)

/**
 * 면과 테두리 결정.
 *
 * 비활성, 오류, 포커스 순으로 상태를 적용한다.
 */
@Composable
private fun fieldStyle(enabled: Boolean, hasError: Boolean, focused: Boolean): FieldStyle {
    val colors = MedicalMateTheme.colors
    return when {
        !enabled -> FieldStyle(colors.bgSubtle, null, elevated = false)
        hasError -> FieldStyle(colors.bgDanger, BorderStroke(MedicalMateSize.borderWidth2, colors.fgDanger))
        focused -> FieldStyle(colors.bgSurface, BorderStroke(MedicalMateSize.borderWidth2, colors.borderFocus))
        else -> FieldStyle(colors.bgSurface, null)
    }
}

/**
 * Text Area의 면과 테두리.
 *
 * 마스터(`334:1102`)가 Text Field와 다르다. 그림자가 없고 선으로 칸을 세운다. 비었을 때만 면이 `bg/subtle`이고,
 * 포커스를 받으면 흰 면에 선 2다 — 비었으면 `border/default`, 적은 글이 있으면 `border/primary`다(1p).
 */
@Composable
private fun textAreaStyle(enabled: Boolean, focused: Boolean, empty: Boolean): FieldStyle {
    val colors = MedicalMateTheme.colors
    if (!enabled) return FieldStyle(colors.bgSubtle, null, elevated = false)
    val container = if (empty && !focused) colors.bgSubtle else colors.bgSurface
    val line =
        when {
            !focused -> colors.borderStrong
            empty -> colors.borderDefault
            else -> colors.borderPrimary
        }
    val width = if (focused) MedicalMateSize.borderWidth2 else MedicalMateSize.borderWidth1
    return FieldStyle(container, BorderStroke(width, line), elevated = false)
}

@Composable
private fun FieldSurface(
    style: FieldStyle,
    minHeight: Dp,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable () -> Unit,
) {
    val shape = MedicalMateRadius.control
    val layer = if (style.elevated) {
        modifier.medicalMateCardShadow(shape)
    } else {
        modifier
    }
    Surface(
        shape = shape,
        color = style.container,
        border = style.border,
        modifier = layer.fillMaxWidth(),
    ) {
        Box(
            modifier =
            Modifier
                .heightIn(min = minHeight)
                .padding(contentPadding),
            contentAlignment = contentAlignment,
            content = { content() },
        )
    }
}

@Composable
private fun FieldText(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String?,
    enabled: Boolean,
    singleLine: Boolean,
    interactionSource: MutableInteractionSource,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    onSend: (() -> Unit)? = null,
) {
    val colors = MedicalMateTheme.colors

    // 안내 문구를 입력 위에 겹친다. 나란히 두면 글을 적기 시작할 때 자리가 밀린다.
    Box(modifier = modifier) {
        if (value.isEmpty() && placeholder != null) {
            Text(
                text = placeholder,
                style = MedicalMateTheme.typography.bodyL,
                color = if (enabled) colors.fgTertiary else colors.fgDisabled,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle =
            MedicalMateTheme.typography.bodyL.copy(
                color = if (enabled) colors.fgDefault else colors.fgDisabled,
            ),
            cursorBrush = SolidColor(colors.borderFocus),
            interactionSource = interactionSource,
            keyboardOptions =
            KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (onSend != null) ImeAction.Send else ImeAction.Default,
            ),
            keyboardActions = KeyboardActions(onSend = { onSend?.invoke() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** 오류 문구가 있으면 도움말을 대신한다. 둘을 함께 보여주면 무엇을 고쳐야 할지 흐려진다. */
@Composable
private fun SupportText(errorText: String?, helperText: String?) {
    val text = errorText ?: helperText ?: return
    Text(
        text = text,
        style = MedicalMateTheme.typography.bodyS,
        color =
        if (errorText != null) {
            MedicalMateTheme.colors.fgDanger
        } else {
            MedicalMateTheme.colors.fgSubtle
        },
    )
}

private val TextAreaMinHeight = 120.dp

/** 자유 서술은 첫 줄이 위에 붙어야 해서 한 줄 입력과 여백이 다르다. */
private val TextAreaPadding =
    PaddingValues(
        horizontal = MedicalMateSpace.s16,
        vertical = MedicalMateSpace.s14,
    )
