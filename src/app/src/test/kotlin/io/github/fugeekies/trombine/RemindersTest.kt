package io.github.fugeekies.trombine

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.pm.PackageManager
import io.github.fugeekies.trombine.platform.BirthdayReminders
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TrombineApplication::class)
class RemindersTest {
    private val app get() = RuntimeEnvironment.getApplication() as TrombineApplication
    private val shown get() = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications
    private val week = MOCKUP_DAY.minusDays(1) // Inès: 5 January, seven days later.

    @Before fun prepare() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        app.repository.save(FRIENDS)
        app.settings.reminders = true
    }

    @Test fun `a week before, once, with the ideas not given yet`() {
        BirthdayReminders.check(app, week)
        BirthdayReminders.check(app, week)
        val notification = shown.single()
        assertEquals("Anniversaire bientôt : Inès, dans 7 jours", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Idées : Cours de tournage", notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
        assertEquals("Un anniversaire approche", notification.publicVersion.extras.getString(Notification.EXTRA_TITLE))
    }

    @Test fun `the ideas stay behind the lock`() {
        app.settings.lock = true
        BirthdayReminders.check(app, week)
        assertNull(shown.single().extras.getCharSequence(Notification.EXTRA_TEXT))
    }

    @Test fun `nothing when turned off`() {
        app.settings.reminders = false
        BirthdayReminders.check(app, week)
        assertTrue(shown.isEmpty())
    }

    @Test fun `the Internet serves the updates, and calls stay with the phone app`() {
        val permissions = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertTrue(Manifest.permission.INTERNET in permissions)
        assertFalse(Manifest.permission.CALL_PHONE in permissions)
    }
}
