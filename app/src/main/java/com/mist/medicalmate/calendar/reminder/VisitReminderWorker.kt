package com.mist.medicalmate.calendar.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mist.medicalmate.R
import com.mist.medicalmate.core.model.VisitNotification
import com.mist.medicalmate.core.model.VisitNotificationHistory
import com.mist.medicalmate.core.model.VisitNotificationType
import com.mist.medicalmate.core.network.ApiResult
import com.mist.medicalmate.visit.data.VisitListItem
import com.mist.medicalmate.visit.data.VisitRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/**
 * 진료 알림을 띄운다. 진료 전 알림과 진료 후 기록 알림(#316)이 같은 일꾼이다.
 *
 * 띄울 내용을 예약할 때 입력으로 실어 둔다. 뜰 때 서버를 다시 읽지 않는 이유는 그 시각에
 * 연결이 있다는 보장이 없어서다. 예약 뒤에 일정이 바뀌면 그 자리에서 예약이 갈아끼워지므로
 * 실린 값이 낡지 않는다.
 *
 * Hilt로 만들지 않는다. WorkManager의 기본 생성 방식을 쓰고, 알림 이력만 [ReminderWorkerEntryPoint]로 꺼낸다.
 *
 * **권한이 없으면 띄우지 않고 끝낸다.** Android 13부터 알림이 권한이고, 거절한 사람에게
 * 띄우려 하면 시스템이 버린다. 실패로 돌려 재시도하게 하면 같은 거절을 되풀이할 뿐이다.
 */
internal class VisitReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val appointmentId = inputData.getLong(KEY_APPOINTMENT_ID, 0L)
        val date = inputData.getString(KEY_DATE)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val clinic = inputData.getString(KEY_CLINIC)?.takeIf { it.isNotBlank() }
        val time = inputData.getString(KEY_TIME)?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        val kind =
            VisitReminderKind.entries.firstOrNull { it.name == inputData.getString(KEY_KIND) }
                ?: VisitReminderKind.BEFORE_VISIT
        val cardId = inputData.getLong(KEY_CARD_ID, NO_CARD).takeIf { it != NO_CARD }
        if (kind == VisitReminderKind.AFTER_VISIT &&
            date != null &&
            cardId?.let { alreadyRecorded(it, date) } == true
        ) {
            return Result.success()
        }
        date?.let { record(appointmentId, it, time, clinic, kind) }
        show(appointmentId, date, kind, text(applicationContext, kind, clinic, time))
        return Result.success()
    }

    /**
     * 알림 목록(1n-3)에 남긴다. 기기 권한과 상관없이 남긴다 — 앱 안 목록은 일정과 토글을 따르고 권한은 휴대폰
     * 알림에만 걸린다(알림 PRD). 그래서 [show]보다 먼저 한다.
     *
     * 같은 일정 · 같은 시각 · 같은 종류가 한 회차다. 일꾼이 다시 돌아도 한 번만 쌓인다.
     */
    private suspend fun record(
        appointmentId: Long,
        date: LocalDate,
        time: LocalTime?,
        clinic: String?,
        kind: VisitReminderKind,
    ) {
        val entryPoint = EntryPointAccessors.fromApplication(applicationContext, ReminderWorkerEntryPoint::class.java)
        entryPoint.notificationHistory().record(
            VisitNotification(
                id = UUID.randomUUID().toString(),
                appointmentId = appointmentId,
                type =
                when (kind) {
                    VisitReminderKind.BEFORE_VISIT -> VisitNotificationType.BEFORE_VISIT
                    VisitReminderKind.AFTER_VISIT -> VisitNotificationType.AFTER_VISIT_RECORD
                },
                occurrenceKey = listOf(appointmentId, kind.name, date, time).joinToString(":"),
                visitDate = date,
                visitTime = time,
                clinic = clinic,
                occurredAt = LocalDateTime.now(entryPoint.clock()),
            ),
        )
    }

    /**
     * 그 날 이 일정의 카드로 진료 후 기록을 이미 남겼는지(알림 PRD — 기록을 저장한 진료는 진료 후 알림을 취소한다).
     *
     * 서버는 기록을 저장해도 일정을 `DONE`으로 바꾸지 않아(Backend `AppointmentRepository` 주석) 예약할 때 걸러 낼 수
     * 없다. 그래서 뜨기 직전에 본다. 다른 기기에서 남긴 기록도 걸린다. 카드를 고치면 id가 바뀌므로 버전을 묶어 주는
     * `GET /api/cards/{cardId}/visits`를 본다(일자 화면이 다녀왔는지 가리는 것과 같은 길).
     *
     * 못 읽으면 기록하지 않은 것으로 본다 — 알림이 한 번 더 오는 쪽이 남기라는 알림을 놓치는 쪽보다 낫다.
     */
    private suspend fun alreadyRecorded(cardId: Long, date: LocalDate): Boolean {
        val visits = EntryPointAccessors.fromApplication(
            applicationContext,
            ReminderWorkerEntryPoint::class.java,
        ).visits()
        return recordedOn((visits.cardVisits(cardId) as? ApiResult.Success)?.value.orEmpty(), date)
    }

    private fun show(appointmentId: Long, date: LocalDate?, kind: VisitReminderKind, text: Pair<String, String>) {
        val context = applicationContext
        // lint가 권한 확인을 알아보려면 호출과 같은 함수 안에 있어야 한다.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel(context)
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(text.first)
                .setContentText(text.second)
                .setContentIntent(
                    openDay(
                        context,
                        VisitReminderTarget(appointmentId, date, kind),
                        notificationId(appointmentId, kind),
                    ),
                )
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .build()
        NotificationManagerCompat.from(context).notify(notificationId(appointmentId, kind), notification)
    }

    internal companion object {
        const val KEY_APPOINTMENT_ID = "appointmentId"
        const val KEY_DATE = "date"
        const val KEY_TIME = "time"
        const val KEY_KIND = "kind"
        const val KEY_CLINIC = "clinic"
        const val KEY_CARD_ID = "cardId"
    }
}

