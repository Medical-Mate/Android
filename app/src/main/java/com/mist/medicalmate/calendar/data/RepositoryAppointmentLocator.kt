package com.mist.medicalmate.calendar.data

import com.mist.medicalmate.core.model.AppointmentLocator
import com.mist.medicalmate.core.network.ApiResult
import jakarta.inject.Inject
import java.time.LocalDate

/**
 * 알림 목록(1n-3)에서 누른 일정이 지금 어느 날에 있는지 찾는다.
 *
 * 다가오는 일정에서 먼저 찾는다 — 알림 뒤에 앞날로 옮긴 일정이 거기 있다. 없으면 알림이 가리키던 날의 일정을 본다.
 * 진료 후 기록 알림은 진료 당일 뒤에 오므로 대개 이쪽이다. 둘 다 없으면 지웠거나 취소한 일정이다.
 *
 * 취소한 일정은 목록에 남아 있어도 없는 것으로 본다. 취소한 진료의 일자 화면을 열 이유가 없다.
 */
internal class RepositoryAppointmentLocator
@Inject
constructor(private val appointments: AppointmentRepository) :
    AppointmentLocator {
    override suspend fun locate(appointmentId: Long, hint: LocalDate): ApiResult<LocalDate?> =
        when (val upcoming = appointments.upcoming()) {
            is ApiResult.Success ->
                upcoming.value.find(appointmentId)?.let { ApiResult.Success(it.on) } ?: onDay(appointmentId, hint)
            is ApiResult.Rejected -> upcoming
            is ApiResult.NetworkUnavailable -> upcoming
        }

    private suspend fun onDay(appointmentId: Long, day: LocalDate): ApiResult<LocalDate?> =
        when (val result = appointments.day(day)) {
            is ApiResult.Success -> ApiResult.Success(result.value.find(appointmentId)?.on)
            is ApiResult.Rejected -> result
            is ApiResult.NetworkUnavailable -> result
        }
}

private fun List<Appointment>.find(id: Long): Appointment? =
    firstOrNull { it.id == id && it.status != AppointmentStatus.CANCELED }
