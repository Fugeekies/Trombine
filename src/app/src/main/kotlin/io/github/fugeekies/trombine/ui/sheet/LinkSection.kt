package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*

/** The friends linked to [friend], family first: a touch opens their sheet, the pen changes the link. */
@Composable
fun LinkSection(friend: Friend, friends: List<Friend>, onOpen: (String) -> Unit, onEdit: (String) -> Unit, onAdd: () -> Unit) {
    val resources = LocalResources.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.links_title))
        val linked = friend.links.groupBy { it.friendId }.entries.sortedBy { (_, links) -> links.minOf { it.kind } }
        linked.forEach { (id, links) ->
            val other = friends.find { it.id == id } ?: return@forEach
            val name = other.displayName(resources)
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 64.dp).clip(RoundedCornerShape(18.dp)).background(other.card.color)
                    .clickable(onClickLabel = stringResource(R.string.open_sheet), role = Role.Button) { onOpen(id) }.padding(start = 10.dp),
                Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
            ) {
                Avatar(other.look, AvatarCrop.BUST, Modifier.align(Alignment.Bottom).size(56.dp, 58.dp))
                Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                    Text(name, style = title(17.sp))
                    Text(links.sortedBy { it.kind }.joinToString(", ") { resources.getString(it.kind.label()) }.asSentence(), fontSize = 15.sp)
                }
                Box(
                    Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { onEdit(id) }
                        .semantics { contentDescription = resources.getString(R.string.edit_link, name) },
                    Alignment.Center,
                ) { GlyphIcon(Glyph.PEN, 18.dp) }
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

/** "Frère ou sœur, Amis très proches" reads better with a single capital. */
private fun String.asSentence() = lowercase().replaceFirstChar(Char::uppercase)
