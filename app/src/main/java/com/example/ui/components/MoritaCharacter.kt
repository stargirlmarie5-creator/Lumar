package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.GrowthStage
import com.example.data.MoodType
import com.example.data.PetStyleState
import com.example.ui.theme.CheekBlush
import com.example.ui.theme.MoritaBalloonPink
import com.example.ui.theme.MoritaBellyCream
import com.example.ui.theme.MoritaEggBase
import com.example.ui.theme.MoritaEggHighlight
import com.example.ui.theme.MoritaEggSpot
import com.example.ui.theme.MoritaFurBase
import com.example.ui.theme.MoritaFurLight
import com.example.ui.theme.MoritaFurStroke
import com.example.ui.theme.MoritaFurTuft
import com.example.ui.theme.MoritaInnerEar
import com.example.ui.theme.MoritaPawCocoa
import com.example.ui.theme.MoritaStarBlue
import com.example.ui.theme.MoritaStarYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Interactive Morita character:
 *  - Stage 1 (HUEVO): Cute spotted pastel-lavender egg that wobbles & starts cracking near 50 XP.
 *  - Stages 2–4 (BEBE, PEQUE, GUARDIAN): Adorable fluffy pastel-purple monster inspired directly
 *    by the user's reference drawing (curved yellow-lined ear-horns, sparkly star eyes, cocoa paw
 *    pads, cream belly, waving hello arm, fluffy fur tufts, pastel stars & heart balloon!).
 */
