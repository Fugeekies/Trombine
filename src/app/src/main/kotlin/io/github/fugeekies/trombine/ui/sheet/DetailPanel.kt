package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.ClothColor
import io.github.fugeekies.trombine.domain.Detail
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.color
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.label
import io.github.fugeekies.trombine.ui.rgb

private const val MAX_DETAIL = 200

/** Writes a new detail, in [category] when one is open, or changes [initial]. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailPanel(initial: Detail?, category: Category?, pet: Boolean, onSave: (Detail) -> Unit, onDelete: () -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    var kind by rememberSaveable { mutableStateOf(initial?.kind ?: category?.kinds(pet)?.first() ?: DetailKind.GIFT) }
    var text by rememberSaveable { mutableStateOf(initial?.text.orEmpty()) }
    var swatch by rememberSaveable { mutableStateOf(initial?.color) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    fun save() {
        if (text.isBlank()) onClose() else onSave(Detail(kind, text.trim(), swatch.takeIf { kind == DetailKind.COLOR }, initial?.done == true && kind == DetailKind.GIFT))
    }
    BottomPanel(modifier) {
        Row(Modifier.fillMaxWidth(), Arrangement.End) {
            if (initial != null) RoundButton(Glyph.BIN, stringResource(R.string.delete_detail), onDelete)
            Spacer(Modifier.weight(1f))
            RoundButton(Glyph.CLOSE, stringResource(R.string.close), onClose)
        }
        FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
            // A note already written can move to another category.
            val choices = if (initial == null && category != null) category.kinds(pet) else DetailKind.entries.filter { if (pet) it.forPets else it.forPeople }
            choices.forEach { option ->
                val on = option == kind
                val chip = RoundedCornerShape(14.dp)
                Box(
                    Modifier.heightIn(min = 44.dp).clip(chip).background(option.color).border(3.dp, if (on) Palette.Ink else Color.Transparent, chip)
                        .selectable(on, role = Role.RadioButton) { kind = option }.padding(horizontal = 12.dp, vertical = 6.dp),
                    Alignment.Center,
                ) { Text(stringResource(option.label(pet)), fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
        if (kind == DetailKind.COLOR) {
            FlowRow(Modifier.selectableGroup()) {
                Swatch(null, swatch == null, stringResource(R.string.swatch_none)) { swatch = null }
                // Keeps a shade that is not in the palette (backup made elsewhere).
                (ClothColor.entries.map { it.rgb to stringResource(it.label()) } + listOfNotNull(initial?.color?.takeIf { c -> ClothColor.entries.none { it.rgb == c } }?.let { it to initial.text }))
                    .forEach { (value, name) ->
                        Swatch(rgb(value), swatch == value, name) {
                            swatch = value
                            if (text.isBlank()) text = name.replaceFirstChar(Char::uppercase)
                        }
                    }
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            PlainField(
                text, { text = it.take(MAX_DETAIL) }, stringResource(R.string.detail_label), Modifier.weight(1f).focusRequester(focus),
                hint = stringResource(R.string.detail_hint), singleLine = false,
                keyboard = KeyboardOptions(KeyboardCapitalization.Sentences, keyboardType = if (kind == DetailKind.PHONE || kind == DetailKind.VET) KeyboardType.Phone else KeyboardType.Text, imeAction = ImeAction.Done), actions = KeyboardActions(onDone = { save() }),
            )
            RoundButton(Glyph.CHECK, stringResource(R.string.save_detail), ::save)
        }
    }
}
