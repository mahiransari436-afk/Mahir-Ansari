package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule

const val CHANNEL_PRAYER_ID = "prayer_times_channel"
const val CHANNEL_DAILY_ID = "daily_reminders_channel"

private const val EXTRA_TITLE = "notif_title"
private const val EXTRA_BODY = "notif_body"
private const val EXTRA_ID = "notif_id"
private const val EXTRA_CHANNEL = "notif_channel"

object IslamicNotificationHelper {
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER_ID,
                context.getString(R.string.notif_channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_prayer_desc)
            }
            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY_ID,
                context.getString(R.string.notif_channel_daily_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notif_channel_daily_desc)
            }
            nm.createNotificationChannel(prayerChannel)
            nm.createNotificationChannel(dailyChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showImmediate(
        context: Context,
        id: Int,
        title: String,
        body: String,
        channelId: String = CHANNEL_PRAYER_ID,
    ) {
        if (!hasNotificationPermission(context)) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_PRAYER_ID) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked dynamically
        }
    }

    fun schedulePrayerAlerts(
        context: Context,
        schedule: PrayerSchedule,
        enabledMap: Map<PrayerName, Boolean>,
        cityLabel: String,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val prayers = listOf(
            PrayerName.FAJR,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA,
        )
        prayers.forEachIndexed { idx, prayer ->
            val requestCode = 1000 + idx
            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, "Time for ${prayer.displayName} (${prayer.arabicName})")
                putExtra(EXTRA_BODY, "It is now time for ${prayer.displayName} prayer in $cityLabel.")
                putExtra(EXTRA_ID, requestCode)
                putExtra(EXTRA_CHANNEL, CHANNEL_PRAYER_ID)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val triggerAt = schedule.timeFor(prayer)
            if (enabledMap[prayer] == true && triggerAt > now) {
                // Uses Play-policy compliant inexact idle-safe alarm (no exact-alarm permission needed)
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            } else {
                alarmManager.cancel(pendingIntent)
            }
        }
    }
}

class PrayerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Prayer Time"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "Time for your daily Salah."
        val id = intent.getIntExtra(EXTRA_ID, 1001)
        val channel = intent.getStringExtra(EXTRA_CHANNEL) ?: CHANNEL_PRAYER_ID
        IslamicNotificationHelper.showImmediate(context, id, title, body, channel)
    }
}