@Composable
fun MoritaCharacter(
    stage: GrowthStage,
    xp: Long,
    mood: MoodType,
    petReactionTick: Int,
    feedReactionTick: Int,
    onPet: () -> Unit,
    style: PetStyleState = PetStyleState(),
    modifier: Modifier = Modifier,
) {
    val idleTransition = rememberInfiniteTransition(label = "morita_idle")
    val breath by idleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val wobble by idleTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wobble",
    )
    val waveAngle by idleTransition.animateFloat(
        initialValue = -10f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wave",
    )
    val floatBob by idleTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "balloon_bob",
    )
    val blinkClock by idleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blink",
    )
    val isBlinking = blinkClock > 0.94f

    val bounceScaleX = remember { Animatable(1f) }
    val bounceScaleY = remember { Animatable(1f) }
    val eggKickRotation = remember { Animatable(0f) }
    val heartProgress = remember { Animatable(0f) }
    val mouthOpen = remember { Animatable(0f) }

    LaunchedEffect(petReactionTick) {
        if (petReactionTick > 0) {
            launch {
                bounceScaleX.animateTo(1.14f, tween(90))
                bounceScaleX.animateTo(0.92f, tween(110))
                bounceScaleX.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 320f))
            }
            launch {
                bounceScaleY.animateTo(0.86f, tween(90))
                bounceScaleY.animateTo(1.12f, tween(110))
                bounceScaleY.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 320f))
            }
            if (stage == GrowthStage.HUEVO) {
                launch {
                    eggKickRotation.animateTo(-14f, tween(80))
                    eggKickRotation.animateTo(14f, tween(100))
                    eggKickRotation.animateTo(-7f, tween(90))
                    eggKickRotation.animateTo(0f, spring(dampingRatio = 0.45f))
                }
            }
            launch {
                heartProgress.snapTo(0.01f)
                heartProgress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
                heartProgress.snapTo(0f)
            }
        }
    }

    LaunchedEffect(feedReactionTick) {
        if (feedReactionTick > 0) {
            launch {
                mouthOpen.snapTo(1f)
                delay(180)
                mouthOpen.animateTo(0.2f, tween(120))
                mouthOpen.animateTo(1f, tween(120))
                delay(180)
                mouthOpen.animateTo(0f, tween(220))
            }
            launch {
                bounceScaleY.animateTo(1.10f, tween(120))
                bounceScaleY.animateTo(0.91f, tween(120))
                bounceScaleY.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 280f))
            }
            launch {
                heartProgress.snapTo(0.01f)
                heartProgress.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
                heartProgress.snapTo(0f)
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .testTag("morita_character")
            .semantics {
                contentDescription = "${stage.title}, toca para acariciar"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onPet,
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.56f
            val unit = minOf(size.width, size.height) * 0.30f

            // Soft pastel blue puddle shadow under Morita (just like the reference drawing!)
            drawOval(
                color = Color(0x66BBD6F2),
                topLeft = Offset(cx - unit * 1.15f, cy + unit * 0.80f),
                size = Size(unit * 2.30f, unit * 0.34f),
            )

            val fur = style.furColor
            if (stage == GrowthStage.HUEVO) {
                drawMoritaEgg(
                    cx = cx,
                    cy = cy,
                    unit = unit,
                    wobbleDeg = wobble + eggKickRotation.value,
                    sx = bounceScaleX.value * (1f + breath * 0.025f),
                    sy = bounceScaleY.value * (1f - breath * 0.025f),
                    crackVisible = xp >= 24L,
                    deepCrack = xp >= 38L,
                    floatBob = floatBob,
                    furBase = fur.base,
                    furHighlight = fur.light,
                    furTuft = fur.tuft,
                    furStroke = fur.stroke,
                    hatId = style.equippedHatId,
                )
            } else {
                val stageScale = when (stage) {
                    GrowthStage.BEBE -> 0.82f
                    GrowthStage.PEQUE -> 0.94f
                    else -> 1.04f
                }
                // Floating pastel stars & heart balloon around Morita
                if (stage.level >= 3) {
                    drawFourPointStar(
                        center = Offset(cx - unit * 1.30f, cy - unit * 0.30f + floatBob * 0.8f),
                        radius = unit * 0.16f,
                        color = MoritaStarBlue,
                    )
                    drawFourPointStar(
                        center = Offset(cx + unit * 1.32f, cy - unit * 0.08f - floatBob * 0.7f),
                        radius = unit * 0.17f,
                        color = MoritaStarYellow,
                    )
                    drawFourPointStar(
                        center = Offset(cx - unit * 1.16f, cy + unit * 0.62f - floatBob * 0.5f),
                        radius = unit * 0.14f,
                        color = MoritaStarYellow,
                    )
                    drawFourPointStar(
                        center = Offset(cx + unit * 1.18f, cy + unit * 0.70f + floatBob * 0.6f),
                        radius = unit * 0.11f,
                        color = MoritaStarBlue,
                    )
                    drawCircle(Color(0xFFC5E8EC), radius = unit * 0.055f, center = Offset(cx + unit * 0.45f, cy - unit * 1.24f + floatBob * 0.6f))
                    drawCircle(Color(0xFFD6C2F5), radius = unit * 0.045f, center = Offset(cx + unit * 1.34f, cy + unit * 0.25f - floatBob * 0.5f))
                }

                // Cute pastel pink heart balloon on Guardian / top stage (just like reference!)
                if (stage == GrowthStage.GUARDIAN) {
                    val balloonCenter = Offset(cx + unit * 1.06f, cy - unit * 1.08f + floatBob)
                    val stringPath = Path().apply {
                        moveTo(balloonCenter.x, balloonCenter.y + unit * 0.20f)
                        quadraticTo(
                            balloonCenter.x - unit * 0.10f,
                            balloonCenter.y + unit * 0.44f,
                            balloonCenter.x + unit * 0.02f,
                            balloonCenter.y + unit * 0.70f,
                        )
                    }
                    drawPath(stringPath, Color(0x889C8DA8), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
                    drawMiniHeart(balloonCenter, unit * 0.42f, MoritaBalloonPink)
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = unit * 0.04f, center = Offset(balloonCenter.x - unit * 0.10f, balloonCenter.y - unit * 0.08f))
                }

                drawFluffyMoritaMonster(
                    cx = cx,
                    cy = cy,
                    r = unit * stageScale,
                    sx = bounceScaleX.value * (1f + breath * 0.028f),
                    sy = bounceScaleY.value * (1f - breath * 0.028f),
                    bobY = -breath * unit * 0.05f,
                    waveAngle = waveAngle,
                    isBlinking = isBlinking || mood == MoodType.SUENO,
                    mouthOpenAmount = mouthOpen.value,
                    mood = mood,
                    showEggBase = stage == GrowthStage.BEBE,
                    style = style,
                )
            }

            // Floating hearts burst when petted or fed
            val hp = heartProgress.value
            if (hp > 0f) {
                val alpha = (1f - hp).coerceIn(0f, 1f)
                val rise = hp * unit * 1.15f
                drawMiniHeart(
                    center = Offset(cx - unit * 0.56f, cy - unit * 0.85f - rise * 0.9f),
                    size = unit * 0.28f * (0.8f + hp * 0.4f),
                    color = MoritaBalloonPink.copy(alpha = alpha),
                )
                drawMiniHeart(
                    center = Offset(cx + unit * 0.58f, cy - unit * 0.72f - rise * 1.1f),
                    size = unit * 0.22f * (0.8f + hp * 0.35f),
                    color = MoritaFurTuft.copy(alpha = alpha),
                )
                drawMiniHeart(
                    center = Offset(cx, cy - unit * 1.05f - rise * 1.25f),
                    size = unit * 0.32f * (0.75f + hp * 0.45f),
                    color = MoritaStarYellow.copy(alpha = alpha),
                )
            }
        }
    }
}

