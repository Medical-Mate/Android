package com.mist.medicalmate.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.mist.medicalmate.auth.ui.LoginDestination
import com.mist.medicalmate.calendar.ui.CalendarDayDestination
import com.mist.medicalmate.calendar.ui.CalendarDestination
import com.mist.medicalmate.card.ui.BriefCardDestination
import com.mist.medicalmate.card.ui.RecordDestination
import com.mist.medicalmate.core.designsystem.FigmaEaseInAndOut
import com.mist.medicalmate.home.ui.HomeDestination
import com.mist.medicalmate.notification.ui.NotificationDestination
import com.mist.medicalmate.profile.ui.OnboardingIntroDestination
import com.mist.medicalmate.profile.ui.ProfileCompleteDestination
import com.mist.medicalmate.profile.ui.ProfileSetupDestination
import com.mist.medicalmate.visit.ui.ClinicConfirmDestination
import com.mist.medicalmate.visit.ui.HospitalPickDestination
import com.mist.medicalmate.visit.ui.VisitNoteDestination

/**
 * 화면 전환. Figma 프로토타입의 `DISSOLVE`다(2026-12-15, 사용자 결정). 전에는 가로로 밀었다(#214).
 *
 * 새 화면이 아래 화면 위에서 나타난다. 아래 화면은 다 덮일 때까지 그대로 둔다 — 둘을 함께 옅게 하면 사이로 바탕이
 * 비쳐 번쩍인다. 돌아갈 때는 뒤집어서, 위 화면이 옅어지며 아래 화면이 드러난다.
 *
 * 길이는 0.22초 `EASE_IN_AND_OUT`이고, 프로토타입이 다른 값을 적은 이동만 따로 둔다([dissolve]). 프로토타입에 값이
 * 없는 이동도 0.22초로 맞춘다 — 이동마다 다르면 고장 난 것으로 보인다.
 *
 * **바로 넘기는 이동이 있다**([instant]). 탭끼리, 병원 찾기 → 브리핑 카드(1m-B), 병원 확인 · 찾기 → 메모(1m-12 · 1m →
 * 1p)다. 프로토타입이 전환을 두지 않았다.
 *
 * 가장자리를 쓸어 돌아가는 것도 같은 전환을 쓴다. 쓸어내는 만큼만 진행되고, 놓으면 남은 만큼이 이어서 돈다.
 */
internal object MedicalMateNavTransitions {
    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (instant()) EnterTransition.None else fadeIn(dissolve())
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (instant()) ExitTransition.None else ExitTransition.KeepUntilTransitionsFinished
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = { EnterTransition.None }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (instant()) ExitTransition.None else fadeOut(dissolve())
    }

    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        popEnter()
    }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        popExit()
    }

    /** 프로토타입이 전환 없이 바로 넘기는 이동인지. 탭끼리와, 병원을 고르고 나가는 길이다. */
    private fun AnimatedContentTransitionScope<NavBackStackEntry>.instant(): Boolean {
        val ends = listOf(initialState.destination, targetState.destination)
        fun has(match: (NavDestination) -> Boolean) = ends.any(match)
        val note = has { it.hasRoute(VisitNoteDestination::class) }
        val pick = has { it.hasRoute(HospitalPickDestination::class) }
        val confirm = has { it.hasRoute(ClinicConfirmDestination::class) }
        val card = has { it.hasRoute(BriefCardDestination::class) }
        return ends.all { it.isTab() } || (pick && (card || note || confirm)) || (confirm && note)
    }

    private fun NavDestination.isTab(): Boolean = hasRoute(HomeDestination::class) ||
        hasRoute(CalendarDestination::class) ||
        hasRoute(RecordDestination::class)

    /** 두 화면 사이의 전환 길이와 곡선. 돌아올 때도 갈 때와 같다(프로토타입의 `BACK`은 온 길을 되감는다). */
    private fun AnimatedContentTransitionScope<NavBackStackEntry>.dissolve(): FiniteAnimationSpec<Float> {
        val ends = listOf(initialState.destination, targetState.destination)
        fun has(match: (NavDestination) -> Boolean) = ends.any(match)
        val onboarding = has { it.hasRoute(OnboardingIntroDestination::class) }
        val complete = has { it.hasRoute(ProfileCompleteDestination::class) }
        return when {
            onboarding &&
                has {
                    it.hasRoute(LoginDestination::class)
                } -> tween(ENTRY_MILLIS, easing = FigmaEaseInAndOut)
            complete && has { it.hasRoute(HomeDestination::class) } -> tween(ENTRY_MILLIS, easing = FigmaEaseInAndOut)
            has { it.hasRoute(ProfileSetupDestination::class) } && (onboarding || complete) ->
                tween(SETUP_MILLIS, easing = FigmaEaseInAndOut)
            has { it.hasRoute(NotificationDestination::class) } && has { it.hasRoute(CalendarDayDestination::class) } ->
                tween(NOTIFICATION_MILLIS, easing = EaseOut)
            else -> tween(DEFAULT_MILLIS, easing = FigmaEaseInAndOut)
        }
    }

    private const val DEFAULT_MILLIS = 220

    /** 로그인 → 온보딩, 신상정보 완료 → 홈. */
    private const val ENTRY_MILLIS = 350

    /** 온보딩 → 신상정보 → 완료. 신상정보 단계끼리도 같은 길이다. */
    private const val SETUP_MILLIS = 280

    /** 알림 → 일자 화면. */
    private const val NOTIFICATION_MILLIS = 200
}
