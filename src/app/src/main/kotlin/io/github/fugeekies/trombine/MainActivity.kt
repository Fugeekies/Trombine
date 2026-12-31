package io.github.fugeekies.trombine

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.viewModels
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.fugeekies.trombine.data.FriendsJson
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.Release
import io.github.fugeekies.trombine.domain.UnreadableBackupException
import io.github.fugeekies.trombine.platform.AppLock
import io.github.fugeekies.trombine.platform.BirthdayReminders
import io.github.fugeekies.trombine.platform.Language
import io.github.fugeekies.trombine.ui.LockScreen
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.TrombineApp
import io.github.fugeekies.trombine.ui.TrombineTheme
import io.github.fugeekies.trombine.ui.TrombineViewModel
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import io.github.fugeekies.trombine.ui.settings.UpdateState
import io.github.fugeekies.trombine.ui.title
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The only window. Talks to the system: files, notifications, unlocking, updates. */
class MainActivity : FragmentActivity() {
    private val app get() = application as TrombineApplication
    private val model by viewModels<TrombineViewModel> {
        viewModelFactory { initializer { TrombineViewModel(app.repository, app.io) } }
    }

    private var today by mutableStateOf(LocalDate.now())
    private var reminders by mutableStateOf(false)
    private var lock by mutableStateOf(false)
    private var folders by mutableStateOf(false)
    private var language by mutableStateOf("")
    private var update by mutableStateOf<UpdateState>(UpdateState.Unknown)
    private var toImport by mutableStateOf<List<Friend>?>(null)

    /** The file picker is another app: coming back from it must not ask for the code again. */
    private var picking = false

    /** Before Android 11 the code of the phone is asked on another screen: coming back from it must not ask twice. */
    private var asking = false

