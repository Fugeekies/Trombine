package io.github.fugeekies.trombine.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.fugeekies.trombine.ui.Palette

/** Round colour choice, ringed in blue once selected. A null [color] is "none", drawn as a cross. */
@Composable
fun Swatch(color: Color?, selected: Boolean, description: String, onSelect: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).border(3.dp, if (selected) Palette.Blue else Color.Transparent, CircleShape)
            .selectable(selected, role = Role.RadioButton, onClick = onSelect).semantics { contentDescription = description }.padding(5.dp),
        Alignment.Center,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(color ?: Color.White).border(2.dp, Palette.Ink.copy(alpha = .16f), CircleShape),
            Alignment.Center,
        ) { if (color == null) GlyphIcon(Glyph.CLOSE, 18.dp) }
    }
}
