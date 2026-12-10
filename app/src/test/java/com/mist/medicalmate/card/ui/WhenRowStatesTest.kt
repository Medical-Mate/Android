package com.mist.medicalmate.card.ui

import com.mist.medicalmate.core.designsystem.component.MedicalMateWhenRowState.CURRENT
import com.mist.medicalmate.core.designsystem.component.MedicalMateWhenRowState.DEFAULT
import com.mist.medicalmate.core.designsystem.component.MedicalMateWhenRowState.PAST
import com.mist.medicalmate.core.designsystem.component.MedicalMateWhenRowState.UPCOMING
import org.junit.Assert.assertEquals
import org.junit.Test

/** 기록 상세 시점 줄의 상태. 시안 1j-3 · 1j-3-R의 `When Row` 인스턴스와 맞춘다. */
class WhenRowStatesTest {
    @Test
    fun `진료 후 기록이 하나면 지난 일과 예정만 있다`() {
        val steps = listOf(pending("09.26 예정"), visit("09.12"), card("09.04"))

        assertEquals(listOf(UPCOMING, DEFAULT, DEFAULT), whenRowStates(steps))
    }

    @Test
    fun `재방문이 쌓이면 최신 기록이 지금이고 이전 방문은 지난 방문이다`() {
        val steps = listOf(visit("09.26"), visit("09.12"), card("09.04"))

        assertEquals(listOf(CURRENT, PAST, DEFAULT), whenRowStates(steps))
    }

    @Test
    fun `내용이 같은 기록도 위치로 가른다`() {
        val steps = listOf(pending("10.10 예정"), visit("09.12"), visit("09.12"), visit("09.12"))

        assertEquals(listOf(UPCOMING, CURRENT, PAST, PAST), whenRowStates(steps))
    }

    @Test
    fun `재방문 누적 픽스처는 시안과 같은 차례로 칠한다`() {
        val states = whenRowStates(recordDetailFixtures.getValue("card-4").steps)

        assertEquals(listOf(CURRENT, PAST, DEFAULT), states.filter { it != UPCOMING })
    }

    private fun visit(at: String) = RecordStep.Block(at = at, title = "진료 후 기록", items = emptyList())

    private fun card(at: String) = RecordStep.Block(
        at = at,
        title = "브리핑 카드",
        items = emptyList(),
        card = RecordStepCard(collapsedItemCount = 0),
    )

    private fun pending(at: String) = RecordStep.Pending(at = at, message = "다음 진료가 예약돼 있어요")
}
