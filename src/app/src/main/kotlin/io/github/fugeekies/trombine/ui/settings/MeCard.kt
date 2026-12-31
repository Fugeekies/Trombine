package io.github.fugeekies.trombine.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.color
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.title

/** The way to the sheet of the user, or to its creation while [me] is null. */
@Composable
fun MeCard(me: Friend?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).heightIn(min = 88.dp).clip(RoundedCornerShape(24.dp)).background(me?.card?.color ?: Palette.Field)
            .clickable(role = Role.Button, onClick = onClick).padding(start = 10.dp, end = 16.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
    ) {
        if (me != null) Avatar(me.portrait, AvatarCrop.BUST, Modifier.align(Alignment.Bottom).size(84.dp, 88.dp))
        else Box(Modifier.padding(horizontal = 6.dp).size(46.dp).clip(CircleShape).background(Palette.Ink), Alignment.Center) { GlyphIcon(Glyph.PLUS, tint = Color.White) }
        Column(Modifier.weight(1f).padding(vertical = 12.dp), Arrangement.spacedBy(3.dp)) {
            Text(stringResource(R.string.me_title), style = title(19.sp))
            val text = if (me == null) stringResource(R.string.me_text) else me.name
            if (text.isNotBlank()) Text(text, fontSize = 15.sp)
        }
    }
}
