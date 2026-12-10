package com.mist.medicalmate.navigation

import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.mist.medicalmate.auth.ui.SessionUiState
import com.mist.medicalmate.auth.ui.loginDestination
import com.mist.medicalmate.calendar.ui.CalendarDayDestination
import com.mist.medicalmate.calendar.ui.CalendarDestination
import com.mist.medicalmate.calendar.ui.ScheduleAddDestination
import com.mist.medicalmate.calendar.ui.calendarDayDestination
import com.mist.medicalmate.calendar.ui.calendarDestination
import com.mist.medicalmate.calendar.ui.scheduleAddDestination
import com.mist.medicalmate.card.ui.BriefCardDestination
import com.mist.medicalmate.card.ui.RecordDetailDestination
import com.mist.medicalmate.card.ui.briefCardListDestination
import com.mist.medicalmate.card.ui.recordDestination
import com.mist.medicalmate.card.ui.recordDetailDestination
import com.mist.medicalmate.core.designsystem.component.MedicalMateTab
import com.mist.medicalmate.home.ui.HomeDestination
import com.mist.medicalmate.intake.ui.IntakeDestination
import com.mist.medicalmate.intake.ui.IntakeDoneDestination
import com.mist.medicalmate.intake.ui.intakeDestination
import com.mist.medicalmate.intake.ui.intakeDoneDestination
import com.mist.medicalmate.notification.ui.notificationDestination
import com.mist.medicalmate.profile.ui.AccountActionCallbacks
import com.mist.medicalmate.profile.ui.HealthEditDestination
import com.mist.medicalmate.profile.ui.MyProfileDestination
import com.mist.medicalmate.profile.ui.ProfileCompleteDestination
import com.mist.medicalmate.profile.ui.ProfileSetupDestination
import com.mist.medicalmate.profile.ui.ReminderTimeDestination
import com.mist.medicalmate.profile.ui.healthEditDestination
import com.mist.medicalmate.profile.ui.myProfileDestination
import com.mist.medicalmate.profile.ui.onboardingIntroDestination
import com.mist.medicalmate.profile.ui.profileCompleteDestination
import com.mist.medicalmate.profile.ui.profileSetupDestination
import com.mist.medicalmate.profile.ui.reminderTimeDestination
import com.mist.medicalmate.visit.ui.ClinicConfirmDestination
import com.mist.medicalmate.visit.ui.HospitalPickDestination
import com.mist.medicalmate.visit.ui.HospitalPickPurpose
import com.mist.medicalmate.visit.ui.VisitDetailDestination
import com.mist.medicalmate.visit.ui.VisitNoteDestination
import com.mist.medicalmate.visit.ui.VisitRecordDestination
import com.mist.medicalmate.visit.ui.clinicConfirmDestination
import com.mist.medicalmate.visit.ui.hospitalPickDestination
import com.mist.medicalmate.visit.ui.visitDetailDestination
import com.mist.medicalmate.visit.ui.visitNoteDestination
import com.mist.medicalmate.visit.ui.visitRecordDestination
import java.time.LocalDate

/**
 * 그래프 등록을 도메인별로 나눈 확장 함수들.
 *
 * `MedicalMateNavHost`에서 옮겼다. 목적지가 열아홉이 되면서 한 파일에 함수가 열하나가
 * 됐고 detekt의 파일당 상한에 닿았다. `NavHost` 파일에는 그래프 본체와 세션 경계 처리만
 * 남긴다.
 *
 * 이 함수들이 `navigation`에 있는 이유는 목적지 사이의 이동을 알아야 하기 때문이다. 라우트
 * 타입과 `composable` 등록은 기능 패키지에 있고, 여기서는 어느 화면에서 어느 화면으로
 * 가는지만 정한다. 조합 루트라서 모든 기능을 참조해도 되는 유일한 패키지다.
 */
/**
 * 진입과 온보딩. Figma 흐름은 `1o → 1a-2 → 1b-1~1b-4`다.
 *
 * [session]을 받는 곳은 로그인 화면 하나다. 자동 로그인을 확인하지 못하고 왔는지에 따라
 * 문구가 달라서, 그 판단을 화면이 아니라 세션 상태가 한다.
 */
