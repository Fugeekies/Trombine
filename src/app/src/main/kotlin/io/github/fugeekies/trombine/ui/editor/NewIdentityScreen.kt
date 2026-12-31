package io.github.fugeekies.trombine.ui.editor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.sheet.BirthdayFields
import io.github.fugeekies.trombine.ui.sheet.IdentityForm
import io.github.fugeekies.trombine.ui.sheet.NameField
import io.github.fugeekies.trombine.ui.sheet.SecondNameField
import io.github.fugeekies.trombine.ui.title

/** First page of a new sheet: who it is. The drawing comes next. */
@Composable
fun NewIdentityScreen(form: IdentityForm, onDraw: () -> Unit, onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    // Coming back from the drawing with a name, the keyboard would only hide the page.
    LaunchedEffect(Unit) { if (form.name.isEmpty()) focus.requestFocus() }
    // Everything scrolls, the button too: with the keyboard open on a small phone, little height is left.
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 24.dp), Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            RoundButton(Glyph.BACK, stringResource(R.string.back), onBack)
            ScreenTitle(stringResource(if (form.friend.me) R.string.me_title else if (form.friend.isPet) R.string.unnamed_pet else R.string.unnamed), Modifier.weight(1f))
        }
        NameField(form, field = Modifier.focusRequester(focus), style = title(22.sp))
        SecondNameField(form)
        BirthdayFields(form)
        PillButton(stringResource(R.string.draw), onDraw, Modifier.fillMaxWidth(), Glyph.PEN, height = 54.dp, enabled = form.valid)
    }
}

@Composable
fun AbandonDialog(onAbandon: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(R.string.abandon_title), style = title(22.sp)) },
        text = { Text(stringResource(R.string.abandon_text)) },
        confirmButton = { TextButton(onAbandon) { Text(stringResource(R.string.abandon), color = Palette.Alert, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onKeep) { Text(stringResource(R.string.keep_going)) } },
    )
}
