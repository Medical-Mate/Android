package com.mist.medicalmate.notification.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mist.medicalmate.core.model.AppointmentLocator
import com.mist.medicalmate.core.model.ReminderSettings
import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationHistory
import com.mist.medicalmate.core.model.VisitNotificationType
import com.mist.medicalmate.core.model.VisitReminderSetting
import com.mist.medicalmate.core.network.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

/** 목록의 큰 상태. 처음 읽는 중 · 읽음 · 처음부터 못 읽음이다. */
internal sealed interface NotificationLoad {
    data object Loading : NotificationLoad

    data class Loaded(val entries: List<VisitNotification>) : NotificationLoad

    data object Failed : NotificationLoad
}

/** 알림을 눌러 열 일자 화면. 화면을 옮기기 전에 [NotificationHistoryViewModel.onOpenHandled]로 소비한다. */
internal data class NotificationTarget(
    val date: LocalDate,
    val appointmentId: Long,
    /** 진료 후 기록 알림이다. 일자 화면이 "이 날 기록"을 보이게 연다. */
    val focusRecord: Boolean = false,
)

/**
 * 알림 화면(1n-3)의 상태.
 *
 * @param refreshFailed 목록을 한 번 읽은 뒤 다시 읽다 실패했다. 목록을 그대로 두고 1n-3-TS2 토스트를 띄운다.
 * @param anyEnabled 진료 전 · 진료 후 기록 토글 중 하나라도 켜져 있다. 휴대폰 알림이 꺼져 있을 때 1n-3-TS를 띄우는 조건이다.
 * @param allDisabled 두 토글이 모두 꺼져 있다. 목록이 비었으면 빈 상태 설명이 설정 안내로 바뀐다(1n-3-4).
 * @param gone 누른 알림의 일정을 더 이상 열 수 없다. "이 일정을 더 이상 열 수 없어요." 토스트다.
 */
internal data class NotificationUiState(
    val tab: HistoryTab = HistoryTab.BEFORE_VISIT,
    val load: NotificationLoad = NotificationLoad.Loading,
    val refreshFailed: Boolean = false,
    val anyEnabled: Boolean = true,
    val allDisabled: Boolean = false,
    val gone: Boolean = false,
    val open: NotificationTarget? = null,
) {
    /** 지금 탭의 알림. 받은 시각 최신순이고 날짜로 묶지 않는다. */
    val rows: List<VisitNotification>
        get() = (load as? NotificationLoad.Loaded)?.entries.orEmpty()
            .filter { it.type == tab.type }
            .sortedByDescending { it.occurredAt }
}

internal val HistoryTab.type: VisitNotificationType
    get() = when (this) {
        HistoryTab.BEFORE_VISIT -> VisitNotificationType.BEFORE_VISIT
        HistoryTab.AFTER_VISIT_RECORD -> VisitNotificationType.AFTER_VISIT_RECORD
    }

/**
 * 알림 화면(1n-3)의 ViewModel. 알림 PRD를 따른다.
 *
 * **처음 여는 탭은 진료 전이다.** 읽지 않은 알림이 진료 후에만 있으면 진료 후 탭으로 연다. 한 번 정한 뒤에는 다시
 * 읽어도 탭을 옮기지 않는다 — 사람이 고른 탭이 갑자기 바뀌면 안 된다.
 *
 * **여는 것만으로 읽지 않는다.** 행을 눌러 열거나, 열 수 없다는 안내를 받았을 때 그 행만 읽은 것으로 둔다.
 */
