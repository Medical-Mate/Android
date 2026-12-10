package com.mist.medicalmate.core.model

import com.mist.medicalmate.core.network.ApiResult
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** 알림 목록(1n-3)에 쌓이는 두 가지. 진료 전 알림과 진료 후 기록 알림이다(알림 PRD). */
enum class VisitNotificationType { BEFORE_VISIT, AFTER_VISIT_RECORD }

/**
 * 받은 진료 알림 하나.
 *
 * 알림 PRD의 데이터 계약을 따른다. 목록에는 일정 날짜 · 시각 · 병원만 보이고, 누르면 [appointmentId]로 최신 일정을
 * 다시 찾아 그 일자 화면을 연다. 진료 소견이나 메모는 담지 않는다.
 *
 * @param occurrenceKey 같은 일정 · 같은 회차 · 같은 종류를 하나로 묶는 열쇠. 같은 열쇠는 두 번 쌓이지 않는다.
 * @param occurredAt 알림이 생긴 시각. 목록의 받은 시각이고 정렬 기준이다.
 * @param readAt 읽은 시각. 아직 안 읽었으면 null이다.
 */
data class VisitNotification(
    val id: String,
    val appointmentId: Long,
    val type: VisitNotificationType,
    val occurrenceKey: String,
    val visitDate: LocalDate,
    val visitTime: LocalTime?,
    val clinic: String?,
    val occurredAt: LocalDateTime,
    val readAt: LocalDateTime? = null,
) {
    val unread: Boolean get() = readAt == null
}

/**
 * 받은 진료 알림의 이력과 읽음 상태.
 *
 * 쌓는 것은 `calendar`의 알림 일꾼, 읽는 것은 `notification`의 목록과 `home`의 벨이다. 서로 직접 부르지 않도록
 * `core`에 둔다([VisitReminders]와 같은 방식).
 *
 * 기기 안에 둔다(사용자 결정). 서버에 알림 이력 API가 없고, 기기에 두면 연결이 없어도 목록이 열린다. 그래도 저장소를
 * 읽고 쓰다 실패할 수 있어 모든 조작이 결과를 값으로 돌려준다 — 알림 일꾼이 저장에 실패해도 알림은 떠야 한다.
 */
interface VisitNotificationHistory {
    /** 이 계정이 받은 알림 전부. 순서는 정하지 않는다 — 화면이 탭마다 최신순으로 줄 세운다. */
    suspend fun load(): ApiResult<List<VisitNotification>>

    /** 알림이 생긴 것을 남긴다. 같은 [VisitNotification.occurrenceKey]가 이미 있으면 아무것도 하지 않는다. */
    suspend fun record(notification: VisitNotification): ApiResult<Unit>

    /** 그 알림을 읽은 것으로 둔다. 이미 읽었으면 처음 읽은 시각을 그대로 둔다. */
    suspend fun markRead(id: String, at: LocalDateTime): ApiResult<Unit>

    /** 로그아웃할 때 지운다. 다음 계정에 이전 계정의 알림이 보이면 안 된다. */
    suspend fun clear(): ApiResult<Unit>
}

/**
 * 알림이 가리키는 일정이 지금 어느 날에 있는지 찾는다. 구현은 `calendar`다.
 *
 * 알림을 받은 뒤 일정이 옮겨졌으면 옮긴 날을, 지웠거나 취소했으면 null을 준다. 서버에 일정 하나를 id로 읽는 경로가
 * 없어 다가오는 일정과 [hint] 날의 일정을 뒤진다.
 */
fun interface AppointmentLocator {
    suspend fun locate(appointmentId: Long, hint: LocalDate): ApiResult<LocalDate?>
}