internal fun NavGraphBuilder.entryDestinations(
    navController: NavHostController,
    session: SessionUiState,
    onAuthenticated: (onboardingRequired: Boolean) -> Unit,
    onOnboardingCompleted: () -> Unit,
) {
    loginDestination(
        restoreFailed = session == SessionUiState.RestoreFailed,
        onAuthenticated = onAuthenticated,
    )
    onboardingIntroDestination(
        onDoneClick = { navController.navigate(ProfileSetupDestination) },
    )
    profileSetupDestination(
        onCompleted = { navController.navigate(ProfileCompleteDestination) },
        onExit = { navController.popBackStack() },
    )
    profileCompleteDestination(
        onFinished = {
            onOnboardingCompleted()
            navController.resetTo(HomeDestination)
            navController.currentBackStackEntry?.savedStateHandle?.set(NavResult.REGISTRATION_COMPLETE, "complete")
        },
    )
}

/**
 * 증상 문답과 그 끝의 갈림길. Figma 흐름은 `1l·1c·1d·1i → 1c-5`다.
 *
 * 1c-5에서 브리핑 카드와 진료 전 병원 찾기로 갈린다. 병원을 먼저 찾아도 결국 카드로 오므로
 * 두 길이 같은 곳에서 만난다.
 */
internal fun NavGraphBuilder.intakeDestinations(navController: NavHostController) {
    intakeDestination(
        // 증상 정리를 백스택에서 걷어 낸다(#338, 사용자 결정). "다음"을 누르면 세 단계를 마친 임시 저장이라 1c-5에서
        // 뒤로 가면 홈이다 — 다시 들어오는 길은 홈의 이어서 하기다. 남겨 두면 뒤로 갈 때 증상 정리가 다시 그려지면서
        // 완료 신호(`completed`)가 또 흘러 1c-5로 되돌아오거나 전환이 멈춰 흰 화면이 났다.
        onCompleted = { sessionId ->
            navController.navigate(IntakeDoneDestination(sessionId)) {
                popUpTo<IntakeDestination> { inclusive = true }
            }
        },
        onExit = { navController.popBackStack() },
    )
    intakeDoneDestination(
        // 카드를 여기서 만들지 않는다. 만들 문답만 넘기고 카드 화면이 만든다. 병원을 먼저
        // 찾고 오는 길과 한 자리에서 만나게 하려는 것이다.
        onCardRequested = { sessionId -> navController.navigate(BriefCardDestination(sessionId = sessionId)) },
        onHospitalClick = { sessionId ->
            navController.navigate(
                HospitalPickDestination(purpose = HospitalPickPurpose.BEFORE_VISIT, sessionId = sessionId),
            )
        },
        onExit = { navController.popBackStack() },
    )
}

/**
 * 내 정보와 건강 정보 수정. Figma 흐름은 `1s-1 → 1s-2`다.
 *
 * 홈 헤더의 아바타에서 들어온다. 하단 탭이 세 개로 확정돼서 내 정보는 탭이 아니다.
 *
 * 계정 동작(로그아웃·회원탈퇴)이 여기로 내려온다. 홈에 임시로 붙어 있던 것이고 1s-1이
 * 그 자리다. 수행은 `SessionViewModel`이 하고 `MainActivity`가 연결한다.
 */
internal fun NavGraphBuilder.profileDestinations(
    navController: NavHostController,
    accountActions: AccountActionCallbacks,
) {
    myProfileDestination(
        accountActions = accountActions,
        onHealthEdit = { navController.navigate(HealthEditDestination) },
        onReminderTime = { navController.navigate(ReminderTimeDestination) },
        onExit = { navController.popBackStack() },
    )
    healthEditDestination(
        onSaved = { navController.popWithResult(NavResult.PROFILE_SAVED to "health") },
        onExit = { navController.popBackStack() },
    )
    reminderTimeDestination(
        onSaved = { navController.popWithResult(NavResult.PROFILE_SAVED to "reminderTime") },
        onExit = { navController.popBackStack() },
    )
}

