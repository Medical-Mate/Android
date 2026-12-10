package com.mist.medicalmate.profile.ui

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * 알림 화면의 `설정`으로 들어왔을 때 알림 칸이 보이게 내린다.
 *
 * 위의 건강 정보가 읽히면 높이가 바뀌어 알림 칸이 다시 밀려나므로 그때도 한 번 더 내린다. 다른 화면에 다녀오면(1s-2 ·
 * 1s-3) 그 뒤로는 내리지 않는다 — 사람이 옮겨 둔 자리를 되돌리면 안 된다.
 */
@Composable
internal fun rememberReminderFocus(focus: Boolean, health: Any?): BringIntoViewRequester {
    val requester = remember { BringIntoViewRequester() }
    var settled by rememberSaveable { mutableStateOf(!focus) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { settled = true }
    LaunchedEffect(health, settled) {
        if (settled) return@LaunchedEffect
        withFrameNanos { }
        requester.bringIntoView()
    }
    return requester
}
