package com.mist.medicalmate.calendar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.screenDestination
import com.mist.medicalmate.core.notification.rememberNotificationPermission
import com.mist.medicalmate.core.voice.VoicePrompt
import com.mist.medicalmate.core.voice.VoiceReply
import com.mist.medicalmate.core.voice.VoiceSave
import com.mist.medicalmate.core.voice.VoiceTargetEffect
import com.mist.medicalmate.core.voice.VoiceWords
import com.mist.medicalmate.core.voice.rememberVoicePrompt
import com.mist.medicalmate.navigation.ConsumeResult
import com.mist.medicalmate.navigation.NavResult
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

/**
 * 와이어프레임 1r-4. 일정 하나를 새로 만든다.
 *
 * [date]는 열릴 때 이미 정해져 있는 날이다. 캘린더에서 그 달의 날을 고르고 들어왔거나,
 * 일자 화면에서 시간을 정하러 온 경우다. 없으면 이 화면에서 고른다(1r-4-D) — 다른 달로
 * 넘겨 아무 날도 고르지 않은 채 들어오는 길이 그것이다.
 *
 * 병원 찾기에서 골라 돌아오는 값은 라우트가 아니라 결과로 받는다. 이유는 `NavResult`에
 * 있다. 라우트의 [hospitalName]은 처음부터 병원이 정해진 채로 열리는 경우다. 시안
 * `1r-4-B`가 그 상태이고,
 * 병원 찾기에서 고르고 돌아올 때도 이 값을 달고 이 목적지를 다시 만든다. 라우트에 담는
 * 이유는 화면이 다시 만들어질 때 살아 있어야 하기 때문이다. 브리핑 카드가 병원을 받는
 * 방식과 같다.
 */
@Serializable
internal data class ScheduleAddDestination(
    val hospitalName: String? = null,
    val date: String? = null,
    /**
     * 고치러 들어온 일정.
     *
     * 있으면 새로 만들지 않고 그 일정을 고친다. 시간 미정으로 저장한 일정에 시각을 채우러
     * 들어오는 길이다. 없으면 새 일정이다.
     */
    val appointmentId: Long? = null,
    /**
     * 미리 골라 둘 카드.
     *
     * 캘린더의 "이 카드로 일정 만들기"로 들어오면 그 카드가 이미 골라져 있어야 한다(#239).
     * 그 문구가 카드를 정해 놓고 들어가는 길이라 화면에서 다시 고르게 하면 두 번 고른다.
     */
    val cardId: String? = null,
    /**
     * 진료 후 기록의 재방문을 확정하러 들어온 것인지.
     *
     * 그러면 일정이 `VISIT_FOLLOW_UP`으로 만들어진다. 홈과 일자 화면이 그 값으로 "재진"을 적어서,
     * 캘린더에 점만 남는 것이 아니라 무엇 하러 가는 날인지가 남는다(#245).
     */
    val followUp: Boolean = false,
    /**
     * 공유받은 예약 문자(#270).
     *
     * 있으면 화면이 열리면서 이 글에서 병원·날짜·시간을 읽어 빈 칸을 채운다. 라우트에 담는 이유는
     * 병원과 같다 — 화면이 다시 만들어져도 남아야 한다.
     */
    val sharedText: String? = null,
    /**
     * 열릴 때 이미 정해진 시각.
     *
     * 다른 앱이 일정 추가를 요청하면서 시각까지 넘겨준 경우다(#270). [date]와 같이 비어 있을 때만
     * 채운다.
     */
    val time: String? = null,
    /**
     * "헤이 메이트"로 연 것인지(#282). [sharedText]가 예약 문자가 아니라 사람이 한 말이다. 병원을
     * 말했으면 병원 찾기가 하나로 좁혀질 때 알아서 고른다.
     */
    val voice: Boolean = false,
    /** 예약 문자 방법 안내 시트(1r-4-S)를 띄운 채 연다. 홈 배너의 "방법 보기"가 이 길이다(#312). */
    val guide: Boolean = false,
)