private fun DrawScope.drawMoritaEgg(
    cx: Float,
    cy: Float,
    unit: Float,
    wobbleDeg: Float,
    sx: Float,
    sy: Float,
    crackVisible: Boolean,
    deepCrack: Boolean,
    floatBob: Float,
    furBase: Color,
    furHighlight: Color,
    furTuft: Color,
    furStroke: Color,
    hatId: String?,
) {
    // Little floating sparkle dots around the egg
    drawFourPointStar(
        center = Offset(cx - unit * 0.95f, cy - unit * 0.45f + floatBob * 0.6f),
        radius = unit * 0.13f,
        color = MoritaStarYellow,
    )
    drawFourPointStar(
        center = Offset(cx + unit * 0.98f, cy - unit * 0.20f - floatBob * 0.7f),
        radius = unit * 0.12f,
        color = MoritaStarBlue,
    )

    withTransform({
        translate(left = cx, top = cy + unit * 0.08f)
        rotate(wobbleDeg, pivot = Offset(0f, unit * 0.78f))
        scale(sx, sy, pivot = Offset(0f, unit * 0.78f))
    }) {
        // Plump egg shape
        val eggPath = Path().apply {
            moveTo(0f, -unit * 0.98f)
            cubicTo(unit * 0.60f, -unit * 0.95f, unit * 0.86f, -unit * 0.10f, unit * 0.80f, unit * 0.38f)
            cubicTo(unit * 0.74f, unit * 0.80f, unit * 0.42f, unit * 0.88f, 0f, unit * 0.88f)
            cubicTo(-unit * 0.42f, unit * 0.88f, -unit * 0.74f, unit * 0.80f, -unit * 0.80f, unit * 0.38f)
            cubicTo(-unit * 0.86f, -unit * 0.10f, -unit * 0.60f, -unit * 0.95f, 0f, -unit * 0.98f)
            close()
        }

        drawPath(
            path = eggPath,
            brush = Brush.radialGradient(
                colors = listOf(furHighlight, furBase, furTuft),
                center = Offset(-unit * 0.26f, -unit * 0.38f),
                radius = unit * 1.55f,
            ),
        )

        // Soft polka spots
        drawOval(furTuft.copy(alpha = 0.65f), Offset(-unit * 0.56f, -unit * 0.12f), Size(unit * 0.34f, unit * 0.28f))
        drawOval(furTuft.copy(alpha = 0.55f), Offset(unit * 0.24f, unit * 0.22f), Size(unit * 0.36f, unit * 0.26f))
        drawOval(furTuft.copy(alpha = 0.45f), Offset(unit * 0.16f, -unit * 0.46f), Size(unit * 0.24f, unit * 0.20f))
        drawOval(Color(0x88FFF6CC), Offset(-unit * 0.30f, unit * 0.38f), Size(unit * 0.32f, unit * 0.22f))

        // Tiny glossy white oval highlight
        withTransform({ rotate(-24f, Offset(-unit * 0.32f, -unit * 0.48f)) }) {
            drawOval(Color.White.copy(alpha = 0.70f), Offset(-unit * 0.42f, -unit * 0.60f), Size(unit * 0.22f, unit * 0.34f))
        }

        // Cute mini heart mark on the egg belly
        drawMiniHeart(Offset(0f, unit * 0.08f), unit * 0.32f, MoritaBalloonPink.copy(alpha = 0.85f))

        // Soft outline
        drawPath(
            path = eggPath,
            color = furStroke,
            style = Stroke(width = unit * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Gentle hatching crack appears when close to hatching (24+ XP)
        if (crackVisible) {
            val crackPath = Path().apply {
                moveTo(-unit * 0.30f, -unit * 0.38f)
                lineTo(-unit * 0.14f, -unit * 0.26f)
                lineTo(unit * 0.02f, -unit * 0.42f)
                lineTo(unit * 0.18f, -unit * 0.25f)
                if (deepCrack) {
                    lineTo(unit * 0.34f, -unit * 0.36f)
                    lineTo(unit * 0.44f, -unit * 0.22f)
                }
            }
            drawPath(
                path = crackPath,
                color = Color(0xFF6B42A3),
                style = Stroke(width = unit * 0.05f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            if (deepCrack) {
                // Little golden glow peeking through the crack
                drawCircle(
                    color = MoritaStarYellow.copy(alpha = 0.85f),
                    radius = unit * 0.09f,
                    center = Offset(unit * 0.02f, -unit * 0.34f),
                )
            }
        }

        // Let equipped hat perch cutely on the egg too!
        drawHatAccessory(hatId, unit * 0.82f, topY = -unit * 0.86f)
    }
}

private fun DrawScope.drawFluffyMoritaMonster(
    cx: Float,
    cy: Float,
    r: Float,
    sx: Float,
    sy: Float,
    bobY: Float,
    waveAngle: Float,
    isBlinking: Boolean,
    mouthOpenAmount: Float,
    mood: MoodType,
    showEggBase: Boolean,
    style: PetStyleState,
) {
    val fur = style.furColor
    withTransform({
        translate(left = cx, top = cy + bobY)
        scale(sx, sy, pivot = Offset(0f, r * 0.8f))
    }) {
        // Tiny fluffy round tail peeking on right side
        drawCircle(fur.tuft, radius = r * 0.20f, center = Offset(r * 0.80f, r * 0.44f))
        drawCircle(fur.stroke, radius = r * 0.20f, center = Offset(r * 0.80f, r * 0.44f), style = Stroke(r * 0.04f))

        // Tiny feet with cute dark cocoa-brown toes (matching reference!)
        drawCuteFoot(Offset(-r * 0.40f, r * 0.82f), r, flip = false, furBase = fur.base, furStroke = fur.stroke)
        drawCuteFoot(Offset(r * 0.40f, r * 0.82f), r, flip = true, furBase = fur.base, furStroke = fur.stroke)

        // Left arm waving hello with dark cocoa-brown paw pad & 3 toe beans!
        withTransform({ rotate(waveAngle, pivot = Offset(-r * 0.72f, r * 0.02f)) }) {
            val leftArm = Path().apply {
                moveTo(-r * 0.62f, r * 0.16f)
                cubicTo(-r * 1.05f, r * 0.18f, -r * 1.24f, -r * 0.12f, -r * 1.18f, -r * 0.34f)
                cubicTo(-r * 1.10f, -r * 0.54f, -r * 0.82f, -r * 0.48f, -r * 0.74f, -r * 0.18f)
                close()
            }
            drawPath(leftArm, fur.base)
            drawPath(leftArm, fur.stroke, style = Stroke(r * 0.04f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Cocoa paw pad & 3 cute toe beans
            drawOval(MoritaPawCocoa, Offset(-r * 1.09f, -r * 0.34f), Size(r * 0.20f, r * 0.16f))
            drawCircle(MoritaPawCocoa, radius = r * 0.048f, center = Offset(-r * 1.11f, -r * 0.40f))
            drawCircle(MoritaPawCocoa, radius = r * 0.052f, center = Offset(-r * 1.00f, -r * 0.44f))
            drawCircle(MoritaPawCocoa, radius = r * 0.046f, center = Offset(-r * 0.89f, -r * 0.39f))
        }

        // Right arm down at the side with cocoa fingertips
        withTransform({ rotate(-waveAngle * 0.35f, pivot = Offset(r * 0.72f, r * 0.06f)) }) {
            val rightArm = Path().apply {
                moveTo(r * 0.66f, -r * 0.02f)
                cubicTo(r * 0.98f, r * 0.06f, r * 1.14f, r * 0.30f, r * 1.06f, r * 0.46f)
                cubicTo(r * 0.98f, r * 0.58f, r * 0.78f, r * 0.50f, r * 0.68f, r * 0.30f)
                close()
            }
            drawPath(rightArm, fur.base)
            drawPath(rightArm, fur.stroke, style = Stroke(r * 0.04f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(MoritaPawCocoa, radius = r * 0.05f, center = Offset(r * 1.06f, r * 0.43f))
            drawCircle(MoritaPawCocoa, radius = r * 0.046f, center = Offset(r * 0.99f, r * 0.49f))
            drawCircle(MoritaPawCocoa, radius = r * 0.042f, center = Offset(r * 0.90f, r * 0.50f))
        }

        // Curved cute ear-horns on top with soft butter-yellow inner triangles!
        drawCurvedEarHorn(r, isLeft = true, furTuft = fur.tuft, furStroke = fur.stroke)
        drawCurvedEarHorn(r, isLeft = false, furTuft = fur.tuft, furStroke = fur.stroke)

        // Fluffy rounded body using selected fur color
        val bodyPath = buildFluffyBodyPath(r)
        drawPath(
            path = bodyPath,
            brush = Brush.radialGradient(
                colors = listOf(fur.light, fur.base, fur.tuft),
                center = Offset(-r * 0.16f, -r * 0.36f),
                radius = r * 1.55f,
            ),
        )
        drawPath(
            path = bodyPath,
            color = fur.stroke,
            style = Stroke(width = r * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Subtle fluffy texture strokes across the fur
        val tuftStroke = Stroke(width = r * 0.025f, cap = StrokeCap.Round)
        listOf(
            Offset(-r * 0.44f, -r * 0.52f) to Offset(-r * 0.38f, -r * 0.42f),
            Offset(r * 0.42f, -r * 0.54f) to Offset(r * 0.36f, -r * 0.44f),
            Offset(-r * 0.56f, r * 0.30f) to Offset(-r * 0.50f, r * 0.42f),
            Offset(r * 0.54f, r * 0.28f) to Offset(r * 0.48f, r * 0.40f),
        ).forEach { (start, end) ->
            drawLine(fur.stroke.copy(alpha = 0.35f), start, end, strokeWidth = tuftStroke.width, cap = StrokeCap.Round)
        }

        // Soft cream-yellow oval belly patch (matching reference!)
        drawOval(
            color = MoritaBellyCream,
            topLeft = Offset(-r * 0.48f, r * 0.08f),
            size = Size(r * 0.96f, r * 0.66f),
        )

        // Little cute cracked eggshell nest rim on Baby stage (shows freshly hatched!)
        if (showEggBase) {
            val shellPath = Path().apply {
                moveTo(-r * 0.66f, r * 0.58f)
                lineTo(-r * 0.46f, r * 0.44f)
                lineTo(-r * 0.22f, r * 0.56f)
                lineTo(0f, r * 0.42f)
                lineTo(r * 0.22f, r * 0.56f)
                lineTo(r * 0.46f, r * 0.44f)
                lineTo(r * 0.66f, r * 0.58f)
                quadraticTo(r * 0.58f, r * 0.88f, 0f, r * 0.90f)
                quadraticTo(-r * 0.58f, r * 0.88f, -r * 0.66f, r * 0.58f)
                close()
            }
            drawPath(shellPath, MoritaEggHighlight)
            drawPath(shellPath, MoritaFurStroke, style = Stroke(r * 0.036f, join = StrokeJoin.Round))
        }

        // Soft oval rosy cheeks
        drawOval(
            color = CheekBlush.copy(alpha = 0.72f),
            topLeft = Offset(-r * 0.62f, -r * 0.06f),
            size = Size(r * 0.28f, r * 0.17f),
        )
        drawOval(
            color = CheekBlush.copy(alpha = 0.72f),
            topLeft = Offset(r * 0.34f, -r * 0.06f),
            size = Size(r * 0.28f, r * 0.17f),
        )

        // Big crisp white eyes with huge glossy dark pupils & sparkling 4-point star catchlights!
        val eyeY = -r * 0.22f
        val eyeX = r * 0.30f
        val scleraR = r * 0.20f
        if (isBlinking) {
            listOf(-eyeX, eyeX).forEach { x ->
                val p = Path().apply {
                    moveTo(x - scleraR * 0.7f, eyeY)
                    quadraticTo(x, eyeY + scleraR * 0.28f, x + scleraR * 0.7f, eyeY)
                }
                drawPath(p, MoritaPawCocoa, style = Stroke(r * 0.055f, cap = StrokeCap.Round))
            }
        } else {
            listOf(-eyeX, eyeX).forEach { x ->
                drawCircle(Color.White, radius = scleraR, center = Offset(x, eyeY))
                drawCircle(Color(0xFFDCCDF0), radius = scleraR, center = Offset(x, eyeY), style = Stroke(r * 0.022f))
                val pupilR = scleraR * 0.72f
                drawCircle(Color(0xFF282022), radius = pupilR, center = Offset(x, eyeY))
                // Sparkling white 4-point star catchlight inside pupil
                drawFourPointStar(Offset(x - pupilR * 0.26f, eyeY - pupilR * 0.26f), pupilR * 0.42f, Color.White)
                drawCircle(Color.White, radius = pupilR * 0.16f, center = Offset(x + pupilR * 0.30f, eyeY + pupilR * 0.28f))
            }
        }

        // Cute tiny open mouth with soft pink tongue!
        val mouthY = -r * 0.04f
        if (mood == MoodType.ANSIOSA || mood == MoodType.ENOJADITA || mood == MoodType.SENSIBLE) {
            val frown = Path().apply {
                moveTo(-r * 0.10f, mouthY + r * 0.04f)
                quadraticTo(0f, mouthY - r * 0.04f, r * 0.10f, mouthY + r * 0.04f)
            }
            drawPath(frown, MoritaPawCocoa, style = Stroke(r * 0.042f, cap = StrokeCap.Round))
        } else {
            val mouthH = r * (0.14f + mouthOpenAmount * 0.14f)
            val mouthPath = Path().apply {
                moveTo(-r * 0.11f, mouthY)
                quadraticTo(0f, mouthY + mouthH * 1.45f, r * 0.11f, mouthY)
                close()
            }
            drawPath(mouthPath, MoritaPawCocoa)
            // Tiny pink tongue
            drawOval(
                color = Color(0xFFFF8AA8),
                topLeft = Offset(-r * 0.07f, mouthY + mouthH * 0.30f),
                size = Size(r * 0.14f, mouthH * 0.56f),
            )
            drawPath(
                path = mouthPath,
                color = MoritaPawCocoa,
                style = Stroke(r * 0.03f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // Boutique outfits, purple shades, chunky gold jewelry & berets/hats
        drawClothingAccessory(style.equippedClothingId, r)
        drawJewelryAccessories(style.equippedJewelryIds, r)
        drawGlassesAccessory(style.equippedGlassesId, r)
        drawHatAccessory(style.equippedHatId, r, topY = -r * 0.72f)
    }
}

private fun buildFluffyBodyPath(r: Float): Path = Path().apply {
    moveTo(-r * 0.18f, -r * 0.78f)
    // Cute spiky fur crest on top of head
    quadraticTo(0f, -r * 0.90f, r * 0.10f, -r * 0.78f)
    quadraticTo(r * 0.24f, -r * 0.86f, r * 0.34f, -r * 0.72f)
    // Right cheek & fluffy body curve
    cubicTo(r * 0.78f, -r * 0.62f, r * 0.90f, -r * 0.14f, r * 0.84f, r * 0.26f)
    cubicTo(r * 0.82f, r * 0.66f, r * 0.60f, r * 0.86f, 0f, r * 0.86f)
    // Left side curve
    cubicTo(-r * 0.60f, r * 0.86f, -r * 0.82f, r * 0.66f, -r * 0.84f, r * 0.26f)
    cubicTo(-r * 0.90f, -r * 0.14f, -r * 0.78f, -r * 0.62f, -r * 0.34f, -r * 0.72f)
    quadraticTo(-r * 0.26f, -r * 0.84f, -r * 0.18f, -r * 0.78f)
    close()
}

private fun DrawScope.drawCurvedEarHorn(r: Float, isLeft: Boolean, furTuft: Color, furStroke: Color) {
    val dir = if (isLeft) -1f else 1f
    val outer = Path().apply {
        moveTo(dir * r * 0.34f, -r * 0.66f)
        cubicTo(
            dir * r * 0.44f, -r * 1.06f,
            dir * r * 0.68f, -r * 1.08f,
            dir * r * 0.70f, -r * 0.78f,
        )
        cubicTo(
            dir * r * 0.68f, -r * 0.62f,
            dir * r * 0.56f, -r * 0.52f,
            dir * r * 0.44f, -r * 0.52f,
        )
        close()
    }
    drawPath(outer, furTuft)
    drawPath(outer, furStroke, style = Stroke(r * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Cute cream-yellow inner ear triangle
    val inner = Path().apply {
        moveTo(dir * r * 0.43f, -r * 0.66f)
        quadraticTo(dir * r * 0.52f, -r * 0.90f, dir * r * 0.61f, -r * 0.74f)
        quadraticTo(dir * r * 0.58f, -r * 0.62f, dir * r * 0.43f, -r * 0.66f)
        close()
    }
    drawPath(inner, MoritaInnerEar)
}

private fun DrawScope.drawCuteFoot(center: Offset, r: Float, flip: Boolean, furBase: Color, furStroke: Color) {
    val dir = if (flip) 1f else -1f
    drawOval(
        color = furBase,
        topLeft = Offset(center.x - r * 0.22f, center.y - r * 0.12f),
        size = Size(r * 0.44f, r * 0.24f),
    )
    drawOval(
        color = furStroke,
        topLeft = Offset(center.x - r * 0.22f, center.y - r * 0.12f),
        size = Size(r * 0.44f, r * 0.24f),
        style = Stroke(r * 0.036f),
    )
    // 3 cute dark cocoa toes
    listOf(-0.11f, 0f, 0.11f).forEach { ox ->
        drawCircle(
            color = MoritaPawCocoa,
            radius = r * 0.048f,
            center = Offset(center.x + r * ox + dir * r * 0.02f, center.y + r * 0.05f),
        )
    }
}

private fun DrawScope.drawFourPointStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.45f, center.y - inner * 0.45f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.45f, center.y + inner * 0.45f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.45f, center.y + inner * 0.45f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.45f, center.y - inner * 0.45f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawMiniHeart(center: Offset, size: Float, color: Color) {
    val half = size / 2f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.78f)
        cubicTo(
            center.x - size * 0.9f,
            center.y + half * 0.1f,
            center.x - size * 0.58f,
            center.y - half * 0.92f,
            center.x,
            center.y - half * 0.26f,
        )
        cubicTo(
            center.x + size * 0.58f,
            center.y - half * 0.92f,
            center.x + size * 0.9f,
            center.y + half * 0.1f,
            center.x,
            center.y + half * 0.78f,
        )
        close()
    }
    drawPath(path, color)
}
