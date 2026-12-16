package com.mist.medicalmate.card.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import com.mist.medicalmate.core.designsystem.component.MedicalMateTab
import com.mist.medicalmate.core.designsystem.screenDestination
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

/** 와이어프레임 1j. 하단 탭의 기록이다. */
@Serializable
internal data object RecordDestination

internal fun NavGraphBuilder.recordDestination(
    onItemClick: (String) -> Unit,
    onStartIntakeClick: () -> Unit,
    onTabSelect: (MedicalMateTab) -> Unit,
) {
    screenDestination<RecordDestination> {
        RecordRoute(
            onItemClick = onItemClick,
            onStartIntakeClick = onStartIntakeClick,
            onTabSelect = onTabSelect,
        )
    }
}

@Composable
private fun RecordRoute(
    onItemClick: (String) -> Unit,
    onStartIntakeClick: () -> Unit,
    onTabSelect: (MedicalMateTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecordViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteToast by remember { mutableIntStateOf(0) }
    LaunchedEffect(deleteToast) {
        if (deleteToast > 0) {
            delay(3_000L)
            deleteToast = 0
        }
    }

    LaunchedEffect(Unit) { viewModel.load() }
    // 말로 기록을 찾아 연다(#324).
    RecordVoiceTarget(uiState = viewModel.uiState, onOpen = { item -> onItemClick(item.id) })

    RecordScreen(
        state = state,
        callbacks =
        RecordCallbacks(
            onItemClick = { item -> onItemClick(item.id) },
            onStartIntakeClick = onStartIntakeClick,
            onRetryClick = viewModel::load,
            onTabSelect = onTabSelect,
            onEditStart = viewModel::onEditStart,
            onEditCancel = viewModel::onEditCancel,
            onSelectChange = viewModel::onSelectChange,
            onDeleteClick = viewModel::onDeleteClick,
            onDeleteConfirm = { viewModel.onDeleteConfirm { deleteToast++ } },
            onDeleteDismiss = viewModel::onDeleteDismiss,
        ),
        modifier = modifier,
        showDeletedToast = deleteToast > 0,
    )
}
