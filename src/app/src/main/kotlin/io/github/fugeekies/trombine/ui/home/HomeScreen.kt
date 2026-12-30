package io.github.fugeekies.trombine.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import java.time.LocalDate

private val WELCOME = Look(SkinTone.GOLDEN, Face.HEART, Hair.CURLY, eyes = EyeColor.GREEN, mouth = Mouth.LAUGH, top = Top.STRIPES, topColor = ClothColor.CORAL, build = 30)

@Composable
fun HomeScreen(friends: List<Friend>, query: String, damaged: Boolean, today: LocalDate, onQuery: (String) -> Unit, onOpen: (String) -> Unit, onCreate: () -> Unit) {
    val resources = LocalResources.current
    val results = remember(friends, query) { search(friends, query, { resources.getString(it.label()) }) { searchableTraits(resources, it) } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo), null, Modifier.size(40.dp))
            ScreenTitle(stringResource(R.string.friends_title), Modifier.weight(1f))
            RoundButton(Glyph.PLUS, stringResource(R.string.add_friend), onCreate)
        }
        if (friends.isNotEmpty()) {
            PlainField(
                query, onQuery, stringResource(R.string.search_label), Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 12.dp),
                hint = stringResource(R.string.search_hint), glyph = Glyph.SEARCH, keyboard = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
        LazyVerticalGrid(
            GridCells.Fixed(2), Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            fun full(content: @Composable () -> Unit) = item(span = { GridItemSpan(maxLineSpan) }) { content() }
            when {
                query.isNotBlank() -> {
                    if (results.isEmpty()) full { Text(stringResource(R.string.search_nobody), Modifier.padding(horizontal = 6.dp, vertical = 20.dp), Palette.Muted) }
                    items(results, key = { it.friend.id }, span = { GridItemSpan(maxLineSpan) }) { ResultRow(it, friends, onOpen) }
                }
                friends.isEmpty() -> full { Welcome(damaged, onCreate) }
                else -> {
                    val next = friends.byNextBirthday(today).first()
                    next.birthday?.next(today)?.let { full { NextBirthdayCard(next, it, onOpen) } }
                    items(friends, key = { it.id }) { FriendCard(it, onOpen) }
                }
            }
        }
    }
}

@Composable
private fun Welcome(damaged: Boolean, onCreate: () -> Unit) {
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
        if (damaged) {
            Text(stringResource(R.string.damaged), Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Palette.Alert).padding(16.dp), Color.White)
        }
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(Palette.Yellow), Alignment.BottomCenter) {
            Avatar(WELCOME, AvatarCrop.FULL, Modifier.padding(top = 4.dp).size(170.dp, 340.dp))
        }
        Text(stringResource(R.string.empty_title), style = title(28.sp), textAlign = TextAlign.Center)
        Text(stringResource(R.string.empty_text), textAlign = TextAlign.Center, color = Palette.Muted)
        PillButton(stringResource(R.string.draw), onCreate, glyph = Glyph.PEN, height = 54.dp)
    }
}

@Composable
private fun NextBirthdayCard(friend: Friend, next: NextBirthday, onOpen: (String) -> Unit) {
    val resources = LocalResources.current
    val name = friend.displayName(resources)
    val days = inDays(resources, next.inDays)
    val ideas = friend.giftIdeas.size
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        BustRow(friend, Palette.Blue, { onOpen(friend.id) }, Modifier.padding(bottom = 26.dp)) {
            val text = next.age?.let { resources.getString(R.string.next_birthday_age, name, resources.getQuantityString(R.plurals.years, it, it), days) }
                ?: resources.getString(R.string.next_birthday, name, days)
            Text(text, style = title(19.sp))
            Text(if (ideas == 0) stringResource(R.string.no_gift_idea) else resources.getQuantityString(R.plurals.gift_ideas, ideas, ideas), fontSize = 15.sp)
        }
    }
}

@Composable
private fun ResultRow(result: SearchResult, friends: List<Friend>, onOpen: (String) -> Unit) {
    val resources = LocalResources.current
    val friend = result.friend
    BustRow(friend, friend.card.color, { onOpen(friend.id) }, Modifier.padding(bottom = 10.dp), 104) {
        Text(friend.displayName(resources), style = title(19.sp))
        result.matches.forEach { match ->
            val (kind, text) = when (match) {
                is Match.InDetail -> resources.getString(match.detail.kind.label()) to match.detail.text
                is Match.InLook -> resources.getString(R.string.match_look) to match.text
                is Match.InLink -> resources.getString(match.link.kind.label()) to friends.first { it.id == match.link.friendId }.displayName(resources)
                Match.InName -> resources.getString(R.string.match_name) to friend.nickname.ifBlank { friend.name }
            }
            val allergy = match is Match.InDetail && match.detail.kind == DetailKind.ALLERGY
            Text(
                resources.getString(R.string.match, kind, text),
                if (allergy) Modifier.padding(vertical = 2.dp).clip(RoundedCornerShape(9.dp)).background(Palette.Alert).padding(horizontal = 9.dp, vertical = 2.dp) else Modifier,
                if (allergy) Color.White else Color.Unspecified, fontSize = 15.sp, fontWeight = if (allergy) FontWeight.Bold else null,
            )
        }
    }
}

@Composable
private fun BustRow(friend: Friend, color: Color, onClick: () -> Unit, modifier: Modifier, minHeight: Int = 88, content: @Composable ColumnScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth().heightIn(min = minHeight.dp).height(IntrinsicSize.Min).clip(RoundedCornerShape(24.dp)).background(color)
            .clickable(role = Role.Button, onClick = onClick).padding(start = 10.dp, end = 16.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
    ) {
        Avatar(friend.look, AvatarCrop.BUST, Modifier.align(Alignment.Bottom).size(84.dp, 88.dp))
        Column(Modifier.weight(1f).padding(vertical = 12.dp), Arrangement.spacedBy(3.dp), content = content)
    }
}

@Composable
private fun FriendCard(friend: Friend, onOpen: (String) -> Unit) {
    Box(Modifier.padding(bottom = 18.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(friend.card.color)
                .clickable(role = Role.Button) { onOpen(friend.id) }.padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 4.dp),
        ) {
            Avatar(friend.look, AvatarCrop.BUST, Modifier.fillMaxWidth().height(142.dp))
            Text(
                friend.displayName(LocalResources.current),
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 7.dp),
                style = title(18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        PaperClip(Palette.Ink, 24.dp, Modifier.offset(18.dp, (-14).dp))
    }
}
