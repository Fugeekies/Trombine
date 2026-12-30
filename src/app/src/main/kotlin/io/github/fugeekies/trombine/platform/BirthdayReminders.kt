package io.github.fugeekies.trombine.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import io.github.fugeekies.trombine.MainActivity
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.TrombineApplication
import io.github.fugeekies.trombine.domain.Reminder
import io.github.fugeekies.trombine.domain.remindersFor
import io.github.fugeekies.trombine.ui.displayName
import io.github.fugeekies.trombine.ui.inDays
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private const val WORK = "birthday-reminders"
private const val CHANNEL = "birthdays"
private val MORNING = LocalTime.of(9, 0)

/** Looks at the birthdays every morning, around nine. */
object BirthdayReminders {
    fun start(context: Context, now: LocalDateTime = LocalDateTime.now()) {
        val next = now.toLocalDate().atTime(MORNING).let { if (it > now) it else it.plusDays(1) }
        val work = PeriodicWorkRequestBuilder<BirthdayWorker>(Duration.ofDays(1)).setInitialDelay(Duration.between(now, next)).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, work)
    }

    fun stop(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK)
    }

    fun allowed(context: Context): Boolean =
        (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()

    /** Runs the check of [today] and shows what it finds. */
    fun check(app: TrombineApplication, today: LocalDate) {
        val settings = app.settings
        if (!settings.reminders || !allowed(app)) return
        remindersFor(app.repository.load().friends, settings.lastReminderCheck, today).forEach { show(app, it, settings.lock) }
        settings.lastReminderCheck = today
    }

    @SuppressLint("MissingPermission") // Checked by allowed().
    private fun show(app: Context, reminder: Reminder, private: Boolean) {
        val context = Language.wrap(app)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, context.getString(R.string.channel_birthdays), NotificationManager.IMPORTANCE_DEFAULT))
        val friend = reminder.friend
        val name = friend.displayName(context.resources)
        val title = if (reminder.birthday.inDays == 0) context.getString(R.string.reminder_today, name)
        else context.getString(R.string.reminder_early, name, inDays(context.resources, reminder.birthday.inDays))
        val ideas = friend.giftIdeas.filterNot { it.done }.joinToString { it.text }
        val open = Intent(context, MainActivity::class.java).setAction("friend:${friend.id}").putExtra(MainActivity.EXTRA_FRIEND, friend.id)
        fun builder() = Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_notification).setColor(0xff3d5af1.toInt())
        // On a locked phone, neither the name nor the present may show.
        val hidden = builder().setContentTitle(context.getString(R.string.reminder_private)).build()
        val notification = builder().setContentTitle(title).setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            .setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(hidden)
        // With the lock on, what is written in the sheet stays behind it.
        if (!private) {
            val text = if (ideas.isEmpty()) context.getString(R.string.reminder_no_gift) else context.getString(R.string.reminder_gifts, ideas)
            notification.setContentText(text).setStyle(Notification.BigTextStyle().bigText(text))
        }
        manager.notify(friend.id, 1, notification.build())
    }
}

class BirthdayWorker(context: Context, parameters: WorkerParameters) : Worker(context, parameters) {
    override fun doWork(): Result {
        BirthdayReminders.check(applicationContext as TrombineApplication, LocalDate.now())
        return Result.success()
    }
}
