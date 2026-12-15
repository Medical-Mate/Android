package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * DESIGN.md의 `KV Row`의 `Type` variant.
 *
 * [EDITING]은 문서에 없다. Figma가 나중에 늘린 variant(`597:4800`)를 옮긴 것이다.
 */
enum class MedicalMateKvRowType {
    DEFAULT,
    EMPHASIS,
    LINK,
    EDITING,
}

/**
 * `KV Row`의 `Size`.
 *
 * [L]은 브리핑 카드 · 진료 후 기록 · 내 정보의 본문 줄이다(키 60 `Body/M` · 값 `Body/L` · 위아래 14 · 간격 16).
 * [S]는 기록 상세(1j-3) 타임라인 블록 안의 요약 줄이다(키 52 `Body/S` · 값 `Body/M` · 위아래 4 · 간격 14).
 * S에는 `Default`와 `Emphasis`만 있다.
 */
enum class MedicalMateKvRowSize {
    L,
    S,
}

/**
 * 행에 삭제 ×를 붙이는 방법. 동작과 접근성 이름을 함께 받는다.
 *
 * 둘을 따로 받으면 이름 없이 버튼만 켜는 호출이 가능해진다. 아이콘 하나뿐인 버튼은 이름이
 * 없으면 스크린 리더에서 무엇을 지우는지 알 수 없다.
 *
 * [MedicalMateTodoRow]와 [MedicalMateEditingKvRow]가 함께 쓴다.
 */
data class MedicalMateRowDelete(val contentDescription: String, val onClick: () -> Unit)

/**
 * 편집 모드의 KV 행. 값 오른쪽에 삭제 ×가 붙는다.
 *
 * 브리핑 카드(1e-1-E)와 진료 후 기록(1q-1-E)이 같은 모양을 쓴다. 두 화면이 각자 조립하면
 * ×의 크기나 값 폭이 갈린다.
 *
 * ×를 [MedicalMateKvRow] 안에 넣지 않는다. 그 컴포넌트는 키 열 폭을 고정해 값의 정렬을
 * 맞추는 것이 일이고, 오른쪽에 버튼이 들어가면 값 폭이 행마다 달라진다. 그래서 행을 감싸서
 * 바깥에 둔다. 값의 밑줄은 그만큼 짧아지고, 시안도 그렇게 그려져 있다.
 *
 * ×는 S 크기(32 상자 · 20 아이콘)다. 문서가 항목 안의 삭제를 S로, 화면·필드 단위 삭제를
 * L로 못박았다. 크기 차이가 곧 위계다.
 */
@Composable
fun MedicalMateEditingKvRow(
    key: String,
    value: String,
    onValueChange: (String) -> Unit,
    delete: MedicalMateRowDelete,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        MedicalMateKvRow(
            key = key,
            value = value,
            type = MedicalMateKvRowType.EDITING,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
        )
        MedicalMateIconButton(
            onClick = delete.onClick,
            icon = MedicalMateIcons.Close,
            contentDescription = delete.contentDescription,
            size = MedicalMateIconButtonSize.S,
        )
    }
}

/**
 * 편집 중에 지운 줄. 줄을 바로 걷지 않고 값 자리에 [message]를 적어 무엇이 빠지는지 보인다(1e-1-E2 · 1q-1-E2).
 *
 * ×가 없다. 되돌리는 길은 Nav의 `취소` 하나다.
 */
@Composable
fun MedicalMateRemovedKvRow(key: String, message: String, modifier: Modifier = Modifier) {
    val colors = MedicalMateTheme.colors
    KvRowLayout(
        key = key,
        value = message,
        spec = kvRowSpec(
            type = MedicalMateKvRowType.EDITING,
            size = MedicalMateKvRowSize.L,
            valueColor = colors.fgTertiary,
        ),
        valueModifier = Modifier.editingUnderline(colors.borderStrong),
        modifier = modifier,
    )
}

/**
 * DESIGN.md의 `KV Row`.
 *
 * 의사가 훑어보는 자리다. key 열 폭을 고정해서 값이 세로로 정렬된다. 정렬이 깨지면
 * 여러 행을 눈으로 훑는 속도가 떨어진다. 마스터(`KV Row`)대로 L은 60, 편집은 52에 간격 10, S는 52다.
 * 값이 여러 줄이면 키는 첫 줄에 맞춰 위에 선다(마스터의 위 정렬).
 *
 * [MedicalMateKvRowType.EMPHASIS]는 카드당 최대 하나만 쓴다. 둘 이상이면 강조가 사라진다.
 *
 * [MedicalMateKvRowType.EDITING]은 값 아래에 `border/strong` 밑줄을 둔다. 고칠 수 있는
 * 값이라는 표시다. 밑줄만으로는 눌러야 한다는 것이 약하므로 [onClick]을 함께 준다.
 *
 * [onValueChange]를 주면 그 자리에서 고친다. 브리핑 카드의 전체 수정(1e-1-E)이 그 경우다.
 * 값만 입력으로 바뀌고 키 폭과 행 높이는 그대로여서 다른 행과의 정렬이 흐트러지지 않는다.
 * 주지 않으면 밑줄만 그린 읽기 값이다.
 */