    private val exportFile = registerForActivityResult(CreateDocument("application/json")) { uri ->
        picking = false
        if (uri != null) export(uri)
    }
    private val importFile = registerForActivityResult(OpenDocument()) { uri ->
        picking = false
        if (uri != null) read(uri)
    }
    private val askNotifications = registerForActivityResult(RequestPermission()) { granted ->
        if (granted) switchReminders(true) else toast(R.string.reminders_denied)
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        Language.override(base)?.let(::applyOverrideConfiguration)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        reminders = app.settings.reminders
        folders = app.settings.folders
        language = Language.get(this)
        // A phone whose code was removed can no longer ask for it: the sheets must stay reachable.
        lock = app.settings.lock && AppLock.available(this)
        applySecrecy()
        if (savedInstanceState == null) openFrom(intent)
        setContent {
            TrombineTheme {
                if (lock && !model.unlocked) LockScreen(::unlock)
                else {
                    TrombineApp(model, today, SettingsActions(reminders, lock, ::pickExport, ::pickImport, ::switchReminders, ::switchLock, folders, ::chooseFolders, language, ::chooseLanguage, version, update, ::checkUpdate, ::download))
                    toImport?.let { ImportDialog(it) }
                    if (model.saveFailed) {
                        LaunchedEffect(Unit) {
                            toast(R.string.save_failed)
                            model.saveFailed = false
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openFrom(intent)
    }

    override fun onStart() {
        super.onStart()
        today = LocalDate.now()
        if (lock && !model.unlocked && !asking) unlock()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && !picking) model.unlocked = false
    }

    private fun openFrom(intent: Intent) {
        intent.getStringExtra(EXTRA_FRIEND)?.let(model::openFriend)
    }

    private fun unlock() = ask { model.unlocked = true }

    private fun ask(onSuccess: () -> Unit) {
        asking = true
        AppLock.ask(this, onEnd = { asking = false }, onSuccess)
    }

    private fun switchLock(on: Boolean) {
        if (!AppLock.available(this)) return toast(R.string.lock_unavailable)
        ask {
            model.unlocked = true
            lock = on
            app.settings.lock = on
            applySecrecy()
        }
    }

    private fun chooseFolders(on: Boolean) {
        folders = on
        app.settings.folders = on
    }

    private fun chooseLanguage(tag: String) {
        if (tag == language) return
        language = tag
        if (Language.set(this, tag)) recreate()
    }

    private val version by lazy { packageManager.getPackageInfo(packageName, 0).versionName.orEmpty() }

    /** The only access to the Internet, and only when the user asks. Not on [TrombineApplication.io]: a slow network must not delay a save. */
    private fun checkUpdate() {
        if (update == UpdateState.Checking) return
        update = UpdateState.Checking
        lifecycleScope.launch {
            update = withContext(Dispatchers.IO) {
                try {
                    app.releases.latest()?.takeIf { it.isNewerThan(version) }?.let(UpdateState::Available) ?: UpdateState.UpToDate
                } catch (_: IOException) {
                    UpdateState.Failed
                }
            }
        }
    }

    /** The browser downloads the file, then Android installs it over this version. */
    private fun download(release: Release) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.download)))
        } catch (_: ActivityNotFoundException) {
            toast(R.string.update_no_browser)
        }
    }

    /** With the lock on, the sheets do not show in the list of recent apps either. */
    private fun applySecrecy() {
        if (lock) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    private fun switchReminders(on: Boolean) {
        if (on && !BirthdayReminders.allowed(this)) {
            val canAsk = Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            if (canAsk) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) else toast(R.string.reminders_denied)
            return
        }
        reminders = on
        app.settings.reminders = on
        if (on) BirthdayReminders.start(this) else BirthdayReminders.stop(this)
    }

    private fun pickExport() = pick(R.string.export_failed) { exportFile.launch("trombine-${LocalDate.now()}.json") }

    // Some file managers do not know the JSON type: any file can be chosen, the content decides.
    private fun pickImport() = pick(R.string.import_failed) { importFile.launch(arrayOf("*/*")) }

    private fun pick(failure: Int, launch: () -> Unit) {
        picking = true
        try {
            launch()
        } catch (_: ActivityNotFoundException) {
            picking = false
            toast(failure)
        }
    }

    private fun export(uri: Uri) {
        lifecycleScope.launch {
            val done = withContext(app.io) {
                try {
                    // Read from the disk: the activity may have been rebuilt behind the picker.
                    val text = FriendsJson.write(app.repository.load().friends)
                    contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray()) } != null
                } catch (_: IOException) {
                    false
                } catch (_: SecurityException) {
                    false
                }
            }
            toast(if (done) R.string.export_done else R.string.export_failed)
        }
    }

    private fun read(uri: Uri) {
        lifecycleScope.launch {
            toImport = withContext(app.io) {
                try {
                    contentResolver.openInputStream(uri)?.use { it.readNBytesCompat(MAX_BACKUP) }?.let { FriendsJson.read(it.decodeToString()) }
                } catch (_: IOException) {
                    null
                } catch (_: SecurityException) {
                    null
                } catch (_: UnreadableBackupException) {
                    null
                }
            }
            if (toImport == null) toast(R.string.import_failed)
        }
    }

    /** InputStream.readNBytes only exists from Android 13. A file over [max] is cut, hence refused as unreadable. */
    private fun java.io.InputStream.readNBytesCompat(max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        while (out.size() < max) {
            val count = read(buffer)
            if (count < 0) break
            out.write(buffer, 0, count)
        }
        return out.toByteArray()
    }

    @Composable
    private fun ImportDialog(friends: List<Friend>) {
        val resources = LocalResources.current
        fun count(n: Int) = resources.getQuantityString(R.plurals.friends_count, n, n)
        AlertDialog(
            onDismissRequest = { toImport = null },
            title = { Text(stringResource(R.string.import_confirm_title), style = title(22.sp)) },
            text = { Text(stringResource(R.string.import_confirm_text, count(friends.size), count(model.friends.orEmpty().size))) },
            confirmButton = {
                TextButton({
                    model.replaceAll(friends)
                    toImport = null
                    toast(R.string.import_done)
                }) { Text(stringResource(R.string.import_replace), color = Palette.Alert, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton({ toImport = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    private fun toast(text: Int) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()

    companion object {
        const val EXTRA_FRIEND = "friend"
        private const val MAX_BACKUP = 20 * 1024 * 1024
    }
}