/**
 * 알림 화면(1n-3). 홈 배너의 벨에서 들어온다(알림 PRD).
 *
 * `설정`은 내 정보(1s-1)를 알림 칸이 보이게 내려서 연다. 행은 그 일정의 일자 화면(1r-2)을 이 화면 위에 연다. 어느 쪽이든
 * 뒤로 가면 알림 목록이 보던 자리로 돌아온다(목록 스크롤은 백스택 항목에 저장된다).
 */
internal fun NavGraphBuilder.notificationDestinations(navController: NavHostController) {
    notificationDestination(
        onBack = { navController.popBackStack() },
        onSettings = { navController.navigate(MyProfileDestination(focusReminders = true)) },
        onOpenDay = { date, appointmentId, focusRecord ->
            navController.navigate(CalendarDayDestination(date.toString(), appointmentId, focusRecord))
        },
    )
}

/**
 * 진료 후 기록 플로우. Figma 흐름은 `1m → 1p → 1q-1 → 1k`다.
 *
 * 캘린더 일자 화면의 "진료 후 기록하기"에서 들어온다. 진료가 끝난 날에 그 날짜를 열어
 * 적는 것이 자연스러운 경로다.
 *
 * 마지막 화면에서 홈으로 나갈 때 백스택을 비운다. 저장이 끝난 흐름을 뒤로 가기로 다시
 * 밟으면 같은 기록을 두 번 저장하게 된다.
 */
/** 캘린더 세 목적지. 월(1r-1) · 일자(1r-2) · 일정 추가(1r-4)다. */
internal fun NavGraphBuilder.calendarDestinations(navController: NavHostController) {
    calendarDestination(
        // 누른 일정을 들고 간다. 하루에 둘 이상일 수 있어 날짜만으로는 첫 건이 열린다(#179).
        onDayOpen = { date, appointmentId ->
            navController.navigate(CalendarDayDestination(date.toString(), appointmentId))
        },
        onCardOpen = { cardId -> navController.navigate(BriefCardDestination(cardId)) },
        onAddClick = { date, cardId ->
            navController.navigate(ScheduleAddDestination(date = date?.toString(), cardId = cardId))
        },
        onTabSelect = navController::selectTab,
    )
    calendarDayDestination(
        onCardOpen = { cardId -> navController.navigate(BriefCardDestination(cardId)) },
        // 이 날 일정에 걸린 카드에 기록이 붙는다. 서버가 카드 하나에 기록 하나를 받는다.
        // 카드 제목도 함께 간다. 1p가 무엇으로 진료받았는지를 그 값으로 적는다.
        //
        // 일정에 병원이 있으면 그 병원이 맞는지 먼저 묻는다(1m-12, #246). 병원은 일정을 추가할
        // 때 이미 등록해 두는 값이라 아는 채로 다시 찾게 할 이유가 없다. 없을 때만 찾기로 간다.
        onRecordAdd = { cardId, cardTitle, visitedOn, clinic, address ->
            navController.openVisitRecord(cardId, cardTitle, visitedOn, clinic, address)
        },
        // 그 날 남긴 기록 하나를 보는 줄이라 기록 상세(1j-3)가 아니라 진료 후 기록 상세로 간다(#256).
        // 1j-3은 카드·기록·예정을 타임라인으로 모아 보이는 자리고, 기록 탭의 줄만 그리로 간다.
        onRecordOpen = { recordId -> navController.navigate(VisitDetailDestination(recordId)) },
        // 1r-2-A의 다음 일정이 시간만 비어 있는 상태다. 확정하러 가면 병원이 이미 채워진
        // 일정 추가(1r-4-B)가 열린다.
        onScheduleConfirm = { clinic, date, appointmentId, cardId, followUp ->
            navController.navigate(
                ScheduleAddDestination(
                    hospitalName = clinic,
                    date = date.toString(),
                    appointmentId = appointmentId,
                    cardId = cardId,
                    followUp = followUp,
                ),
            )
        },
        onExit = { deleted ->
            if (!deleted) {
                navController.popBackStack()
            } else {
                if (!navController.popBackStack<CalendarDestination>(inclusive = false)) {
                    navController.selectTab(MedicalMateTab.CALENDAR)
                }
                navController.currentBackStackEntry?.savedStateHandle?.set(NavResult.SCHEDULE_DELETED, "deleted")
            }
        },
    )
    scheduleAddDestination(
        // 병원 칸에 적힌 이름(예약 문자에서 읽은 것 포함)으로 검색된 채 연다(#270).
        onHospitalPick = { query, voice ->
            navController.navigate(
                HospitalPickDestination(purpose = HospitalPickPurpose.SCHEDULE, query = query, voicePick = voice),
            )
        },
        // 새 카드는 증상 문답부터다. 만들고 나면 그 카드가 목록에 들어온다.
        onCardNew = { navController.navigate(IntakeDestination()) },
        onSaved = { navController.popBackStack() },
        onExit = { navController.popBackStack() },
    )
}

