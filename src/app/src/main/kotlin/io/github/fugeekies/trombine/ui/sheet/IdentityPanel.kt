package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.title

/** Name, nickname or breed, and birthday. */
@Composable
fun IdentityPanel(friend: Friend, onSave: (Friend) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val form = rememberSaveable(saver = IdentityForm.saver(friend)) { IdentityForm(friend) }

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
        PillButton(stringResource(R.string.ok), { onSave(form.result()) }, Modifier.align(Alignment.End), enabled = form.valid)
    }
}