@Composable
fun MedicalMateKvRow(
    key: String,
    value: String,
    modifier: Modifier = Modifier,
    type: MedicalMateKvRowType = MedicalMateKvRowType.DEFAULT,
    size: MedicalMateKvRowSize = MedicalMateKvRowSize.L,
    onClick: (() -> Unit)? = null,
    onValueChange: ((String) -> Unit)? = null,
) {
    val colors = MedicalMateTheme.colors
    val spec = kvRowSpec(type = type, size = size)
    val valueModifier =
        if (type == MedicalMateKvRowType.EDITING) {
            Modifier.editingUnderline(colors.borderStrong)
        } else {
            Modifier
        }

    val row: @Composable () -> Unit = {
        KvRowLayout(
            key = key,
            value = value,
            spec = spec,
            valueModifier = valueModifier,
            onValueChange = onValueChange.takeIf { type == MedicalMateKvRowType.EDITING },
        )
    }

    if (onClick == null) {
        Box(modifier = modifier, content = { row() })
    } else {
        Surface(
            onClick = onClick,
            color = colors.bgSurface,
            contentColor = colors.fgDefault,
            modifier = modifier,
            content = row,
        )
    }
}

/** 키와 값을 나란히 놓는다. */
@Composable
private fun KvRowLayout(
    key: String,
    value: String,
    spec: KvRowSpec,
    valueModifier: Modifier,
    modifier: Modifier = Modifier,
    onValueChange: ((String) -> Unit)? = null,
) {
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .padding(vertical = spec.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(spec.gap),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = key,
            style = spec.keyStyle,
            color = MedicalMateTheme.colors.fgSubtle,
            modifier = Modifier.width(spec.keyWidth),
        )
        KvValue(
            value = value,
            style = spec.valueStyle,
            onValueChange = onValueChange,
            modifier = valueModifier,
        )
    }
}

/** `KV Row`의 크기 · 타입별 값. */
private class KvRowSpec(
    val keyStyle: TextStyle,
    val valueStyle: TextStyle,
    val keyWidth: Dp,
    val gap: Dp,
    val verticalPadding: Dp,
)

@Composable
private fun kvRowSpec(
    type: MedicalMateKvRowType,
    size: MedicalMateKvRowSize,
    valueColor: Color = kvValueColor(type),
): KvRowSpec {
    val typography = MedicalMateTheme.typography
    val emphasis = type == MedicalMateKvRowType.EMPHASIS
    return if (size == MedicalMateKvRowSize.S) {
        KvRowSpec(
            keyStyle = typography.bodyS,
            valueStyle = (if (emphasis) typography.bodyMStrong else typography.bodyM).copy(color = valueColor),
            keyWidth = KeyColumnWidthNarrow.withFontScale(),
            gap = MedicalMateSpace.s14,
            verticalPadding = MedicalMateSpace.s4,
        )
    } else {
        val editing = type == MedicalMateKvRowType.EDITING
        KvRowSpec(
            keyStyle = typography.bodyM,
            valueStyle = (if (emphasis) typography.bodyLStrong else typography.bodyL).copy(color = valueColor),
            keyWidth = (if (editing) KeyColumnWidthNarrow else KeyColumnWidth).withFontScale(),
            gap = if (editing) MedicalMateSpace.s10 else MedicalMateSpace.s16,
            verticalPadding = MedicalMateSpace.s14,
        )
    }
}

@Composable
private fun kvValueColor(type: MedicalMateKvRowType): Color = when (type) {
    MedicalMateKvRowType.EMPHASIS -> MedicalMateTheme.colors.fgPrimary
    MedicalMateKvRowType.LINK -> MedicalMateTheme.colors.fgLink
    else -> MedicalMateTheme.colors.fgDefault
}

/**
 * 값 칸. [onValueChange]가 있으면 그 자리에서 고치고 없으면 읽기 값이다.
 *
 * 두 경우의 글자 모양이 같아야 한다. 수정으로 열릴 때 글자가 움직이면 무엇이 바뀐 것인지
 * 알기 어렵다.
 */
@Composable
private fun KvValue(
    value: String,
    style: TextStyle,
    onValueChange: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (onValueChange == null) {
        Text(text = value, style = style, modifier = modifier)
        return
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = style,
        cursorBrush = SolidColor(MedicalMateTheme.colors.borderFocus),
        modifier = modifier,
    )
}

/**
 * 값 아래 밑줄.
 *
 * `Modifier.border`는 네 변을 다 두르므로 아래만 그린다. 인라인으로 고치는 칸이라
 * Text Field처럼 면을 채우면 행 높이가 늘어나 다른 KV Row와 정렬이 어긋난다.
 */
private fun Modifier.editingUnderline(color: Color): Modifier = this
    .fillMaxWidth()
    .drawBehind {
        val stroke = UnderlineWidth.toPx()
        val y = size.height - stroke / 2f
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = stroke,
        )
    }

private val UnderlineWidth = MedicalMateSize.borderWidth1

/**
 * 글꼴을 키운 기기에서 key 열도 같은 비율로 넓힌다. 폭을 고정하면 배율 1.15에서 "동반 증상"이 두 줄로 꺾인다.
 * 줄마다 같은 값이라 값 열의 세로 정렬은 그대로다. 배율 1에서는 마스터 값이고, 더 줄이지는 않는다.
 */
@Composable
private fun Dp.withFontScale(): Dp = this * LocalDensity.current.fontScale.coerceIn(1f, MAX_KEY_SCALE)

private const val MAX_KEY_SCALE = 1.5f

/** 마스터 `KV Row` L의 key 열 폭 60. 값 열이 세로로 정렬되게 만든다. */
private val KeyColumnWidth = 60.dp

/** 마스터 `KV Row` S와 `Type=Editing`의 key 열 폭 52. */
private val KeyColumnWidthNarrow = 52.dp
