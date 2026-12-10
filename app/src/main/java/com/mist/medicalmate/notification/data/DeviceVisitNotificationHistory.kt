package com.mist.medicalmate.notification.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationHistory
import com.mist.medicalmate.core.model.VisitNotificationType
import com.mist.medicalmate.core.network.ApiResult
import jakarta.inject.Inject
import jakarta.inject.Qualifier
import jakarta.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 알림 이력 파일. 깨졌으면 빈 이력으로 다시 시작한다 — 받은 알림 목록을 잃는 것이 앱이 열리지 않는 것보다 낫다.
 */
internal val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "notification",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** 알림 이력이 쓰는 [DataStore]. 시험이 임시 파일로 갈아 끼운다. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class NotificationStore

/**
 * 받은 진료 알림을 기기 안에 둔다(사용자 결정).
 *
 * 서버에 알림 이력 API가 없고, 알림 PRD가 적은 갱신 실패(연결 없음 · 서버 장애 · 로그인 만료)가 기기 저장에서는 생기지
 * 않는다. 앱이 닫혀 있어도 알림 일꾼이 여기에 남기고, 앱을 다시 열면 그대로 보인다.
 *
 * 목록 전체를 JSON 한 덩어리로 둔다. 일정 하나에 알림이 둘이라 수가 작고, 읽음 처리와 중복 확인이 한 번의 쓰기 안에서
 * 끝나야 두 일꾼이 동시에 써도 한쪽이 사라지지 않는다 — [DataStore.edit]가 그 한 번을 보장한다.
 *
 * 계정을 가르지 않는다. 로그아웃할 때 [clear]로 지운다.
 *
 * **받은 지 [RETENTION_DAYS]일이 지난 알림은 목록을 읽을 때 지운다**(사용자 결정). 가이드와 알림 PRD에 값이 없다. 일정
 * 하나에 알림이 둘이라 그대로 두면 목록이 끝없이 길어진다. 그 밖에는 로그아웃할 때 모두 지운다.
 */
@Singleton
internal class DeviceVisitNotificationHistory
@Inject
constructor(
    @NotificationStore private val store: DataStore<Preferences>,
    private val clock: Clock,
) : VisitNotificationHistory {
    override suspend fun load(): ApiResult<List<VisitNotification>> = io {
        val since = LocalDateTime.now(clock).minusDays(RETENTION_DAYS)
        val kept =
            store.edit { preferences ->
                val saved = read(preferences)
                val fresh = saved.filter { it.receivedAfter(since) }
                if (fresh.size != saved.size) write(preferences, fresh)
            }
        // 한 칸을 못 읽으면 그 칸만 뺀다. 목록 한 칸 때문에 알림 화면이 막히면 안 된다.
        read(kept).mapNotNull { runCatching { it.toModel() }.getOrNull() }
    }

    override suspend fun record(notification: VisitNotification): ApiResult<Unit> = io {
        store.edit { preferences ->
            val saved = read(preferences)
            if (saved.none { it.occurrenceKey == notification.occurrenceKey }) {
                write(preferences, saved + StoredNotification.of(notification))
            }
        }
        Unit
    }

    override suspend fun markRead(id: String, at: LocalDateTime): ApiResult<Unit> = io {
        store.edit { preferences ->
            write(
                preferences,
                read(preferences).map { if (it.id == id && it.readAt == null) it.copy(readAt = at.toString()) else it },
            )
        }
        Unit
    }

    override suspend fun clear(): ApiResult<Unit> = io {
        store.edit { it.remove(entriesKey) }
        Unit
    }

    /** 파일을 읽고 쓰다 실패하면 값으로 돌려준다. 연결 문제가 아니지만 화면에는 같은 "불러오지 못했어요"다. */
    private suspend fun <T> io(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: IOException) {
        ApiResult.NetworkUnavailable(e)
    }

    /** 앞선 판에서 남긴 모양을 통째로 못 읽으면 빈 이력으로 본다. */
    private fun read(preferences: Preferences): List<StoredNotification> {
        val raw = preferences[entriesKey] ?: return emptyList()
        return runCatching { json.decodeFromString<List<StoredNotification>>(raw) }.getOrDefault(emptyList())
    }

    private fun write(preferences: MutablePreferences, entries: List<StoredNotification>) {
        preferences[entriesKey] = json.encodeToString(entries)
    }

    private companion object {
        /** 알림을 두는 날 수. */
        const val RETENTION_DAYS = 90L

        val entriesKey = stringPreferencesKey("visit_notifications")
        val json = Json { ignoreUnknownKeys = true }
    }
}

/** 저장 모양. 날짜와 시각은 ISO 문자열이다. */
@Serializable
internal data class StoredNotification(
    val id: String,
    val appointmentId: Long,
    val type: String,
    val occurrenceKey: String,
    val visitDate: String,
    val visitTime: String? = null,
    val clinic: String? = null,
    val occurredAt: String,
    val readAt: String? = null,
) {
    /** [since]보다 뒤에 받았는지. 받은 시각을 못 읽으면 남긴다 — 지우는 쪽이 되돌릴 수 없다. */
    fun receivedAfter(since: LocalDateTime): Boolean =
        runCatching { LocalDateTime.parse(occurredAt).isAfter(since) }.getOrDefault(true)

    fun toModel() = VisitNotification(
        id = id,
        appointmentId = appointmentId,
        type = VisitNotificationType.entries.firstOrNull { it.name == type } ?: VisitNotificationType.BEFORE_VISIT,
        occurrenceKey = occurrenceKey,
        visitDate = LocalDate.parse(visitDate),
        visitTime = visitTime?.let(LocalTime::parse),
        clinic = clinic,
        occurredAt = LocalDateTime.parse(occurredAt),
        readAt = readAt?.let(LocalDateTime::parse),
    )

    companion object {
        fun of(notification: VisitNotification) = StoredNotification(
            id = notification.id,
            appointmentId = notification.appointmentId,
            type = notification.type.name,
            occurrenceKey = notification.occurrenceKey,
            visitDate = notification.visitDate.toString(),
            visitTime = notification.visitTime?.toString(),
            clinic = notification.clinic,
            occurredAt = notification.occurredAt.toString(),
            readAt = notification.readAt?.toString(),
        )
    }
}
