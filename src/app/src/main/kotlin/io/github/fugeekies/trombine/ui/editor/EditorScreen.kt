package io.github.fugeekies.trombine.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import kotlin.math.roundToInt

const val MAX_NAME = 24

private enum class EditorTab(val label: Int, val pet: Boolean = false) {
    HAIR(R.string.tab_hair), FACE(R.string.tab_face), BODY(R.string.tab_body), CLOTHES(R.string.tab_clothes), ACCESSORIES(R.string.tab_accessories),
    SPECIES(R.string.pet_tab_species, true), EARS(R.string.pet_tab_ears, true), COAT(R.string.pet_tab_coat, true), EYES(R.string.group_eyes, true),
    HEAD(R.string.group_head, true), WEAR(R.string.pet_accessory, true), SIZE(R.string.pet_tab_size, true)
}

@Composable
fun EditorScreen(friend: Friend, canUndo: Boolean, onLook: (Portrait) -> Unit, onName: (String) -> Unit, onUndo: () -> Unit, onRandom: () -> Unit, onDone: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(if (friend.isPet) EditorTab.SPECIES else EditorTab.HAIR) }
    // While a slider moves, only this preview changes; the friend changes once, when the finger leaves.
    var preview by remember(friend.portrait) { mutableStateOf(friend.portrait) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            RoundButton(Glyph.UNDO, stringResource(R.string.undo), onUndo, enabled = canUndo)
            RoundButton(Glyph.DICE, stringResource(R.string.random), onRandom)
            PlainField(
                friend.name, { onName(it.take(MAX_NAME)) }, stringResource(if (friend.isPet) R.string.pet_name else R.string.first_name), Modifier.weight(1f),
                hint = stringResource(if (friend.isPet) R.string.unnamed_pet else R.string.unnamed), background = Color.Transparent, style = title(if (friend.name.length > 7) 16.sp else 22.sp).copy(textAlign = TextAlign.Center), padding = 4.dp,
                keyboard = KeyboardOptions(KeyboardCapitalization.Words),
            )
            PillButton(stringResource(R.string.done), onDone)
        }
        Box(Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp).fillMaxWidth().weight(1f).heightIn(max = 322.dp).clip(RoundedCornerShape(30.dp)).background(friend.card.color)) {
            Avatar(preview, AvatarCrop.FULL, Modifier.fillMaxSize().padding(top = 4.dp))
            (preview as? Look)?.let { Text(
                heightText(LocalResources.current, it.height),
                Modifier.align(Alignment.BottomEnd).padding(14.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 6.dp),
                fontWeight = FontWeight.Bold,
            ) }
        }
        Tabs(EditorTab.entries.filter { it.pet == friend.isPet }, tab) { tab = it }
        key(tab) {
            Column(Modifier.fillMaxWidth().weight(1.1f).verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 22.dp)) {
                when (val portrait = preview) {
                    is Look -> Options(tab, portrait, onLook, { preview = it }) { onLook(preview) }
                    is PetLook -> PetOptions(tab, portrait, onLook, { preview = it }) { onLook(preview) }
                }
            }
        }
    }
}

