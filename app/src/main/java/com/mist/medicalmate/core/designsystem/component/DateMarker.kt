package com.mist.medicalmate.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mist.medicalmate.R

/**
 * 날짜 아래 표시의 뜻.
 *
 * [RECORD]는 그 날 기록이 있다는 사실, [PLANNED]는 앞으로의 일정이다. 캘린더 범례가
 * `기록 있음` · `예정`으로 둘을 나눠 적는다.
 */
enum class MedicalMateDateMarker { NONE, RECORD, PLANNED, BOTH }

/** 날짜와 상태를 한 번에 읽는다. 점만 두면 스크린 리더에 표시의 뜻이 전달되지 않는다. */
@Composable
internal fun dateCellDescription(day: Int, isToday: Boolean, marker: MedicalMateDateMarker): String {
    val todayLabel = stringResource(R.string.date_cell_today)
    val markerLabel =
        when (marker) {
            MedicalMateDateMarker.NONE -> null
            MedicalMateDateMarker.RECORD -> stringResource(R.string.date_cell_has_record)
            MedicalMateDateMarker.PLANNED -> stringResource(R.string.date_cell_planned)
            MedicalMateDateMarker.BOTH -> listOf(
                stringResource(R.string.date_cell_has_record),
                stringResource(R.string.date_cell_planned),
            ).joinToString(", ")
        }
    return buildString {
        append(day)
        if (isToday) append(", $todayLabel")
        markerLabel?.let { append(", $it") }
    }
}
