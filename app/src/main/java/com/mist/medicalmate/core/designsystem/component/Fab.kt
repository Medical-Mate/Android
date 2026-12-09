package com.mist.medicalmate.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.mist.medicalmate.core.designsystem.MedicalMateEffects
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateTheme

/**
 * Figma의 `FAB`. `Icon Button`(`298:715`)의 `Style=Solid, Size=L` 인스턴스에 `Elevation/Float`을 얹은 것이다
 * (1p `3663:14374` · 1r-1 `3663:15395`). 48 원형에 브랜드 채움이다.
 *
 * 본문 흐름에 있지 않고 화면 위에 떠 있는 조작이다. 스크롤 어디에 있든 손이 닿아야 하는
 * 것에만 쓴다. 진료 후 메모(1p)의 마이크와 캘린더(1r-1)의 일정 추가다.
 *
 * [MedicalMateIconButton]의 `SOLID`와 크기·색이 같고 그림자만 더한다. 그쪽은 줄 안에 놓이는
 * 버튼이라 뜰 이유가 없고, 이쪽은 본문 위에 떠서 글을 가리므로 그림자로 층을 알린다.
 */
@Composable
fun MedicalMateFab(
    onClick: () -> Unit,
    @DrawableRes icon: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MedicalMateRadius.full,
        color = MedicalMateTheme.colors.bgPrimary,
        contentColor = MedicalMateTheme.colors.fgOnPrimary,
        modifier = modifier
            .size(MedicalMateSize.controlMd)
            .dropShadow(MedicalMateRadius.full, MedicalMateEffects.floatWide)
            .dropShadow(MedicalMateRadius.full, MedicalMateEffects.floatTight),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                modifier = Modifier.size(MedicalMateSize.iconLg),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F6FA)
@Composable
private fun MedicalMateFabPreview() {
    MedicalMateTheme {
        Surface(color = Color.Transparent) {
            MedicalMateFab(onClick = {}, icon = MedicalMateIcons.Mic, contentDescription = "음성으로 적기")
        }
    }
}
