package io.github.fugeekies.trombine.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import io.github.fugeekies.trombine.domain.Portrait
import io.github.fugeekies.trombine.domain.drawing.Drawing
import io.github.fugeekies.trombine.domain.drawing.Pose
import io.github.fugeekies.trombine.domain.drawing.Shape
import io.github.fugeekies.trombine.domain.drawing.draw
import io.github.fugeekies.trombine.ui.rgb

enum class AvatarCrop { FULL, BUST }

private class ReadyShape(val shape: Shape, val path: Path, val clip: Path?)

/** A character or an animal. Decorative: the name is always written beside it. */
@Composable
fun Avatar(portrait: Portrait, crop: AvatarCrop, modifier: Modifier = Modifier, pose: Pose = Pose()) {
    val drawing = remember(portrait, pose) { draw(portrait, pose) }
    val shapes = remember(drawing, crop) {
        (if (crop == AvatarCrop.FULL) drawing.shapes else drawing.bustShapes).map { ReadyShape(it, parse(it.path), it.clip?.let(::parse)) }
    }
    Canvas(modifier) { drawFrame(if (crop == AvatarCrop.FULL) drawing.full else drawing.bust, shapes) }
}

private fun parse(path: String): Path = PathParser().parsePathString(path).toPath()

private fun DrawScope.drawFrame(frame: Drawing.Frame, shapes: List<ReadyShape>) {
    val scale = minOf(size.width / frame.width, size.height / frame.height)
    val left = (size.width - frame.width * scale) / 2
    val top = (size.height - frame.height * scale) / 2
    clipRect {
        withTransform({
            translate(left, top)
            scale(scale, scale, Offset.Zero)
            translate(-frame.x, -frame.y)
        }) {
            shapes.forEach { ready ->
                withTransform({
                    translate(ready.shape.dx, ready.shape.dy)
                    if (ready.shape.mirrored) scale(-1f, 1f, Offset.Zero)
                }) {
                    if (ready.clip != null) clipPath(ready.clip) { drawShape(ready) } else drawShape(ready)
                }
            }
        }
    }
}

private fun DrawScope.drawShape(ready: ReadyShape) {
    val shape = ready.shape
    shape.fill?.let { drawPath(ready.path, rgb(it), shape.alpha) }
    shape.stroke?.let {
        drawPath(ready.path, rgb(it), shape.alpha, Stroke(shape.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
