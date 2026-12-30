package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*

/** Beyond this number of friends, a name is quicker to type than to find. */
private const val MANY_FRIENDS = 8

/** Chooses a friend, then what they are to [friend]. [initialId] when the link already exists. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinkPanel(friend: Friend, friends: List<Friend>, initialId: String?, onSave: (String, List<LinkKind>) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    val others = remember(friends, friend.id) { friends.filter { it.id != friend.id }.sortedBy { normalize(it.displayName(resources)) } }
    var otherId by rememberSaveable { mutableStateOf(initialId) }
    var family by rememberSaveable { mutableStateOf(friend.linkWith(initialId, LinkGroup.FAMILY)) }
    var relation by rememberSaveable { mutableStateOf(friend.linkWith(initialId, LinkGroup.RELATION)) }
    var filter by rememberSaveable { mutableStateOf("") }
    val other = others.find { it.id == otherId }

    BottomPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val question = if (other == null) stringResource(R.string.link_choose)
            else stringResource(R.string.link_question, other.displayName(resources), friend.displayName(resources))
            Text(question, Modifier.weight(1f).semantics { heading() }, style = title(20.sp))
            if (initialId != null) RoundButton(Glyph.BIN, stringResource(R.string.delete_link), { onSave(initialId, emptyList()) })
            RoundButton(Glyph.CLOSE, stringResource(R.string.close), onClose)
        }
        if (initialId == null) {
            if (others.size > MANY_FRIENDS) {
                PlainField(filter, { filter = it }, stringResource(R.string.link_filter), hint = stringResource(R.string.link_filter), glyph = Glyph.SEARCH)
            }
            val shown = others.filter { normalize(filter) in normalize(it.displayName(resources)) || normalize(filter) in normalize(it.nickname) }
            LazyRow(Modifier.selectableGroup(), rememberLazyListState(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shown, key = { it.id }) { candidate ->
                    FriendTile(candidate, candidate.id == otherId) {
                        otherId = candidate.id
                        // A friend already linked keeps their links until something else is chosen.
                        family = friend.linkWith(candidate.id, LinkGroup.FAMILY)
                        relation = friend.linkWith(candidate.id, LinkGroup.RELATION)
                    }
                }
            }
        }
        if (other != null) {
            Kinds(LinkGroup.FAMILY, family) { family = it }
            Kinds(LinkGroup.RELATION, relation) { relation = it }
            PillButton(
                stringResource(R.string.ok), { onSave(other.id, listOfNotNull(family, relation)) },
                Modifier.align(Alignment.End), enabled = family != null || relation != null,
            )
        }
    }
}

private fun Friend.linkWith(id: String?, group: LinkGroup): LinkKind? = links.find { it.friendId == id && it.kind.group == group }?.kind

@Composable
private fun FriendTile(friend: Friend, selected: Boolean, onSelect: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.width(88.dp).clip(shape).background(friend.card.color).border(3.dp, if (selected) Palette.Ink else Color.Transparent, shape)
            .selectable(selected, role = Role.RadioButton, onClick = onSelect).padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(friend.look, AvatarCrop.BUST, Modifier.size(70.dp, 72.dp))
        Text(
            friend.displayName(LocalResources.current), Modifier.fillMaxWidth().background(Color.White.copy(alpha = .75f)).padding(6.dp),
            fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** One choice at most in each group; touching it again takes it back. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Kinds(group: LinkGroup, selected: LinkKind?, onSelect: (LinkKind?) -> Unit) {
    SectionTitle(stringResource(group.label()))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LinkKind.entries.filter { it.group == group }.forEach { kind ->
            val on = kind == selected
            val shape = RoundedCornerShape(14.dp)
            Box(
                Modifier.heightIn(min = 44.dp).clip(shape).background(group.color).border(3.dp, if (on) Palette.Ink else Color.Transparent, shape)
                    .toggleable(on, role = Role.Checkbox) { onSelect(if (it) kind else null) }.padding(horizontal = 12.dp, vertical = 6.dp),
                Alignment.Center,
            ) { Text(stringResource(kind.label()), fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}
