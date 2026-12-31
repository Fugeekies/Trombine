package io.github.fugeekies.trombine.ui.gifts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.components.*
import java.time.LocalDate

/** Every gift idea for the others, nearest birthday first. */
@Composable
fun GiftsScreen(friends: List<Friend>, today: LocalDate, onToggle: (friendId: String, index: Int) -> Unit) {
    val resources = LocalResources.current
    val sorted = friends.others().filter { it.giftIdeas.isNotEmpty() }.byNextBirthday(today)
    Column(Modifier.fillMaxSize()) {
        ScreenTitle(stringResource(R.string.gifts_title), Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
        if (sorted.isEmpty()) Text(stringResource(R.string.gifts_empty), Modifier.padding(24.dp), Palette.Muted)
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sorted, key = { it.id }) { friend ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(friend.card.color).padding(start = 8.dp, end = 16.dp, bottom = 6.dp),
                    Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
                ) {
                    Avatar(friend.portrait, AvatarCrop.BUST, Modifier.size(86.dp, 92.dp))
                    Column(Modifier.weight(1f).padding(top = 12.dp)) {
                        Text(friend.displayName(resources), style = title(19.sp))
                        friend.birthday?.let { Text(stringResource(R.string.gift_date, it.dateText(resources), inDays(resources, it.next(today).inDays)), fontSize = 14.sp) }
                        friend.details.forEachIndexed { index, detail ->
                            if (detail.kind == DetailKind.GIFT) GiftLine(detail.text, detail.done, { onToggle(friend.id, index) })
                        }
                    }
                }
            }
        }
    }
}
