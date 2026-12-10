package com.mist.medicalmate.notification.data

import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationHistory
import com.mist.medicalmate.core.network.ApiResult
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime

/**
 * 받은 진료 알림을 앱 메모리에 둔다.
 *
 * **임시다.** 저장 위치(기기 안 · 서버)를 아직 정하지 않아 화면과 흐름을 먼저 붙이려고 둔 구현이다. 앱 프로세스가
 * 내려가면 이력이 사라진다 — 알림 일꾼이 앱이 닫힌 채 돌면 그 프로세스가 끝날 때 함께 사라진다. 저장 위치를 정하면
 * 이 클래스를 갈아 끼우고 [NotificationModule]의 바인딩만 바꾼다.
 */
@Singleton
internal class InMemoryVisitNotificationHistory
@Inject
constructor() : VisitNotificationHistory {
    private val mutex = Mutex()
    private val entries = mutableListOf<VisitNotification>()

    override suspend fun load(): ApiResult<List<VisitNotification>> = mutex.withLock {
        ApiResult.Success(entries.toList())
    }

    override suspend fun record(notification: VisitNotification) {
        mutex.withLock {
            if (entries.none { it.occurrenceKey == notification.occurrenceKey }) entries.add(notification)
        }
    }

    override suspend fun markRead(id: String, at: LocalDateTime): ApiResult<Unit> = mutex.withLock {
        val index = entries.indexOfFirst { it.id == id }
        if (index >= 0 && entries[index].readAt == null) entries[index] = entries[index].copy(readAt = at)
        ApiResult.Success(Unit)
    }

    override suspend fun clear() {
        mutex.withLock { entries.clear() }
    }
}
