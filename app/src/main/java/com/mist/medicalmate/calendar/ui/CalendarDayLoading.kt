package com.mist.medicalmate.calendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateLoadingSpinner
import com.mist.medicalmate.core.designsystem.component.MedicalMateNavBar
import java.time.LocalDate

/**
 * 그 날을 읽는 동안의 일자 화면. 기록 상세처럼 상단 바를 먼저 세우고 본문 자리에 로딩을 둔다.
 *
 * 아무것도 그리지 않으면 흰 화면이 끼어 앞 화면에서 겹쳐 바뀌는 전환도 보이지 않는다. 편집은 읽은 뒤에 선다.
 */
@Composable
internal fun CalendarDayLoading(date: LocalDate, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().background(MedicalMateTheme.colors.bgSurface)) {
        MedicalMateNavBar(title = date.format(dayTitleFormat), onLeadingClick = onBackClick)
        MedicalMateLoadingSpinner(modifier = Modifier.weight(1f))
    }
}
