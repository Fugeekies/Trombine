package io.github.fugeekies.trombine

import android.app.Application
import io.github.fugeekies.trombine.data.FileFriendRepository
import io.github.fugeekies.trombine.data.GitHubReleases
import io.github.fugeekies.trombine.domain.FriendRepository
import io.github.fugeekies.trombine.domain.ReleaseSource
import io.github.fugeekies.trombine.platform.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Composition root: everything the screens and the reminders share. */
class TrombineApplication : Application() {
    val repository: FriendRepository by lazy { FileFriendRepository(filesDir) }
    val settings by lazy { Settings(this) }
    val releases: ReleaseSource = GitHubReleases()

    /** One disk access at a time, in order. */
    val io: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1)
}
