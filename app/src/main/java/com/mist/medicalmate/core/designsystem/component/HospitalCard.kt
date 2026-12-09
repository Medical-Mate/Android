package com.mist.medicalmate.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateRadius
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.medicalMateCardShadow

/**
 * 브리핑 카드(1e-1)의 병원 칸. Figma 1e-1(`3663:7393`)의 `Hospital Card` 프레임 320x80이다.
 *
 * 예전 마스터 `_Hospital Card`(`1129:9195`, 날짜 칩 줄이 딸린 320x141)는 DS 페이지의
 * Archive(앱 미사용)로 옮겨졌다. 정본 화면은 인스턴스가 아니라 이 프레임을 직접 그리므로
 * 그 값을 따른다 — 반경 20 · `Elevation/Card`, 여백 16, 아이콘 상자 44 · 반경 12 ·
 * `bg/primary-faint` 안에 `Icon/location-pin` 24, 상자와 글자 사이 12, 이름 · 주소 사이 2.
 * 병원 아이콘은 건물에서 위치 핀으로 바뀌었다(D10).
 *
 * 면색은 `bg/surface`다.
 */
@Composable
fun MedicalMateHospitalCard(name: String, modifier: Modifier = Modifier, address: String? = null) {
    val colors = MedicalMateTheme.colors
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .medicalMateCardShadow(MedicalMateRadius.lg)
            .clip(MedicalMateRadius.lg)
            .background(colors.bgSurface)
            .padding(MedicalMateSpace.insetCard),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier =
            Modifier
                .size(IconBoxSize)
                .background(color = colors.bgPrimaryFaint, shape = MedicalMateRadius.sm),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(MedicalMateIcons.LocationPin),
                contentDescription = null,
                tint = colors.fgPrimary,
                modifier = Modifier.size(MedicalMateSize.iconLg),
            )
        }
        // 주소가 없으면 그 줄을 그리지 않는다. 목록에서 연 카드는 주소를 받지 못한다(Backend#101).
        Column(verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s2)) {
            // `Body/L Strong`이다. `Heading/S`는 같은 17이지만 자간이 -1이라 병원 이름이 좁아 보인다.
            Text(text = name, style = MedicalMateTheme.typography.bodyLStrong, color = colors.fgDefault)
            if (!address.isNullOrBlank()) {
                Text(text = address, style = MedicalMateTheme.typography.bodyS, color = colors.fgSubtle)
            }
        }
    }
}

/** 아이콘 상자 44. Figma 프레임에 변수가 묶여 있지 않고 크기 스케일(40 · 48)에도 없는 값이다. */
private val IconBoxSize = 44.dp