/** 일꾼은 Hilt가 만들지 않아 알림 이력을 여기로 꺼내 쓴다. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface ReminderWorkerEntryPoint {
    fun notificationHistory(): VisitNotificationHistory

    fun clock(): Clock

    fun visits(): VisitRepository
}

/** 그 날 남긴 기록이 있는지. 카드 하나로 재방문 기록이 쌓이므로 날짜로 가린다. */
internal fun recordedOn(visits: List<VisitListItem>, date: LocalDate): Boolean = visits.any { it.visitedOn == date }

/** 카드 없는 일정. WorkManager 입력은 null 숫자를 싣지 못한다. */
internal const val NO_CARD = -1L

/**
 * 알림 제목과 본문(#316). 디자인 트랙이 넘긴 네 가지 문구다.
 *
 * | | 시각 있음 | 시간 미정 |
 * | -- | -- | -- |
 * | 진료 전 | 내일 오전 10:30 진료예요 | 내일 진료가 있어요 |
 * | 진료 후 기록 | 진료 잘 다녀오셨어요? | 오늘 진료 다녀오셨어요? |
 *
 * 본문은 "서울OO병원 내과 · 일정 확인하기", 진료 후 기록은 "… · 들은 말 남기기"다. 병원이 없으면 할 일만 적는다.
 */
private fun text(context: Context, kind: VisitReminderKind, clinic: String?, time: LocalTime?): Pair<String, String> {
    val title =
        when (kind) {
            VisitReminderKind.BEFORE_VISIT ->
                time?.let { context.getString(R.string.visit_reminder_title_timed, it.format(TIME)) }
                    ?: context.getString(R.string.visit_reminder_title)
            VisitReminderKind.AFTER_VISIT ->
                context.getString(
                    if (time !=
                        null
                    ) {
                        R.string.visit_record_reminder_title_timed
                    } else {
                        R.string.visit_record_reminder_title
                    },
                )
        }
    val action =
        context.getString(
            if (kind == VisitReminderKind.BEFORE_VISIT) {
                R.string.visit_reminder_action
            } else {
                R.string.visit_record_reminder_action
            },
        )
    return title to (clinic?.let { context.getString(R.string.visit_reminder_body, it, action) } ?: action)
}

/** 일정 하나에 알림이 둘이라 종류마다 번호를 달리한다. 같으면 뒤에 뜬 것이 앞의 것을 덮는다. */
private fun notificationId(appointmentId: Long, kind: VisitReminderKind): Int =
    (appointmentId * 2 + kind.ordinal).hashCode()

/**
 * 알림을 누르면 그 일정의 일자 화면(1r-2)을 연다.
 *
 * 앱의 시작 인텐트에 [VisitReminderLink]를 싣는다. `MainActivity`를 이름으로 부르지 않는 것은
 * 도메인이 앱 진입점을 참조하지 않게 하려는 것이다. 열려 있던 앱이면 그 Activity가 새
 * 인텐트를 받도록 위에 쌓인 것을 걷어낸다 — 새 Activity가 하나 더 뜨면 세션 확인과
 * 스플래시를 다시 거친다.
 *
 * 요청 코드를 일정마다 다르게 둔다. 같으면 시스템이 앞서 만든 `PendingIntent`의 내용을
 * 덮어서, 알림이 둘일 때 어느 쪽을 눌러도 같은 날이 열린다.
 *
 * 날짜를 못 읽은 예약이면 앱만 연다. 세션 확인을 거쳐 홈으로 간다.
 */
private fun openDay(context: Context, target: VisitReminderTarget, requestCode: Int): PendingIntent? {
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
    val intent =
        launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP).also { intent ->
            target.date?.let {
                VisitReminderLink(it, target.appointmentId, focusRecord = target.kind == VisitReminderKind.AFTER_VISIT)
                    .writeTo(intent)
            }
        }
    return PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}

/** 채널은 이미 있으면 그대로 둔다. 사용자가 시스템 설정에서 바꾼 중요도를 덮지 않는다. */
private fun ensureChannel(context: Context) {
    val channel =
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.visit_reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.visit_reminder_channel_description) }
    context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
}

private const val CHANNEL_ID = "visit-reminder"

private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

/** 알림을 눌렀을 때 열 자리. 진료 후 기록 알림은 일자 화면의 "이 날 기록"을 보이게 연다. */
private class VisitReminderTarget(val appointmentId: Long, val date: LocalDate?, val kind: VisitReminderKind)
