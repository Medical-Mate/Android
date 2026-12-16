package com.mist.medicalmate.visit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mist.medicalmate.R
import com.mist.medicalmate.core.designsystem.MedicalMateIcons
import com.mist.medicalmate.core.designsystem.MedicalMateScreenPreviews
import com.mist.medicalmate.core.designsystem.MedicalMateSize
import com.mist.medicalmate.core.designsystem.MedicalMateSpace
import com.mist.medicalmate.core.designsystem.MedicalMateTheme
import com.mist.medicalmate.core.designsystem.component.MedicalMateButton
import com.mist.medicalmate.core.designsystem.component.MedicalMateButtonSize
import com.mist.medicalmate.core.designsystem.component.MedicalMateButtonType
import com.mist.medicalmate.core.designsystem.component.MedicalMateEmptyState
import com.mist.medicalmate.core.designsystem.component.MedicalMateEmptyStateType
import com.mist.medicalmate.core.designsystem.component.MedicalMateFooter
import com.mist.medicalmate.core.designsystem.component.MedicalMateNavBar
import com.mist.medicalmate.core.designsystem.component.MedicalMateOptionRow
import com.mist.medicalmate.core.designsystem.component.MedicalMatePageTitle
import com.mist.medicalmate.core.designsystem.component.MedicalMateSearchField
import com.mist.medicalmate.core.designsystem.component.MedicalMateToast
import com.mist.medicalmate.core.designsystem.component.MedicalMateToastHost
import com.mist.medicalmate.core.designsystem.component.MedicalMateToastTone
import com.mist.medicalmate.core.designsystem.medicalMateBottomInset
import com.mist.medicalmate.core.voice.rememberVoiceScrollState
import com.mist.medicalmate.core.voice.voicePanelSpace
import kotlinx.coroutines.delay

/** 12월 전달본의 1m-B와 1m. 진료 전은 상단에서, 진료 후는 실패하거나 결과가 없을 때 병원 선택을 생략할 수 있다. */
@Composable
fun HospitalPickScreen(
    state: HospitalPickUiState,
    onQueryChange: (String) -> Unit,
    onHospitalClick: (Hospital) -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipClick: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val loading = rememberDelayedLoading(state.searching)
    val showToast = rememberFailureToast(state.failed)

    Box(modifier = modifier.fillMaxSize().background(MedicalMateTheme.colors.bgSurface)) {
        Column(Modifier.fillMaxSize()) {
            MedicalMateNavBar(
                title = stringResource(R.string.hospital_pick_title),
                onLeadingClick = onBackClick,
                actionLabel = if (state.canSkipBeforeVisit) stringResource(R.string.hospital_pick_skip) else null,
                onActionClick = onSkipClick.takeIf { state.canSkipBeforeVisit },
            )
            Column(Modifier.weight(1f).fillMaxWidth().padding(top = MedicalMateSize.contentTop)) {
                SearchHeader(state, onQueryChange)
                when {
                    loading && state.searching -> SearchLoading()
                    state.showSubmit -> SearchResults(state, onHospitalClick)
                    !state.searching -> SearchEmpty(state, onSkip = onSkipClick.takeIf { state.canSkipAfterVisit })
                }
            }
            if (state.showSubmit) SubmitFooter(state, hideSkip = showToast, onSkipClick, onSubmitClick)
        }
        val clearance =
            if (state.showSubmit) MedicalMateSize.controlLg + MedicalMateSpace.s16 else MedicalMateSpace.s16
        MedicalMateToastHost(
            value = clearance.takeIf { showToast },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) { bottom ->
            MedicalMateToast(
                message = stringResource(R.string.hospital_pick_partial),
                modifier = Modifier
                    .medicalMateBottomInset()
                    .padding(horizontal = MedicalMateSize.gutter, vertical = bottom),
                tone = MedicalMateToastTone.WARNING,
                actionLabel = stringResource(R.string.hospital_pick_retry),
                onActionClick = onRetry,
            )
        }
    }
}

/** 검색이 잠깐 걸리면 바로 띄우지 않고 [LOADING_DELAY_MS] 뒤에 로딩을 보인다. 빠른 응답에 깜빡이지 않게 한다. */
@Composable
private fun rememberDelayedLoading(searching: Boolean): Boolean {
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(searching) {
        loading = false
        if (searching) {
            delay(LOADING_DELAY_MS)
            loading = true
        }
    }
    return loading
}

/** 검색이 실패하면 [RETRY_TOAST_MS] 동안 다시 찾기 토스트를 띄운다. */
@Composable
private fun rememberFailureToast(failed: Boolean): Boolean {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(failed) {
        shown = failed
        if (failed) {
            delay(RETRY_TOAST_MS)
            shown = false
        }
    }
    return failed && shown
}

/** 결과가 없거나 못 찾았을 때. 남은 높이의 가운데에 선다. */
@Composable
private fun ColumnScope.SearchEmpty(state: HospitalPickUiState, onSkip: (() -> Unit)?) {
    Box(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(
            start = MedicalMateSize.gutter,
            end = MedicalMateSize.gutter,
            top = MedicalMateSpace.s20,
            bottom = MedicalMateSize.contentBottom,
        ),
        contentAlignment = Alignment.Center,
    ) {
        SearchEmptyState(state = state, onSkip = onSkip)
    }
}

/**
 * 하단 버튼. 진료 후에는 병원 없이 넘어가는 글자 버튼이 위에 선다.
 *
 * 토스트가 떠 있는 동안은 그 버튼 자리를 비워 둔다 — 토스트가 그 자리에 선다.
 */