internal fun NavGraphBuilder.scheduleAddDestination(
    onHospitalPick: (query: String?, voice: Boolean) -> Unit,
    onCardNew: () -> Unit,
    onSaved: () -> Unit,
    onExit: () -> Unit,
) {
    screenDestination<ScheduleAddDestination> { entry ->
        val route = entry.toRoute<ScheduleAddDestination>()
        ScheduleAddRoute(
            entry = entry,
            hospitalName = route.hospitalName,
            date = route.date?.let(LocalDate::parse),
            appointmentId = route.appointmentId,
            cardId = route.cardId,
            followUp = route.followUp,
            sharedText = route.sharedText,
            time = route.time?.let(LocalTime::parse),
            voice = route.voice,
            guide = route.guide,
            onHospitalPick = onHospitalPick,
            onCardNew = onCardNew,
            onSaved = onSaved,
            onExit = onExit,
        )
    }
}

/**
 * 일정 추가의 진입점.
 *
 * 저장과 수정은 기존 일정 API를 사용한다. 실패하면 입력값을 유지하고 다시 시도할 수 있다.
 */
@Composable
private fun ScheduleAddRoute(
    entry: NavBackStackEntry,
    hospitalName: String?,
    date: LocalDate?,
    appointmentId: Long?,
    cardId: String?,
    followUp: Boolean,
    sharedText: String?,
    time: LocalTime?,
    voice: Boolean,
    guide: Boolean,
    onHospitalPick: (query: String?, voice: Boolean) -> Unit,
    onCardNew: () -> Unit,
    onSaved: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScheduleAddViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val requestNotificationPermission = rememberNotificationPermission()

    // 캘린더에서 고른 날이나 일자 화면의 그 날. 없이 열리면 이 화면에서 고른다(1r-4-D).
    // 다른 앱의 일정 추가 요청이면 시각도 함께 온다(#270). 글을 읽기 전에 채워 둔다 — 읽은 결과는
    // 빈 칸만 채우고, 날짜 칸이 찼는지로 안내를 고른다.
    LaunchedEffect(date, time) { viewModel.onDatePrefilled(date, time) }

    // 문자 앱에서 공유받았으면 그 글로 빈 칸을 채운다(#270).
    LaunchedEffect(Unit) {
        viewModel.openedByVoice = voice
        viewModel.load(appointmentId, date, cardId, followUp, sharedText)
    }

    OpenGuideOnce(guide) { viewModel.onSheetOpen(ScheduleAddSheet.GUIDE) }

    // 병원 찾기에서 골라 돌아온 값. 엔트리가 그대로 살아 있어서 적어 둔 날짜·시간·할 일이
    // 남는다. 라우트 인자는 처음부터 병원이 정해진 채로 열리는 경우(1r-4-B)에 쓴다.
    entry.ConsumeResult(NavResult.HOSPITAL_NAME, viewModel::onHospitalPicked)

    LaunchedEffect(hospitalName) { viewModel.onHospitalPicked(hospitalName) }

    val prompt = rememberVoicePrompt()
    HospitalSearchAndPromptEffects(
        state,
        prompt,
        onHospitalSearchOpened = viewModel::onHospitalSearchOpened,
        onHospitalPick,
    )

    var saveFailure by rememberSaveFailure()
    val save = {
        saveFailure = 0
        // 일정을 잡는 순간이 진료 알림이 왜 필요한지 보이는 자리다.
        requestNotificationPermission()
        // 화면과 음성에 실패를 함께 알린다.
        viewModel.onSaveClick(onFailed = {
            saveFailure++
            prompt(VoiceSave.failed)
        }) {
            prompt(VoiceSave.saved)
            onSaved()
        }
    }

    ScheduleAddVoiceTarget(
        editing = state.appointmentId != null,
        voice = viewModel.voice,
        routes =
        ScheduleAddVoiceRoutes(
            save = save,
            exit = onExit,
            openHospital = { onHospitalPick(state.hospital, false) },
            newCard = onCardNew,
        ),
        onGuide = { viewModel.onSheetOpen(ScheduleAddSheet.GUIDE) },
    )

    ScheduleAddScreen(
        state = state,
        callbacks =
        viewModel.screenCallbacks(
            onExit = onExit,
            onHospitalClick = { onHospitalPick(state.hospital, false) },
            onCardNew = onCardNew,
            onSave = save,
        ),
        modifier = modifier,
        showSaveFailure = saveFailure > 0,
    )
}

/** 저장하지 못했다는 알림. 0보다 크면 떠 있고 5초 뒤 걷힌다. */
@Composable
private fun rememberSaveFailure(): MutableIntState {
    val failure = remember { mutableIntStateOf(0) }
    LaunchedEffect(failure.intValue) {
        if (failure.intValue > 0) {
            delay(5_000L)
            failure.intValue = 0
        }
    }
    return failure
}

