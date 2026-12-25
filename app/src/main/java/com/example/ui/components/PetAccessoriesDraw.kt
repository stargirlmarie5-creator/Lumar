package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.data.BoutiqueItem

private val LeopardBase = Color(0xFFD9A972)
private val LeopardHighlight = Color(0xFFEDD0A6)
private val LeopardCenter = Color(0xFFA76B38)
private val LeopardSpotDark = Color(0xFF3A2417)

private val GoldLight = Color(0xFFFFF0A8)
private val GoldBase = Color(0xFFE5B339)
private val GoldDeep = Color(0xFFAD7A14)

private val PurpleVelvet = Color(0xFF7B4CA8)
private val PurpleVelvetDeep = Color(0xFF512D73)
private val PurpleScarf = Color(0xFF9366C2)
private val PlumKnit = Color(0xFF6B3E82)

fun DrawScope.drawClothingAccessory(clothingId: String?, r: Float) {
    when (clothingId) {
        BoutiqueItem.ABRIGO_LEOPARDO.id -> drawLeopardCoat(r)
        BoutiqueItem.BUFANDA_LEOPARDO.id -> drawScarf(r, base = LeopardBase, stroke = LeopardSpotDark, isLeopard = true)
        BoutiqueItem.BUFANDA_VIOLETA.id -> drawScarf(r, base = PurpleScarf, stroke = PurpleVelvetDeep, isLeopard = false)
        BoutiqueItem.CHALECO_CIRUELA.id -> drawPlumVest(r)
    }
}

fun DrawScope.drawGlassesAccessory(glassesId: String?, r: Float) {
    if (glassesId != BoutiqueItem.LENTES_LILAS.id) return
    val eyeY = -r * 0.22f
    val eyeX = r * 0.30f
    val lensW = r * 0.42f
    val lensH = r * 0.30f
    val frameColor = Color(0xFF58347D)
    val lensTint = Brush.linearGradient(
        colors = listOf(Color(0xBB9E6FE0), Color(0x88D4B7F7)),
        start = Offset(-eyeX - lensW / 2, eyeY - lensH / 2),
        end = Offset(eyeX + lensW / 2, eyeY + lensH / 2),
    )

    // Side temples
    drawLine(frameColor, Offset(-eyeX - lensW * 0.48f, eyeY - r * 0.02f), Offset(-r * 0.80f, eyeY - r * 0.10f), strokeWidth = r * 0.036f, cap = StrokeCap.Round)
    drawLine(frameColor, Offset(eyeX + lensW * 0.48f, eyeY - r * 0.02f), Offset(r * 0.80f, eyeY - r * 0.10f), strokeWidth = r * 0.036f, cap = StrokeCap.Round)

    // Nose bridge
    val bridge = Path().apply {
        moveTo(-r * 0.10f, eyeY - r * 0.02f)
        quadraticTo(0f, eyeY - r * 0.10f, r * 0.10f, eyeY - r * 0.02f)
    }
    drawPath(bridge, frameColor, style = Stroke(r * 0.038f, cap = StrokeCap.Round))

    listOf(-eyeX, eyeX).forEach { x ->
        val topLeft = Offset(x - lensW / 2, eyeY - lensH / 2)
        drawOval(brush = lensTint, topLeft = topLeft, size = Size(lensW, lensH))
        // Subtle glossy diagonal reflection
        drawLine(
            color = Color.White.copy(alpha = 0.60f),
            start = Offset(x - lensW * 0.22f, eyeY - lensH * 0.24f),
            end = Offset(x - lensW * 0.02f, eyeY - lensH * 0.02f),
            strokeWidth = r * 0.032f,
            cap = StrokeCap.Round,
        )
        drawOval(
            color = frameColor,
            topLeft = topLeft,
            size = Size(lensW, lensH),
            style = Stroke(r * 0.042f),
        )
    }
}

fun DrawScope.drawJewelryAccessories(jewelryIds: Set<String>, r: Float) {
    if (BoutiqueItem.AROS_DORADOS_CHUNKY.id in jewelryIds) {
        drawChunkyGoldHoops(r)
    }
    if (BoutiqueItem.COLLAR_DORADO_CHUNKY.id in jewelryIds) {
        drawChunkyGoldNecklace(r)
    }
}

fun DrawScope.drawHatAccessory(hatId: String?, r: Float, topY: Float = -r * 0.72f) {
    when (hatId) {
        BoutiqueItem.BOINA_MORADA.id -> drawBeret(r, topY, base = PurpleVelvet, rim = PurpleVelvetDeep, isLeopard = false)
        BoutiqueItem.BOINA_LEOPARDO.id -> drawBeret(r, topY, base = LeopardBase, rim = LeopardSpotDark, isLeopard = true)
        BoutiqueItem.SOMBRERO_CHIC.id -> drawChicWideHat(r, topY)
    }
}

