package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.inOrder
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import java.time.LocalDate

/** Room at the bottom of a page for the "Noter un détail" button. */
private val BUTTON_ROOM = 100.dp
private val CLIPS = 24.dp

/** One category at a time, chosen by its coloured tab. The tabs stay in sight when the page is scrolled. */
@Composable
fun TabbedSheet(
    friend: Friend, friends: List<Friend>, today: LocalDate, selected: Category, actions: HeaderActions,
    onSelect: (Category) -> Unit, onChange: ((Friend) -> Friend) -> Unit, onEdit: (Int) -> Unit, onMoment: (String) -> Unit,
) {
    val card = friend.card.color
    val list = key(friend.id) { rememberLazyListState() }
    val stuck by remember(list) { derivedStateOf { list.firstVisibleItemIndex > 0 } }
    LazyColumn(Modifier.fillMaxSize().twoColours(card, selected.paper), list) {
        item { SheetHeader(friend, friends, today, actions, under = 10.dp, clips = CLIPS) }
        stickyHeader {
            // As wide as their names need: seven equal tabs would leave no room for "Allergies".
            val measurer = rememberTextMeasurer()
            val style = LocalTextStyle.current.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(
                Modifier.fillMaxWidth().background(if (stuck) card else Color.Transparent).selectableGroup().height(58.dp).padding(horizontal = 4.dp),
                Arrangement.spacedBy(2.dp), Alignment.Bottom,
            ) {
                Category.all(friend.isPet).forEach {
                    TabFlap(it, it == selected, card, Modifier.weight(measurer.measure(stringResource(it.label), style).size.width.toFloat())) { onSelect(it) }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(selected.paper).heightIn(min = 300.dp).padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = BUTTON_ROOM)) {
                if (selected == Category.DATES) MomentList(friend, friends, onMoment) else DetailList(friend, selected, onChange, onEdit)
            }
        }
    }
}

@Composable
private fun TabFlap(category: Category, selected: Boolean, card: Color, modifier: Modifier, onSelect: () -> Unit) {
    Box(modifier.height(if (selected) 58.dp else 52.dp)) {
        Box(
            Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(if (selected) category.paper else lerp(card, category.paper, .72f))
                .selectable(selected, role = Role.Tab, onClick = onSelect).padding(start = 1.dp, end = 1.dp, top = if (selected) 16.dp else 12.dp),
            Alignment.Center,
        ) {
            Text(
                stringResource(category.label), color = if (selected) Palette.Ink else Palette.Muted, fontWeight = FontWeight.Bold, maxLines = 1,
                autoSize = TextAutoSize.StepBased(9.sp, if (selected) 14.sp else 13.sp, .5.sp),
            )
        }
        PaperClip(category.clip, if (selected) 26.dp else 20.dp, Modifier.align(Alignment.TopCenter).offset(y = if (selected) (-28).dp else (-22).dp))
    }
}

/** Every category at a glance, as folders with a preview. */
@Composable
fun FolderSheet(friend: Friend, friends: List<Friend>, today: LocalDate, actions: HeaderActions, onOpen: (Category) -> Unit) {
    val scroll = key(friend.id) { rememberScrollState() }
    Column(Modifier.fillMaxSize().twoColours(friend.card.color, Color.White).verticalScroll(scroll)) {
        SheetHeader(friend, friends, today, actions, under = 20.dp, clips = 0.dp)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)).background(Color.White)
                .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = BUTTON_ROOM),
            Arrangement.spacedBy(22.dp),
        ) {
            Category.all(friend.isPet).chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), Arrangement.spacedBy(12.dp)) {
                    pair.forEach { FolderTile(friend, it, Modifier.weight(1f)) { onOpen(it) } }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FolderTile(friend: Friend, category: Category, modifier: Modifier, onOpen: () -> Unit) {
    val kinds = category.kinds(friend.isPet)
    // What is still to be known first: a gift already given is no longer an idea.
    val texts = if (category == Category.DATES) friend.moments.inOrder().map { it.title } else friend.details.filter { it.kind in kinds && !it.done }.sortedBy { kinds.indexOf(it.kind) }.map { it.text }
    Box(modifier.fillMaxHeight()) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight().heightIn(min = 116.dp).clip(RoundedCornerShape(20.dp)).background(category.paper)
                .clickable(role = Role.Button, onClick = onOpen).padding(start = 14.dp, end = 12.dp, top = 20.dp, bottom = 12.dp),
            Arrangement.spacedBy(5.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(category.label), Modifier.weight(1f), style = title(18.sp))
                if (texts.isNotEmpty()) {
                    Text("${texts.size}", Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 9.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                if (texts.isEmpty()) stringResource(R.string.nothing_yet) else texts.joinToString(", "),
                fontSize = 14.sp, lineHeight = 19.sp, maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
        }
        PaperClip(category.clip, 22.dp, Modifier.offset(14.dp, (-16).dp))
    }
}

/** A folder, opened over the whole sheet. */
@Composable
fun OpenFolder(
    friend: Friend, friends: List<Friend>, category: Category, onBack: () -> Unit,
    onChange: ((Friend) -> Friend) -> Unit, onEdit: (Int) -> Unit, onMoment: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(category.paper)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            RoundButton(Glyph.BACK, stringResource(R.string.back_to_sheet), onBack)
            ScreenTitle(stringResource(category.label), Modifier.weight(1f))
            PaperClip(category.clip, 26.dp)
            Avatar(friend.portrait, AvatarCrop.BUST, Modifier.size(52.dp, 54.dp))
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = BUTTON_ROOM)) {
            if (category == Category.DATES) MomentList(friend, friends, onMoment) else DetailList(friend, category, onChange, onEdit)
        }
    }
}

/** One colour above, the other below: neither shows a gap when the page is pulled. */
private fun Modifier.twoColours(above: Color, below: Color) = drawBehind {
    drawRect(above)
    drawRect(below, Offset(0f, size.height * .6f), Size(size.width, size.height * .4f))
}
