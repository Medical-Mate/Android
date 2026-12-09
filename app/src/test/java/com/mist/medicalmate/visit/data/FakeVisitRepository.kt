package com.mist.medicalmate.visit.data

import com.mist.medicalmate.core.network.ApiResult
import java.io.IOException
import java.time.LocalDate

/**
 * 진료 기록 저장소 대역.
 *
 * 세 자리의 응답을 따로 정한다. 목록·상세·저장을 보는 화면이 각각이고, 한 화면을 시험할 때
 * 나머지 둘은 무엇이 오든 상관이 없다.
 *
 * 저장 요청은 [request]에 남긴다. 무엇을 보냈는지가 이 대역을 쓰는 시험의 관심사다.
 */
internal class FakeVisitRepository(
    private val list: ApiResult<List<VisitListItem>> = ApiResult.Success(emptyList()),
    private val detail: ApiResult<Visit> = ApiResult.Success(EMPTY_VISIT),
    private val saved: ApiResult<Visit> = ApiResult.Success(EMPTY_VISIT.copy(id = SAVED_ID)),
    /**
     * id마다 다른 상세.
     *
     * 1k가 이번 기록과 직전 기록을 함께 읽어서 둘이 달라야 한다. 여기 없는 id는 [detail]로
     * 떨어진다.
     */
    private val details: Map<Long, ApiResult<Visit>> = emptyMap(),
) : VisitRepository {
    var requestedId: Long? = null
    var createCount = 0
    var cardId: Long? = null
    var request: NewVisit? = null

    /** 지워 달라고 받은 id. 기록 삭제가 카드가 아니라 기록으로 나가는지 보는 데 쓴다. */
    val deletedIds = mutableListOf<String>()

    /** 지우지 못할 id. 일부만 실패하는 경우를 만든다. */
    var deleteFails: Set<String> = emptySet()

    /** 물어본 차례대로. 몇 번 불렀는지가 관심사인 시험이 있다. */
    val requestedIds = mutableListOf<Long>()

    override suspend fun visits(): ApiResult<List<VisitListItem>> = list

    /**
     * 한 카드에 쌓인 기록. 기본은 빈 목록이라 열어 본 기록 하나만 그려진다.
     *
     * 재방문 누적을 보는 시험에서만 채운다.
     */
    var cardVisits: ApiResult<List<VisitListItem>> = ApiResult.Success(emptyList())

    /** 모아 달라고 받은 카드 id. */
    var cardVisitsOf: Long? = null

    override suspend fun cardVisits(cardId: Long): ApiResult<List<VisitListItem>> {
        cardVisitsOf = cardId
        return cardVisits
    }

    override suspend fun visit(visitId: Long): ApiResult<Visit> {
        requestedId = visitId
        requestedIds += visitId
        return details[visitId] ?: detail
    }

    /** 저장이 거절되는 경우를 만든다. 확정하지 않은 카드에 서버가 400을 준다(#196). */
    var createFails: Boolean = false

    /** 서버가 받지 않은 경우. 연결이 끊긴 것([createFails])과 갈래가 다르다. */
    var createRejection: ApiResult.Rejected? = null

    override suspend fun create(cardId: Long, visit: NewVisit): ApiResult<Visit> {
        createCount += 1
        this.cardId = cardId
        request = visit
        return createRejection ?: if (createFails) OFFLINE else saved
    }

    var updatedId: Long? = null
    var updateCount = 0
    var updateFails = false

    override suspend fun update(visitId: Long, visit: NewVisit): ApiResult<Visit> {
        updatedId = visitId
        updateCount++
        request = visit
        return if (updateFails) OFFLINE else saved
    }

    override suspend fun delete(visitId: Long): ApiResult<Unit> {
        deletedIds += visitId.toString()
        return if (visitId.toString() in deleteFails) OFFLINE else ApiResult.Success(Unit)
    }

    /** 나눈 결과. 기본은 실패라 화면이 빈 네 줄로 열린다. */
    var classification: ApiResult<VisitClassification> = OFFLINE

    /** 나눠 달라고 받은 요청. labels를 돌려보내는지가 관심사다. */
    var classifyRequests = mutableListOf<Map<String, String>?>()

    override suspend fun classify(
        memo: String,
        visitedOn: LocalDate?,
        clinic: String?,
        labels: Map<String, String>?,
    ): ApiResult<VisitClassification> {
        classifyRequests += labels
        return classification
    }

    override suspend fun deleteAll(visitIds: Set<String>): Set<String> = visitIds
        .mapNotNull { id -> id.toLongOrNull()?.takeIf { delete(it) is ApiResult.Success }?.let { id } }
        .toSet()

    companion object {
        const val SAVED_ID = "77"

        val EMPTY_VISIT =
            Visit(
                id = "1",
                cardId = null,
                clinic = null,
                visitedOn = null,
                items = emptyList(),
                followUp = null,
                patientNotes = emptyList(),
                rawNote = null,
            )

        /** 연결이 없는 경우. 저장이 나가지 않았는지 보는 데 쓴다. */
        val OFFLINE = ApiResult.NetworkUnavailable(IOException("offline"))
    }
}
