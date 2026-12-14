package com.mist.medicalmate.home.ui

import com.mist.medicalmate.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/** "다음 진료 언제야"의 답(1n-1-M3 `Mate Card` `답`). */
class HomeNextVisitVoiceTest {
    @Test
    fun `병원과 시각이 있는 재진은 시안 그대로 답한다`() {
        val reply =
            nextVisitReply(
                HomeSchedule(
                    id = "a",
                    date = LocalDate.of(2026, 9, 25),
                    time = LocalTime.of(10, 30),
                    clinic = "서울OO병원",
                    department = "내과",
                    followUp = true,
                ),
            )

        assertEquals(R.string.voice_home_next_visit_at_follow_up, reply.message)
        assertEquals(listOf("9월 25일 (금) 오전 10:30", "서울OO병원 내과"), reply.args)
        assertTrue(reply.answer)
    }

    @Test
    fun `병원도 시각도 없는 초진은 날짜만 적는다`() {
        val reply =
            nextVisitReply(
                HomeSchedule(
                    id = "a",
                    date = LocalDate.of(2026, 10, 20),
                    time = null,
                    clinic = null,
                    department = null,
                ),
            )

        assertEquals(R.string.voice_home_next_visit_first, reply.message)
        assertEquals(listOf("10월 20일 (화)"), reply.args)
        assertTrue(reply.answer)
    }
}