@Composable
private fun Tabs(tabs: List<EditorTab>, selected: EditorTab, onSelect: (EditorTab) -> Unit) {
    val scroll = rememberScrollState()
    var target by remember { mutableIntStateOf(0) }
    LaunchedEffect(selected, target) { scroll.animateScrollTo(target) }
    Row(Modifier.horizontalScroll(scroll).selectableGroup().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp), Arrangement.spacedBy(6.dp)) {
        tabs.forEach { tab ->
            val on = tab == selected
            Box(
                Modifier.onGloballyPositioned { if (on) target = (it.positionInParent().x - it.size.width).roundToInt().coerceAtLeast(0) }
                    .heightIn(min = 44.dp).clip(CircleShape).background(if (on) Palette.Ink else Color.Transparent)
                    .selectable(on, role = Role.Tab) { onSelect(tab) }.padding(horizontal = 15.dp),
                Alignment.Center,
            ) { Text(stringResource(tab.label), color = if (on) Color.White else Palette.Ink, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Options(tab: EditorTab, look: Look, onLook: (Look) -> Unit, onPreview: (Look) -> Unit, onPreviewDone: () -> Unit) {
    when (tab) {
        EditorTab.HAIR -> {
            Tiles(R.string.group_haircut, Hair.entries, look.hair, { look.copy(hair = it) }, onLook)
            Swatches(R.string.group_color, HairColor.entries, look.hairColor) { onLook(look.copy(hairColor = it)) }
        }
        EditorTab.FACE -> {
            Swatches(R.string.group_skin, SkinTone.entries, look.skin) { onLook(look.copy(skin = it)) }
            Tiles(R.string.group_shape, Face.entries, look.face, { look.copy(face = it) }, onLook)
            Swatches(R.string.group_eyes, EyeColor.entries, look.eyes) { onLook(look.copy(eyes = it)) }
            Tiles(R.string.group_mouth, Mouth.entries, look.mouth, { look.copy(mouth = it) }, onLook)
            Tiles(R.string.group_beard, Beard.entries, look.beard, { look.copy(beard = it) }, onLook)
            Tiles(R.string.group_marks, Mark.entries, look.mark, { look.copy(mark = it) }, onLook)
        }
        EditorTab.BODY -> {
            val resources = LocalResources.current
            Ruler(R.string.group_height, R.string.small, R.string.tall, look.height, Look.HEIGHTS, { heightText(resources, it) }, { onPreview(look.copy(height = it)) }, onPreviewDone)
            Ruler(R.string.group_build, R.string.slim, R.string.broad, look.build, Look.BUILDS, { "$it %" }, { onPreview(look.copy(build = it)) }, onPreviewDone)
        }
        EditorTab.CLOTHES -> {
            Tiles(R.string.group_top, Top.entries, look.top, { look.copy(top = it) }, onLook, AvatarCrop.FULL)
            Swatches(R.string.group_color, ClothColor.entries, look.topColor) { onLook(look.copy(topColor = it)) }
            Tiles(R.string.group_bottom, Bottom.entries, look.bottom, { look.copy(bottom = it) }, onLook, AvatarCrop.FULL)
        }
        EditorTab.ACCESSORIES -> {
            Tiles(R.string.group_glasses, Glasses.entries, look.glasses, { look.copy(glasses = it) }, onLook)
            Tiles(R.string.group_head, Headwear.entries, look.headwear, { look.copy(headwear = it) }, onLook)
            Swatches(R.string.group_color, ClothColor.entries, look.headwearColor) { onLook(look.copy(headwearColor = it)) }
        }
        else -> Unit
    }
}

@Composable
private fun PetOptions(tab: EditorTab, pet: PetLook, onLook: (PetLook) -> Unit, onPreview: (PetLook) -> Unit, onPreviewDone: () -> Unit) {
    when (tab) {
        EditorTab.SPECIES -> Tiles(R.string.pet_tab_species, Species.entries, pet.species, { pet.of(it) }, onLook)
        EditorTab.EARS -> Tiles(R.string.pet_tab_ears, pet.species.ears, pet.ears, { pet.copy(ears = it) }, onLook)
        EditorTab.COAT -> {
            Tiles(R.string.coat_pattern, Coat.entries, pet.coat, { pet.copy(coat = it) }, onLook)
            Tiles(R.string.fur_length, FurLength.entries, pet.fur, { pet.copy(fur = it) }, onLook)
            Swatches(R.string.group_color, FurColor.entries, pet.furColor) { onLook(pet.copy(furColor = it)) }
            if (pet.coat.hasSecondColor) Swatches(R.string.second_color, FurColor.entries, pet.secondColor) { onLook(pet.copy(secondColor = it)) }
        }
        EditorTab.EYES -> Swatches(R.string.group_eyes, PetEyeColor.entries, pet.eyes) { onLook(pet.copy(eyes = it)) }
        EditorTab.HEAD -> Tiles(R.string.group_mouth, PetMouth.entries, pet.mouth, { pet.copy(mouth = it) }, onLook)
        EditorTab.WEAR -> {
            Tiles(R.string.pet_accessory, PetWear.entries, pet.wear, { pet.copy(wear = it) }, onLook)
            if (pet.wear != PetWear.NONE) Swatches(R.string.group_color, ClothColor.entries, pet.wearColor) { onLook(pet.copy(wearColor = it)) }
        }
        EditorTab.SIZE -> {
            Ruler(R.string.pet_tab_size, R.string.pet_small, R.string.pet_big, pet.size, PetLook.SIZES, { "$it %" }, { onPreview(pet.copy(size = it)) }, onPreviewDone)
            Ruler(R.string.group_build, R.string.slim, R.string.pet_round, pet.build, PetLook.BUILDS, { "$it %" }, { onPreview(pet.copy(build = it)) }, onPreviewDone)
        }
        else -> Unit
    }
}

/** Each tile shows the friend or the animal with the option: four in a row, or three when a fifth would be left alone. */
@Composable
private fun <T : Option, P : Portrait> Tiles(title: Int, options: List<T>, selected: T, wear: (T) -> P, onLook: (P) -> Unit, crop: AvatarCrop = AvatarCrop.BUST) {
    val columns = if (options.size == 5) 3 else 4
    SectionTitle(stringResource(title), Modifier.padding(vertical = 8.dp))
    Column(Modifier.selectableGroup().padding(bottom = 12.dp), Arrangement.spacedBy(8.dp)) {
        options.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    val on = option == selected
                    val shape = RoundedCornerShape(18.dp)
                    Column(
                        Modifier.weight(1f).fillMaxHeight().clip(shape).background(if (on) Palette.Selected else Palette.Field)
                            .border(3.dp, if (on) Palette.Blue else Color.Transparent, shape)
                            .selectable(on, role = Role.RadioButton) { onLook(wear(option)) }.padding(start = 3.dp, end = 3.dp, top = 5.dp, bottom = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Avatar(wear(option), crop, Modifier.fillMaxWidth().height(74.dp))
                        Text(stringResource(option.label()), fontSize = 13.sp, lineHeight = 15.sp, textAlign = TextAlign.Center, fontWeight = if (on) FontWeight.Bold else null)
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Swatches(title: Int, options: List<T>, selected: T, onSelect: (T) -> Unit) where T : ColorOption {
    val group = stringResource(title)
    SectionTitle(group, Modifier.padding(vertical = 8.dp))
    FlowRow(Modifier.selectableGroup().padding(bottom = 12.dp), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val name = stringResource(R.string.match, group, stringResource(option.label()))
            Swatch(option.color, option == selected, name) { onSelect(option) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Ruler(title: Int, start: Int, end: Int, value: Int, range: IntRange, describe: (Int) -> String, onChange: (Int) -> Unit, onFinished: () -> Unit) {
    val name = stringResource(title)
    val state = remember(range) { SliderState(value.toFloat(), trackRange = range.first.toFloat()..range.last.toFloat()) }
    // Undo and the dice move the slider too.
    LaunchedEffect(value) { if (state.value.roundToInt() != value) state.value = value.toFloat() }
    SectionTitle(name, Modifier.padding(vertical = 8.dp))
    Row(Modifier.heightIn(min = 52.dp).padding(bottom = 10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Text(stringResource(start), fontWeight = FontWeight.SemiBold)
        Slider(
            state,
            {
                state.value = it
                onChange(it.roundToInt())
            },
            Modifier.weight(1f).semantics {
                contentDescription = name
                stateDescription = describe(value)
            },
            onValueChangeFinished = onFinished,
            thumb = { Box(Modifier.size(24.dp).clip(CircleShape).background(Palette.Blue)) },
            track = { SliderDefaults.Track(it, Modifier.height(8.dp), colors = SliderDefaults.colors(inactiveTrackColor = Palette.Field), drawStopIndicator = null, thumbTrackGapSize = 0.dp) },
        )
        Text(stringResource(end), fontWeight = FontWeight.SemiBold)
    }
}