/**
 * 1m-12 병원 확인(#246). 일정에 등록한 병원이 맞으면 그 병원으로 바로 메모(1p)로 가고, 다른
 * 곳에서 진료받았으면 전처럼 병원 찾기(1m)로 간다. 1m을 거칠 때와 같은 값을 나른다.
 */
private fun NavGraphBuilder.clinicConfirmFlow(navController: NavHostController) {
    clinicConfirmDestination(
        onConfirmed = { clinic, cardId, cardTitle, visitedOn ->
            navController.navigate(
                VisitNoteDestination(clinic = clinic, cardId = cardId, cardTitle = cardTitle, visitedOn = visitedOn),
            )
        },
        onOther = { cardId, cardTitle, visitedOn ->
            navController.navigate(
                HospitalPickDestination(cardId = cardId, cardTitle = cardTitle, visitedOn = visitedOn),
            )
        },
        onExit = { navController.popBackStack() },
    )
}

internal fun NavGraphBuilder.visitDestinations(navController: NavHostController) {
    clinicConfirmFlow(navController)
    visitDetailDestination(onExit = { navController.popBackStack() })
    hospitalPickDestination(
        // 진료 후(1m). 고른 병원이 있으면 이름을 메모 화면으로 넘긴다.
        onPicked = { cardId, cardTitle, visitedOn, hospital ->
            navController.navigate(
                VisitNoteDestination(
                    clinic = hospital?.name,
                    cardId = cardId,
                    cardTitle = cardTitle,
                    visitedOn = visitedOn,
                ),
            )
        },
        // 진료 전(1m-B)에서 카드로. cardId가 있으면 카드의 `변경`에서 온 것이라 고른
        // 병원만 남기고 그 카드로 돌아간다. 엔트리를 갈아치우면 그 화면이 편집 중이던 값을
        // 잃는다. cardId가 없으면 문답을 마치고 온 것이라 그 문답으로 카드를 만든다.
        onCardRequested = { cardId, sessionId, hospital ->
            if (cardId == null) {
                navController.navigate(
                    BriefCardDestination(
                        sessionId = sessionId,
                        hospitalName = hospital?.name,
                        hospitalAddress = hospital?.address,
                    ),
                )
            } else {
                navController.popWithResult(
                    NavResult.HOSPITAL_NAME to hospital?.name,
                    NavResult.HOSPITAL_ADDRESS to hospital?.address,
                )
            }
        },
        // 일정 추가(1r-4)의 병원 필드에서 온 것. 고른 이름만 남기고 뒤로 간다. 엔트리를
        // 갈아치우면 그 화면의 ViewModel이 정리되면서 적어 둔 날짜·시간·할 일이 사라진다.
        onScheduleRequested = { hospital ->
            navController.popWithResult(NavResult.HOSPITAL_NAME to hospital?.name)
        },
        onExit = { navController.popBackStack() },
    )
    visitNoteDestination(
        onSaved = { clinic, cardId, note, visitedOn ->
            navController.navigate(
                VisitRecordDestination(clinic = clinic, cardId = cardId, note = note, visitedOn = visitedOn),
            )
        },
        onExit = { navController.popBackStack() },
    )
    visitRecordDestination(
        // 저장하면 흐름이 시작된 캘린더 일자로 돌아간다. 그 화면이 다시 읽으면서 방금 남긴
        // 기록이 "이 날 기록"으로 선다(1r-2-A). 시안에 있던 이번 진료 정리(1k)는 사라졌다.
        onSaved = { navController.popBackStack<CalendarDayDestination>(inclusive = false) },
        // 지운 기록의 화면에 남을 수 없다. 한 단계만 pop하면 방금 적은 메모 화면(1p)으로
        // 돌아가는데, 거기서 저장하면 지운 것을 다시 만든다. 그래서 흐름이 시작된 캘린더
        // 일자까지 되돌린다.
        onDeleted = { navController.popBackStack<CalendarDayDestination>(inclusive = false) },
        onExit = { navController.popBackStack() },
    )
}

