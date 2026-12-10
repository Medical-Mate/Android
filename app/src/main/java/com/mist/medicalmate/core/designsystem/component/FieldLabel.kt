package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma `Field Label`(`5253:14477`). 입력 칸 위 이름표다. `Body/S` · `fg/subtle`, 폭을 채운다.
 *
 * 아래 입력과의 간격 8은 화면이 둔다. 날짜 · 시간처럼 두 칸을 묶는 이름표에도 쓴다.
 */
// figma: 5253:14477 Field Label
@Composable
fun MedicalMateFieldLabel(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        style = MedicalMateTheme.typography.bodyS,
        color = MedicalMateTheme.colors.fgSubtle,
        modifier = modifier.fillMaxWidth(),
    )
}
