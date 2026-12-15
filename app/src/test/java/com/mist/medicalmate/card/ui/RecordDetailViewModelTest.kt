package com.mist.medicalmate.card.ui

import com.mist.medicalmate.calendar.data.Appointment
import com.mist.medicalmate.calendar.data.AppointmentEdit
import com.mist.medicalmate.calendar.data.AppointmentRepository
import com.mist.medicalmate.calendar.data.NewAppointment
import com.mist.medicalmate.core.designsystem.MedicalMateSeverity
import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.visit.data.FakeVisitRepository
import com.mist.medicalmate.visit.data.Visit
import com.mist.medicalmate.visit.data.VisitFollowUp
import com.mist.medicalmate.visit.data.VisitItem
import com.mist.medicalmate.visit.data.VisitListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class RecordDetailViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `처음에는 불러오는 중이다`() {
        assertEquals(RecordDetailUiState.Loading, viewModel().uiState.value)
    }

    @Test
    fun `숫자가 아닌 id는 서버를 부르지 않고 실패다`() {
        // 목록에서만 들어오는 경로라 지금은 나지 않는다. 지워진 기록의 링크가 이 자리다.
        val repository = FakeVisitRepository()
        val viewModel = viewModel(repository = repository)

        viewModel.load("card-없음")

        assertEquals(RecordDetailUiState.Failed, viewModel.uiState.value)
        assertNull(repository.requestedId)
    }

    @Test
    fun `불러오면 그 id로 읽는다`() {
        val repository = FakeVisitRepository()

        viewModel(repository = repository).load("77")

        assertEquals(77L, repository.requestedId)
    }

    @Test
    fun `진료에서 들은 것이 한 단계로 나온다`() {
        val detail = content(FULL).detail

        assertEquals("서울OO병원 내과", detail.title)
        // 시안 `1j-3`이 병원을 앞에, 날짜를 뒤에 둔다. 재방문이 쌓인 `1j-3-R`과 같은 차례다.
        assertEquals("서울OO병원 내과 · 09.12 진료", detail.clinicLine)
        assertEquals(RecordItem.Status.CONFIRMED, detail.status)

        val step = detail.steps.single() as RecordStep.Block
        assertEquals("09.12 · 진료 후 기록", step.at)
        assertEquals("진료 후 기록", step.title)
        assertEquals(listOf("소견", "검사", "약"), step.items.map { it.key })
        assertEquals(listOf("위염 초기", "혈액검사", "2주분"), step.items.map { it.value })
    }

    @Test
    fun `원문은 담지 않는다`() {
        // 시안의 진료 후 기록 단계에는 저장된 항목만 있다. 원문은 1q-1에서 확인하고 저장하는
        // 값이고, 기록 상세는 나중에 다시 읽는 자리다.
        val step = content(FULL).detail.steps.single() as RecordStep.Block

        assertNull(step.quote)
    }

    @Test
    fun `카드가 있으면 브리핑 카드 단계가 붙는다`() {
        val steps = content(FULL, card = CARD).detail.steps

        assertEquals(2, steps.size)
        val card = steps.last() as RecordStep.Block
        // 시점 줄은 작성일만이다. 들고 간 날은 바로 위 진료 후 기록 단계가 적는다.
        assertEquals("09.04 작성", card.at)
        assertEquals("브리핑 카드", card.title)
        assertEquals(listOf("부위", "기간", "양상"), card.items.map { it.key })
    }

    @Test
    fun `펼치면 나오는 것까지 카드 단계가 들고 있다`() {
        // 1j-3-X가 펼친 상태다. 접으면 앞 세 줄, 펴면 강도·알러지·질문까지 나온다.
        val card = content(FULL, card = CARD).detail.steps.last() as RecordStep.Block

        assertEquals(3, card.card?.collapsedItemCount)
        assertEquals(MedicalMateSeverity.LEVEL_3, card.card?.severity)
        assertEquals(listOf("페니실린"), card.card?.allergies)
        assertEquals(listOf("검사를 받아야 하나요?"), card.card?.questions)
    }

    @Test
    fun `카드를 못 읽어도 기록은 나온다`() {
        // 상세를 여는 사람이 보려는 것은 진료에서 들은 말이다. 준비물이 없다고 그것까지
        // 감출 이유가 없다.
        val steps = content(FULL).detail.steps

        assertEquals(1, steps.size)
        assertEquals("진료 후 기록", (steps.single() as RecordStep.Block).title)
    }

    @Test
    fun `그 카드로 잡힌 일정이 있으면 예정이 맨 위다`() {
        val steps = content(FULL, card = CARD, appointments = listOf(NEXT)).detail.steps

        assertEquals(3, steps.size)
        val pending = steps.first() as RecordStep.Pending
        assertEquals("09.26 예정", pending.at)
        assertEquals("다음 진료가 예약돼 있어요", pending.message)
        assertEquals("9월 26일 (토) 오전 10:30", pending.detail)
    }

    @Test
    fun `그 날 일정은 예정으로 세우지 않는다`() {
        // 서버의 "앞으로의 일정"이 오늘 것을 하루 종일 담는다(Backend#123). 진료한 날 상세를
        // 열면 그 진료 자체의 일정이 다음 진료로 섰다.
        val sameDay = NEXT.copy(on = LocalDate.of(2026, 9, 12))
        val steps = content(FULL, card = CARD, appointments = listOf(sameDay)).detail.steps

        assertTrue(steps.none { it is RecordStep.Pending })
    }

    @Test
    fun `잡아 둔 일정이 없으면 기록의 재방문 날짜가 예정이다`() {
        // 캘린더가 같은 값으로 점을 찍는다. 상세만 비어 있으면 달력과 상세가 다른 말을 한다.
        val withRevisit = FULL.copy(followUp = VisitFollowUp(date = LocalDate.of(2026, 9, 22), approximate = true))
        val pending = content(withRevisit).detail.steps.first() as RecordStep.Pending

        assertEquals("09.22 예정", pending.at)
        assertEquals("재방문 예정이에요", pending.message)
        assertEquals("9월 22일 (화) 전후", pending.detail)
    }

    @Test
    fun `첫 기록에서 열어도 예정은 최신 기록보다 뒤다`() {
        // 첫 진료(09.12) 뒤 재방문(09.26)을 다녀왔고 그 재방문에서 09.30이 잡혔다. 첫 기록을
        // 열면 09.26 일정이 첫 진료보다 뒤라 예정으로 섰다 — 이미 다녀온 날인데(#251).
        val revisitDay = NEXT.copy(id = 8, on = LocalDate.of(2026, 9, 26))
        val after = NEXT.copy(id = 9, on = LocalDate.of(2026, 9, 30))
        val steps = revisited(appointments = listOf(revisitDay, after), opened = "77").detail.steps

        assertEquals("09.30 예정", (steps.first() as RecordStep.Pending).at)
    }

    @Test
    fun `다른 카드의 일정은 끌어오지 않는다`() {
        val other = listOf(com.mist.medicalmate.calendar.data.AppointmentCard(id = 99, title = null))
        val steps = content(FULL, appointments = listOf(NEXT.copy(cards = other))).detail.steps

        assertTrue(steps.none { it is RecordStep.Pending })
    }

    @Test
    fun `카드 제목이 있으면 그것이 머리글이다`() {
        // 병원 이름보다 무엇 때문에 갔는지가 먼저 읽힌다.
        assertEquals("복부 통증 · 3주", content(FULL, card = CARD).detail.title)
    }

    @Test
    fun `모르는 축도 줄로 나온다`() {
        // 항목 이름이 닫힌 목록이 아니다. 아는 것만 그리면 환자가 적은 줄이 사라진다.
        val extra = VisitItem(axis = "referral", label = "referral", value = "큰 병원 가보래요")
        val step =
            content(FULL.copy(items = FULL.items + extra)).detail.steps.single { it is RecordStep.Block }
                as RecordStep.Block

        assertEquals("큰 병원 가보래요", step.items.last().value)
    }

    @Test
    fun `재방문 줄과 카드에서 세운 줄을 강조한다`() {
        val followUp = VisitItem(axis = "follow_up", label = "재방문", value = "2주 뒤")
        val onset = BriefCardItem(key = "시작", value = "3주 전", emphasized = true)
        val blocks =
            content(
                FULL.copy(items = FULL.items + followUp),
                card = CARD.copy(items = CARD.items + onset),
            ).detail.steps.filterIsInstance<RecordStep.Block>()

        assertEquals(listOf("재방문", "시작"), blocks.flatMap { it.items }.filter { it.emphasized }.map { it.key })
    }

    @Test
    fun `원문이 없으면 인용을 넣지 않는다`() {
        val step = content(FULL.copy(rawNote = null)).detail.steps.single() as RecordStep.Block

        assertNull(step.quote)
    }

    @Test
    fun `날짜가 없으면 병원만 적는다`() {
        val detail = content(FULL.copy(visitedOn = null)).detail

        assertEquals("서울OO병원 내과", detail.clinicLine)
        // 날짜 자리가 통째로 빠진다. 전에는 빈 자리에 가운뎃점만 남아 " · 진료 후 기록"이었다.
        assertEquals("진료 후 기록", (detail.steps.single() as RecordStep.Block).at)
    }

    @Test
    fun `재방문이 쌓이면 한 화면에 모두 선다`() {
        // 카드 하나에 기록 하나였던 것이 풀렸다(Backend#119). 다시 간 진료는 같은 문답에
        // 이어 붙고 상세가 그 흐름을 한 줄로 보여준다(1j-3-R).
        val detail = revisited().detail

        assertEquals("진료 2회", detail.badge)
        assertEquals("서울OO병원 내과 · 09.12 초진 · 09.26 재방문", detail.clinicLine)

        val records = detail.steps.filterIsInstance<RecordStep.Block>()
        assertEquals(listOf("09.26 · 진료 후 기록 · 재방문", "09.12 · 진료 후 기록 · 초진"), records.map { it.at })
        assertEquals(listOf("약을 바꿨어요", "위염 초기"), records.map { it.items.first().value })
    }

    @Test
    fun `기록을 카드 번호로 거르지 않는다`() {
        // 재방문 전에 카드를 고치면 두 기록이 서로 다른 카드 행에 붙는다. 목록의 cardId는
        // 최신 버전이라 묶을 열쇠가 못 된다(Backend#121).
        val repository = revisitedRepository()

        viewModel(repository = repository).load("78")

        assertEquals(3L, repository.cardVisitsOf)
    }

    @Test
    fun `한 번만 다녀왔으면 횟수를 적지 않는다`() {
        val detail = content(FULL).detail

        assertNull(detail.badge)
        assertEquals("09.12 · 진료 후 기록", (detail.steps.single() as RecordStep.Block).at)
    }

    @Test
    fun `모으지 못하면 열어 본 기록만 그린다`() {
        // 지금까지 하던 것과 같다. 한 경로가 막혔다고 이미 읽은 기록까지 못 보게 할 이유가 없다.
        val repository = revisitedRepository()
        repository.cardVisits = FakeVisitRepository.OFFLINE
        val viewModel = viewModel(repository = repository)

        viewModel.load("77")

        val detail = (viewModel.uiState.value as RecordDetailUiState.Content).detail
        assertNull(detail.badge)
        assertEquals(1, detail.steps.size)
    }

    @Test
    fun `읽지 못한 재방문은 빼고 그린다`() {
        // 한 건 때문에 화면 전체를 실패로 두면 이미 읽은 기록까지 못 보게 된다.
        val repository = revisitedRepository(second = FakeVisitRepository.OFFLINE)
        val viewModel = viewModel(repository = repository)

        viewModel.load("77")

        val detail = (viewModel.uiState.value as RecordDetailUiState.Content).detail
        assertNull(detail.badge)
        assertEquals("09.12 · 진료 후 기록", (detail.steps.single() as RecordStep.Block).at)
    }

    @Test
    fun `읽지 못하면 실패다`() {
        val viewModel = viewModel(repository = FakeVisitRepository(detail = FakeVisitRepository.OFFLINE))

        viewModel.load("77")

        assertEquals(RecordDetailUiState.Failed, viewModel.uiState.value)
    }

    @Test
    fun `펼침은 자리마다 따로 켜고 끈다`() {
        val viewModel = viewModel()
        viewModel.load("77")

        viewModel.onExpandToggle(2)
        assertEquals(setOf(2), viewModel.expandedSteps.value)

        viewModel.onExpandToggle(0)
        assertEquals(setOf(0, 2), viewModel.expandedSteps.value)

        viewModel.onExpandToggle(2)
        assertEquals(setOf(0), viewModel.expandedSteps.value)
    }

    @Test
    fun `다른 건을 열면 펼친 것이 접힌다`() {
        val viewModel = viewModel()
        viewModel.load("77")
        viewModel.onExpandToggle(2)

        viewModel.load("78")

        assertEquals(emptySet<Int>(), viewModel.expandedSteps.value)
    }

    @Test
    fun `다시 불러와도 같은 기록이 나온다`() {
        val viewModel = viewModel()

        viewModel.load("77")
        val first = viewModel.uiState.value
        viewModel.load("77")

        assertEquals(first, viewModel.uiState.value)
    }

    private fun viewModel(
        repository: FakeVisitRepository? = null,
        visit: Visit? = null,
        card: BriefCard? = null,
        appointments: List<Appointment> = emptyList(),
    ) = RecordDetailViewModel(
        repository ?: FakeVisitRepository(detail = visit?.let { ApiResult.Success(it) } ?: ApiResult.Success(FULL)),
        // 카드가 없는 시험이 대부분이다. 없으면 카드 단계가 빠지고 나머지는 그대로다.
        FakeCardRepository(result = card?.let { ApiResult.Success(it) } ?: FakeVisitRepository.OFFLINE),
        FakeUpcomingRepository(appointments),
    )

    /** 두 번 다녀온 카드. 상세는 최신([SECOND])을 연 것으로 둔다. */
    private fun revisited(
        appointments: List<Appointment> = emptyList(),
        opened: String = "78",
    ): RecordDetailUiState.Content {
        val viewModel = viewModel(repository = revisitedRepository(), appointments = appointments)
        viewModel.load(opened)
        return viewModel.uiState.value as RecordDetailUiState.Content
    }

    private fun revisitedRepository(second: ApiResult<Visit> = ApiResult.Success(SECOND)) =
        FakeVisitRepository(detail = ApiResult.Success(FULL), details = mapOf(78L to second)).apply {
            cardVisits = ApiResult.Success(listOf(SECOND.toSummary(), FULL.toSummary()))
        }

    private fun content(
        visit: Visit,
        card: BriefCard? = null,
        appointments: List<Appointment> = emptyList(),
    ): RecordDetailUiState.Content {
        val viewModel = viewModel(visit = visit, card = card, appointments = appointments)
        viewModel.load("77")
        return viewModel.uiState.value as RecordDetailUiState.Content
    }

    private companion object {
        /** 그 진료를 준비한 카드. */
        val CARD =
            BriefCard(
                id = "3",
                title = "복부 통증 · 3주",
                patientLine = "김OO · 32세 여",
                items =
                listOf(
                    BriefCardItem(key = "부위", value = "복부"),
                    BriefCardItem(key = "기간", value = "3주 전 시작"),
                    BriefCardItem(key = "양상", value = "식후 쓰림"),
                ),
                severity = MedicalMateSeverity.LEVEL_3,
                allergies = listOf("페니실린"),
                questions = listOf("검사를 받아야 하나요?"),
                writtenOn = LocalDate.of(2026, 9, 4),
            )

        /** 그 카드로 잡힌 재방문. */
        val NEXT =
            Appointment(
                id = 9,
                title = "서울OO병원 내과",
                on = java.time.LocalDate.of(2026, 9, 26),
                time = java.time.LocalTime.of(10, 30),
                status = com.mist.medicalmate.calendar.data.AppointmentStatus.SCHEDULED,
                cards =
                listOf(
                    com.mist.medicalmate.calendar.data.AppointmentCard(id = 3, title = "복부 통증 · 3주"),
                ),
            )

        /** 같은 카드로 두 주 뒤에 다시 간 진료. */
        val SECOND =
            Visit(
                id = "78",
                cardId = 3,
                clinic = "서울OO병원 내과",
                visitedOn = LocalDate.of(2026, 9, 26),
                items = listOf(VisitItem(axis = "findings", label = "소견", value = "약을 바꿨어요")),
                followUp = null,
                patientNotes = emptyList(),
                rawNote = null,
            )

        val FULL =
            Visit(
                id = "77",
                cardId = 3,
                clinic = "서울OO병원 내과",
                visitedOn = LocalDate.of(2026, 9, 12),
                items =
                listOf(
                    VisitItem(axis = "findings", label = "소견", value = "위염 초기"),
                    VisitItem(axis = "tests", label = "검사", value = "혈액검사"),
                    VisitItem(axis = "medication_instructions", label = "약", value = "2주분"),
                ),
                followUp = null,
                patientNotes = emptyList(),
                rawNote = "배가 아파서 갔더니 위염이래요",
            )
    }
}

/** 상세를 모아 주는 목록의 줄로. 그 목록에는 축이 없어서 상세를 따로 읽는다. */
private fun Visit.toSummary() = VisitListItem(
    id = id,
    cardId = cardId,
    cardTitle = "복부 통증 · 3주",
    clinic = clinic,
    visitedOn = requireNotNull(visitedOn),
)

/** 앞으로의 일정만 돌려주는 대역. 예정 단계가 붙는지를 본다. */
private class FakeUpcomingRepository(private val list: List<Appointment>) : AppointmentRepository {
    override suspend fun month(month: java.time.YearMonth) = ApiResult.Success(list)

    override suspend fun day(date: LocalDate) = ApiResult.Success(list)

    override suspend fun upcoming() = ApiResult.Success(list)

    override suspend fun create(appointment: NewAppointment) = ApiResult.Success(list.first())

    override suspend fun update(id: Long, edit: AppointmentEdit) = ApiResult.Success(list.first())

    override suspend fun delete(id: Long): ApiResult<Unit> = ApiResult.Success(Unit)
}
