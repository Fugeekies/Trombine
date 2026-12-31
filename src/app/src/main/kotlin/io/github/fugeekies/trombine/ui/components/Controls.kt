package io.github.fugeekies.trombine.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.title

@Composable
fun RoundButton(glyph: Glyph, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Box(
            modifier.alpha(if (enabled) 1f else .25f).size(46.dp).clip(CircleShape).background(Palette.Ink)
                .clickable(enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = description },
            Alignment.Center,
        ) { GlyphIcon(glyph) }
    }
}

/** With [shrink], the text gets smaller rather than broken when the room is short. */
@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, glyph: Glyph? = null, color: Color = Palette.Blue, height: Dp = 46.dp, enabled: Boolean = true, shrink: Boolean = false) {
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Row(
            modifier.alpha(if (enabled) 1f else .35f).heightIn(min = height).clip(CircleShape).background(color).clickable(enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
        ) {
            glyph?.let { GlyphIcon(it, 19.dp) }
            Text(
                text, fontWeight = FontWeight.Bold, maxLines = if (shrink) 1 else Int.MAX_VALUE,
                autoSize = if (shrink) TextAutoSize.StepBased(10.sp, LocalTextStyle.current.fontSize, .5.sp) else null,
            )
        }
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.semantics { heading() }, style = title(28.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) = Text(text, modifier.semantics { heading() }, style = title(17.sp))

/** Text field without decoration but a rounded background. */
@Composable
fun PlainField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hint: String = "",
    glyph: Glyph? = null,
    background: Color = Palette.Field,
    style: TextStyle = LocalTextStyle.current,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    actions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    padding: Dp = 18.dp,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    BasicTextField(
        value, onValueChange, modifier.semantics { contentDescription = label },
        textStyle = style.copy(color = Palette.Ink), singleLine = singleLine, maxLines = if (singleLine) 1 else 4,
        keyboardOptions = keyboard, keyboardActions = actions, interactionSource = source, cursorBrush = SolidColor(Palette.Blue),
        decorationBox = { field ->
            Row(
                Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(25.dp)).background(background)
                    .border(3.dp, if (focused) Palette.Blue else Color.Transparent, RoundedCornerShape(25.dp))
                    .padding(horizontal = padding, vertical = 10.dp),
                Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
            ) {
                glyph?.let { GlyphIcon(it, 20.dp) }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(hint, Modifier.fillMaxWidth(), Palette.Muted, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    field()
                }
            }
        },
    )
}

/** A gift idea with its box, ticked once given. */
@Composable
fun GiftLine(text: String, done: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, onEdit: (() -> Unit)? = null, editLabel: String = "") {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).heightIn(min = 46.dp).clip(RoundedCornerShape(12.dp))
                .toggleable(done, role = Role.Checkbox) { onToggle() },
            Arrangement.spacedBy(11.dp), Alignment.CenterVertically,
        ) {
            val shape = RoundedCornerShape(9.dp)
            Box(
                Modifier.size(26.dp).clip(shape).background(if (done) Palette.Mint else Color.White).border(2.5.dp, Palette.Ink, shape),
                Alignment.Center,
            ) { if (done) GlyphIcon(Glyph.CHECK, 16.dp) }
            Text(text, color = if (done) Palette.Muted else Palette.Ink, fontWeight = FontWeight.SemiBold)
        }
        if (onEdit != null) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onEdit)
                    .semantics { contentDescription = editLabel },
                Alignment.Center,
            ) { GlyphIcon(Glyph.PEN, 18.dp, Palette.Muted) }
        }
    }
}


