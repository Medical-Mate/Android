package com.mist.medicalmate.notification.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationType
import com.mist.medicalmate.core.network.ApiResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class DeviceVisitNotificationHistoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `남긴 알림을 같은 파일에서 다시 읽는다`() = runTest {
        val file = File(folder.root, "notification.preferences_pb")
        DeviceVisitNotificationHistory(store(file), clock).record(notification("n1"))

        // 앱을 다시 연 것처럼 같은 파일을 새 객체로 읽는다. DataStore는 한 파일에 하나만 열 수 있어 앞의 것을 닫는다.
        scope.cancel()
        val reopened = DeviceVisitNotificationHistory(PreferenceDataStoreFactory.create(produceFile = { file }), clock)

        assertEquals(listOf(notification("n1")), loaded(reopened))
    }

    @Test
    fun `같은 회차는 한 번만 쌓인다`() = runTest {
        val history = DeviceVisitNotificationHistory(store(), clock)

        history.record(notification("n1", key = "1:BEFORE_VISIT"))
        history.record(notification("n2", key = "1:BEFORE_VISIT"))

        assertEquals(listOf("n1"), loaded(history).map { it.id })
    }

    @Test
    fun `읽은 시각은 처음 읽은 때로 남는다`() = runTest {
        val history = DeviceVisitNotificationHistory(store(), clock)
        history.record(notification("n1"))
        val first = LocalDateTime.of(2026, 9, 17, 12, 0)

        history.markRead("n1", first)
        history.markRead("n1", first.plusHours(1))

        assertEquals(first, loaded(history).single().readAt)
    }

    @Test
    fun `지우면 비어 있다`() = runTest {
        val history = DeviceVisitNotificationHistory(store(), clock)
        history.record(notification("n1"))

        history.clear()

        assertEquals(emptyList<VisitNotification>(), loaded(history))
    }

    @Test
    fun `못 읽는 모양으로 남아 있으면 빈 이력으로 본다`() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("visit_notifications")] = "not json" }

        assertEquals(emptyList<VisitNotification>(), loaded(DeviceVisitNotificationHistory(store, clock)))
    }

    @Test
    fun `시간 미정 일정은 시각 없이 남는다`() = runTest {
        val history = DeviceVisitNotificationHistory(store(), clock)

        history.record(notification("n1", time = null))

        assertNull(loaded(history).single().visitTime)
    }

    private fun store(file: File = File(folder.root, "notification.preferences_pb")): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })

    private suspend fun loaded(history: DeviceVisitNotificationHistory) = (history.load() as ApiResult.Success).value

    @Test
    fun `받은 지 90일이 지난 알림은 읽을 때 지운다`() = runTest {
        val history = DeviceVisitNotificationHistory(store(), clock)
        history.record(notification("old", received = NOW.minusDays(91)))
        history.record(notification("edge", received = NOW.minusDays(89)))
        history.record(notification("new", received = NOW.minusDays(1)))

        assertEquals(listOf("edge", "new"), loaded(history).map { it.id })
        // 지운 것은 다시 읽어도 돌아오지 않는다.
        assertEquals(listOf("edge", "new"), loaded(history).map { it.id })
    }

    private val clock: Clock = Clock.fixed(NOW.atZone(ZoneId.of("Asia/Seoul")).toInstant(), ZoneId.of("Asia/Seoul"))

    private fun notification(
        id: String,
        key: String = id,
        time: LocalTime? = LocalTime.of(10, 30),
        received: LocalDateTime = LocalDateTime.of(2026, 9, 17, 10, 30),
    ) = VisitNotification(
        id = id,
        appointmentId = 1,
        type = VisitNotificationType.BEFORE_VISIT,
        occurrenceKey = key,
        visitDate = LocalDate.of(2026, 9, 18),
        visitTime = time,
        clinic = "서울OO병원 내과",
        occurredAt = received,
    )

    private companion object {
        val NOW: LocalDateTime = LocalDateTime.of(2026, 10, 1, 9, 0)
    }
}
