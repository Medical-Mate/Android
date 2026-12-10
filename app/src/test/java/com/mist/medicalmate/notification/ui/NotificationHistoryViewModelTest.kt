package com.mist.medicalmate.notification.ui

import com.mist.medicalmate.core.model.AppointmentLocator
import com.mist.medicalmate.core.model.ReminderSettings
import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationHistory
import com.mist.medicalmate.core.model.VisitNotificationType
import com.mist.medicalmate.core.model.VisitReminderSetting
import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.notification.data.InMemoryVisitNotificationHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationHistoryViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `처음에는 불러오는 중이다`() {
        assertEquals(NotificationLoad.Loading, viewModel().uiState.value.load)
    }

    @Test
    fun `탭마다 그 종류만 받은 시각 최신순으로 보인다`() = runTest {
        val history = history(
            notification("old", hour = 9),
            notification("new", hour = 11),
            notification("after", type = VisitNotificationType.AFTER_VISIT_RECORD),
        )
        val viewModel = viewModel(history = history)

        viewModel.load()

        assertEquals(listOf("new", "old"), viewModel.uiState.value.rows.map { it.id })
        viewModel.onTab(HistoryTab.AFTER_VISIT_RECORD)
        assertEquals(listOf("after"), viewModel.uiState.value.rows.map { it.id })
    }

    @Test
    fun `읽지 않은 알림이 진료 후에만 있으면 진료 후 탭으로 연다`() = runTest {
        val history = history(
            notification("before", readAt = READ_AT),
            notification("after", type = VisitNotificationType.AFTER_VISIT_RECORD),
        )
        val viewModel = viewModel(history = history)

        viewModel.load()

        assertEquals(HistoryTab.AFTER_VISIT_RECORD, viewModel.uiState.value.tab)
    }

    @Test
    fun `읽지 않은 알림이 없으면 진료 전 탭으로 연다`() {
        assertEquals(HistoryTab.BEFORE_VISIT, initialTab(emptyList()))
    }

    @Test
    fun `다시 읽어도 고른 탭을 옮기지 않는다`() = runTest {
        val history = history(notification("after", type = VisitNotificationType.AFTER_VISIT_RECORD))
        val viewModel = viewModel(history = history)
        viewModel.load()

        viewModel.onTab(HistoryTab.BEFORE_VISIT)
        viewModel.load()

        assertEquals(HistoryTab.BEFORE_VISIT, viewModel.uiState.value.tab)
    }

    @Test
    fun `처음부터 못 읽으면 실패 화면이다`() {
        val viewModel = viewModel(history = FailingHistory())

        viewModel.load()

        assertEquals(NotificationLoad.Failed, viewModel.uiState.value.load)
    }

    @Test
    fun `한 번 읽은 뒤 다시 읽다 실패하면 목록을 두고 갱신 실패를 알린다`() = runTest {
        val history = FailingHistory(fail = false, entries = listOf(notification("n1")))
        val viewModel = viewModel(history = history)
        viewModel.load()

        history.fail = true
        viewModel.load()

        assertTrue(viewModel.uiState.value.load is NotificationLoad.Loaded)
        assertTrue(viewModel.uiState.value.refreshFailed)
    }

    @Test
    fun `행을 누르면 그 행만 읽고 일정이 있는 날을 연다`() = runTest {
        val history = history(notification("n1"), notification("n2", hour = 8))
        val moved = LocalDate.of(2026, 9, 20)
        val viewModel = viewModel(history = history, locator = { _, _ -> ApiResult.Success(moved) })
        viewModel.load()

        viewModel.onOpen("n1")

        assertEquals(NotificationTarget(moved, 1), viewModel.uiState.value.open)
        val entries = (history.load() as ApiResult.Success).value
        assertFalse(entries.first { it.id == "n1" }.unread)
        assertTrue(entries.first { it.id == "n2" }.unread)
        viewModel.onOpenHandled()
        assertNull(viewModel.uiState.value.open)
    }

    @Test
    fun `지웠거나 취소한 일정이면 열지 않고 알리며 읽은 것으로 둔다`() = runTest {
        val history = history(notification("n1"))
        val viewModel = viewModel(history = history, locator = { _, _ -> ApiResult.Success(null) })
        viewModel.load()

        viewModel.onOpen("n1")

        assertTrue(viewModel.uiState.value.gone)
        assertNull(viewModel.uiState.value.open)
        assertFalse((history.load() as ApiResult.Success).value.single().unread)
    }

    @Test
    fun `일정을 못 찾으면 알림이 가리키던 날을 연다`() = runTest {
        val viewModel = viewModel(
            history = history(notification("n1")),
            locator = { _, _ -> ApiResult.NetworkUnavailable(IOException()) },
        )
        viewModel.load()

        viewModel.onOpen("n1")

        assertEquals(NotificationTarget(VISIT_DATE, 1), viewModel.uiState.value.open)
    }

    @Test
    fun `두 토글이 모두 꺼져 있으면 그렇게 알린다`() {
        val viewModel = viewModel(settings = ReminderSettings(beforeVisit = false, afterVisit = false))

        viewModel.load()

        assertTrue(viewModel.uiState.value.allDisabled)
        assertFalse(viewModel.uiState.value.anyEnabled)
    }

    private suspend fun history(vararg entries: VisitNotification) =
        InMemoryVisitNotificationHistory().apply { entries.forEach { record(it) } }

    private fun viewModel(
        history: VisitNotificationHistory = InMemoryVisitNotificationHistory(),
        settings: ReminderSettings = ReminderSettings(),
        locator: AppointmentLocator = AppointmentLocator { _, hint -> ApiResult.Success(hint) },
    ) = NotificationHistoryViewModel(
        history = history,
        setting = VisitReminderSetting { ApiResult.Success(settings) },
        locator = locator,
        clock = Clock.fixed(LocalDateTime.of(2026, 9, 17, 12, 0).atZone(ZONE).toInstant(), ZONE),
    )

    private fun notification(
        id: String,
        type: VisitNotificationType = VisitNotificationType.BEFORE_VISIT,
        hour: Int = 10,
        readAt: LocalDateTime? = null,
    ) = VisitNotification(
        id = id,
        appointmentId = 1,
        type = type,
        occurrenceKey = id,
        visitDate = VISIT_DATE,
        visitTime = null,
        clinic = "서울OO병원 내과",
        occurredAt = LocalDateTime.of(2026, 9, 17, hour, 0),
        readAt = readAt,
    )

    /** [fail]이 켜져 있으면 읽기가 연결 실패다. */
    private class FailingHistory(var fail: Boolean = true, private val entries: List<VisitNotification> = emptyList()) :
        VisitNotificationHistory {
        override suspend fun load(): ApiResult<List<VisitNotification>> =
            if (fail) ApiResult.NetworkUnavailable(IOException()) else ApiResult.Success(entries)

        override suspend fun record(notification: VisitNotification) = Unit

        override suspend fun markRead(id: String, at: LocalDateTime): ApiResult<Unit> = ApiResult.Success(Unit)

        override suspend fun clear() = Unit
    }

    private companion object {
        val ZONE: ZoneId = ZoneId.of("Asia/Seoul")
        val VISIT_DATE: LocalDate = LocalDate.of(2026, 9, 18)
        val READ_AT: LocalDateTime = LocalDateTime.of(2026, 9, 17, 11, 30)
    }
}