@Composable
private fun SubmitFooter(
    state: HospitalPickUiState,
    hideSkip: Boolean,
    onSkipClick: () -> Unit,
    onSubmitClick: () -> Unit,
) {
    val submitLabel = when {
        state.purpose == HospitalPickPurpose.AFTER_VISIT -> R.string.hospital_pick_next
        state.canSkipBeforeVisit -> R.string.hospital_pick_submit_before
        else -> R.string.hospital_pick_submit
    }
    MedicalMateFooter(buttonSpacing = MedicalMateSpace.s12) {
        if (state.canSkipAfterVisit) {
            if (hideSkip) {
                Spacer(Modifier.height(MedicalMateSize.touchMin))
            } else {
                MedicalMateButton(
                    onClick = onSkipClick,
                    label = stringResource(R.string.hospital_pick_skip_record),
                    modifier = Modifier.fillMaxWidth(),
                    type = MedicalMateButtonType.TEXT,
                    size = MedicalMateButtonSize.M,
                )
            }
        }
        MedicalMateButton(
            onClick = onSubmitClick,
            label = stringResource(submitLabel),
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canSubmit,
        )
    }
}

@Composable
private fun SearchHeader(state: HospitalPickUiState, onQueryChange: (String) -> Unit) {
    val before = state.purpose.beforeVisit
    // 건너뛰라는 말은 건너뛰기가 있을 때만 적는다. 일정 추가에서 열면 그 버튼이 없다. 일정에는 주소가 남지 않아
    // (일정 응답에 자리가 없다) 주소를 등록한다는 설명도 쓰지 않고 비운다.
    val description = when {
        state.canSkipBeforeVisit -> R.string.hospital_pick_description_before
        state.purpose == HospitalPickPurpose.SCHEDULE -> null
        else -> R.string.hospital_pick_description
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = MedicalMateSize.gutter),
        verticalArrangement = Arrangement.spacedBy(MedicalMateSpace.s20),
    ) {
        // figma: 5309:14944 Page Title · Type=Question
        MedicalMatePageTitle(
            title = stringResource(
                if (before) R.string.hospital_pick_question_before else R.string.hospital_pick_question,
            ),
            description = description?.let { stringResource(it) },
        )
        MedicalMateSearchField(
            value = state.query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.hospital_pick_search_placeholder),
            clearContentDescription = stringResource(R.string.hospital_pick_search_clear),
        )
    }
}

@Composable
private fun SearchLoading() {
    Row(
        modifier = Modifier.padding(horizontal = MedicalMateSize.gutter, vertical = MedicalMateSpace.s20),
        horizontalArrangement = Arrangement.spacedBy(MedicalMateSpace.s12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(MedicalMateSize.iconLg))
        Text(
            text = stringResource(R.string.hospital_pick_result_searching),
            style = MedicalMateTheme.typography.bodyM,
            color = MedicalMateTheme.colors.fgSubtle,
        )
    }
}

@Composable
private fun SearchEmptyState(state: HospitalPickUiState, onSkip: (() -> Unit)?) {
    val before = state.purpose.beforeVisit
    val queried = state.query.isNotBlank() || state.failed
    val title = when {
        queried -> R.string.hospital_pick_no_matches_title
        before -> R.string.hospital_pick_before_empty_title
        else -> R.string.hospital_pick_after_empty_title
    }
    val description = when {
        queried -> R.string.hospital_pick_no_matches_description
        before -> R.string.hospital_pick_before_empty_description
        else -> R.string.hospital_pick_after_empty_description
    }
    MedicalMateEmptyState(
        type = MedicalMateEmptyStateType.NO_RESULT,
        title = stringResource(title),
        description = stringResource(description),
        icon = if (queried) null else MedicalMateIcons.LocationPin,
        actionLabel = if (onSkip != null) stringResource(R.string.hospital_pick_skip_record) else null,
        onActionClick = onSkip,
    )
}

@Composable
private fun SearchResults(state: HospitalPickUiState, onHospitalClick: (Hospital) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberVoiceScrollState())
            .voicePanelSpace(),
    ) {
        Text(
            text = if (state.truncated) {
                stringResource(R.string.hospital_pick_result_truncated, state.total, state.results.size)
            } else {
                stringResource(R.string.hospital_pick_result_count, state.results.size)
            },
            modifier = Modifier.padding(horizontal = MedicalMateSize.gutter, vertical = MedicalMateSpace.s20),
            style = MedicalMateTheme.typography.labelM,
            color = MedicalMateTheme.colors.fgSubtle,
        )
        Column(Modifier.selectableGroup()) {
            state.results.forEachIndexed { index, hospital ->
                MedicalMateOptionRow(
                    title = hospital.name,
                    meta = hospital.address,
                    selected = hospital == state.selected,
                    showDivider = index < state.results.lastIndex,
                    onClick = { onHospitalClick(hospital) },
                )
            }
        }
    }
}

private const val LOADING_DELAY_MS = 500L
private const val RETRY_TOAST_MS = 5_000L

/** Preview에서만 쓰는 결과. 실제 검색에는 주소가 있을 수 있다. */
private val previewHospitals =
    listOf(
        Hospital("서울OO병원 내과"),
        Hospital("서울OO병원 이비인후과"),
        Hospital("OO이비인후과의원"),
        Hospital("OO정형외과의원"),
    )

@MedicalMateScreenPreviews
@Composable
private fun HospitalPickScreenPreview() {
    MedicalMateTheme {
        HospitalPickScreen(
            state =
            HospitalPickUiState(
                query = "서울OO병원",
                results = previewHospitals,
                selected = previewHospitals.first(),
            ),
            onQueryChange = {},
            onHospitalClick = {},
            onSubmitClick = {},
            onBackClick = {},
        )
    }
}
