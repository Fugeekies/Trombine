package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.Birthday
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.components.PlainField
import io.github.fugeekies.trombine.ui.components.SectionTitle

const val MAX_NAME = 24

/** What is being typed about who [friend] is: a date may be incomplete or impossible in the meantime. */
class IdentityForm(val friend: Friend) {
    var name by mutableStateOf(friend.name)
    var nickname by mutableStateOf(friend.nickname)
    var breed by mutableStateOf(friend.breed)
    var day by mutableStateOf(friend.birthday?.day?.toString().orEmpty())
    var month by mutableStateOf(friend.birthday?.month?.toString().orEmpty())
    var year by mutableStateOf(friend.birthday?.year?.toString().orEmpty())

    private val noBirthday get() = day.isEmpty() && month.isEmpty() && year.isEmpty()
    val valid get() = noBirthday || (day.isNotEmpty() && month.isNotEmpty() && Birthday.isValid(day.toInt(), month.toInt(), year.toIntOrNull()))

    /** The friend with what was typed, without the birthday when it is not [valid]. */
    fun result(): Friend = friend.copy(
        name = name.trim(), nickname = nickname.trim(), breed = breed.trim(),
        birthday = if (noBirthday || !valid) null else Birthday(day.toInt(), month.toInt(), year.toIntOrNull()),
    )

    companion object {
        fun saver(friend: Friend) = listSaver<IdentityForm, String>(
            save = { listOf(it.name, it.nickname, it.breed, it.day, it.month, it.year) },
            restore = { saved ->
                IdentityForm(friend).apply {
                    name = saved[0]
                    nickname = saved[1]
                    breed = saved[2]
                    day = saved[3]
                    month = saved[4]
                    year = saved[5]
                }
            },
        )
    }
}

@Composable
fun NameField(form: IdentityForm, modifier: Modifier = Modifier, field: Modifier = Modifier, style: TextStyle = LocalTextStyle.current) =
    Labelled(if (form.friend.isPet) R.string.pet_name else R.string.first_name, form.name, { form.name = it }, modifier, field, style)

/** The nickname of a friend, or the breed of an animal. */
@Composable
fun SecondNameField(form: IdentityForm, modifier: Modifier = Modifier) =
    if (form.friend.isPet) Labelled(R.string.breed, form.breed, { form.breed = it }, modifier)
    else Labelled(R.string.nickname_label, form.nickname, { form.nickname = it }, modifier)

@Composable
fun BirthdayFields(form: IdentityForm) {
    SectionTitle(stringResource(R.string.birthday_label))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateField(R.string.day, form.day, 2, Modifier.weight(1f)) { form.day = it }
        DateField(R.string.month, form.month, 2, Modifier.weight(1f)) { form.month = it }
        DateField(R.string.year, form.year, 4, Modifier.weight(1.2f), ImeAction.Done) { form.year = it }
    }
    Text(stringResource(if (form.valid) R.string.birthday_help else R.string.birthday_invalid), color = if (form.valid) Palette.Muted else Palette.Alert, fontSize = 14.sp)
}

@Composable
private fun Labelled(label: Int, value: String, onChange: (String) -> Unit, modifier: Modifier, field: Modifier = Modifier, style: TextStyle = LocalTextStyle.current) {
    Column(modifier, Arrangement.spacedBy(6.dp)) {
        SectionTitle(stringResource(label))
        PlainField(
            value, { onChange(it.take(MAX_NAME)) }, stringResource(label), field.fillMaxWidth(), style = style,
            keyboard = KeyboardOptions(KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        )
    }
}

@Composable
internal fun DateField(label: Int, value: String, length: Int, modifier: Modifier, action: ImeAction = ImeAction.Next, onChange: (String) -> Unit) {
    PlainField(
        value, { text -> onChange(text.filter { it in '0'..'9' }.take(length)) }, stringResource(label), modifier,
        hint = stringResource(label), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = action),
    )
}
