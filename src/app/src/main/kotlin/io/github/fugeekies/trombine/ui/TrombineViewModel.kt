package io.github.fugeekies.trombine.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.FriendRepository
import io.github.fugeekies.trombine.domain.Look
import io.github.fugeekies.trombine.domain.nextCardColor
import java.io.IOException
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Tab { FRIENDS, GIFTS, SETTINGS }

/** What is on screen and the friends behind it. Every change is saved at once, one after the other. */
class TrombineViewModel(
    private val repository: FriendRepository,
    /** Must run one task at a time, so that an old list never overwrites a newer one. */
    private val io: CoroutineDispatcher,
) : ViewModel() {
    /** Null while the file is being read. */
    var friends by mutableStateOf<List<Friend>?>(null)
        private set
    var damaged by mutableStateOf(false)
        private set
    var saveFailed by mutableStateOf(false)

    var tab by mutableStateOf(Tab.FRIENDS)
    var query by mutableStateOf("")
    var openId by mutableStateOf<String?>(null)
        private set
    var drawing by mutableStateOf(false)
        private set
    var unlocked by mutableStateOf(false)

    private val undoStack = mutableStateListOf<Look>()
    val canUndo: Boolean get() = undoStack.isNotEmpty()

    /** A friend just created with "+", as it was at first: leaving it untouched removes it. */
    private var created: Friend? = null

    val open: Friend? get() = friends?.find { it.id == openId }

    init {
        viewModelScope.launch {
            val loaded = withContext(io) { repository.load() }
            friends = loaded.friends
            damaged = loaded.damaged
        }
    }

    fun openFriend(id: String) {
        openId = id
        drawing = false
        undoStack.clear()
    }

    fun draw() {
        undoStack.clear()
        drawing = true
    }

    fun create() {
        val list = friends ?: return
        val friend = Friend(UUID.randomUUID().toString(), card = nextCardColor(list))
        created = friend
        damaged = false
        replaceAll(listOf(friend) + list)
        openId = friend.id
        draw()
    }

    /** The "Terminé" button. */
    fun finishDrawing() {
        created = null
        drawing = false
        openId?.let { id -> update(id) { it.copy(name = it.name.trim()) } }
    }

    /** The system back gesture; false when there is nothing to leave. */
    fun back(): Boolean {
        when {
            drawing && created != null && open == created -> {
                delete(created!!.id)
                created = null
            }
            drawing -> finishDrawing()
            openId != null -> openId = null
            query.isNotEmpty() && tab == Tab.FRIENDS -> query = ""
            tab != Tab.FRIENDS -> tab = Tab.FRIENDS
            else -> return false
        }
        return true
    }

    fun update(id: String, change: (Friend) -> Friend) {
        val list = friends ?: return
        val next = list.map { if (it.id == id) change(it) else it }
        if (next != list) replaceAll(next)
    }

    fun setLook(look: Look) {
        val friend = open ?: return
        if (friend.look == look) return
        if (undoStack.size == MAX_UNDO) undoStack.removeAt(0)
        undoStack.add(friend.look)
        update(friend.id) { it.copy(look = look) }
    }

    fun randomLook() = setLook(Look.random(Random.Default))

    fun undo() {
        val look = undoStack.removeLastOrNullSafe() ?: return
        openId?.let { id -> update(id) { it.copy(look = look) } }
    }

    fun delete(id: String) {
        if (openId == id) {
            openId = null
            drawing = false
        }
        replaceAll(friends.orEmpty().filter { it.id != id })
    }

    fun replaceAll(list: List<Friend>) {
        friends = list
        viewModelScope.launch {
            try {
                withContext(io) { repository.save(list) }
            } catch (_: IOException) {
                saveFailed = true
            }
        }
    }

    /** List.removeLast() of Java 21 does not exist on the older phones. */
    private fun MutableList<Look>.removeLastOrNullSafe(): Look? = if (isEmpty()) null else removeAt(size - 1)

    private companion object {
        const val MAX_UNDO = 40
    }
}
