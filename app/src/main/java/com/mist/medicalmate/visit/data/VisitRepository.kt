package com.mist.medicalmate.visit.data

import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.core.network.apiCall
import com.mist.medicalmate.core.network.map
import com.mist.medicalmate.core.ondevice.OnDeviceBundle
import com.mist.medicalmate.core.ondevice.OnDeviceExtractor
import com.mist.medicalmate.core.ondevice.OnDeviceResult
import com.mist.medicalmate.core.ondevice.wireName
import jakarta.inject.Inject
import kotlinx.serialization.json.Json
import java.time.LocalDate

/** 진료 후 기록 읽고 쓰기. */
interface VisitRepository {
    suspend fun visits(): ApiResult<List<VisitListItem>>

    suspend fun visit(visitId: Long): ApiResult<Visit>

    /**
     * 한 카드의 기록 전부. 최근 진료일 순이다.
     *
     * **[visits]를 `cardId`로 거르면 안 된다.** 재방문 전에 카드를 고치면 기록들이 서로 다른
     * 카드 행에 붙고, 목록이 주는 `cardId`는 최신 버전이라 묶을 열쇠로 쓸 수 없다.
     */
    suspend fun cardVisits(cardId: Long): ApiResult<List<VisitListItem>>

    /**
     * 진료 후 기록을 남긴다.
     *
     * @param cardId 확정한 카드여야 한다. 같은 카드에도 방문별로 새 기록을 만든다.
     */
    suspend fun create(cardId: Long, visit: NewVisit): ApiResult<Visit>

    suspend fun update(visitId: Long, visit: NewVisit): ApiResult<Visit>

    /** 기록 하나를 지운다. 카드는 남는다. */
    suspend fun delete(visitId: Long): ApiResult<Unit>

    /**
     * 여러 건을 지우고 **실제로 지워진 id만** 돌려준다.
     *
     * 한 번에 지우는 API가 없어서 한 건씩 부른다. 일부가 실패해도 나머지는 계속 지운다.
     * 하나 실패했다고 멈추면 이미 지운 것과 화면이 어긋나고, 다시 누르면 지운 것을 또
     * 부르게 된다.
     */
    suspend fun deleteAll(visitIds: Set<String>): Set<String>

    /**
     * 적어 둔 메모를 항목으로 나눈다. 저장하지 않는다.
     *
     * 휴대폰에서 정리하기를 켜 두었고 모델이 있으면 폰이 라벨을 붙인다(#289). 아니면 서버가
     * 나눈다. 부르는 쪽은 어느 쪽이었는지 몰라도 된다.
     *
     * @param labels 직전 결과의 분류. 있으면 함께 보낸다. 안 보내면 AI 모델을 다시 부른다.
     */
    suspend fun classify(
        memo: String,
        visitedOn: LocalDate?,
        clinic: String?,
        labels: Map<String, String>?,
    ): ApiResult<VisitClassification>
}

/**
 * 남길 기록.
 *
 * 모두 선택이다. [rawNote]만 적어도 저장된다. 병원을 막 나온 사람에게 필수 입력을 요구하면
 * 아무것도 안 남는다.
 */
data class NewVisit(
    val clinicName: String? = null,
    val visitedOn: LocalDate? = null,
    /** 적은 항목. 축 id와 값만 보낸다. 상태와 출처는 서버가 정한다. */
    val items: List<NewVisitItem> = emptyList(),
    val followUp: VisitFollowUp? = null,
    /** 어느 항목에도 들어가지 않은 문장. */
    val patientNotes: List<String> = emptyList(),
    val rawNote: String? = null,
)

data class NewVisitItem(val axis: String, val value: String)

