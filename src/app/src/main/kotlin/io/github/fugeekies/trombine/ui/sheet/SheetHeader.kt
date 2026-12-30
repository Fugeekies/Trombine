package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.drawing.Pose
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.sin

/** What the header can do. */
class HeaderActions(val onDraw: () -> Unit, val onBack: () -> Unit, val onIdentity: () -> Unit, val onLinks: () -> Unit)

/**
 * Name, birthday and links beside the character. The feet are hidden by what comes below, as if the friend stood behind it:
 * the drawing goes [under] the next element by that much. [clips] is the room kept for the paper clips of the tabs.
 */
@Composable
fun SheetHeader(friend: Friend, friends: List<Friend>, today: LocalDate, actions: HeaderActions, under: Dp, clips: Dp) {
    val resources = LocalResources.current
    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            RoundButton(Glyph.BACK, stringResource(R.string.back), actions.onBack)
            Spacer(Modifier.weight(1f))
            RoundButton(Glyph.SETTINGS, stringResource(R.string.edit_identity), actions.onIdentity)
            PillButton(stringResource(R.string.draw), actions.onDraw, glyph = Glyph.PEN)
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 214.dp + clips)) {
            Column(Modifier.weight(1f).padding(top = 22.dp, bottom = 12.dp + clips)) {
                val name = friend.displayName(resources)
                Text(name, style = title(if (name.length > 8) 30.sp else 42.sp))
                if (friend.nickname.isNotBlank()) Text(stringResource(R.string.nickname, friend.nickname), Modifier.padding(top = 4.dp))
                friend.birthday?.let {
                    Text(it.dateText(), Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
                    Text(it.next(today).countdown(resources))
                }
                if (friends.size > 1) LinksPill(friend, friends, actions.onLinks, Modifier.padding(top = 10.dp))
            }
            Box(
                Modifier.align(Alignment.Bottom).width(160.dp).height(214.dp + clips)
                    .drawWithContent { clipRect(bottom = size.height + under.toPx()) { this@drawWithContent.drawContent() } }
                    .wrapContentSize(Alignment.TopCenter, unbounded = true),
            ) { Avatar(friend.look, AvatarCrop.FULL, Modifier.offset(y = (-14).dp).size(160.dp, 320.dp), hello(friend.id)) }
        }
    }
}

/** The friend waves once when the sheet opens. */
@Composable
private fun hello(id: String): Pose {
    val time = remember(id) { Animatable(0f) }
    LaunchedEffect(id) { time.animateTo(1f, tween(1700)) }
    val t = time.value
    if (t == 0f || t == 1f) return Pose()
    val raise = minOf(1f, t / .2f, (1 - t) / .2f)
    return Pose(raise * raise * (3 - 2 * raise), 9 * sin(t * 6 * PI).toFloat())
}

val Friend.hasAllergy: Boolean get() = details.any { it.kind == DetailKind.ALLERGY }

/** Always in sight, whatever the open tab. A touch on one changes it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllergyBand(friend: Friend, onEdit: (Int) -> Unit, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        FlowRow(
            modifier.fillMaxWidth().padding(horizontal = 18.dp).clip(RoundedCornerShape(16.dp)).background(Palette.Alert).padding(horizontal = 12.dp, vertical = 5.dp),
            Arrangement.spacedBy(6.dp), Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.kind_allergy), Modifier.align(Alignment.CenterVertically).padding(end = 2.dp), style = title(17.sp))
            friend.details.forEachIndexed { index, detail ->
                if (detail.kind != DetailKind.ALLERGY) return@forEachIndexed
                Box(
                    Modifier.heightIn(min = 38.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .16f))
                        .clickable(onClickLabel = stringResource(R.string.edit_detail), role = Role.Button) { onEdit(index) }.padding(horizontal = 11.dp, vertical = 6.dp),
                    Alignment.Center,
                ) { Text(detail.text, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
