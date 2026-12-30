package io.github.fugeekies.trombine.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Line icons of the mock-up, on a 24 × 24 grid. */
enum class Glyph(val path: String) {
    BACK("M15 5l-7 7 7 7"),
    PLUS("M12 5v14M5 12h14"),
    CLOSE("M6 6l12 12M18 6L6 18"),
    SEARCH("M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14M16 16l4 4"),
    UNDO("M8 5L4 9l4 4M4 9h10a5 5 0 0 1 0 10h-3"),
    DICE("M5 5h14v14H5zM9 9h.01M15 15h.01M12 12h.01"),
    GIFT("M4 11h16v9H4zM3 7h18v4H3zM12 7v13M12 7C9 1 4 5 8 7M12 7c3-6 8-2 4 0"),
    PEOPLE("M9 5a3.5 3.5 0 1 0 0 7 3.5 3.5 0 0 0 0-7M3 20c0-8 12-8 12 0M16 6a3 3 0 0 1 0 6M18 15c2 1 3 3 3 5"),
    SETTINGS("M4 7h9M17 7h3M4 17h3M11 17h9M15 5v4M9 15v4"),
    PEN("M4 20l1-4L16 5l3 3L8 19zM14 7l3 3"),
    CHECK("M5 13l4 4L19 7"),
    BIN("M5 7h14M10 7V4h4v3M7 7l1 13h8l1-13"),
    PHONE("M6 4h4l2 5-3 2a11 11 0 0 0 5 5l2-3 5 2v4a2 2 0 0 1-2 2A17 17 0 0 1 4 6a2 2 0 0 1 2-2"),
    PIN("M12 21c-5-6-7-8-7-11a7 7 0 0 1 14 0c0 3-2 5-7 11M12 8a2 2 0 1 0 0 4 2 2 0 0 0 0-4"),
}

@Composable
fun GlyphIcon(glyph: Glyph, size: Dp = 24.dp, tint: Color = LocalContentColor.current) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.path).toPath() }
    Canvas(Modifier.size(size)) {
        withTransform({ scale(this@Canvas.size.width / 24, this@Canvas.size.height / 24, Offset.Zero) }) {
            drawPath(path, tint, style = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** The paper clip holding every card: the signature of Trombine. */
@Composable
fun PaperClip(color: Color, width: Dp, modifier: Modifier = Modifier) {
    val path = remember { PathParser().parsePathString("M0 22V-16A13 13 0 0 1 26-16V30A20 20 0 0 1-14 30V-18").toPath() }
    Canvas(modifier.size(width, width * (94f / 52f))) {
        withTransform({
            scale(size.width / 52, size.width / 52, Offset.Zero)
            translate(20f, 36f)
        }) { drawPath(path, color, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
    }
}
