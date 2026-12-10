package com.mist.medicalmate.core.designsystem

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
 * 다른 화면이 "이 자리를 보여 달라"며 열었을 때 그 자리가 보이게 내린다.
 *
 * 알림 화면의 `설정`이 내 정보의 알림 칸을, 진료 후 기록 알림이 일자 화면의 "이 날 기록"을 이렇게 연다(핸드오프
 * 가이드의 알림 행 동작). 위쪽 내용이 늦게 읽혀 높이가 바뀌면 그 자리가 다시 밀려나므로 [keys]가 바뀔 때마다 한 번 더
 * 내린다. 다른 화면에 다녀오면 그 뒤로는 내리지 않는다 — 사람이 옮겨 둔 자리를 되돌리면 안 된다.
 */
@Composable
internal fun rememberArrivalFocus(focus: Boolean, vararg keys: Any?): BringIntoViewRequester {
    val requester = remember { BringIntoViewRequester() }
    var settled by rememberSaveable { mutableStateOf(!focus) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { settled = true }
    LaunchedEffect(settled, *keys) {
        if (settled) return@LaunchedEffect
        withFrameNanos { }
        requester.bringIntoView()
    }
    return requester
}
