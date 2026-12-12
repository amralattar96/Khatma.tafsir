package com.omar.khatmatafsir.ui

import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Eight-point star (khatam) made of two overlapping squares. */
fun DrawScope.eightPointStar(center: Offset, r: Float, color: Color, stroke: Float) {
    for (rot in listOf(0.0, Math.PI / 4)) {
        val p = Path()
        for (k in 0..3) {
            val a = rot + Math.PI / 4 + k * Math.PI / 2
            val pt = Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat())
            if (k == 0) p.moveTo(pt.x, pt.y) else p.lineTo(pt.x, pt.y)
        }
        p.close()
        drawPath(p, color, style = Stroke(stroke))
    }
}

/** Tiled girih-style star lattice used as the header background accent. */
@Composable
fun GeometricPattern(modifier: Modifier = Modifier, color: Color = Gold.copy(alpha = 0.16f)) {
    Canvas(modifier) {
        val cell = 44.dp.toPx()
        val r = cell * 0.42f
        val sw = 1.dp.toPx()
        var y = 0f
        var row = 0
        while (y < size.height + cell) {
            var x = if (row % 2 == 0) 0f else cell / 2
            while (x < size.width + cell) {
                eightPointStar(Offset(x, y), r, color, sw)
                drawCircle(color, r * 0.18f, Offset(x, y), style = Stroke(sw))
                x += cell
            }
            y += cell / 2; row++
        }
    }
}

@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cy = size.height / 2
        val cx = size.width / 2
        val gap = 10.dp.toPx()
        drawLine(Gold.copy(alpha = 0.7f), Offset(0f, cy), Offset(cx - gap, cy), 1.dp.toPx())
        drawLine(Gold.copy(alpha = 0.7f), Offset(cx + gap, cy), Offset(size.width, cy), 1.dp.toPx())
        eightPointStar(Offset(cx, cy), 6.dp.toPx(), Gold, 1.2.dp.toPx())
    }
}
