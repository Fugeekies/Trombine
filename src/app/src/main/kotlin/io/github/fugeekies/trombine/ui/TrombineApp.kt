package io.github.fugeekies.trombine.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.me
import io.github.fugeekies.trombine.ui.components.Glyph
import io.github.fugeekies.trombine.ui.components.GlyphIcon
import io.github.fugeekies.trombine.ui.components.PillButton
import io.github.fugeekies.trombine.ui.editor.AbandonDialog
import io.github.fugeekies.trombine.ui.editor.EditorScreen
import io.github.fugeekies.trombine.ui.editor.NewIdentityScreen
import io.github.fugeekies.trombine.ui.gifts.GiftsScreen
import io.github.fugeekies.trombine.ui.home.HomeScreen
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import io.github.fugeekies.trombine.ui.settings.SettingsScreen
import io.github.fugeekies.trombine.ui.sheet.SheetScreen
import io.github.fugeekies.trombine.ui.sheet.toggleGift
import java.time.LocalDate

@Composable
fun TrombineApp(model: TrombineViewModel, today: LocalDate, settings: SettingsActions) {
    val friends = model.friends
    val open = model.open
    val identity = model.identity
    BackHandler(model.identity != null || open != null || model.tab != Tab.FRIENDS || model.query.isNotEmpty()) { model.back() }
    // The colour of the sheet goes up behind the clock.
    var sheetTop by remember(open?.id) { mutableStateOf(open?.card?.color ?: Color.White) }
    val top = if (open != null && !model.drawing) sheetTop else Color.White
    Box(Modifier.fillMaxSize().background(Color.White), Alignment.TopCenter) {
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.safeDrawing).background(top))
        Column(Modifier.fillMaxSize().safeDrawingPadding().widthIn(max = 600.dp)) {
            when {
                friends == null -> Unit
                identity != null -> {
                    NewIdentityScreen(identity, model::finishIdentity) { model.back() }
                    if (model.abandoning) AbandonDialog(model::abandon) { model.abandoning = false }
                }
                open != null && model.drawing -> EditorScreen(open, model.canUndo, model::setLook, model::undo, model::randomLook, model::finishDrawing)
                open != null -> SheetScreen(
                    open, friends, today, settings.folders, { sheetTop = it }, { change -> model.update(open.id, change) }, { id, kinds -> model.link(open.id, id, kinds) },
                    model::saveMoment, model::deleteMoment,
                    model::openLinked, model::draw, { model.back() },
                ) { model.delete(open.id) }
                else -> {
                    Box(Modifier.weight(1f)) {
                        when (model.tab) {
                            Tab.FRIENDS -> HomeScreen(friends, model.query, model.filter, model.damaged, today, { model.query = it }, { model.filter = it }, model::openFriend) { model.create(it) }
                            Tab.GIFTS -> GiftsScreen(friends, today) { id, index -> model.update(id) { it.toggleGift(index) } }
                            Tab.SETTINGS -> SettingsScreen(settings, friends.me, model::openMe)
                        }
                    }
                    BottomBar(model.tab) { model.tab = it }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    HorizontalDivider(thickness = 2.dp, color = Palette.Field)
    Row(Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 10.dp, vertical = 8.dp)) {
        Tab.entries.forEach { tab ->
            val (glyph, label) = when (tab) {
                Tab.FRIENDS -> Glyph.PEOPLE to R.string.tab_friends
                Tab.GIFTS -> Glyph.GIFT to R.string.tab_gifts
                Tab.SETTINGS -> Glyph.SETTINGS to R.string.tab_settings
            }
            val color = if (tab == selected) Palette.Blue else Palette.Muted
            Column(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp)).selectable(tab == selected, role = Role.Tab) { onSelect(tab) },
                Arrangement.spacedBy(2.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
            ) {
                GlyphIcon(glyph, tint = color)
                Text(stringResource(label), color = color, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LockScreen(onUnlock: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Palette.Yellow).safeDrawingPadding(), Arrangement.spacedBy(28.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.logo), null, Modifier.size(150.dp))
        Text(stringResource(R.string.app_name), style = title(44.sp))
        PillButton(stringResource(R.string.unlock), onUnlock, color = Palette.Ink, height = 54.dp)
    }
}
