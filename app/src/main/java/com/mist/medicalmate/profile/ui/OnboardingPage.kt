package com.mist.medicalmate.profile.ui

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.mist.medicalmate.R

/** 12월 전달본의 온보딩 V2-00~03. 각 장은 문구를 가지고 앱 미리보기는 [OnboardingPreview]가 그린다. */
@Keep
enum class OnboardingPage(@StringRes val title: Int, @StringRes val description: Int) {
    PREPARE(
        title = R.string.onboarding_prepare_title,
        description = R.string.onboarding_prepare_description,
    ),
    POINT(
        title = R.string.onboarding_point_title,
        description = R.string.onboarding_point_description,
    ),
    CARD(
        title = R.string.onboarding_card_title,
        description = R.string.onboarding_card_description,
    ),
    FOLLOW(
        title = R.string.onboarding_follow_title,
        description = R.string.onboarding_follow_description,
    ),
    ;

    /** 진행 표시의 현재 단계. 1부터 센다. */
    val step: Int get() = ordinal + 1

    val isLast: Boolean get() = this == entries.last()

    /** 하단 버튼. 마지막 장만 시작하기다. */
    @get:StringRes
    val ctaLabel: Int get() = if (isLast) R.string.onboarding_start else R.string.onboarding_next

    companion object {
        val total: Int = entries.size
    }
}
