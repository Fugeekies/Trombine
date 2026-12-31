package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.LinkKind
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*

private const val FACES = 2

/** On the sheet, beside the portrait: the faces of the linked friends, or the way to add a first one. */
@Composable
fun LinksPill(friend: Friend, friends: List<Friend>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val linked = friend.linkedFriends(friends)
    Row(
        modifier.heightIn(min = 44.dp).clip(CircleShape).background(Color.White).clickable(role = Role.Button, onClick = onClick)
            .padding(start = if (linked.isEmpty()) 14.dp else 5.dp, end = if (linked.isEmpty()) 14.dp else 12.dp),
        Arrangement.spacedBy(6.dp), Alignment.CenterVertically,
    ) {
        if (linked.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
            linked.take(FACES).forEach {
                Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(it.card.color), Alignment.BottomCenter) {
                    Avatar(it.portrait, AvatarCrop.BUST, Modifier.size(29.dp, 30.dp))
                }
            }
        }
        // An animal says who it lives with, unless it is also linked to others.
        val onlyHome = linked.all { other -> friend.links.any { it.friendId == other.id && it.kind == LinkKind.HUMAN } }
        val text = when {
            linked.isEmpty() -> stringResource(R.string.add_link)
            onlyHome && linked.size == 1 -> stringResource(R.string.lives_with, linked.single().displayName(LocalResources.current))
            onlyHome -> pluralStringResource(R.plurals.lives_with_count, linked.size, linked.size)
            else -> pluralStringResource(R.plurals.links, linked.size, linked.size)
        }
        Text(
            text,
            lineHeight = 18.sp, fontWeight = FontWeight.Bold, maxLines = if (onlyHome) 2 else 1, overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(12.sp, 14.sp, .5.sp),
        )
    }
}

/** Family first. */
private fun Friend.linkedFriends(friends: List<Friend>): List<Friend> =
    links.sortedBy { it.kind }.map { it.friendId }.distinct().mapNotNull { id -> friends.find { it.id == id } }

/** The friends linked to [friend]: a touch opens their sheet, the pen changes the link and the bin deletes it from both sheets. */
@Composable
fun LinksPanel(
    friend: Friend, friends: List<Friend>, onOpen: (String) -> Unit, onEdit: (String) -> Unit, onDelete: (String) -> Unit, onAdd: () -> Unit,
    onClose: () -> Unit, modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }
    friends.find { it.id == deletingId }?.let { other ->
        DeleteDialog(
            stringResource(R.string.delete_link_title, other.displayName(resources)), stringResource(R.string.delete_link_text),
            onDelete = {
                deletingId = null
                onDelete(other.id)
            },
            onClose = { deletingId = null },
        )
    }
    BottomPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.links_title), Modifier.weight(1f).semantics { heading() }, style = title(24.sp))
            RoundButton(Glyph.CLOSE, stringResource(R.string.close), onClose)
        }
        friend.linkedFriends(friends).forEach { other ->
            val id = other.id
            val links = friend.links.filter { it.friendId == id }
            val name = other.displayName(resources)
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 64.dp).clip(RoundedCornerShape(18.dp)).background(other.card.color)
                    .clickable(onClickLabel = stringResource(R.string.open_sheet), role = Role.Button) { onOpen(id) }.padding(start = 10.dp),
                Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
            ) {
                Avatar(other.portrait, AvatarCrop.BUST, Modifier.align(Alignment.Bottom).size(56.dp, 58.dp))
                Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                    // One line per word at most: a long name gets smaller rather than broken.
                    Text(name, style = title(17.sp), maxLines = name.split(' ').size, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(11.sp, 17.sp, .5.sp))
                    Text(links.sortedBy { it.kind }.joinToString(", ") { resources.getString(it.kind.label()) }.asSentence(resources.getString(R.string.language_tag)), fontSize = 15.sp)
                }
                Row {
                    LinkButton(Glyph.PEN, stringResource(R.string.edit_link, name)) { onEdit(id) }
                    LinkButton(Glyph.BIN, stringResource(R.string.delete_link, name)) { deletingId = id }
                }
            }
        }
        Row(
            Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp)).background(Palette.Field).clickable(role = Role.Button, onClick = onAdd)
                .padding(horizontal = 13.dp, vertical = 8.dp),
            Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
        ) {
            GlyphIcon(Glyph.PLUS, 18.dp)
            Text(stringResource(R.string.add_link), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun LinkButton(glyph: Glyph, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
        Alignment.Center,
    ) { GlyphIcon(glyph, 18.dp) }
}

/** "Frère ou sœur, amis très proches" reads better with a single capital, but German nouns keep theirs. */
private fun String.asSentence(language: String) = if (language == "de") this else lowercase().replaceFirstChar(Char::uppercase)
