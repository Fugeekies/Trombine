package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.displayName
import io.github.fugeekies.trombine.ui.title

/** Name, nickname or breed, and birthday, with the deletion of the sheet at the bottom. */
@Composable
fun IdentityPanel(friend: Friend, onSave: (Friend) -> Unit, onClose: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val form = rememberSaveable(saver = IdentityForm.saver(friend)) { IdentityForm(friend) }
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

    BottomPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.identity_title), Modifier.weight(1f).semantics { heading() }, style = title(24.sp))
            RoundButton(Glyph.CLOSE, stringResource(R.string.close), onClose)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NameField(form, Modifier.weight(1f))
            SecondNameField(form, Modifier.weight(1f))
        }
        BirthdayFields(form)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            TextButton({ deleting = true }) { Text(stringResource(R.string.delete_friend), color = Palette.Alert, fontWeight = FontWeight.Bold) }
            PillButton(stringResource(R.string.ok), { onSave(form.result()) }, enabled = form.valid)
        }
    }
}
