package io.github.fugeekies.trombine.domain

/** Port to the friends kept on the phone. Calls block: run them off the main thread. */
interface FriendRepository {
    fun load(): LoadedFriends
    fun save(friends: List<Friend>)
}

/** [damaged] when the file could not be read: it is set aside, never overwritten. */
data class LoadedFriends(val friends: List<Friend>, val damaged: Boolean = false)

/** Port to the backup file the user keeps. */
interface BackupFormat {
    fun write(friends: List<Friend>): String

    /** Throws [UnreadableBackupException] when [text] is not a Trombine backup. */
    fun read(text: String): List<Friend>
}

class UnreadableBackupException(message: String, cause: Throwable? = null) : Exception(message, cause)