/**
 * 카드를 아직 만들지 않은 문답을 잇는다. 홈의 이어서 하기와 브리핑 카드 목록의 문답 줄이 함께 쓴다.
 *
 * 질문 고르기까지 마친 임시 저장이면 증상 정리 완료(1c-5)로 가서 카드를 만들지 병원을 먼저 찾을지 고른다(#338, 사용자
 * 결정). 아니면 멈춘 곳부터 문답을 잇는다. 문답 id가 없으면 새로 시작한다.
 */
internal fun NavHostController.resumeIntake(sessionId: Long?, tempSaved: Boolean) {
    if (tempSaved &&
        sessionId != null
    ) {
        navigate(IntakeDoneDestination(sessionId))
    } else {
        navigate(IntakeDestination(sessionId))
    }
}

/**
 * 기록 탭과 그 아래 화면.
 *
 * 목록에서 상세로, 상세의 "카드 열기"에서 브리핑 카드로 이어진다. 이 묶음만 따로 뺀 이유는
 * [MedicalMateNavHost]의 길이다. 화면이 늘면 도메인별로 이렇게 나눈다.
 */
internal fun NavGraphBuilder.recordDestinations(navController: NavHostController) {
    recordDestination(
        onItemClick = { recordId -> navController.navigate(RecordDetailDestination(recordId)) },
        onStartIntakeClick = { navController.navigate(IntakeDestination()) },
        onTabSelect = navController::selectTab,
    )
    recordDetailDestination(onBackClick = { navController.popBackStack() })
    // 1j-4. 기록 탭이 아니라 홈의 "전체 보기"에서 들어오는데, 목록과 줄이 기록과 같은
    // 짜임이라 여기 함께 둔다.
    briefCardListDestination(
        onCardClick = { cardId -> navController.navigate(BriefCardDestination(cardId = cardId)) },
        onResumeClick = { sessionId, tempSaved -> navController.resumeIntake(sessionId, tempSaved) },
        onStartIntakeClick = { navController.navigate(IntakeDestination()) },
        onExit = { navController.popBackStack() },
    )
}

/**
 * 방금 만든 카드의 임시 id.
 *
 * 문답을 마치면 서버가 카드를 만들고 그 id를 준다. 그 호출이 아직 없어서 자리만 채운다.
 * 카드 화면은 지금 id를 보지 않고 픽스처를 그린다.
 */

/**
 * 방금 만든 방문의 임시 id.
 *
 * 메모를 저장하면 서버가 방문을 만들고 그 id를 준다. 그 호출이 아직 없어서 자리만 채운다.
 */

/**
 * 진료 후 기록을 시작한다. 캘린더 일자의 "진료 후 기록하기"와 홈 배너의 같은 링크가 함께 쓴다(#312).
 *
 * 일정에 병원이 있으면 그 병원이 맞는지 먼저 묻는다(1m-12, #246). 없을 때만 병원 찾기로 간다. 기록 날짜는 오늘이
 * 아니라 그 일정의 날이다 — 어제 진료를 오늘 적어도 기록은 그 날에 남는다.
 */
internal fun NavHostController.openVisitRecord(
    cardId: String,
    cardTitle: String,
    visitedOn: LocalDate,
    clinic: String?,
    address: String? = null,
) {
    val on = visitedOn.toString()
    navigate(
        if (clinic.isNullOrBlank()) {
            HospitalPickDestination(cardId = cardId, cardTitle = cardTitle, visitedOn = on)
        } else {
            ClinicConfirmDestination(
                clinic = clinic,
                address = address,
                cardId = cardId,
                cardTitle = cardTitle,
                visitedOn = on,
            )
        },
    )
}
