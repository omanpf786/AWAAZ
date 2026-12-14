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
import java.util.Calendar

const val AWAAZ_REMINDER_CHANNEL_ID = "awaaz_daily_reminder"
private const val REMINDER_REQUEST_CODE = 4201
private const val REMINDER_NOTIFICATION_ID = 4202
const val EXTRA_REMINDER_NAME = "extra_reminder_name"
const val EXTRA_REMINDER_NOTE = "extra_reminder_note"

class DailyReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val name = intent.getStringExtra(EXTRA_REMINDER_NAME)?.takeIf { it.isNotBlank() } ?: "Friend"
    val note = intent.getStringExtra(EXTRA_REMINDER_NOTE)?.takeIf { it.isNotBlank() }
      ?: "Take one calm breath today — you are not alone on AWAAZ."
    DailyReminderScheduler.showReminderNotification(context, name, note)
  }
}

object DailyReminderScheduler {

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val existing = manager.getNotificationChannel(AWAAZ_REMINDER_CHANNEL_ID)
      if (existing == null) {
        val channel = NotificationChannel(
          AWAAZ_REMINDER_CHANNEL_ID,
          "Daily Positive Reminder",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = "Daily supportive reminder and calm check-in from AWAAZ"
        }
        manager.createNotificationChannel(channel)
      }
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

  fun scheduleDailyReminder(
    context: Context,
    hour: Int,
    minute: Int,
    userName: String,
    message: String,
  ) {
    ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, userName, message)
    alarmManager.cancel(pendingIntent)

    val target = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
      set(Calendar.MINUTE, minute.coerceIn(0, 59))
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      if (timeInMillis <= System.currentTimeMillis()) {
        add(Calendar.DAY_OF_YEAR, 1)
      }
    }

    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      target.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pendingIntent,
    )
  }

  fun cancelDailyReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, "", "")
    alarmManager.cancel(pendingIntent)
  }

  fun showReminderNotification(
    context: Context,
    userName: String,
    message: String,
  ): Boolean {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return false

    val openAppIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentIntent = PendingIntent.getActivity(
      context,
      REMINDER_NOTIFICATION_ID,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(context, AWAAZ_REMINDER_CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle("AWAAZ Daily Reminder • $userName")
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(contentIntent)
      .build()

    return runCatching {
      NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
      true
    }.getOrDefault(false)
  }

  private fun buildPendingIntent(
    context: Context,
    userName: String,
    message: String,
  ): PendingIntent {
    val intent = Intent(context, DailyReminderReceiver::class.java).apply {
      putExtra(EXTRA_REMINDER_NAME, userName)
      putExtra(EXTRA_REMINDER_NOTE, message)
    }
    return PendingIntent.getBroadcast(
      context,
      REMINDER_REQUEST_CODE,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