@HiltViewModel
internal class NotificationHistoryViewModel
@Inject
constructor(
    private val history: VisitNotificationHistory,
    private val setting: VisitReminderSetting,
    private val locator: AppointmentLocator,
    private val clock: Clock,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = mutableUiState.asStateFlow()

    private var tabChosen = false

    /** 화면이 보일 때마다 부른다. 설정에서 돌아오면 토글과 권한이 바뀌었을 수 있다. */
    fun load() {
        viewModelScope.launch {
            val settings = (setting.settings() as? ApiResult.Success)?.value
            mutableUiState.update { it.withSettings(settings) }
            when (val result = history.load()) {
                is ApiResult.Success -> onLoaded(result.value)
                is ApiResult.Rejected, is ApiResult.NetworkUnavailable -> onFailed()
            }
        }
    }

    fun onTab(tab: HistoryTab) {
        tabChosen = true
        mutableUiState.update { it.copy(tab = tab) }
    }

    /**
     * 행을 눌렀다. 먼저 읽은 것으로 두고, 그 일정을 다시 찾아 지금 있는 날의 일자 화면(1r-2)을 연다.
     *
     * 일정을 찾다 연결이 끊기면 알림이 가리키던 날을 연다. 그 화면이 스스로 못 읽었다고 알린다 — 여기서 막으면
     * 지운 일정과 못 찾은 일정이 같은 말로 보인다.
     */
    fun onOpen(id: String) {
        val entry = (uiState.value.load as? NotificationLoad.Loaded)?.entries?.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            markRead(entry)
            when (val found = locator.locate(entry.appointmentId, entry.visitDate)) {
                is ApiResult.Success ->
                    mutableUiState.update { state ->
                        found.value
                            ?.let { state.copy(open = NotificationTarget(it, entry.appointmentId, entry.recordsVisit)) }
                            ?: state.copy(gone = true)
                    }

                is ApiResult.Rejected, is ApiResult.NetworkUnavailable ->
                    mutableUiState.update {
                        it.copy(open = NotificationTarget(entry.visitDate, entry.appointmentId, entry.recordsVisit))
                    }
            }
        }
    }

    /** 일자 화면으로 옮기기 전에 부른다. 돌아왔을 때 같은 곳으로 다시 가지 않는다. */
    fun onOpenHandled() {
        mutableUiState.update { it.copy(open = null) }
    }

    fun onGoneShown() {
        mutableUiState.update { it.copy(gone = false) }
    }

    private suspend fun markRead(entry: VisitNotification) {
        if (!entry.unread) return
        val now = LocalDateTime.now(clock)
        // 읽음을 남기지 못해도 화면에서는 읽은 것으로 보인다. 다음에 읽을 때 저장된 값으로 돌아온다.
        history.markRead(entry.id, now)
        mutableUiState.update { state ->
            val loaded = state.load as? NotificationLoad.Loaded ?: return@update state
            state.copy(
                load = loaded.copy(
                    entries = loaded.entries.map { if (it.id == entry.id) it.copy(readAt = now) else it },
                ),
            )
        }
    }

    private fun onLoaded(entries: List<VisitNotification>) {
        mutableUiState.update { state ->
            val tab = if (tabChosen) state.tab else initialTab(entries)
            state.copy(tab = tab, load = NotificationLoad.Loaded(entries), refreshFailed = false)
        }
        tabChosen = true
    }

    private fun onFailed() {
        mutableUiState.update { state ->
            if (state.load is NotificationLoad.Loaded) {
                state.copy(refreshFailed = true)
            } else {
                state.copy(load = NotificationLoad.Failed)
            }
        }
    }
}

/** 읽지 않은 알림이 진료 후에만 있으면 진료 후 탭, 아니면 진료 전 탭이다. */
internal fun initialTab(entries: List<VisitNotification>): HistoryTab {
    val unread = entries.filter { it.unread }
    val onlyAfter = unread.isNotEmpty() && unread.all { it.type == VisitNotificationType.AFTER_VISIT_RECORD }
    return if (onlyAfter) HistoryTab.AFTER_VISIT_RECORD else HistoryTab.BEFORE_VISIT
}

/** 토글을 못 읽으면 켜진 것으로 본다. 서버 기본값이 둘 다 켜짐이고, 꺼졌다고 잘못 보이면 빈 상태 설명이 틀린다. */
private fun NotificationUiState.withSettings(settings: ReminderSettings?): NotificationUiState {
    val value = settings ?: ReminderSettings()
    return copy(
        anyEnabled = value.beforeVisit || value.afterVisit,
        allDisabled = !value.beforeVisit && !value.afterVisit,
    )
}

/** 진료 후 기록 알림인지. 누르면 기록하는 자리로 간다. */
private val VisitNotification.recordsVisit: Boolean
    get() = type == VisitNotificationType.AFTER_VISIT_RECORD