private fun DrawScope.drawLeopardSpots(offsets: List<Triple<Float, Float, Float>>) {
    offsets.forEach { (sx, sy, sr) ->
        drawOval(
            color = LeopardCenter.copy(alpha = 0.85f),
            topLeft = Offset(sx - sr * 0.85f, sy - sr * 0.65f),
            size = Size(sr * 1.7f, sr * 1.3f),
        )
        drawArc(
            color = LeopardSpotDark,
            startAngle = 25f,
            sweepAngle = 155f,
            useCenter = false,
            topLeft = Offset(sx - sr, sy - sr * 0.82f),
            size = Size(sr * 2f, sr * 1.64f),
            style = Stroke(sr * 0.42f, cap = StrokeCap.Round),
        )
        drawArc(
            color = LeopardSpotDark,
            startAngle = 215f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(sx - sr, sy - sr * 0.82f),
            size = Size(sr * 2f, sr * 1.64f),
            style = Stroke(sr * 0.36f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawLeopardCoat(r: Float) {
    // Chic open-front leopard-print coat wrapping the sides and lower torso
    val leftPanel = Path().apply {
        moveTo(-r * 0.72f, r * 0.04f)
        cubicTo(-r * 0.90f, r * 0.24f, -r * 0.88f, r * 0.56f, -r * 0.68f, r * 0.74f)
        lineTo(-r * 0.24f, r * 0.76f)
        quadraticTo(-r * 0.32f, r * 0.34f, -r * 0.34f, r * 0.08f)
        close()
    }
    val rightPanel = Path().apply {
        moveTo(r * 0.72f, r * 0.04f)
        cubicTo(r * 0.90f, r * 0.24f, r * 0.88f, r * 0.56f, r * 0.68f, r * 0.74f)
        lineTo(r * 0.24f, r * 0.76f)
        quadraticTo(r * 0.32f, r * 0.34f, r * 0.34f, r * 0.08f)
        close()
    }
    listOf(leftPanel, rightPanel).forEach { panel ->
        drawPath(
            panel,
            brush = Brush.verticalGradient(listOf(LeopardHighlight, LeopardBase)),
        )
        clipPath(panel) {
            drawLeopardSpots(
                listOf(
                    Triple(-r * 0.64f, r * 0.24f, r * 0.095f),
                    Triple(-r * 0.44f, r * 0.42f, r * 0.085f),
                    Triple(-r * 0.60f, r * 0.60f, r * 0.09f),
                    Triple(-r * 0.38f, r * 0.68f, r * 0.075f),
                    Triple(r * 0.64f, r * 0.24f, r * 0.095f),
                    Triple(r * 0.44f, r * 0.42f, r * 0.085f),
                    Triple(r * 0.60f, r * 0.60f, r * 0.09f),
                    Triple(r * 0.38f, r * 0.68f, r * 0.075f),
                ),
            )
        }
        drawPath(panel, LeopardSpotDark.copy(alpha = 0.78f), style = Stroke(r * 0.036f, join = StrokeJoin.Round))
    }

    // Fluffy cozy coat collar rims
    listOf(-1f, 1f).forEach { dir ->
        val collar = Path().apply {
            moveTo(dir * r * 0.34f, r * 0.08f)
            quadraticTo(dir * r * 0.56f, r * 0.02f, dir * r * 0.72f, r * 0.14f)
            quadraticTo(dir * r * 0.58f, r * 0.26f, dir * r * 0.30f, r * 0.24f)
            close()
        }
        drawPath(collar, Color(0xFFF6E7D2))
        drawPath(collar, LeopardSpotDark.copy(alpha = 0.55f), style = Stroke(r * 0.026f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawScarf(r: Float, base: Color, stroke: Color, isLeopard: Boolean) {
    // Hanging tail
    val tail = Path().apply {
        moveTo(r * 0.22f, r * 0.16f)
        lineTo(r * 0.44f, r * 0.16f)
        lineTo(r * 0.50f, r * 0.62f)
        lineTo(r * 0.26f, r * 0.62f)
        close()
    }
    drawPath(tail, base)
    if (isLeopard) {
        clipPath(tail) {
            drawLeopardSpots(
                listOf(
                    Triple(r * 0.35f, r * 0.30f, r * 0.07f),
                    Triple(r * 0.38f, r * 0.48f, r * 0.07f),
                ),
            )
        }
    }
    drawPath(tail, stroke, style = Stroke(r * 0.032f, join = StrokeJoin.Round))
    // Tiny fringe
    listOf(0.29f, 0.36f, 0.43f, 0.48f).forEach { fx ->
        drawLine(stroke, Offset(r * fx, r * 0.62f), Offset(r * fx, r * 0.70f), strokeWidth = r * 0.026f, cap = StrokeCap.Round)
    }

    // Wrap around neck
    val wrap = Path().apply {
        moveTo(-r * 0.76f, r * 0.02f)
        quadraticTo(0f, r * 0.22f, r * 0.76f, r * 0.02f)
        quadraticTo(r * 0.78f, r * 0.20f, r * 0.68f, r * 0.26f)
        quadraticTo(0f, r * 0.42f, -r * 0.68f, r * 0.26f)
        quadraticTo(-r * 0.78f, r * 0.20f, -r * 0.76f, r * 0.02f)
        close()
    }
    drawPath(wrap, base)
    if (isLeopard) {
        clipPath(wrap) {
            drawLeopardSpots(
                listOf(
                    Triple(-r * 0.48f, r * 0.16f, r * 0.075f),
                    Triple(-r * 0.18f, r * 0.24f, r * 0.08f),
                    Triple(r * 0.14f, r * 0.23f, r * 0.075f),
                    Triple(r * 0.46f, r * 0.16f, r * 0.075f),
                ),
            )
        }
    } else {
        // Cozy knit lines
        listOf(-0.46f, -0.22f, 0.02f, 0.26f, 0.50f).forEach { kx ->
            drawLine(Color.White.copy(alpha = 0.22f), Offset(r * kx, r * 0.10f), Offset(r * kx, r * 0.30f), strokeWidth = r * 0.02f, cap = StrokeCap.Round)
        }
    }
    drawPath(wrap, stroke, style = Stroke(r * 0.036f, join = StrokeJoin.Round))
}

private fun DrawScope.drawPlumVest(r: Float) {
    val vest = Path().apply {
        moveTo(-r * 0.72f, r * 0.10f)
        quadraticTo(0f, r * 0.28f, r * 0.72f, r * 0.10f)
        cubicTo(r * 0.84f, r * 0.38f, r * 0.78f, r * 0.66f, r * 0.58f, r * 0.78f)
        quadraticTo(0f, r * 0.86f, -r * 0.58f, r * 0.78f)
        cubicTo(-r * 0.78f, r * 0.66f, -r * 0.84f, r * 0.38f, -r * 0.72f, r * 0.10f)
        close()
    }
    drawPath(vest, Brush.verticalGradient(listOf(Color(0xFF83529E), PlumKnit)))
    // V-neck seam & chunky gold buttons
    drawLine(Color(0xFFDCCDF0).copy(alpha = 0.4f), Offset(0f, r * 0.20f), Offset(0f, r * 0.80f), strokeWidth = r * 0.026f)
    listOf(0.34f, 0.52f, 0.70f).forEach { by ->
        drawCircle(GoldDeep, radius = r * 0.052f, center = Offset(0f, r * by))
        drawCircle(GoldBase, radius = r * 0.042f, center = Offset(0f, r * by))
        drawCircle(GoldLight, radius = r * 0.016f, center = Offset(-r * 0.014f, r * (by - 0.014f)))
    }
    drawPath(vest, Color(0xFF422154), style = Stroke(r * 0.036f, join = StrokeJoin.Round))
}

private fun DrawScope.drawChunkyGoldHoops(r: Float) {
    // Bold chunky sculpted gold hoop earrings hanging gracefully near cheeks
    val hoopY = -r * 0.02f
    listOf(-r * 0.80f, r * 0.80f).forEach { x ->
        // Outer shadow rim
        drawOval(
            color = GoldDeep,
            topLeft = Offset(x - r * 0.13f, hoopY - r * 0.02f),
            size = Size(r * 0.26f, r * 0.30f),
            style = Stroke(r * 0.105f),
        )
        // Rich gold body
        drawOval(
            color = GoldBase,
            topLeft = Offset(x - r * 0.13f, hoopY - r * 0.02f),
            size = Size(r * 0.26f, r * 0.30f),
            style = Stroke(r * 0.075f),
        )
        // Crisp warm specular highlight arc
        drawArc(
            color = GoldLight,
            startAngle = 195f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(x - r * 0.13f, hoopY - r * 0.02f),
            size = Size(r * 0.26f, r * 0.30f),
            style = Stroke(r * 0.030f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawChunkyGoldNecklace(r: Float) {
    // Bold interlocking chunky gold chain links draped across upper chest
    val linkCount = 7
    for (i in 0 until linkCount) {
        val t = i.toFloat() / (linkCount - 1)
        val x = (-0.54f + t * 1.08f) * r
        val sag = (1f - (2f * t - 1f) * (2f * t - 1f)) * r * 0.22f
        val y = r * 0.12f + sag
        val angle = (t - 0.5f) * -32f
        withTransform({ rotate(angle, pivot = Offset(x, y)) }) {
            drawRoundRect(
                color = GoldDeep,
                topLeft = Offset(x - r * 0.12f, y - r * 0.075f),
                size = Size(r * 0.24f, r * 0.15f),
                cornerRadius = CornerRadius(r * 0.075f, r * 0.075f),
                style = Stroke(r * 0.068f),
            )
            drawRoundRect(
                color = GoldBase,
                topLeft = Offset(x - r * 0.12f, y - r * 0.075f),
                size = Size(r * 0.24f, r * 0.15f),
                cornerRadius = CornerRadius(r * 0.075f, r * 0.075f),
                style = Stroke(r * 0.044f),
            )
            drawLine(
                color = GoldLight,
                start = Offset(x - r * 0.06f, y - r * 0.068f),
                end = Offset(x + r * 0.04f, y - r * 0.068f),
                strokeWidth = r * 0.022f,
                cap = StrokeCap.Round,
            )
        }
    }
    // Chunky centerpiece medallion charm
    val charmCenter = Offset(0f, r * 0.42f)
    drawCircle(GoldDeep, radius = r * 0.115f, center = charmCenter)
    drawCircle(GoldBase, radius = r * 0.095f, center = charmCenter)
    drawCircle(GoldLight, radius = r * 0.032f, center = Offset(charmCenter.x - r * 0.032f, charmCenter.y - r * 0.032f))
}

private fun DrawScope.drawBeret(r: Float, topY: Float, base: Color, rim: Color, isLeopard: Boolean) {
    withTransform({
        translate(left = r * 0.06f, top = topY - r * 0.08f)
        rotate(12f)
    }) {
        // Tiny beret stem
        drawLine(rim, Offset(0f, -r * 0.26f), Offset(r * 0.04f, -r * 0.36f), strokeWidth = r * 0.048f, cap = StrokeCap.Round)

        // Plump tilted beret crown
        val crown = Path().apply {
            moveTo(-r * 0.62f, r * 0.08f)
            cubicTo(-r * 0.78f, -r * 0.26f, r * 0.74f, -r * 0.34f, r * 0.66f, r * 0.08f)
            quadraticTo(0f, r * 0.24f, -r * 0.62f, r * 0.08f)
            close()
        }
        drawPath(crown, base)
        if (isLeopard) {
            clipPath(crown) {
                drawLeopardSpots(
                    listOf(
                        Triple(-r * 0.34f, -r * 0.06f, r * 0.085f),
                        Triple(0f, -r * 0.12f, r * 0.095f),
                        Triple(r * 0.32f, -r * 0.05f, r * 0.085f),
                        Triple(-r * 0.16f, r * 0.08f, r * 0.075f),
                        Triple(r * 0.18f, r * 0.08f, r * 0.07f),
                    ),
                )
            }
        } else {
            drawOval(Color.White.copy(alpha = 0.20f), Offset(-r * 0.32f, -r * 0.16f), Size(r * 0.42f, r * 0.14f))
        }
        drawPath(crown, rim, style = Stroke(r * 0.038f, join = StrokeJoin.Round))

        // Snug headband rim
        drawRoundRect(
            color = rim,
            topLeft = Offset(-r * 0.46f, r * 0.04f),
            size = Size(r * 0.92f, r * 0.12f),
            cornerRadius = CornerRadius(r * 0.06f, r * 0.06f),
        )
    }
}

private fun DrawScope.drawChicWideHat(r: Float, topY: Float) {
    val cream = Color(0xFFF6ECDB)
    val stroke = Color(0xFFB39878)
    withTransform({
        translate(left = 0f, top = topY - r * 0.02f)
        rotate(-4f)
    }) {
        // Crown
        val crown = Path().apply {
            moveTo(-r * 0.46f, r * 0.06f)
            cubicTo(-r * 0.46f, -r * 0.38f, r * 0.46f, -r * 0.38f, r * 0.46f, r * 0.06f)
            close()
        }
        drawPath(crown, cream)
        drawPath(crown, stroke, style = Stroke(r * 0.036f, join = StrokeJoin.Round))

        // Purple silk ribbon band
        drawRoundRect(
            color = PurpleVelvet,
            topLeft = Offset(-r * 0.46f, -r * 0.06f),
            size = Size(r * 0.92f, r * 0.12f),
            cornerRadius = CornerRadius(r * 0.04f, r * 0.04f),
        )

        // Wide chic brim
        drawOval(
            color = cream,
            topLeft = Offset(-r * 0.92f, -r * 0.02f),
            size = Size(r * 1.84f, r * 0.28f),
        )
        drawOval(
            color = stroke,
            topLeft = Offset(-r * 0.92f, -r * 0.02f),
            size = Size(r * 1.84f, r * 0.28f),
            style = Stroke(r * 0.036f),
        )
    }
}
