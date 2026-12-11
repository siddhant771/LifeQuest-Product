package com.app.lifequest.data.local

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object MissionReminderScheduler {
    fun schedule(context: Context, missionId: String, title: String, scheduledDate: String) {
        val date = runCatching { LocalDate.parse(scheduledDate) }.getOrNull() ?: return
        val now = ZonedDateTime.now()
        var reminder = date.atTime(LocalTime.of(9, 0)).atZone(ZoneId.systemDefault())
        if (!reminder.isAfter(now)) reminder = now.plusMinutes(1)

        val input = Data.Builder()
            .putString(MissionReminderWorker.KEY_TITLE, title)
            .putString(MissionReminderWorker.KEY_MISSION_ID, missionId)
            .build()
        val request = OneTimeWorkRequestBuilder<MissionReminderWorker>()
            .setInputData(input)
            .setInitialDelay(
                (reminder.toInstant().toEpochMilli() - now.toInstant().toEpochMilli()).coerceAtLeast(0),
                TimeUnit.MILLISECONDS
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(missionId),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, missionId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(missionId))
    }

    private fun workName(missionId: String) = "lifequest-mission-reminder-$missionId"
}