/**
 * 기록 저장소.
 *
 * **메모 분류는 두 길이다.** 폰 모델이 있으면 세 번에 나눠 한다(AI `api-postvisit.md`).
 * 1. 서버가 모델 없이 문장만 나눈다(`classify: false`). 폰이 문장을 나누지 않는다 — 폰과 서버가
 *    같은 번호를 가리켜야 서버가 라벨로 카드를 조립한다.
 * 2. 폰이 문장마다 라벨을 붙인다. 메모 원문이 외부 AI 업체로 가지 않는다.
 * 3. 라벨을 서버에 보내 조립한다. 모델을 부르지 않는다.
 *
 * **어디서 막혀도 서버 분류로 넘어간다.** 모델이 아직 없거나 엔진이 실패하거나, 1과 3 사이에
 * 서버의 문장 분리 규칙이 바뀌어 409가 와도 그렇다. 폰에서 못 했다고 메모를 못 나누면 안 된다.
 * 지금까지 앱이 쓰던 길이 그 서버 분류이고 그대로 남는다.
 */
internal class DefaultVisitRepository
@Inject
constructor(
    private val api: VisitApi,
    private val json: Json,
    private val onDevice: OnDeviceExtractor,
) : VisitRepository {
    override suspend fun visits(): ApiResult<List<VisitListItem>> =
        apiCall(json) { api.visits() }.map { list -> list.map { it.toListItem() } }

    override suspend fun visit(visitId: Long): ApiResult<Visit> =
        apiCall(json) { api.visit(visitId) }.map { it.toVisit() }

    override suspend fun cardVisits(cardId: Long): ApiResult<List<VisitListItem>> =
        apiCall(json) { api.cardVisits(cardId) }.map { list -> list.map { it.toListItem() } }

    override suspend fun create(cardId: Long, visit: NewVisit): ApiResult<Visit> = apiCall(json) {
        api.create(
            cardId,
            CreateVisitRequest(
                clinicName = visit.clinicName,
                visitedOn = visit.visitedOn?.toString(),
                axes = visit.toAxes(),
                followUp =
                visit.followUp?.let {
                    FollowUpRequest(
                        date = it.date.toString(),
                        text = it.text,
                        approximate = it.approximate,
                    )
                },
                patientNotes = visit.patientNotes,
                rawNote = visit.rawNote,
            ),
        )
    }.map { it.toVisit() }

    override suspend fun update(visitId: Long, visit: NewVisit): ApiResult<Visit> =
        apiCall(json) { api.update(visitId, UpdateVisitRequest(axes = visit.toAxes())) }.map { it.toVisit() }

    private fun NewVisit.toAxes(): List<VisitAxisRequest> = items.map { item ->
        // 재방문 줄의 날짜는 구조화된 followUp 값으로 다룬다.
        val value = if (item.axis == AXIS_FOLLOW_UP) item.value.withoutRevisitNote(followUp) else item.value
        VisitAxisRequest(axis = item.axis, value = value)
    }

    override suspend fun delete(visitId: Long): ApiResult<Unit> = apiCall(json) { api.delete(visitId) }

    override suspend fun deleteAll(visitIds: Set<String>): Set<String> = visitIds
        .mapNotNull { id -> id.toLongOrNull()?.takeIf { delete(it) is ApiResult.Success }?.let { id } }
        .toSet()

    override suspend fun classify(
        memo: String,
        visitedOn: LocalDate?,
        clinic: String?,
        labels: Map<String, String>?,
    ): ApiResult<VisitClassification> {
        // 직전 결과의 라벨이 있으면 다시 나눌 것이 없다. 서버가 그 라벨로 조립만 한다.
        if (labels.isNullOrEmpty() && onDevice.available()) {
            classifyOnDevice(ClassifyMemoRequest(memo, visitedOn?.toString(), clinic))?.let { return it }
        }
        return apiCall(json) {
            api.classify(
                ClassifyMemoRequest(
                    memo = memo,
                    visitedOn = visitedOn?.toString(),
                    clinicName = clinic,
                    labels = labels?.takeIf { it.isNotEmpty() },
                ),
            )
        }.map { it.toClassification() }
    }

    /** 폰이 라벨을 붙인다. 어느 단계든 막히면 null이고 서버 분류로 넘어간다. */
    private suspend fun classifyOnDevice(base: ClassifyMemoRequest): ApiResult<VisitClassification>? {
        val split = apiCall(json) { api.classify(base.copy(classify = false)) }
        val sentences = (split as? ApiResult.Success)?.value ?: return null
        // 나눌 문장이 없으면 폰이 붙일 라벨도 없다. 서버가 돌려준 빈 결과가 답이다.
        return if (sentences.sentences.isEmpty()) {
            ApiResult.Success(sentences.toClassification())
        } else {
            assembleWithPhoneLabels(base, sentences)
        }
    }

    /** 폰이 붙인 라벨을 보내 서버가 조립하게 한다. 폰이 못 붙였거나 서버가 거절하면 null이다. */
    private suspend fun assembleWithPhoneLabels(
        base: ClassifyMemoRequest,
        split: ClassifyMemoResponse,
    ): ApiResult<VisitClassification>? {
        val labeled = onDevice.labelMemo(split.sentences) as? OnDeviceResult.Success ?: return null
        val assembled =
            apiCall(json) {
                api.classify(
                    base.copy(
                        labels = labeled.value.entries.associate { (index, label) ->
                            index.toString() to label.wireName
                        },
                        labelsMeta = LabelsMetaRequest(OnDeviceBundle.MODEL_ID, OnDeviceBundle.MEMO_PROMPT_VERSION),
                        splitVersion = split.splitVersion,
                    ),
                )
            }
        return (assembled as? ApiResult.Success)?.map { it.toClassification() }
    }
}

