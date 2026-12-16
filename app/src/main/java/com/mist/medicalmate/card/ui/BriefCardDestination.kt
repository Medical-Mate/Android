package com.mist.medicalmate.card.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.screenDestination
import com.mist.medicalmate.navigation.ConsumeResult
import com.mist.medicalmate.navigation.NavResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.LocalDate

/**
 * 와이어프레임 1e-1. 문답을 마치거나 홈·기록에서 카드를 눌러 들어온다.
 *
 * [cardId]를 라우트에 담는다. 어느 카드를 여는지가 목적지의 일부이고, 화면이 다시
 * 만들어질 때 살아 있어야 한다. 서버 연동 전에는 쓰이지 않고 픽스처가 나온다.
 */
@Serializable
internal data class BriefCardDestination(
    val cardId: String? = null,
    /**
     * 아직 카드가 없을 때 그 카드를 만들 문답.
     *
     * 문답을 마치면(1c-5) 카드가 없다. 병원을 먼저 찾고 오든 바로 오든 이 화면에서 만든다.
     * 두 길이 여기서 만나고, 만드는 자리가 하나라 어느 쪽으로 와도 같은 카드가 나온다.
     */
    val sessionId: Long? = null,
    /**
     * 카드를 만들 때 함께 보낼 진료받을 병원. 1m-B에서 고른 것이다.
     *
     * **만들 때만 쓴다.** 만들고 나면 카드가 그 값을 들고 서버가 응답에 실어 준다
     * (Backend#101). 이미 있는 카드를 열 때는 비어 있다.
     */
    val hospitalName: String? = null,
    val hospitalAddress: String? = null,
    /** 열리자마자 이미지로 내보내기 시트(1e-1-X)를 띄울지. 홈 배너 4의 "카드 저장하기"다(#312). */
    val export: Boolean = false,
)

/**
 * 카드에서 나가는 길들(#314).
 *
 * [onHome]은 증상 정리에서 막 만든 카드를 저장한 뒤의 뒤로 가기다. 그 아래에는 문답 화면이 쌓여 있어서 그냥
 * 되돌아가면 끝난 문답이 다시 열린다. 전에는 저장하기가 곧 홈으로 나가기였다.
 */
internal class BriefCardRoutes(
    val onHome: () -> Unit,
    val onDeleted: () -> Unit,
    val onHospitalChange: (String) -> Unit,
    val onExit: () -> Unit,
    val schedule: BriefCardScheduleRoutes,
)

/** 하단 버튼 셋이 가는 곳(#314). 일정 추가 · 일자 화면 · 진료 후 기록(1m-12)이다. */
internal class BriefCardScheduleRoutes(
    val onScheduleAdd: (cardId: String) -> Unit,
    val onViewSchedule: (date: LocalDate, appointmentId: String) -> Unit,
    val onRecordVisit: (cardId: String, cardTitle: String, date: LocalDate, clinic: String?) -> Unit,
)

internal fun NavGraphBuilder.briefCardDestination(routes: BriefCardRoutes) {
    screenDestination<BriefCardDestination> { entry ->
        val route = entry.toRoute<BriefCardDestination>()
        BriefCardRoute(
            entry = entry,
            // 라우트는 문자열로 들고 다닌다. 서버 id는 숫자라 여기서 바꾼다.
            cardId = route.cardId?.toLongOrNull(),
            sessionId = route.sessionId,
            hospital = briefCardHospital(route),
            export = route.export,
            routes = routes,
        )
    }
}

/**
 * 상태 있는 진입점.
 *
 * 편집 모드에서는 하단에 저장하기가 없다. 그 자리가 `브리핑 카드 삭제`이고, 사본을 카드에
 * 옮기는 것은 Nav 우측 `확인`이 한다. 그래서 저장하기는 읽는 중에만 나오고 항상 화면을
 * 나간다. 나가는 판단을 여기서 하는 이유는 목적지 이동이 그래프의 일이기 때문이다.
 *
 * 삭제는 대화상자의 `삭제`를 누른 뒤 화면을 나간다. 지운 카드의 화면에 남을 수 없다.
 */
