package io.github.fugeekies.trombine.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.Release
import io.github.fugeekies.trombine.platform.Language
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.components.ScreenTitle
import io.github.fugeekies.trombine.ui.title

/** What is known of a newer version. Unknown until the user asks. */
sealed interface UpdateState {
    data object Unknown : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data object Failed : UpdateState
    data class Available(val release: Release) : UpdateState
}

/** What the settings can do; the activity does it, since each one talks to the system. */
data class SettingsActions(
    val reminders: Boolean = false,
    val lock: Boolean = false,
    val onExport: () -> Unit = {},
    val onImport: () -> Unit = {},
    val onReminders: (Boolean) -> Unit = {},
    val onLock: (Boolean) -> Unit = {},
    val folders: Boolean = false,
    val onFolders: (Boolean) -> Unit = {},
    /** Tag of the chosen language, empty to follow the phone. */
    val language: String = "",
    val onLanguage: (String) -> Unit = {},
    /** The installed version. */
    val version: String = "",
    val update: UpdateState = UpdateState.Unknown,
    val onCheckUpdate: () -> Unit = {},
    val onDownload: (Release) -> Unit = {},
)

@Composable
fun SettingsScreen(actions: SettingsActions, me: Friend?, onMe: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenTitle(stringResource(R.string.settings_title), Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 22.dp)) {
            MeCard(me, onMe)
            Column(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(26.dp)).background(Palette.Yellow).padding(18.dp)) {
                Image(painterResource(R.drawable.logo_face), null, Modifier.offset((-8).dp, (-6).dp).size(92.dp))
                Text(stringResource(R.string.safe_title), style = title(23.sp))
                Text(stringResource(R.string.safe_text), Modifier.padding(top = 6.dp))
            }
            Line(R.string.export_title, R.string.export_text, Modifier.clickable(role = Role.Button, onClick = actions.onExport))
            Line(R.string.import_title, R.string.import_text, Modifier.clickable(role = Role.Button, onClick = actions.onImport))
            SheetStyle(actions.folders, actions.onFolders)
            LanguageChoice(actions.language, actions.onLanguage)
            Line(R.string.reminders_title, R.string.reminders_text, Modifier.toggleable(actions.reminders, role = Role.Switch, onValueChange = actions.onReminders), actions.reminders)
            Line(R.string.lock_title, R.string.lock_text, Modifier.toggleable(actions.lock, role = Role.Switch, onValueChange = actions.onLock), actions.lock)
            UpdateLine(actions)
        }
    }
}

@Composable
private fun SheetStyle(folders: Boolean, onChoose: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Text(stringResource(R.string.sheet_style_title), fontWeight = FontWeight.Bold)
        Text(stringResource(if (folders) R.string.style_folders_text else R.string.style_tabs_text), color = Palette.Muted, fontSize = 15.sp)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp).selectableGroup(), Arrangement.spacedBy(8.dp)) {
            listOf(false to R.string.style_tabs, true to R.string.style_folders).forEach { (value, label) ->
                Choice(stringResource(label), value == folders, Modifier.weight(1f)) { onChoose(value) }
            }
        }
    }
    HorizontalDivider(thickness = 2.dp, color = Palette.Field)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageChoice(language: String, onChoose: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Text(stringResource(R.string.language_title), fontWeight = FontWeight.Bold)
        FlowRow(Modifier.fillMaxWidth().padding(top = 10.dp).selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
            Choice(stringResource(R.string.language_phone), language.isEmpty()) { onChoose("") }
            Language.NAMES.forEach { (tag, name) -> Choice(name, tag == language) { onChoose(tag) } }
        }
    }
    HorizontalDivider(thickness = 2.dp, color = Palette.Field)
}

@Composable
private fun Choice(text: String, on: Boolean, modifier: Modifier = Modifier, onChoose: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier.heightIn(min = 48.dp).clip(shape).background(if (on) Palette.Selected else Palette.Field)
            .border(3.dp, if (on) Palette.Blue else Color.Transparent, shape).selectable(on, role = Role.RadioButton, onClick = onChoose).padding(horizontal = 14.dp, vertical = 8.dp),
        Alignment.Center,
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
private fun UpdateLine(actions: SettingsActions) {
    val state = actions.update
    val text = when (state) {
        UpdateState.Unknown -> stringResource(R.string.update_text, actions.version)
        UpdateState.Checking -> stringResource(R.string.update_checking)
        UpdateState.UpToDate -> stringResource(R.string.update_none, actions.version)
        UpdateState.Failed -> stringResource(R.string.update_failed)
        is UpdateState.Available -> stringResource(R.string.update_found_text)
    }
    val title = if (state is UpdateState.Available) stringResource(R.string.update_found_title, state.release.version) else stringResource(R.string.update_title)
    val onClick = { if (state is UpdateState.Available) actions.onDownload(state.release) else actions.onCheckUpdate() }
    // The answer comes later: a screen reader says it.
    Line(title, text, Modifier.semantics { liveRegion = LiveRegionMode.Polite }.clickable(state != UpdateState.Checking, role = Role.Button, onClick = onClick))
}

@Composable
private fun Line(title: Int, text: Int, action: Modifier, checked: Boolean? = null) = Line(stringResource(title), stringResource(text), action, checked)

@Composable
private fun Line(title: String, text: String, action: Modifier, checked: Boolean? = null) {
    Row(Modifier.fillMaxWidth().then(action).padding(vertical = 14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(text, color = Palette.Muted, fontSize = 15.sp)
        }
        if (checked != null) Switch(checked, null)
    }
    HorizontalDivider(thickness = 2.dp, color = Palette.Field)
}
