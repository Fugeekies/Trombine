package io.github.fugeekies.trombine.ui.sheet

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Detail
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.components.*
import io.github.fugeekies.trombine.ui.label
import io.github.fugeekies.trombine.ui.rgb

private val SLIP = Color.White.copy(alpha = .75f)

/** Everything noted in a category, one section per kind. */
@Composable
fun DetailList(friend: Friend, category: Category, onChange: ((Friend) -> Friend) -> Unit, onEdit: (Int) -> Unit) {
    val byKind = friend.details.withIndex().groupBy { it.value.kind }
    val kinds = category.kinds(friend.isPet).filter { it in byKind }
    if (kinds.isEmpty()) Text(stringResource(if (friend.details.isEmpty()) R.string.empty_sheet else R.string.nothing_yet), color = Palette.Muted)
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        kinds.forEach { kind ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (category.kinds(friend.isPet).size > 1 || kind == DetailKind.VET) SectionTitle(stringResource(kind.label(friend.isPet)))
                Section(kind, byKind.getValue(kind), onChange, onEdit)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Section(kind: DetailKind, details: List<IndexedValue<Detail>>, onChange: ((Friend) -> Friend) -> Unit, onEdit: (Int) -> Unit) = when (kind) {
    DetailKind.GIFT -> Column {
        details.forEach { (index, gift) ->
            GiftLine(gift.text, gift.done, { onChange { it.toggleGift(index) } }, onEdit = { onEdit(index) }, editLabel = "${stringResource(R.string.edit_detail)} ${gift.text}")
        }
    }
    DetailKind.PHONE, DetailKind.ADDRESS, DetailKind.VET -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        details.forEach { (index, detail) -> ContactCard(detail) { onEdit(index) } }
    }
    // Sentences read better one under the other.
    DetailKind.NOTE -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        details.forEach { (index, detail) -> Slip(detail, Modifier.fillMaxWidth()) { onEdit(index) } }
    }
    else -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        details.forEach { (index, detail) -> Slip(detail, Modifier) { onEdit(index) } }
    }
}

@Composable
private fun Slip(detail: Detail, modifier: Modifier, onEdit: () -> Unit) {
    val alert = detail.kind == DetailKind.ALLERGY
    Row(
        modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(14.dp)).background(if (alert) Palette.Alert else SLIP)
            .clickable(onClickLabel = stringResource(R.string.edit_detail), role = Role.Button, onClick = onEdit).padding(horizontal = 13.dp, vertical = 8.dp),
        Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
    ) {
        detail.color?.let { Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(rgb(it))) }
        Text(detail.text, color = if (alert) Color.White else Palette.Ink, fontWeight = FontWeight.SemiBold)
    }
}

/** A number to call or an address to go to: another app does it, Trombine needs no permission. */
@Composable
private fun ContactCard(detail: Detail, onEdit: () -> Unit) {
    val context = LocalContext.current
    val phone = detail.kind != DetailKind.ADDRESS
    val action = stringResource(if (phone) R.string.call else R.string.directions)
    val edit = "${stringResource(R.string.edit_detail)} ${detail.text}"
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(SLIP).padding(start = 13.dp, end = 13.dp, top = 4.dp, bottom = 12.dp), Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(detail.text, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Box(
                Modifier.size(46.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onEdit).semantics { contentDescription = edit },
                Alignment.Center,
            ) { GlyphIcon(Glyph.PEN, 18.dp, Palette.Muted) }
        }
        PillButton(action, { context.open(detail) }, Modifier.fillMaxWidth(), if (phone) Glyph.PHONE else Glyph.PIN, Category.CONTACT.clip)
    }
}

private fun Context.open(detail: Detail) {
    // The number is only typed in: the person still presses the call button.
    val intent = if (detail.kind != DetailKind.ADDRESS) Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", detail.text, null))
    else Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(detail.text)}"))
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app, Toast.LENGTH_LONG).show()
    }
}

fun Friend.toggleGift(index: Int): Friend =
    copy(details = details.mapIndexed { i, detail -> if (i == index) detail.copy(done = !detail.done) else detail })