@Composable
private fun BriefCardRoute(
    entry: NavBackStackEntry,
    cardId: Long?,
    sessionId: Long?,
    hospital: BriefCardHospital?,
    export: Boolean,
    routes: BriefCardRoutes,
    modifier: Modifier = Modifier,
    viewModel: BriefCardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(cardId, sessionId, hospital) { viewModel.open(cardId, sessionId, hospital) }

    // 병원 `변경`에서 골라 돌아온 값. 엔트리가 살아 있어서 편집 중이던 값이 남는다.
    entry.ConsumeResult(NavResult.HOSPITAL_NAME, NavResult.HOSPITAL_ADDRESS, viewModel::onHospitalPicked)

    // 일정 추가에서 돌아오면 하단이 `진료 일정 보기`로 바뀌어야 한다(#314).
    LifecycleResumeEffect(Unit) {
        viewModel.refreshSchedule()
        onPauseOrDispose {}
    }

    val content = state as? BriefCardUiState.Content
    // 말로 내보내기 시트를 연다(#320). 누를 때마다 하나씩 늘려 화면이 시트를 띄운다.
    var exportRequest by remember { mutableIntStateOf(0) }
    // 문답에서 막 만든 카드면 뒤로 가기가 홈이다. 아래에 끝난 문답이 쌓여 있다. 카드는 만들 때 이미 확정돼 있다.
    val toHome = sessionId != null && content != null
    BackHandler(enabled = toHome, onBack = routes.onHome)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // 갤러리에 저장했는지 알리는 글(#306). 잠깐 띄우고 걷는다.
    val toast = rememberSaveToast()
    val saveImage = rememberBriefCardSaver { image, saved ->
        val message = if (saved) R.string.brief_card_export_saved else R.string.brief_card_export_save_failed
        toast.show(message, retryImage = image.takeUnless { saved })
    }

    val callbacks =
        BriefCardCallbacks(
            onBackClick = if (toHome) routes.onHome else routes.onExit,
            onEditClick = viewModel::onEditClick,
            onEditDoneClick = { viewModel.onEditDoneClick { toast.show(R.string.toast_saved) } },
            onCancelClick = viewModel::onCancelClick,
            edit = viewModel.editActions,
            onDeleteClick = viewModel::onDeleteClick,
            onOverlayDismiss = viewModel::onOverlayDismiss,
            onDeleteConfirm = { viewModel.onDeleteConfirm(routes.onDeleted) },
            onHospitalChangeClick = { content?.card?.id?.let(routes.onHospitalChange) },
            onRetryClick = { viewModel.open(cardId, sessionId, hospital) },
            onShareClick = { image -> scope.launch { shareBriefCard(context, image) } },
            onSaveImageClick = saveImage,
        ).withSchedule(card = content?.card, routes = routes.schedule, closeSheet = viewModel::onOverlayDismiss)
    BriefCardVoice(
        content = content,
        routes =
        BriefCardVoiceRoutes(
            onExport = { exportRequest++ },
            onLater = viewModel::onOverlayDismiss,
            callbacks = { callbacks },
            onBackHome = routes.onHome.takeIf { toHome },
        ),
    )
    BriefCardScreen(
        state = state,
        callbacks = callbacks,
        modifier = modifier,
        toastMessage = toast.message?.let { stringResource(it) },
        retryToast = toast.failedImage?.let { image ->
            {
                toast.clear()
                saveImage(image)
            }
        },
        openExport = export,
        exportRequest = exportRequest,
    )
}

/** 저장 결과를 잠깐 띄우는 토스트. 실패하면 다시 저장할 이미지를 들고 5초, 아니면 3초 선다. */
@Stable
private class SaveToast {
    var message by mutableStateOf<Int?>(null)
        private set
    var failedImage by mutableStateOf<ImageBitmap?>(null)
        private set
    var sequence by mutableIntStateOf(0)
        private set

    fun show(message: Int, retryImage: ImageBitmap? = null) {
        this.message = message
        failedImage = retryImage
        sequence++
    }

    fun clear() {
        message = null
        failedImage = null
    }
}

@Composable
private fun rememberSaveToast(): SaveToast {
    val toast = remember { SaveToast() }
    LaunchedEffect(toast.sequence) {
        if (toast.message != null) {
            delay(if (toast.failedImage == null) 3_000L else 5_000L)
            toast.clear()
        }
    }
    return toast
}

/**
 * 하단 버튼 셋(#314)이 가는 곳을 붙인다. `진료 일정 잡기`는 일정 시트(1e-1-S)에서도 누르므로 시트를 닫고 간다 —
 * 돌아왔을 때 다시 떠 있으면 안 된다. 진료 후 기록의 병원은 일정에 적은 것, 없으면 카드의 병원이다.
 */
private fun BriefCardCallbacks.withSchedule(
    card: BriefCard?,
    routes: BriefCardScheduleRoutes,
    closeSheet: () -> Unit,
): BriefCardCallbacks = copy(
    onScheduleClick = {
        closeSheet()
        card?.id?.let(routes.onScheduleAdd)
    },
    onViewScheduleClick = { routes.onViewSchedule(it.date, it.id) },
    onRecordVisitClick = { appointment ->
        card?.let { routes.onRecordVisit(it.id, it.title, appointment.date, appointment.clinic ?: it.hospital?.name) }
    },
)

/**
 * 라우트가 들고 온 병원.
 *
 * 이름이 없으면 병원이 없는 것이다. 이름만 있고 주소가 없는 경우는 만들지 않는다. 병원
 * 찾기가 둘을 함께 넘긴다.
 */
private fun briefCardHospital(route: BriefCardDestination): BriefCardHospital? {
    val name = route.hospitalName ?: return null
    return BriefCardHospital(name = name, address = route.hospitalAddress)
}
