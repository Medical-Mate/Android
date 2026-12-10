package com.mist.medicalmate.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeEntryMotionTest {
    @Test
    fun `불러오는 동안은 헤더가 나타나기 전에서 멈춘다`() {
        assertEquals(100L, homeEntryContentElapsed(sinceEntry = 100, loadedAt = null))
        assertEquals(150L, homeEntryContentElapsed(sinceEntry = 2_000, loadedAt = null))
    }

    @Test
    fun `멈추기 전에 불러오면 시안 시간 그대로 간다`() {
        assertEquals(800L, homeEntryContentElapsed(sinceEntry = 800, loadedAt = 100))
        assertEquals(1_550L, homeEntryContentElapsed(sinceEntry = 1_550, loadedAt = 100))
    }

    @Test
    fun `늦게 불러오면 멈춘 자리부터 원래 속도로 이어 간다`() {
        // 3초에 불러왔다. 그 순간 150에 있고, 그 뒤로 흐른 만큼 나아간다.
        assertEquals(150L, homeEntryContentElapsed(sinceEntry = 3_000, loadedAt = 3_000))
        assertEquals(650L, homeEntryContentElapsed(sinceEntry = 3_500, loadedAt = 3_000))
        // 끝은 불러온 뒤 1.4초다.
        assertEquals(1_550L, homeEntryContentElapsed(sinceEntry = 4_400, loadedAt = 3_000))
        assertEquals(1_550L, homeEntryContentElapsed(sinceEntry = 9_000, loadedAt = 3_000))
    }
}
