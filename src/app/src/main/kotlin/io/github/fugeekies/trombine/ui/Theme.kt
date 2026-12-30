@file:OptIn(ExperimentalTextApi::class)

package io.github.fugeekies.trombine.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.domain.ColorOption
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.domain.LinkGroup

/** Colours of docs/design/mockups/app.css. One light look, like the mock-up. */
object Palette {
    val Ink = Color(0xff221a3d)
    val Blue = Color(0xff3d5af1)
    val Yellow = Color(0xffffd23f)
    val Coral = Color(0xffff5a4e)
    val Alert = Color(0xffc9241a)
    val Field = Color(0xffefeaf9)
    val Selected = Color(0xffdfe5ff)
    val Muted = Color(0xff5a5275)
    val Mint = Color(0xffc5efda)
}

fun rgb(value: Int) = Color(0xff000000 or value.toLong())
val ColorOption.color: Color get() = rgb(rgb)

val DetailKind.color: Color
    get() = when (this) {
        DetailKind.ALLERGY -> Color(0xffffd9d5)
        DetailKind.LIKES_EATING -> Color(0xffffe9a8)
        DetailKind.DISLIKES -> Color(0xffe6e2f1)
        DetailKind.COLOR -> Color(0xffd3e8fd)
        DetailKind.SIZE -> Color(0xffd9ccff)
        DetailKind.HOBBY -> Color(0xffc5efda)
        DetailKind.GIFT -> Color(0xffffd0df)
        DetailKind.NOTE -> Color(0xffefeaf9)
        DetailKind.PHONE, DetailKind.ADDRESS -> Color(0xffbfe8e0)
        DetailKind.GAME -> Color(0xffc5efda)
        DetailKind.CARE -> Color(0xffd3e8fd)
        DetailKind.VET -> Color(0xffc5efda)
    }

val LinkGroup.color: Color
    get() = when (this) {
        LinkGroup.FAMILY -> Color(0xffffe9a8)
        LinkGroup.RELATION -> Color(0xffffd0df)
        LinkGroup.HOME -> Color(0xffc5efda)
    }

private fun family(font: Int, vararg weights: Int) = FontFamily(
    weights.map { Font(font, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it))) },
)

private val Fredoka = family(R.font.fredoka, 600)
private val Figtree = family(R.font.figtree, 500, 600, 700)

fun title(size: TextUnit) = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = size, lineHeight = size * 1.15f)

private val Body = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.6.sp)

@Composable
fun TrombineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Blue,
            onPrimary = Color.White,
            surface = Color.White,
            onSurface = Palette.Ink,
            onSurfaceVariant = Palette.Muted,
            background = Color.White,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = Palette.Field,
            error = Palette.Alert,
        ),
    ) {
        CompositionLocalProvider(LocalTextStyle provides Body, LocalContentColor provides Palette.Ink, content = content)
    }
}
