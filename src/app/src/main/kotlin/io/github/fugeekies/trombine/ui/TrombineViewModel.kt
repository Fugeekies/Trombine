package io.github.fugeekies.trombine.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.FriendRepository
import io.github.fugeekies.trombine.domain.LinkKind
import io.github.fugeekies.trombine.domain.Look
import io.github.fugeekies.trombine.domain.Moment
import io.github.fugeekies.trombine.domain.PetLook
import io.github.fugeekies.trombine.domain.Portrait
import io.github.fugeekies.trombine.domain.link
import io.github.fugeekies.trombine.domain.me
import io.github.fugeekies.trombine.domain.nextCardColor
import io.github.fugeekies.trombine.domain.withMoment
import io.github.fugeekies.trombine.domain.without
import io.github.fugeekies.trombine.domain.withoutMoment
import io.github.fugeekies.trombine.ui.sheet.IdentityForm
import java.io.IOException
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Tab { FRIENDS, GIFTS, SETTINGS }

/** What the list of friends shows. */
enum class ListFilter { ALL, PEOPLE, PETS }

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
    var filter by mutableStateOf(ListFilter.ALL)
    var openId by mutableStateOf<String?>(null)
        private set
    var drawing by mutableStateOf(false)
        private set
    /** The first page of a new sheet, null elsewhere. Kept here so that neither a rotation nor the lock loses the text. */
    var identity by mutableStateOf<IdentityForm?>(null)
        private set
    /** Asks before losing a sheet already started. */
    var abandoning by mutableStateOf(false)
    var unlocked by mutableStateOf(false)

    /** The sheets passed through to reach the open one. */
    private var trail = emptyList<String>()

    private val undoStack = mutableStateListOf<Portrait>()
    val canUndo: Boolean get() = undoStack.isNotEmpty()

    /** The friend being created, as it was at first, until its drawing is done. It joins the list with the drawing. */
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
        trail = emptyList()
        show(id)
    }

    /** From a sheet to the one of a linked friend: going back returns to the first. */
    fun openLinked(id: String) {
        val from = openId ?: return openFriend(id)
        // Going round in circles does not make the way back longer.
        trail = (trail + from).takeWhile { it != id }
        show(id)
    }

    private fun show(id: String) {
        settleCreation()
        openId = id
        drawing = false
        undoStack.clear()
    }

    fun draw() {
        undoStack.clear()
        drawing = true
    }

    fun create(pet: Boolean = false, me: Boolean = false) {
        val list = friends ?: return
        val friend = Friend(UUID.randomUUID().toString(), card = nextCardColor(list), pet = if (pet) PetLook() else null, me = me)
        created = friend
        undoStack.clear()
        identity = IdentityForm(friend)
    }

    /** From the first page of a new sheet to its drawing, whose changes can still be undone after a way back. */
    fun finishIdentity() {
        val friend = identity?.takeIf { it.valid }?.result() ?: return
        identity = null
        damaged = false
        keep(friend)
        filter = ListFilter.ALL
        trail = emptyList()
        openId = friend.id
        drawing = true
    }

    /** Leaves a new sheet without keeping anything of it. */
    fun abandon() {
        val friend = created ?: return
        created = null
        identity = null
        abandoning = false
        if (friends.orEmpty().any { it.id == friend.id }) delete(friend.id)
    }

    /** A reminder opens another sheet in the middle of a creation: what was started is kept, an untouched sheet is not. */
    private fun settleCreation() {
        val first = created ?: return
        val current = identity?.result() ?: open ?: first
        if (current == first) return abandon()
        keep(current)
        created = null
        identity = null
        abandoning = false
    }

    private fun keep(friend: Friend) {
        val list = friends ?: return
        if (list.any { it.id == friend.id }) update(friend.id) { friend } else replaceAll(listOf(friend) + list)
    }

    /** The sheet of the user: created the first time, opened afterwards. */
    fun openMe() {
        val list = friends ?: return
        list.me?.let { openFriend(it.id) } ?: create(me = true)
    }

    /** The "Terminé" button. */
    fun finishDrawing() {
        created = null
        drawing = false
    }

    /** The system back gesture; false when there is nothing to leave. */
    fun back(): Boolean {
        when {
            identity != null -> if (identity?.let { it.valid && it.result() == created } == true) abandon() else abandoning = true
            drawing && created != null -> {
                identity = open?.let(::IdentityForm)
                drawing = false
                openId = null
            }
            drawing -> finishDrawing()
            openId != null -> {
                openId = trail.lastOrNull()
                trail = trail.dropLast(1)
            }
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

    fun link(id: String, otherId: String, kinds: List<LinkKind>) {
        val list = friends ?: return
        val next = list.link(id, otherId, kinds)
        if (next != list) replaceAll(next)
    }

    /** An important date, on the sheets of [friendIds]. */
    fun saveMoment(moment: Moment, friendIds: List<String>) {
        val list = friends ?: return
        val next = list.withMoment(moment, friendIds)
        if (next != list) replaceAll(next)
    }

    fun deleteMoment(id: String) {
        friends?.let { replaceAll(it.withoutMoment(id)) }
    }

    fun setLook(look: Portrait) {
        val friend = open ?: return
        if (friend.portrait == look) return
        if (undoStack.size == MAX_UNDO) undoStack.removeAt(0)
        undoStack.add(friend.portrait)
        update(friend.id) { it.with(look) }
    }

    fun randomLook() {
        val friend = open ?: return
        setLook(if (friend.isPet) PetLook.random(Random.Default) else Look.random(Random.Default))
    }

    fun undo() {
        val look = undoStack.removeLastOrNullSafe() ?: return
        openId?.let { id -> update(id) { it.with(look) } }
    }

    fun delete(id: String) {
        trail = trail - id
        if (openId == id) {
            openId = trail.lastOrNull()
            trail = trail.dropLast(1)
            drawing = false
        }
        replaceAll(friends.orEmpty().without(id))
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
    private fun MutableList<Portrait>.removeLastOrNullSafe(): Portrait? = if (isEmpty()) null else removeAt(size - 1)

    private companion object {
        const val MAX_UNDO = 40
    }
}
