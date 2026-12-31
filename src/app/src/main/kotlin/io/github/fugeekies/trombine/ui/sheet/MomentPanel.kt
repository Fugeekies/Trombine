package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import java.util.UUID

private const val MAX_TITLE = 100
private const val YEAR_LENGTH = 4

/** Beyond this number of friends, a name is quicker to type than to find. */
private const val MANY_FRIENDS = 8

/** Writes an important date of [friend], or changes [initial], and says who else was there. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MomentPanel(friend: Friend, friends: List<Friend>, initial: Moment?, onSave: (Moment, List<String>) -> Unit, onDelete: () -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    var text by rememberSaveable { mutableStateOf(initial?.title.orEmpty()) }
    var day by rememberSaveable { mutableStateOf(initial?.date?.day?.toString().orEmpty()) }
    var month by rememberSaveable { mutableStateOf(initial?.date?.month?.toString().orEmpty()) }
    var year by rememberSaveable { mutableStateOf(initial?.date?.year?.toString().orEmpty()) }
    var season by rememberSaveable { mutableStateOf(initial?.date?.season) }
    val before = remember(friend.id, initial?.id) { initial?.let { friends.sharing(it.id) }.orEmpty().filter { it.id != friend.id } }
    var withIds by rememberSaveable { mutableStateOf(before.map { it.id }) }
    var filter by rememberSaveable { mutableStateOf("") }
    var deleting by rememberSaveable { mutableStateOf(false) }

    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text(stringResource(R.string.delete_moment_title), style = title(22.sp)) },
            text = { Text(stringResource(R.string.delete_moment_text, before.joinToString(", ") { it.displayName(resources) })) },
            confirmButton = { TextButton(onDelete) { Text(stringResource(R.string.delete), color = Palette.Alert, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton({ deleting = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    val valid = MomentDate.isValid(year.toIntOrNull() ?: 0, month.toIntOrNull(), day.toIntOrNull(), season)
    // Not before the whole date is typed: a year being written is not a mistake.
    val impossible = !valid && year.length == YEAR_LENGTH && (day.isEmpty() || month.isNotEmpty())
    BottomPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.moment_title), Modifier.weight(1f).semantics { heading() }, style = title(22.sp))
            // On the sheets of others too, it deserves a question.
            if (initial != null) RoundButton(Glyph.BIN, stringResource(R.string.delete_moment), { if (before.isEmpty()) onDelete() else deleting = true })
            RoundButton(Glyph.CLOSE, stringResource(R.string.close), onClose)
        }
        PlainField(
            text, { text = it.take(MAX_TITLE) }, stringResource(R.string.moment_label), Modifier.fillMaxWidth(),
            hint = stringResource(R.string.moment_hint), keyboard = KeyboardOptions(KeyboardCapitalization.Sentences), singleLine = false,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateField(R.string.day, day, 2, Modifier.weight(1f)) {
                day = it
                season = null
            }
            DateField(R.string.month, month, 2, Modifier.weight(1f)) {
                month = it
                season = null
            }
            DateField(R.string.year, year, YEAR_LENGTH, Modifier.weight(1.2f)) { year = it }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Season.entries.forEach { option ->
                val on = option == season
                val shape = RoundedCornerShape(14.dp)
                Box(
                    Modifier.heightIn(min = 44.dp).clip(shape).background(Category.DATES.paper).border(3.dp, if (on) Palette.Ink else Color.Transparent, shape)
                        .toggleable(on, role = Role.Checkbox) {
                            season = if (it) option else null
                            day = ""
                            month = ""
                        }.padding(horizontal = 12.dp, vertical = 6.dp),
                    Alignment.Center,
                ) { Text(stringResource(option.label()).replaceFirstChar(Char::uppercase), fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
        Text(stringResource(if (impossible) R.string.birthday_invalid else R.string.moment_help), color = if (impossible) Palette.Alert else Palette.Muted, fontSize = 14.sp)
        // Those already there come first, and do not move while they are being chosen.
        val others = remember(friends, friend.id) { friends.filter { it.id != friend.id }.sortedWith(compareBy({ it !in before }, { !it.me }, { normalize(it.displayName(resources)) })) }
        if (others.isNotEmpty()) {
            SectionTitle(stringResource(R.string.moment_who))
            if (others.size > MANY_FRIENDS) PlainField(filter, { filter = it }, stringResource(R.string.link_filter), hint = stringResource(R.string.link_filter), glyph = Glyph.SEARCH)
            val shown = others.filter { normalize(filter) in normalize(it.tileName(resources)) || normalize(filter) in normalize(it.displayName(resources)) || normalize(filter) in normalize(it.nickname) }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shown, key = { it.id }) { other ->
                    PresentTile(other, other.id in withIds) { withIds = if (it) withIds + other.id else withIds - other.id }
                }
            }
        }
        PillButton(
            stringResource(R.string.ok),
            {
                val date = MomentDate(year.toInt(), month.toIntOrNull(), day.toIntOrNull(), season)
                onSave(Moment(initial?.id ?: UUID.randomUUID().toString(), text.trim(), date), withIds + friend.id)
            },
            Modifier.align(Alignment.End), enabled = valid && text.isNotBlank(),
        )
    }
}

@Composable
private fun PresentTile(friend: Friend, present: Boolean, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.width(80.dp).clip(shape).background(friend.card.color).border(3.dp, if (present) Palette.Ink else Color.Transparent, shape)
            .toggleable(present, role = Role.Checkbox, onValueChange = onChange).padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(friend.portrait, AvatarCrop.BUST, Modifier.size(54.dp, 56.dp))
        Text(
            friend.tileName(LocalResources.current), Modifier.fillMaxWidth().background(Color.White.copy(alpha = .75f)).padding(6.dp),
            fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}
