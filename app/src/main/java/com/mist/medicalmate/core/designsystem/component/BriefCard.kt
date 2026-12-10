package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.medicalMateCardShadow

/** `Brief Card`의 `Type` variant. */
enum class MedicalMateBriefCardType {
    /** 증상 브리핑 카드(1e-1). 제목 `Heading/M` + 배지 + 메뉴, 메타와 간격 4. */
    BRIEF,

    /** 진료 후 기록 카드(1q-1). 제목 `Heading/S` + 메타. */
    RECORD,
}

/** `Brief Card`의 `Mode` variant. */
enum class MedicalMateBriefCardMode {
    /** 안쪽 16 · 아래 6. */
    VIEW,

    /** 선 `border/focus` 2, 안쪽 16 · 아래 16. 메뉴를 그리지 않는다. */
    EDIT,
}

/**
 * Figma `Brief Card`(`5313:15350`). 환자가 확인 · 수정하는 카드다.
 *
 * 반경 20 · `bg/surface` · `Elevation/Card`. 머리 아래 14를 띄우고 [content] 슬롯(간격 0)에 Divider · KV Row ·
 * Severity Readout · 안내 줄을 화면이 넣는다. [badge]와 [menu]는 `Brief`에서만 그리고 [menu]는 `View`에서만
 * 그린다. 아래 여백은 마스터대로 `View` 6 · `Edit` 16이고, 시안이 덮어쓴 자리(1e-1-A2 · DC)만 [bottomPadding]으로
 * 바꾼다.
 */
// figma: 5313:15350 Brief Card
@Composable
fun MedicalMateBriefCard(
    title: String,
    meta: String,
    modifier: Modifier = Modifier,
    type: MedicalMateBriefCardType = MedicalMateBriefCardType.BRIEF,
    mode: MedicalMateBriefCardMode = MedicalMateBriefCardMode.VIEW,
    badge: (@Composable () -> Unit)? = null,
    menu: (@Composable () -> Unit)? = null,
    bottomPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MedicalMateTheme.colors
    val shape = MedicalMateRadius.card
    val editing = mode == MedicalMateBriefCardMode.EDIT
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .medicalMateCardShadow(shape)
            .background(colors.bgSurface, shape)
            .then(if (editing) Modifier.border(MedicalMateSize.borderWidth2, colors.borderFocus, shape) else Modifier)
            .padding(
                start = MedicalMateSpace.insetCard,
                end = MedicalMateSpace.insetCard,
                top = MedicalMateSpace.insetCard,
                bottom = bottomPadding ?: if (editing) MedicalMateSpace.insetCard else MedicalMateSpace.s6,
            ),
    ) {
        if (type == MedicalMateBriefCardType.BRIEF) {
            BriefHead(title = title, meta = meta, badge = badge, menu = menu.takeIf { !editing })
        } else {
            RecordHead(title = title, meta = meta)
        }
        content()
    }
}

@Composable
private fun BriefHead(title: String, meta: String, badge: (@Composable () -> Unit)?, menu: (@Composable () -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = MedicalMateSpace.s14),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s4),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MedicalMateTheme.typography.headingM,
                    color = MedicalMateTheme.colors.fgDefault,
                    modifier = Modifier.weight(1f, fill = false).semantics { heading() },
                )
                badge?.invoke()
            }
            menu?.invoke()
        }
        Meta(meta)
    }
}

@Composable
private fun RecordHead(title: String, meta: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = MedicalMateSpace.s14)) {
        Text(
            text = title,
            style = MedicalMateTheme.typography.headingS,
            color = MedicalMateTheme.colors.fgDefault,
            modifier = Modifier.semantics { heading() },
        )
        Meta(meta)
    }
}

@Composable
private fun Meta(meta: String) {
    Text(text = meta, style = MedicalMateTheme.typography.bodyS, color = MedicalMateTheme.colors.fgSubtle)
}
