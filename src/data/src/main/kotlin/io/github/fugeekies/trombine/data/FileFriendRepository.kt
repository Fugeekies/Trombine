package io.github.fugeekies.trombine.data

import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.FriendRepository
import io.github.fugeekies.trombine.domain.LoadedFriends
import io.github.fugeekies.trombine.domain.UnreadableBackupException
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/** All the friends in one JSON file: written aside, then swapped, so that a power cut never leaves half a file. */
class FileFriendRepository(private val directory: File) : FriendRepository {
    private val file = File(directory, "friends.json")

    @Synchronized
    override fun load(): LoadedFriends {
        if (!file.exists()) return LoadedFriends(emptyList())
        return try {
            LoadedFriends(FriendsJson.read(file.readText()))
        } catch (_: UnreadableBackupException) {
            // Kept beside: the next save would erase the only copy.
            Files.move(file.toPath(), File(directory, "friends-damaged-${System.currentTimeMillis()}.json").toPath())
            LoadedFriends(emptyList(), damaged = true)
        }
    }

    @Synchronized
    override fun save(friends: List<Friend>) {
        directory.mkdirs()
        val next = File(directory, "friends.json.tmp")
        FileOutputStream(next).use {
            it.write(FriendsJson.write(friends).toByteArray())
            it.fd.sync()
        }
        Files.move(next.toPath(), file.toPath(), REPLACE_EXISTING, ATOMIC_MOVE)
    }
}