/** 화면의 손 조작. 나가기 · 병원 · 새 카드 · 저장은 라우트가 정한 길로 간다. */
private fun ScheduleAddViewModel.screenCallbacks(
    onExit: () -> Unit,
    onHospitalClick: () -> Unit,
    onCardNew: () -> Unit,
    onSave: () -> Unit,
): ScheduleAddCallbacks = ScheduleAddCallbacks(
    todo = todo,
    onCloseClick = onExit,
    onHospitalClick = onHospitalClick,
    onSheetOpen = ::onSheetOpen,
    onSheetDismiss = ::onSheetDismiss,
    onDateConfirm = ::onDateConfirm,
    onTimeConfirm = ::onTimeConfirm,
    onCardPickChange = ::onCardPickChange,
    onCardNewClick = onCardNew,
    onSaveClick = onSave,
)

/**
 * 병원 찾기를 바로 여는 것과 빠진 칸을 묻는 것.
 *
 * 예약 문자에서 병원 이름을 읽었으면 그 이름으로 찾은 목록을 바로 연다(#270). 같은 이름의 다른 지점이 있을 수
 * 있어 사람이 주소를 보고 고른다. 옮기기 전에 소비 표시를 남긴다.
 *
 * 말로 하는 중이면 빠진 칸을 묻는다(#282). 들어올 때, 병원 찾기에서 돌아올 때, 병원 · 날짜 · 카드가 채워질
 * 때마다다. 병원 찾기를 열려는 참이면 그쪽이 묻는다. 막대가 닫혀 있으면 버려진다.
 */
@Composable
private fun HospitalSearchAndPromptEffects(
    state: ScheduleAddUiState,
    prompt: (VoicePrompt) -> Unit,
    onHospitalSearchOpened: () -> Unit,
    onHospitalPick: (query: String?, voice: Boolean) -> Unit,
) {
    LaunchedEffect(state.hospitalSearch) {
        val query = state.hospitalSearch ?: return@LaunchedEffect
        val byVoice = state.hospitalSearchByVoice
        onHospitalSearchOpened()
        onHospitalPick(query, byVoice)
    }
    LaunchedEffect(state.hospital == null, state.date == null, state.cardMissing) {
        if (state.hospitalSearch == null) prompt(VoicePrompt(question = state.nextQuestion()))
    }
}

/**
 * "헤이 메이트" 다음의 말(#282). 화면의 칸과 버튼을 모두 말로 부른다. 저장과 나가기는 확인을 받는다.
 *
 * **이미 잡은 일정을 고치러 연 화면이면 말로 하지 않는다**(#296) — 여기서의 저장이 곧 저장된 일정의 수정이다.
 * 이 화면의 말이면 화면에서 하라고 하고, 아니면 "뒤로" 같은 전역 명령으로 넘긴다. 새 일정을 적는 중에
 * 잘못 넣은 것을 말로 고치고 지우는 것은 그대로다.
 */
@Composable
private fun ScheduleAddVoiceTarget(
    editing: Boolean,
    voice: ScheduleAddVoiceActions,
    routes: ScheduleAddVoiceRoutes,
    onGuide: () -> Unit,
) {
    VoiceTargetEffect(if (editing) emptyList() else SCHEDULE_ADD_SUGGESTIONS) { text ->
        when {
            // "예약 문자 방법 보여 줘"는 칸 위 안내 줄(Hint Row)과 같다(#320). 전에는 "예약"으로 캘린더가 열렸다.
            !editing && GUIDE.containsMatchIn(VoiceWords.compact(text)) -> {
                onGuide()
                VoiceReply.Done(R.string.voice_schedule_guide)
            }

            !editing -> voice.handle(text, routes)
            isScheduleEditRequest(text, LocalDate.now()) -> VoiceReply.Done(R.string.voice_by_hand)
            else -> VoiceReply.NotMine
        }
    }
}

/** 예약 문자로 채우는 방법을 보자는 말. "예약 문자 방법 보여 줘", "문자로 어떻게 넣어". */
private val GUIDE = Regex("""문자.{0,6}(?:방법|어떻게|넣|채우|보여)|방법.{0,4}(?:보여|알려)""")