/**
 * 메모를 나눈 결과.
 *
 * [labels]를 들고 있다가 다시 나눌 때 돌려준다. 그것이 AI 모델을 다시 부르지 않게 하는
 * 유일한 방법이다.
 */
data class VisitClassification(
    val items: List<VisitItem>,
    val followUp: VisitFollowUp?,
    val patientNotes: List<String>,
    val labels: Map<String, String>,
)

/** 목록의 기록 한 줄. 원문은 담기지 않는다. */
data class VisitListItem(
    val id: String,
    /**
     * 이 기록이 매달린 카드.
     *
     * **없을 수 있다.** 카드를 지워도 기록은 남고 그때 연결만 끊긴다. 줄의 제목은 [cardTitle]로
     * 그린다 — 카드를 만들 때 박아둔 값이라 연결이 끊겨도 남아 있다.
     */
    val cardId: Long?,
    val cardTitle: String,
    val clinic: String?,
    val visitedOn: LocalDate,
    /** 다시 오라고 들은 날. 달력에 점을 찍는 데 쓴다. */
    /** 재방문. 대략이면 화면이 "전후"를 붙인다. */
    val followUp: VisitFollowUp? = null,
)

/**
 * 기록 하나.
 *
 * **항목이 가변이다**(#178). 브리핑 카드처럼 축 목록이고 AI가 축을 늘려도 실린다. 값이 없는
 * 항목은 줄이 없다.
 */
data class Visit(
    val id: String,
    val cardId: Long?,
    val clinic: String?,
    val visitedOn: LocalDate?,
    val items: List<VisitItem>,
    val followUp: VisitFollowUp?,
    val patientNotes: List<String>,
    val rawNote: String?,
)

/** 기록의 한 줄. [axis]는 서버 축 id이고 [label]은 화면에 적는 이름이다. */
data class VisitItem(val axis: String, val label: String, val value: String)

/**
 * 다시 오라고 들은 날.
 *
 * [approximate]면 환자가 "2주 뒤"처럼 범위로 말한 것이다. 화면이 "9월 27일 전후"로 적는다.
 * 정확한 날짜처럼 그리면 그날이 아니면 안 되는 것으로 읽힌다.
 *
 * **이 값으로 일정이 생기지 않는다.** 서버가 저장만 하고, 캘린더에 올리는 것은 환자가 보고
 * 정하는 흐름(1r-2-A)이다. AI가 날짜를 잘못 뽑을 수 있어서 조용히 일정이 생기면 안 된다.
 */
data class VisitFollowUp(val date: LocalDate, val text: String? = null, val approximate: Boolean = false)
