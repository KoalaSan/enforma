package com.koalasa.enforma.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.MaterialTheme
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.EquipmentGroup

@Composable
fun equipmentTint(equipment: Equipment): Color {
    val colors = MaterialTheme.colorScheme
    return when (equipment.group) {
        EquipmentGroup.BASICO -> colors.primary
        EquipmentGroup.PESO -> colors.error
        EquipmentGroup.RESISTENCIA -> colors.tertiary
        EquipmentGroup.APOYO -> colors.secondary
        EquipmentGroup.CARDIO -> colors.primary
        EquipmentGroup.MOVILIDAD -> colors.tertiary
        EquipmentGroup.HOGAR -> colors.secondary
        EquipmentGroup.TECNOLOGIA -> colors.primary
    }
}

@Composable
fun EquipmentDrawing(equipment: Equipment, modifier: Modifier = Modifier) {
    val tint = equipmentTint(equipment)
    val detail = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    val fill = tint.copy(alpha = 0.14f)
    Canvas(modifier = modifier) {
        val s = size.minDimension / 100f
        val cx = size.width / 2
        val cy = size.height / 2

        fun p(x: Float, y: Float) = Offset(cx + x * s, cy + y * s)

        fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color = tint, width: Float = 3f) {
            drawLine(color, p(x1, y1), p(x2, y2), strokeWidth = width * s, cap = StrokeCap.Round)
        }

        fun circle(x: Float, y: Float, r: Float, color: Color = tint, solid: Boolean = true, width: Float = 3f) {
            drawCircle(
                color = color,
                radius = r * s,
                center = p(x, y),
                style = if (solid) Fill else Stroke(width = width * s),
            )
        }

        fun oval(x: Float, y: Float, rx: Float, ry: Float, color: Color = tint, solid: Boolean = true, width: Float = 3f) {
            drawOval(
                color = color,
                topLeft = p(x - rx, y - ry),
                size = Size(rx * 2 * s, ry * 2 * s),
                style = if (solid) Fill else Stroke(width = width * s),
            )
        }

        fun rect(
            left: Float,
            top: Float,
            right: Float,
            bottom: Float,
            corner: Float = 4f,
            color: Color = tint,
            solid: Boolean = false,
            width: Float = 3f,
        ) {
            drawRoundRect(
                color = color,
                topLeft = p(left, top),
                size = Size((right - left) * s, (bottom - top) * s),
                cornerRadius = CornerRadius(corner * s),
                style = if (solid) Fill else Stroke(width = width * s),
            )
        }

        fun Path.move(x: Float, y: Float) {
            moveTo(p(x, y).x, p(x, y).y)
        }

        fun Path.to(x: Float, y: Float) {
            lineTo(p(x, y).x, p(x, y).y)
        }

        fun Path.curve(x1: Float, y1: Float, x2: Float, y2: Float) {
            quadraticTo(p(x1, y1).x, p(x1, y1).y, p(x2, y2).x, p(x2, y2).y)
        }

        fun poly(vararg points: Float, color: Color = tint, solid: Boolean = false, width: Float = 3f) {
            val path = Path().apply {
                move(points[0], points[1])
                for (i in 2 until points.size step 2) to(points[i], points[i + 1])
                close()
            }
            drawPath(path, color, style = if (solid) Fill else Stroke(width = width * s))
        }

        fun arc(x: Float, y: Float, rx: Float, ry: Float, start: Float, sweep: Float, color: Color = tint, width: Float = 3f) {
            drawArc(
                color = color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = p(x - rx, y - ry),
                size = Size(rx * 2 * s, ry * 2 * s),
                style = Stroke(width = width * s),
            )
        }

        when (equipment) {
            Equipment.NINGUNO -> {
                circle(0f, -28f, 8f)
                line(0f, -18f, 0f, 14f, width = 4f)
                line(-18f, -2f, 18f, -2f, detail)
                line(0f, 14f, -12f, 40f, width = 4f)
                line(0f, 14f, 12f, 40f, width = 4f)
            }

            Equipment.ESTERILLA -> {
                rect(-42f, -20f, 28f, 30f, corner = 5f, color = fill, solid = true)
                rect(-42f, -20f, 28f, 30f, corner = 5f)
                rect(24f, -26f, 42f, 36f, corner = 8f)
                circle(33f, -18f, 4f, detail, solid = false, width = 2f)
                line(-34f, -8f, 24f, -8f, detail, 2f)
                line(-34f, 18f, 24f, 18f, detail, 2f)
            }

            Equipment.SILLA -> {
                rect(-24f, -42f, 24f, -8f, corner = 5f, color = fill, solid = true)
                rect(-24f, -42f, 24f, -8f, corner = 5f)
                line(-30f, -2f, 30f, -2f, width = 5f)
                line(-24f, -2f, -28f, 40f, width = 4f)
                line(24f, -2f, 28f, 40f, width = 4f)
                line(-28f, 20f, 28f, 20f, detail, 2f)
            }

            Equipment.BOTELLAS -> {
                rect(-30f, -34f, -14f, 38f, corner = 5f, color = fill, solid = true)
                rect(-30f, -34f, -14f, 38f, corner = 5f)
                rect(-26f, -44f, -18f, -34f, corner = 2f, solid = true)
                rect(14f, -34f, 30f, 38f, corner = 5f, color = fill, solid = true)
                rect(14f, -34f, 30f, 38f, corner = 5f)
                rect(18f, -44f, 26f, -34f, corner = 2f, solid = true)
                line(-28f, 4f, -16f, 4f, detail, 2f)
                line(16f, 4f, 28f, 4f, detail, 2f)
            }

            Equipment.BANDA -> {
                val path = Path().apply {
                    move(-44f, -10f)
                    curve(-24f, -38f, 0f, -10f)
                    curve(24f, 18f, 44f, -10f)
                }
                drawPath(path, tint, style = Stroke(width = 5f * s))
                val shine = Path().apply {
                    move(-42f, 8f)
                    curve(-20f, -14f, 0f, 10f)
                    curve(20f, 34f, 42f, 8f)
                }
                drawPath(shine, detail, style = Stroke(width = 2f * s))
            }

            Equipment.BARRA -> {
                line(-44f, 0f, 44f, 0f, width = 4f)
                rect(-44f, -20f, -34f, 20f, corner = 3f, color = tint, solid = true)
                rect(34f, -20f, 44f, 20f, corner = 3f, color = tint, solid = true)
                rect(-32f, -12f, -26f, 12f, corner = 2f, color = detail, solid = true)
                rect(26f, -12f, 32f, 12f, corner = 2f, color = detail, solid = true)
            }

            Equipment.COJIN -> {
                rect(-34f, -34f, 34f, 34f, corner = 12f, color = fill, solid = true)
                rect(-34f, -34f, 34f, 34f, corner = 12f)
                circle(0f, 0f, 4f)
                line(-20f, -20f, -10f, -10f, detail, 2f)
                line(20f, 20f, 10f, 10f, detail, 2f)
            }

            Equipment.ALMOHADA -> {
                rect(-40f, -26f, 40f, 26f, corner = 16f, color = fill, solid = true)
                rect(-40f, -26f, 40f, 26f, corner = 16f)
                line(-30f, -14f, 30f, -14f, detail, 2f)
                line(-30f, 14f, 30f, 14f, detail, 2f)
            }

            Equipment.TOALLA -> {
                rect(-25f, -40f, 25f, 36f, corner = 5f, color = fill, solid = true)
                rect(-25f, -40f, 25f, 36f, corner = 5f)
                line(-25f, -24f, 25f, -24f, detail, 2f)
                line(-25f, -16f, 25f, -16f, detail, 2f)
                arc(0f, -40f, 12f, 10f, 180f, 180f, detail, 2f)
            }

            Equipment.SABANA -> {
                poly(-42f, -28f, 42f, -28f, 38f, 28f, -38f, 28f, color = fill, solid = true)
                poly(-42f, -28f, 42f, -28f, 38f, 28f, -38f, 28f)
                line(-34f, -8f, 34f, -8f, detail, 2f)
                line(-32f, 12f, 32f, 12f, detail, 2f)
            }

            Equipment.MOCHILA -> {
                rect(-28f, -24f, 28f, 38f, corner = 10f, color = fill, solid = true)
                rect(-28f, -24f, 28f, 38f, corner = 10f)
                arc(0f, -22f, 18f, 18f, 180f, 180f)
                line(-34f, -12f, -34f, 22f, detail, 3f)
                line(34f, -12f, 34f, 22f, detail, 3f)
                rect(-12f, 8f, 12f, 22f, corner = 3f, color = detail)
            }

            Equipment.LIBROS -> {
                rect(-36f, 20f, 34f, 34f, corner = 3f, color = fill, solid = true)
                rect(-36f, 20f, 34f, 34f, corner = 3f)
                rect(-32f, 2f, 38f, 16f, corner = 3f, color = tint, solid = true)
                rect(-28f, -16f, 32f, -2f, corner = 3f, color = detail, solid = true)
                line(-28f, 27f, 22f, 27f, detail, 2f)
            }

            Equipment.BIDON -> {
                rect(-30f, -28f, 26f, 38f, corner = 4f, color = fill, solid = true)
                rect(-30f, -28f, 26f, 38f, corner = 4f)
                rect(-18f, -40f, 10f, -28f, corner = 4f)
                circle(16f, -8f, 9f, detail, solid = false, width = 3f)
                line(-24f, 12f, 20f, 12f, detail, 2f)
            }

            Equipment.GARRAFA -> {
                rect(-24f, -22f, 24f, 40f, corner = 6f, color = fill, solid = true)
                rect(-24f, -22f, 24f, 40f, corner = 6f)
                rect(-10f, -40f, 10f, -22f, corner = 3f, solid = true)
                arc(26f, 0f, 14f, 16f, -90f, 180f, detail, 3f)
                line(-18f, 10f, 18f, 10f, detail, 2f)
            }

            Equipment.CUBO -> {
                poly(-34f, -20f, 34f, -20f, 26f, 38f, -26f, 38f, color = fill, solid = true)
                poly(-34f, -20f, 34f, -20f, 26f, 38f, -26f, 38f)
                arc(0f, -20f, 34f, 24f, 180f, 180f, detail, 3f)
                line(-24f, 16f, 24f, 16f, detail, 2f)
            }

            Equipment.BALDE -> {
                poly(-38f, -16f, 38f, -16f, 28f, 38f, -28f, 38f, color = fill, solid = true)
                poly(-38f, -16f, 38f, -16f, 28f, 38f, -28f, 38f)
                line(-40f, -16f, 40f, -16f, width = 4f)
                arc(0f, -14f, 32f, 30f, 180f, 180f, detail, 3f)
                line(-20f, 20f, 20f, 20f, detail, 2f)
            }

            Equipment.BOLSA -> {
                rect(-36f, -12f, 36f, 38f, corner = 6f, color = fill, solid = true)
                rect(-36f, -12f, 36f, 38f, corner = 6f)
                arc(-16f, -12f, 12f, 18f, 180f, 180f)
                arc(16f, -12f, 12f, 18f, 180f, 180f)
                line(-36f, 8f, 36f, 8f, detail, 2f)
            }

            Equipment.MALETIN -> {
                rect(-40f, -14f, 40f, 34f, corner = 5f, color = fill, solid = true)
                rect(-40f, -14f, 40f, 34f, corner = 5f)
                rect(-14f, -28f, 14f, -14f, corner = 4f)
                line(-40f, 6f, 40f, 6f, detail, 2f)
                circle(0f, 18f, 4f, detail)
            }

            Equipment.ALFOMBRA -> {
                rect(-38f, -26f, 38f, 26f, corner = 3f, color = fill, solid = true)
                rect(-38f, -26f, 38f, 26f, corner = 3f)
                rect(-30f, -18f, 30f, 18f, corner = 2f, color = detail)
                for (i in -2..2) {
                    val x = i * 16f
                    line(x, -26f, x, -38f, detail, 2f)
                    line(x, 26f, x, 38f, detail, 2f)
                }
            }

            Equipment.SILLON -> {
                rect(-32f, -38f, 32f, 10f, corner = 10f, color = fill, solid = true)
                rect(-32f, -38f, 32f, 10f, corner = 10f)
                rect(-40f, -6f, -26f, 28f, corner = 6f, solid = true)
                rect(26f, -6f, 40f, 28f, corner = 6f, solid = true)
                rect(-26f, 4f, 26f, 28f, corner = 5f)
                line(-22f, 28f, -26f, 42f)
                line(22f, 28f, 26f, 42f)
            }

            Equipment.TABURETE -> {
                oval(0f, -22f, 34f, 10f, color = fill, solid = true)
                oval(0f, -22f, 34f, 10f, solid = false)
                line(-26f, -18f, -30f, 38f, width = 4f)
                line(26f, -18f, 30f, 38f, width = 4f)
                line(-30f, 14f, 30f, 14f, detail, 2f)
            }

            Equipment.BANCO -> {
                rect(-42f, -16f, 42f, -2f, corner = 3f, color = fill, solid = true)
                rect(-42f, -16f, 42f, -2f, corner = 3f)
                line(-34f, -2f, -30f, 38f, width = 4f)
                line(34f, -2f, 30f, 38f, width = 4f)
                line(-30f, 20f, 30f, 20f, detail, 2f)
            }

            Equipment.MESA -> {
                rect(-44f, -22f, 44f, -8f, corner = 3f, color = fill, solid = true)
                rect(-44f, -22f, 44f, -8f, corner = 3f)
                line(-32f, -8f, -30f, 40f, width = 4f)
                line(32f, -8f, 30f, 40f, width = 4f)
                line(-30f, 26f, 30f, 26f, detail, 2f)
            }

            Equipment.SOFA -> {
                rect(-42f, -30f, 42f, 18f, corner = 8f, color = fill, solid = true)
                rect(-42f, -30f, 42f, 18f, corner = 8f)
                line(-4f, -18f, -4f, 18f, detail, 2f)
                line(-42f, -2f, 42f, -2f, detail, 2f)
                line(-34f, 18f, -38f, 38f)
                line(34f, 18f, 38f, 38f)
            }

            Equipment.ESCALERA -> {
                line(-26f, -42f, -26f, 42f, width = 4f)
                line(26f, -42f, 26f, 42f, width = 4f)
                for (i in -2..2) line(-26f, i * 15f, 26f, i * 15f, detail, 3f)
            }

            Equipment.STEP -> {
                rect(-42f, -8f, 42f, 10f, corner = 4f, color = fill, solid = true)
                rect(-42f, -8f, 42f, 10f, corner = 4f)
                rect(-32f, 10f, -20f, 38f, corner = 2f, solid = true)
                rect(20f, 10f, 32f, 38f, corner = 2f, solid = true)
                line(-30f, 0f, 30f, 0f, detail, 2f)
            }

            Equipment.BARANDILLA -> {
                line(-44f, -26f, 44f, -26f, width = 5f)
                line(-34f, -26f, -34f, 40f)
                line(0f, -26f, 0f, 40f)
                line(34f, -26f, 34f, 40f)
                line(-44f, 40f, 44f, 40f, detail, 2f)
            }

            Equipment.PUERTA -> {
                rect(-30f, -42f, 30f, 42f, corner = 3f, color = fill, solid = true)
                rect(-30f, -42f, 30f, 42f, corner = 3f)
                rect(-22f, -34f, 22f, 34f, corner = 2f, color = detail)
                circle(14f, 2f, 3f)
            }

            Equipment.PARED -> {
                rect(-44f, -36f, 44f, 36f, corner = 2f, color = fill, solid = true)
                rect(-44f, -36f, 44f, 36f, corner = 2f)
                line(-44f, -12f, 44f, -12f, detail, 2f)
                line(-44f, 12f, 44f, 12f, detail, 2f)
                line(-16f, -36f, -16f, -12f, detail, 2f)
                line(16f, -12f, 16f, 12f, detail, 2f)
                line(-16f, 12f, -16f, 36f, detail, 2f)
            }

            Equipment.CINCHA -> {
                rect(-44f, -12f, 44f, 12f, corner = 4f, color = fill, solid = true)
                rect(-44f, -12f, 44f, 12f, corner = 4f)
                rect(-12f, -16f, 14f, 16f, corner = 3f, color = detail)
                rect(-8f, -8f, 10f, 8f, corner = 2f, color = tint, solid = true)
                for (i in 2..4) line(i * 9f, -8f, i * 9f, 8f, detail, 2f)
            }

            Equipment.CUERDA -> {
                val rope = Path().apply {
                    move(-32f, -30f)
                    curve(-42f, 30f, 0f, 48f)
                    curve(42f, 30f, 32f, -30f)
                }
                drawPath(rope, tint, style = Stroke(width = 3f * s))
                line(-38f, -42f, -26f, -26f, detail, 5f)
                line(26f, -26f, 38f, -42f, detail, 5f)
            }

            Equipment.CORDEL -> {
                circle(-8f, 4f, 22f, color = fill, solid = false, width = 4f)
                circle(-8f, 4f, 14f, color = tint, solid = false, width = 3f)
                line(12f, -12f, 38f, -34f, width = 3f)
                line(38f, -34f, 42f, -24f, width = 3f)
            }

            Equipment.GOMA -> {
                oval(0f, 0f, 40f, 24f, color = fill, solid = false, width = 5f)
                oval(0f, 0f, 32f, 17f, color = detail, solid = false, width = 2f)
                circle(-38f, 0f, 4f)
            }

            Equipment.BANDA_CIRCULAR -> {
                circle(0f, 0f, 34f, color = fill, solid = false, width = 7f)
                circle(0f, 0f, 34f, color = tint, solid = false, width = 3f)
                circle(0f, -34f, 3f, detail)
            }

            Equipment.RESISTENCIA_TUBO -> {
                val tube = Path().apply {
                    move(-30f, 0f)
                    curve(-14f, -24f, 0f, 0f)
                    curve(14f, 24f, 30f, 0f)
                }
                drawPath(tube, tint, style = Stroke(width = 5f * s))
                line(-44f, -14f, -44f, 14f, detail, 5f)
                line(44f, -14f, 44f, 14f, detail, 5f)
                line(-30f, 0f, -44f, 0f)
                line(30f, 0f, 44f, 0f)
            }

            Equipment.EXPANDER -> {
                rect(-8f, -36f, 8f, -22f, corner = 3f, solid = true)
                for (i in -1..2) {
                    val y = i * 14f
                    line(-8f, y, 8f, y + 8f, tint, 2f)
                    line(8f, y, -8f, y + 8f, detail, 2f)
                }
                line(-40f, -18f, -40f, 30f, detail, 5f)
                line(40f, -18f, 40f, 30f, detail, 5f)
            }

            Equipment.CINCHA_TOBILLO -> {
                val foot = Path().apply {
                    move(-36f, 22f)
                    to(10f, 22f)
                    curve(34f, 18f, 40f, 34f)
                    to(-36f, 34f)
                    close()
                }
                drawPath(foot, fill)
                drawPath(foot, tint, style = Stroke(width = 3f * s))
                rect(-22f, -24f, 22f, 8f, corner = 4f, solid = true)
                line(-18f, -8f, 18f, -8f, detail, 2f)
                circle(0f, -24f, 4f, detail)
            }

            Equipment.PESAS_TOBILLO -> {
                oval(0f, 6f, 34f, 22f, color = fill, solid = true)
                oval(0f, 6f, 34f, 22f, solid = false)
                line(-30f, -14f, 30f, -14f, detail, 4f)
                circle(-12f, 6f, 5f, detail)
                circle(12f, 6f, 5f, detail)
            }

            Equipment.PESAS_MUNECA -> {
                circle(22f, 4f, 14f, color = fill, solid = true)
                circle(22f, 4f, 14f, solid = false)
                rect(-34f, -12f, 10f, 20f, corner = 6f, solid = true)
                line(-28f, -4f, -4f, -4f, detail, 2f)
                line(-28f, 12f, -4f, 12f, detail, 2f)
            }

            Equipment.CHALECO_PESAS -> {
                poly(-26f, -36f, 26f, -36f, 34f, 36f, -34f, 36f, color = fill, solid = true)
                poly(-26f, -36f, 26f, -36f, 34f, 36f, -34f, 36f)
                line(-22f, -34f, -30f, 34f, detail, 2f)
                line(22f, -34f, 30f, 34f, detail, 2f)
                line(-22f, -4f, 22f, -4f, detail, 2f)
                line(-26f, 18f, 26f, 18f, detail, 2f)
            }

            Equipment.CINTURON_PESAS -> {
                rect(-44f, -16f, 44f, 18f, corner = 4f, color = fill, solid = true)
                rect(-44f, -16f, 44f, 18f, corner = 4f)
                for (i in -2..2) rect(i * 17f, -10f, i * 17f + 12f, 12f, corner = 2f, color = detail, solid = true)
                rect(-6f, -20f, 6f, 22f, corner = 2f, color = tint, solid = true)
            }

            Equipment.MANCUERNA -> {
                line(-36f, 0f, 36f, 0f, width = 5f)
                rect(-44f, -18f, -34f, 18f, corner = 3f, solid = true)
                rect(34f, -18f, 44f, 18f, corner = 3f, solid = true)
                rect(-30f, -12f, -24f, 12f, corner = 2f, color = detail, solid = true)
                rect(24f, -12f, 30f, 12f, corner = 2f, color = detail, solid = true)
            }

            Equipment.PESA_RUSA -> {
                arc(0f, -24f, 14f, 14f, 180f, 180f, width = 5f)
                circle(0f, 12f, 26f, color = fill, solid = true)
                circle(0f, 12f, 26f, solid = false, width = 4f)
                line(-16f, 22f, 16f, 22f, detail, 2f)
            }

            Equipment.KETTLEBELL -> {
                arc(0f, -22f, 12f, 14f, 180f, 180f, detail, 4f)
                poly(-24f, -8f, 24f, -8f, 30f, 34f, -30f, 34f, color = fill, solid = true)
                poly(-24f, -8f, 24f, -8f, 30f, 34f, -30f, 34f)
                line(-18f, 14f, 18f, 14f, detail, 2f)
            }

            Equipment.DISCO -> {
                circle(0f, 0f, 38f, color = fill, solid = true)
                circle(0f, 0f, 38f, solid = false, width = 5f)
                circle(0f, 0f, 12f, color = tint, solid = false, width = 4f)
                circle(0f, -26f, 3f, detail)
            }

            Equipment.BARRA_PARED -> {
                line(-42f, -28f, -42f, 40f, detail, 4f)
                line(42f, -28f, 42f, 40f, detail, 4f)
                line(-44f, -28f, 44f, -28f, width = 5f)
                line(-36f, -28f, -36f, -12f, width = 4f)
                line(36f, -28f, 36f, -12f, width = 4f)
                line(-44f, 40f, 44f, 40f, detail, 2f)
            }

            Equipment.SACO_ARENA -> {
                line(-18f, -42f, -18f, -24f, detail, 3f)
                line(18f, -42f, 18f, -24f, detail, 3f)
                rect(-28f, -26f, 28f, 42f, corner = 10f, color = fill, solid = true)
                rect(-28f, -26f, 28f, 42f, corner = 10f)
                line(-28f, -6f, 28f, -6f, detail, 2f)
                line(-22f, 22f, 22f, 22f, detail, 2f)
            }

            Equipment.LADRILLOS -> {
                rect(-38f, 14f, 38f, 30f, corner = 2f, color = tint, solid = true)
                rect(-32f, -6f, 32f, 10f, corner = 2f, color = detail, solid = true)
                rect(-38f, -26f, 38f, -10f, corner = 2f, color = tint, solid = true)
                line(-16f, 14f, -16f, 30f, fill, 2f)
                line(14f, -26f, 14f, -10f, fill, 2f)
            }

            Equipment.PIEDRAS -> {
                poly(-38f, 24f, -22f, -4f, 4f, 8f, -8f, 36f, color = fill, solid = true)
                poly(-38f, 24f, -22f, -4f, 4f, 8f, -8f, 36f)
                poly(8f, 30f, 22f, -14f, 42f, 30f, color = detail, solid = true)
                poly(8f, 30f, 22f, -14f, 42f, 30f)
            }

            Equipment.PELOTA -> {
                circle(0f, 0f, 36f, color = fill, solid = true)
                circle(0f, 0f, 36f, solid = false, width = 4f)
                arc(-8f, 0f, 28f, 36f, -60f, 120f, detail, 2f)
                arc(8f, 0f, 28f, 36f, 120f, 120f, detail, 2f)
            }

            Equipment.BALON -> {
                circle(0f, 0f, 36f, color = fill, solid = true)
                circle(0f, 0f, 36f, solid = false, width = 4f)
                poly(-10f, -4f, 10f, -4f, 16f, 12f, 0f, 22f, -16f, 12f, color = detail, solid = true)
                line(0f, -36f, 0f, -4f, detail, 2f)
                line(-34f, 8f, -16f, 12f, detail, 2f)
                line(34f, 8f, 16f, 12f, detail, 2f)
            }

            Equipment.PELOTA_TENIS -> {
                circle(0f, 0f, 36f, color = tint.copy(alpha = 0.5f), solid = true)
                circle(0f, 0f, 36f, solid = false, width = 4f)
                val seam = Path().apply {
                    move(-30f, -18f)
                    curve(0f, 8f, 30f, -18f)
                }
                drawPath(seam, detail, style = Stroke(width = 3f * s))
            }

            Equipment.PELOTA_PILATES -> {
                circle(0f, 0f, 40f, color = fill, solid = true)
                circle(0f, 0f, 40f, solid = false, width = 4f)
                arc(0f, 0f, 16f, 40f, 90f, 180f, detail, 2f)
                arc(0f, 0f, 16f, 40f, -90f, 180f, detail, 2f)
                line(-38f, 0f, 38f, 0f, detail, 2f)
            }

            Equipment.RODILLO -> {
                line(-16f, -36f, -16f, -14f, detail, 4f)
                line(-30f, -36f, -2f, -36f, detail, 4f)
                rect(-32f, -14f, 32f, 20f, corner = 6f, color = fill, solid = true)
                rect(-32f, -14f, 32f, 20f, corner = 6f)
                circle(-32f, 3f, 14f, solid = false)
                line(24f, -6f, 42f, 30f, detail, 3f)
            }

            Equipment.FOAM_ROLLER -> {
                rect(-42f, -22f, 42f, 22f, corner = 11f, color = fill, solid = true)
                rect(-42f, -22f, 42f, 22f, corner = 11f)
                oval(-42f, 0f, 10f, 22f, color = tint, solid = true)
                oval(42f, 0f, 10f, 22f, color = detail, solid = true)
                line(-10f, -18f, -10f, 18f, detail, 2f)
                line(12f, -18f, 12f, 18f, detail, 2f)
            }

            Equipment.BLOQUE_YOGA -> {
                poly(-34f, -26f, 34f, -26f, 42f, 28f, -42f, 28f, color = fill, solid = true)
                poly(-34f, -26f, 34f, -26f, 42f, 28f, -42f, 28f)
                line(-34f, -10f, 38f, -10f, detail, 2f)
                line(-38f, 12f, 40f, 12f, detail, 2f)
            }

            Equipment.BICICLETA -> {
                circle(-28f, 14f, 18f, solid = false, width = 3f)
                circle(28f, 14f, 18f, solid = false, width = 3f)
                line(-28f, 14f, -6f, -16f)
                line(28f, 14f, -6f, -16f)
                line(-28f, 14f, 10f, 14f)
                line(10f, 14f, -6f, -16f)
                line(-6f, -16f, 18f, -28f, detail, 3f)
                line(10f, 14f, 18f, -28f, detail, 3f)
            }

            Equipment.CINTA_CORRER -> {
                line(-42f, 28f, 34f, 28f, width = 5f)
                line(-34f, 28f, -24f, -12f)
                line(20f, 28f, 14f, -12f)
                line(-28f, -12f, 18f, -12f, width = 4f)
                rect(-8f, -38f, 22f, -18f, corner = 3f, solid = true)
                line(-4f, -30f, 18f, -30f, fill, 2f)
            }

            Equipment.ELIPTICA -> {
                oval(0f, 8f, 40f, 28f, color = fill, solid = false, width = 3f)
                line(-20f, -20f, 20f, -20f, detail, 4f)
                line(-20f, -20f, -32f, 36f)
                line(20f, -20f, 32f, 36f)
                line(-32f, 36f, 20f, -20f, detail, 2f)
                line(32f, 36f, -20f, -20f, detail, 2f)
            }

            Equipment.REMO_MAQUINA -> {
                circle(-34f, 22f, 13f, solid = false, width = 3f)
                line(-20f, 22f, 38f, 22f, width = 4f)
                line(-30f, -12f, 26f, -12f, detail, 3f)
                line(-24f, -12f, -16f, 22f)
                line(10f, -12f, 2f, 22f)
                rect(-22f, -26f, 4f, -12f, corner = 2f, solid = true)
                line(-34f, 22f, -30f, -12f, detail, 2f)
            }

            Equipment.MOVIL -> {
                rect(-22f, -42f, 22f, 42f, corner = 5f, color = fill, solid = true)
                rect(-22f, -42f, 22f, 42f, corner = 5f)
                rect(-16f, -32f, 16f, 30f, corner = 2f, color = detail)
                line(-8f, -38f, 8f, -38f, detail, 2f)
                circle(0f, 35f, 3f, detail)
            }

            Equipment.RELOJ -> {
                rect(-20f, -16f, 20f, 16f, corner = 5f, color = fill, solid = true)
                rect(-20f, -16f, 20f, 16f, corner = 5f)
                line(-14f, -16f, -10f, -40f, detail, 4f)
                line(14f, -16f, 10f, -40f, detail, 4f)
                line(-14f, 16f, -10f, 40f, detail, 4f)
                line(14f, 16f, 10f, 40f, detail, 4f)
                line(0f, -8f, 0f, 2f)
                line(0f, 2f, 10f, 8f)
            }

            Equipment.TABLET -> {
                rect(-34f, -42f, 34f, 42f, corner = 5f, color = fill, solid = true)
                rect(-34f, -42f, 34f, 42f, corner = 5f)
                rect(-26f, -34f, 26f, 30f, corner = 2f, color = detail)
                circle(0f, 36f, 3f, tint)
            }

            Equipment.BALANZA -> {
                rect(-34f, -30f, 34f, 36f, corner = 6f, color = fill, solid = true)
                rect(-34f, -30f, 34f, 36f, corner = 6f)
                rect(-20f, -16f, 20f, 8f, corner = 3f, color = detail, solid = true)
                line(-10f, -4f, 10f, -4f, fill, 3f)
                arc(0f, 10f, 16f, 14f, 200f, 140f, detail, 3f)
            }

            Equipment.ALTAVOZ -> {
                rect(-26f, -40f, 26f, 40f, corner = 6f, color = fill, solid = true)
                rect(-26f, -40f, 26f, 40f, corner = 6f)
                circle(0f, -18f, 10f, solid = false)
                circle(0f, 14f, 15f, solid = false)
                circle(0f, 14f, 4f, detail)
            }
        }
    }
}
