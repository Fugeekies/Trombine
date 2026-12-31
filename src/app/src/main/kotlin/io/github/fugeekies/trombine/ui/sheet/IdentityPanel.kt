package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Birthday
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.displayName
import io.github.fugeekies.trombine.ui.editor.MAX_NAME
import io.github.fugeekies.trombine.ui.title

/** Name, nickname or breed, and birthday, with the deletion of the sheet at the bottom. */
@Composable
fun IdentityPanel(friend: Friend, onSave: (Friend) -> Unit, onClose: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var name by rememberSaveable { mutableStateOf(friend.name) }
    var nickname by rememberSaveable { mutableStateOf(friend.nickname) }
    var breed by rememberSaveable { mutableStateOf(friend.breed) }
    var day by rememberSaveable { mutableStateOf(friend.birthday?.day?.toString().orEmpty()) }
    var month by rememberSaveable { mutableStateOf(friend.birthday?.month?.toString().orEmpty()) }
    var year by rememberSaveable { mutableStateOf(friend.birthday?.year?.toString().orEmpty()) }
    var deleting by rememberSaveable { mutableStateOf(false) }

    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text(stringResource(R.string.delete_friend_title, friend.displayName(LocalResources.current)), style = title(22.sp)) },
            text = { Text(stringResource(R.string.delete_friend_text)) },
            confirmButton = { TextButton(onDelete) { Text(stringResource(R.string.delete), color = Palette.Alert, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton({ deleting = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    val noBirthday = day.isEmpty() && month.isEmpty() && year.isEmpty()
    val valid = noBirthday || (day.isNotEmpty() && month.isNotEmpty() && Birthday.isValid(day.toInt(), month.toInt(), year.toIntOrNull()))
    BottomPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.identity_title), Modifier.weight(1f).semantics { heading() }, style = title(24.sp))
            RoundButton(Glyph.CLOSE, stringResource(R.string.close), onClose)
        }
        val words = KeyboardOptions(KeyboardCapitalization.Words)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Labelled(if (friend.isPet) R.string.pet_name else R.string.first_name, name, { name = it.take(MAX_NAME) }, words)
            if (friend.isPet) Labelled(R.string.breed, breed, { breed = it.take(MAX_NAME) }, words)
            else Labelled(R.string.nickname_label, nickname, { nickname = it.take(MAX_NAME) }, words)
        }
        SectionTitle(stringResource(R.string.birthday_label))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateField(R.string.day, day, 2, Modifier.weight(1f)) { day = it }
            DateField(R.string.month, month, 2, Modifier.weight(1f)) { month = it }
            DateField(R.string.year, year, 4, Modifier.weight(1.2f)) { year = it }
        }
        Text(stringResource(if (valid) R.string.birthday_help else R.string.birthday_invalid), color = if (valid) Palette.Muted else Palette.Alert, fontSize = 14.sp)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            TextButton({ deleting = true }) { Text(stringResource(R.string.delete_friend), color = Palette.Alert, fontWeight = FontWeight.Bold) }
            PillButton(
                stringResource(R.string.ok),
                { onSave(friend.copy(name = name.trim(), nickname = nickname.trim(), breed = breed.trim(), birthday = if (noBirthday) null else Birthday(day.toInt(), month.toInt(), year.toIntOrNull()))) },
                enabled = valid,
            )
        }
    }
}

@Composable
private fun RowScope.Labelled(label: Int, value: String, onChange: (String) -> Unit, keyboard: KeyboardOptions) {
    Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
        SectionTitle(stringResource(label))
        PlainField(value, onChange, stringResource(label), keyboard = keyboard)
    }
}

@Composable
internal fun DateField(label: Int, value: String, length: Int, modifier: Modifier, onChange: (String) -> Unit) {
    PlainField(
        value, { text -> onChange(text.filter { it in '0'..'9' }.take(length)) }, stringResource(label), modifier,
        hint = stringResource(label), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
