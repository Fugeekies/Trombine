package io.github.fugeekies.trombine.ui.sheet

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.domain.drawing.Pose
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.sin

private const val CLOSED = -2
private const val NEW = -1

/** A friend's sheet: who they are, then everything noted, section by section. */
@Composable
fun SheetScreen(
    friend: Friend, friends: List<Friend>, today: LocalDate, onChange: ((Friend) -> Friend) -> Unit, onLink: (String, List<LinkKind>) -> Unit,
    onOpen: (String) -> Unit, onDraw: () -> Unit, onBack: () -> Unit, onDelete: () -> Unit,
) {
    // Index of the detail being written: a position in the list, NEW or CLOSED.
    var editing by rememberSaveable(friend.id) { mutableIntStateOf(CLOSED) }
    var identity by rememberSaveable(friend.id) { mutableStateOf(false) }
    // The list of links stays open under the panel that changes one.
    var listing by rememberSaveable(friend.id) { mutableStateOf(false) }
    var linking by rememberSaveable(friend.id) { mutableStateOf(false) }
    // The friend whose link is being changed, null for a new link.
    var linkedId by rememberSaveable(friend.id) { mutableStateOf<String?>(null) }
    val scroll = key(friend.id) { rememberScrollState() }
    fun editLink(id: String?) {
        linkedId = id
        linking = true
    }

    Box(Modifier.fillMaxSize()) {
        val card = friend.card.color
        Column(
            // The colour above, the white of the paper below: neither shows a gap when the page is pulled.
            Modifier.fillMaxSize().drawBehind {
                drawRect(card)
                drawRect(Color.White, Offset(0f, size.height * .6f), Size(size.width, size.height * .4f))
            }.verticalScroll(scroll),
        ) {
            Header(friend, friends, today, onDraw, onBack, { identity = true }) {
                listing = true
                if (friend.links.isEmpty()) editLink(null)
            }
            Paper(friend, onChange) { editing = it }
        }
        if (identity) {
            BackHandler { identity = false }
            IdentityPanel(
                friend,
                onSave = { changed ->
                    onChange { it.copy(name = changed.name, nickname = changed.nickname, birthday = changed.birthday) }
                    identity = false
                },
                onClose = { identity = false },
                onDelete = onDelete,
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
            LinksPanel(friend, friends, onOpen, ::editLink, { editLink(null) }, { listing = false }, Modifier.align(Alignment.BottomCenter))
        } else if (editing == CLOSED) {
            PillButton(
                stringResource(R.string.note_detail), { editing = NEW },
                Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp), Glyph.PLUS, Palette.Ink, 54.dp,
            )
        } else {
            BackHandler { editing = CLOSED }
            DetailPanel(
                initial = friend.details.getOrNull(editing),
                onSave = { detail ->
                    val index = editing
                    onChange { it.copy(details = if (index in it.details.indices) it.details.toMutableList().apply { set(index, detail) } else it.details + detail) }
                    editing = CLOSED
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

@Composable
private fun Header(
    friend: Friend, friends: List<Friend>, today: LocalDate, onDraw: () -> Unit, onBack: () -> Unit, onIdentity: () -> Unit, onLinks: () -> Unit,
) {
    val resources = LocalResources.current
    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            RoundButton(Glyph.BACK, stringResource(R.string.back), onBack)
            Spacer(Modifier.weight(1f))
            RoundButton(Glyph.SETTINGS, stringResource(R.string.edit_identity), onIdentity)
            PillButton(stringResource(R.string.draw), onDraw, glyph = Glyph.PEN)
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp).heightIn(min = 292.dp)) {
            Column(Modifier.weight(1f).padding(top = 26.dp, bottom = 12.dp)) {
                val name = friend.displayName(resources)
                Text(name, style = title(if (name.length > 8) 30.sp else 42.sp))
                if (friend.nickname.isNotBlank()) Text(stringResource(R.string.nickname, friend.nickname), Modifier.padding(top = 4.dp))
                friend.birthday?.let {
                    Text(it.dateText(), Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
                    Text(it.next(today).countdown(resources))
                }
                Spacer(Modifier.height(8.dp))
                (mainTraits(resources, friend.look) + heightText(resources, friend.look.height)).forEach {
                    Text(it, Modifier.padding(vertical = 2.dp), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                if (friends.size > 1) LinksPill(friend, friends, onLinks, Modifier.padding(top = 8.dp))
            }
            // Bigger than its place: the feet are hidden by the paper, as if the friend stood behind it.
            Box(Modifier.align(Alignment.Bottom).width(180.dp).height(292.dp)) {
                Avatar(friend.look, AvatarCrop.FULL, Modifier.requiredSize(188.dp, 376.dp).offset(y = (-16).dp), hello(friend.id))
            }
        }
    }
}

/** The friend waves once when the sheet opens. */
@Composable
private fun hello(id: String): Pose {
    val time = remember(id) { Animatable(0f) }
    LaunchedEffect(id) { time.animateTo(1f, tween(1700)) }
    val t = time.value
    if (t == 0f || t == 1f) return Pose()
    val raise = minOf(1f, t / .2f, (1 - t) / .2f)
    return Pose(raise * raise * (3 - 2 * raise), 9 * sin(t * 6 * PI).toFloat())
}

@Composable
private fun Paper(friend: Friend, onChange: ((Friend) -> Friend) -> Unit, onEdit: (Int) -> Unit) {
    Box {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 400.dp).clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)).background(Color.White)
                .padding(start = 18.dp, end = 18.dp, top = 26.dp, bottom = 100.dp),
            Arrangement.spacedBy(20.dp),
        ) {
            if (friend.details.isEmpty()) Text(stringResource(R.string.empty_sheet), color = Palette.Muted)
            val byKind = friend.details.withIndex().groupBy { it.value.kind }
            DetailKind.entries.forEach { kind -> byKind[kind]?.let { Section(kind, it, onChange, onEdit) } }
        }
        PaperClip(Palette.Coral, 30.dp, Modifier.align(Alignment.TopEnd).offset((-30).dp, (-24).dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Section(kind: DetailKind, details: List<IndexedValue<Detail>>, onChange: ((Friend) -> Friend) -> Unit, onEdit: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(kind.label()))
        if (kind == DetailKind.GIFT) {
            Column {
                details.forEach { (index, gift) ->
                    GiftLine(gift.text, gift.done, { onChange { it.toggleGift(index) } }, onEdit = { onEdit(index) }, editLabel = "${stringResource(R.string.edit_detail)} ${gift.text}")
                }
            }
            return@Column
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            details.forEach { (index, detail) ->
                val alert = kind == DetailKind.ALLERGY
                CompositionLocalProvider(LocalContentColor provides if (alert) Color.White else Palette.Ink) {
                    Row(
                        Modifier.heightIn(min = 38.dp).clip(RoundedCornerShape(14.dp)).background(if (alert) Palette.Alert else kind.color)
                            .clickable(onClickLabel = stringResource(R.string.edit_detail), role = Role.Button) { onEdit(index) }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
                    ) {
                        detail.color?.let { Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(rgb(it))) }
                        Text(detail.text, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

fun Friend.toggleGift(index: Int): Friend =
    copy(details = details.mapIndexed { i, detail -> if (i == index) detail.copy(done = !detail.done) else detail })
