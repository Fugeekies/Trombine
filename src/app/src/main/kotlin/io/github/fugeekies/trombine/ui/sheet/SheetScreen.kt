package io.github.fugeekies.trombine.ui.sheet

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.LinkKind
import io.github.fugeekies.trombine.domain.Moment
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.color
import io.github.fugeekies.trombine.ui.components.Glyph
import io.github.fugeekies.trombine.ui.components.PillButton
import io.github.fugeekies.trombine.ui.displayName
import java.time.LocalDate

private const val CLOSED = -2
private const val NEW = -1

/** The sheet of a friend or an animal: who they are, then everything noted, in tabs or in folders. [onTop] gets the colour to show behind the clock. */
@Composable
fun SheetScreen(
    friend: Friend, friends: List<Friend>, today: LocalDate, folders: Boolean, onTop: (Color) -> Unit, onChange: ((Friend) -> Friend) -> Unit, onLink: (String, List<LinkKind>) -> Unit,
    onMoment: (Moment, List<String>) -> Unit, onDeleteMoment: (String) -> Unit,
    onOpen: (String) -> Unit, onDraw: () -> Unit, onBack: () -> Unit, onDelete: () -> Unit,
) {
    // Index of the detail being written: a position in the list, NEW or CLOSED.
    var editing by rememberSaveable(friend.id) { mutableIntStateOf(CLOSED) }
    // The important date being written: its id, empty for a new one.
    var dating by rememberSaveable(friend.id) { mutableStateOf<String?>(null) }
    var identity by rememberSaveable(friend.id) { mutableStateOf(false) }
    var deleting by rememberSaveable(friend.id) { mutableStateOf(false) }
    // The list of links stays open under the panel that changes one.
    var listing by rememberSaveable(friend.id) { mutableStateOf(false) }
    var linking by rememberSaveable(friend.id) { mutableStateOf(false) }
    // The friend whose link is being changed, null for a new link.
    var linkedId by rememberSaveable(friend.id) { mutableStateOf<String?>(null) }
    var tab by rememberSaveable(friend.id) { mutableStateOf(Category.TASTES) }
    var folder by rememberSaveable(friend.id) { mutableStateOf<Category?>(null) }
    val opened = folder.takeIf { folders }
    val top = opened?.paper ?: friend.card.color
    LaunchedEffect(top) { onTop(top) }
    fun editLink(id: String?) {
        linkedId = id
        linking = true
    }

    if (deleting) {
        DeleteDialog(
            stringResource(R.string.delete_friend_title, friend.displayName(LocalResources.current)), stringResource(R.string.delete_friend_text),
            onDelete, { deleting = false },
        )
    }
    Box(Modifier.fillMaxSize()) {
        val actions = HeaderActions(onDraw, onBack, { deleting = true }, { identity = true }) {
            listing = true
            if (friend.links.isEmpty()) editLink(null)
        }
        when {
            opened != null -> {
                BackHandler { folder = null }
                OpenFolder(friend, friends, opened, { folder = null }, onChange, { editing = it }) { dating = it }
            }
            folders -> FolderSheet(friend, friends, today, actions) { folder = it }
            else -> TabbedSheet(friend, friends, today, tab, actions, { tab = it }, onChange, { editing = it }) { dating = it }
        }
        if (identity) {
            BackHandler { identity = false }
            IdentityPanel(
                friend,
                onSave = { changed ->
                    onChange { it.copy(name = changed.name, nickname = changed.nickname, breed = changed.breed, birthday = changed.birthday) }
                    identity = false
                },
                onClose = { identity = false },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        } else if (linking) {
            BackHandler { linking = false }
            LinkPanel(
                friend, friends, linkedId,
                onSave = { id, kinds ->
                    onLink(id, kinds)
                    linking = false
                },
                onClose = { linking = false },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        } else if (listing && friend.links.isNotEmpty()) {
            BackHandler { listing = false }
            LinksPanel(friend, friends, onOpen, ::editLink, { onLink(it, emptyList()) }, { editLink(null) }, { listing = false }, Modifier.align(Alignment.BottomCenter))
        } else if (dating != null) {
            BackHandler { dating = null }
            MomentPanel(
                friend, friends, friend.moments.find { it.id == dating },
                onSave = { moment, ids ->
                    onMoment(moment, ids)
                    dating = null
                },
                onDelete = {
                    dating?.let(onDeleteMoment)
                    dating = null
                },
                onClose = { dating = null },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        } else if (editing == CLOSED) {
            val dates = (if (folders) opened else tab) == Category.DATES
            PillButton(
                stringResource(if (dates) R.string.add_moment else R.string.note_detail), { if (dates) dating = "" else editing = NEW },
                Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp), Glyph.PLUS, Palette.Ink, 54.dp,
            )
        } else {
            BackHandler { editing = CLOSED }
            DetailPanel(
                initial = friend.details.getOrNull(editing),
                // The important dates have their own panel: from there, any kind of detail can be chosen.
                category = (if (folders) opened else tab).takeIf { it != Category.DATES },
                pet = friend.isPet,
                onSave = { detail ->
                    val index = editing
                    onChange { it.copy(details = if (index in it.details.indices) it.details.toMutableList().apply { set(index, detail) } else it.details + detail) }
                    editing = CLOSED
                    // Shows where the note went.
                    Category.of(detail.kind, friend.isPet)?.let {
                        tab = it
                        if (opened != null) folder = it
                    }
                },
                onDelete = {
                    val index = editing
                    onChange { it.copy(details = it.details.filterIndexed { i, _ -> i != index }) }
                    editing = CLOSED
                },
                onClose = { editing = CLOSED },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

