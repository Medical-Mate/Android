package com.mist.medicalmate.notification.data

import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationHistory
import com.mist.medicalmate.core.network.ApiResult
import java.io.IOException
import java.time.LocalDateTime

/** 메모리에 두는 알림 이력. [failLoad]를 켜면 읽기가 실패한다. */
internal class FakeVisitNotificationHistory(var failLoad: Boolean = false) : VisitNotificationHistory {
    private val entries = mutableListOf<VisitNotification>()

    override suspend fun load(): ApiResult<List<VisitNotification>> =
        if (failLoad) ApiResult.NetworkUnavailable(IOException()) else ApiResult.Success(entries.toList())

    override suspend fun record(notification: VisitNotification): ApiResult<Unit> {
        if (entries.none { it.occurrenceKey == notification.occurrenceKey }) entries.add(notification)
        return ApiResult.Success(Unit)
    }

    override suspend fun markRead(id: String, at: LocalDateTime): ApiResult<Unit> {
        val index = entries.indexOfFirst { it.id == id }
        if (index >= 0 && entries[index].readAt == null) entries[index] = entries[index].copy(readAt = at)
        return ApiResult.Success(Unit)
    }

    override suspend fun clear(): ApiResult<Unit> {
        entries.clear()
        return ApiResult.Success(Unit)
    }
}
