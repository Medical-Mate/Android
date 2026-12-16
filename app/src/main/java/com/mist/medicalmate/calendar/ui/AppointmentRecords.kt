package com.mist.medicalmate.calendar.ui

import com.mist.medicalmate.calendar.data.Appointment
import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.visit.data.VisitListItem
import com.mist.medicalmate.visit.data.VisitRepository

/**
 * 그 날 기록 가운데 이 일정의 카드로 남긴 것(#302).
 *
 * **그 날 기록이 모두 이 일정의 것은 아니다.** 일정을 지우고 같은 날 다른 카드로 새 일정을 잡으면, 지운 일정의
 * 기록이 그 날에 남아 있다. 그 날 기록이 하나라도 있으면 다녀온 것으로 보던 때는 새 일정이 "진료 완료"로
 * 서고 그 카드로는 기록을 남길 수 없었다. 다른 카드의 기록은 이 일정의 진료가 아니라서 "이 날 기록"에도
 * 세우지 않는다 — 이 일정으로 아직 적지 않았으면 그 자리는 "아직 진료 전이에요"다.
 *
 * 카드를 고치면 id가 바뀌어(Backend#114) 일정이 든 옛 id와 기록 목록의 최신 id가 다를 수 있다. 버전을 묶어
 * 주는 `GET /api/cards/{cardId}/visits`의 기록과, id가 그대로 같은 기록을 함께 본다. 모아 주는 목록을 못
 * 읽으면 id가 같은 것만 남는다.
 *
 * **카드를 지운 일정이면 카드가 없는 기록 가운데 병원이 같은 것을 본다.** 카드를 지워도 기록은 남고 서버가 양쪽의 연결만 끊는다. 일정은
 * 카드가 있어야 만들 수 있어서(#312), 카드 없는 일정은 카드를 지운 것이다. 비워 두면 다녀온 진료가 "아직 진료
 * 전이에요"로 선다. 병원까지 보는 것은 일정을 지울 때 이 기록도 함께 지우기 때문이다 — 같은 날 다른 진료의
 * 기록을 지우면 안 된다.
 */
internal suspend fun VisitRepository.ownRecords(
    appointment: Appointment,
    records: List<VisitListItem>,
): List<VisitListItem> {
    val cardId = appointment.cards.firstOrNull()?.id
        ?: return records.filter { it.cardId == null && it.clinic == appointment.clinic }
    val linked = (cardVisits(cardId) as? ApiResult.Success)?.value.orEmpty().map { it.id }.toSet()
    return records.filter { it.id in linked || it.cardId == cardId }
}

/**
 * 진료 후 기록까지 마친 일정의 id. 월 화면이 일자 화면과 같은 규칙으로 "진료 완료"를 적는다(2026-12-16 사용자 결정).
 *
 * 그 날 기록이 없는 일정은 카드의 기록을 따로 읽지 않는다.
 */
internal suspend fun VisitRepository.visitedIds(
    appointments: List<Appointment>,
    visits: List<VisitListItem>,
): Set<Long> = appointments
    .filter { appointment ->
        val onDay = visits.filter { it.visitedOn == appointment.on }
        onDay.isNotEmpty() && ownRecords(appointment, onDay).isNotEmpty()
    }
    .map { it.id }
    .toSet()
