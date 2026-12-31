package io.github.fugeekies.trombine.ui.sheet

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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.Moment
import io.github.fugeekies.trombine.domain.inOrder
import io.github.fugeekies.trombine.domain.sharing
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*

private const val FACES = 3

/** The important dates of a sheet, the oldest first, each with the faces of the others who were there. */
@Composable
fun MomentList(friend: Friend, friends: List<Friend>, onEdit: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.moments_title))
        if (friend.moments.isEmpty()) Text(stringResource(R.string.moments_empty), color = Palette.Muted)
        friend.moments.inOrder().forEach { moment -> MomentCard(moment, friends.sharing(moment.id).filter { it.id != friend.id }) { onEdit(moment.id) } }
    }
}

@Composable
private fun MomentCard(moment: Moment, others: List<Friend>, onEdit: () -> Unit) {
    val resources = LocalResources.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = .75f))
            .clickable(onClickLabel = stringResource(R.string.edit_detail), role = Role.Button, onClick = onEdit).padding(horizontal = 13.dp, vertical = 10.dp),
        Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(moment.date.dateText(resources).replaceFirstChar(Char::uppercase), color = Palette.Muted, fontSize = 14.sp)
            Text(moment.title, fontWeight = FontWeight.SemiBold)
        }
        if (others.isNotEmpty()) {
            val names = stringResource(R.string.moment_with, others.joinToString(", ") { it.displayName(resources) })
            Row(Modifier.semantics { contentDescription = names }, Arrangement.spacedBy((-10).dp), Alignment.CenterVertically) {
                others.take(FACES).forEach {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(it.card.color), Alignment.BottomCenter) {
                        Avatar(it.portrait, AvatarCrop.BUST, Modifier.size(29.dp, 30.dp))
                    }
                }
                if (others.size > FACES) Text("+${others.size - FACES}", Modifier.padding(start = 14.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
