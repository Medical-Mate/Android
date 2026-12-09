package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma `Tabs`(`4781:18569`). 상단 바 아래 두 칸 탭이고 높이 48에 폭을 채운다. 알림(1n-3)의 진료 전 · 진료 후다.
 *
 * 선택한 칸은 `Body/M Strong` `fg/default`에 아래 막대 2 `bg/primary`, 나머지는 `Body/M` `fg/subtle`이다.
 * 아래 선 `border/subtle` 1이 맨 뒤에 깔리고 선택 막대가 같은 바닥선에 겹친다. 누르는 영역은 칸 전체다.
 */
@Composable
fun MedicalMateTabs(
    firstLabel: String,
    secondLabel: String,
    firstSelected: Boolean,
    onSelect: (first: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MedicalMateTheme.colors
    Box(modifier.fillMaxWidth().height(MedicalMateSize.touchMin)) {
        HorizontalDivider(
            modifier = Modifier.align(Alignment.BottomCenter),
            thickness = MedicalMateSize.borderWidth1,
            color = colors.borderSubtle,
        )
        Row(Modifier.fillMaxSize().selectableGroup()) {
            listOf(true to firstLabel, false to secondLabel).forEach { (first, label) ->
                val selected = first == firstSelected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(first) }),
                    contentAlignment = Alignment.Center,
                ) {
                    val typography = MedicalMateTheme.typography
                    Text(
                        text = label,
                        style = if (selected) typography.bodyMStrong else typography.bodyM,
                        color = if (selected) colors.fgDefault else colors.fgSubtle,
                    )
                    if (selected) {
                        HorizontalDivider(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            thickness = MedicalMateSize.borderWidth2,
                            color = colors.bgPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MedicalMateTabsPreview() {
    MedicalMateTheme {
        MedicalMateTabs(firstLabel = "진료 전", secondLabel = "진료 후", firstSelected = true, onSelect = {})
    }
}
