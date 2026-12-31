package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The picture is drawn on a 300 x 196 board, with the lotus growing from ROOT
private const val BOARD_WIDTH = 300f
private const val BOARD_HEIGHT = 196f
private val ROOT = Offset(150f, 176f)
private val SHOULDER = Offset(174f, 122f)

private class Petal(
    val shutAngle: Float,
    val openAngle: Float,
    val shutScale: Float,
    val openScale: Float,
    val color: Color
)

private val PETALS_BEHIND = listOf(
    Petal(-9f, -68f, 1.12f, 1.12f, Color(0xFFEFA79E)),
    Petal(9f, 68f, 1.12f, 1.12f, Color(0xFFEFA79E)),
    Petal(-5f, -36f, 1.2f, 1.2f, Color(0xFFF4BBB3)),
    Petal(5f, 36f, 1.2f, 1.2f, Color(0xFFF4BBB3))
)
private val PETALS_IN_FRONT = listOf(
    Petal(-6f, -52f, 1.1f, 0.72f, Color(0xFFF8D0CA)),
    Petal(6f, 52f, 1.1f, 0.72f, Color(0xFFF8D0CA)),
    Petal(-2f, -20f, 0.98f, 0.6f, Color(0xFFFBE0DB)),
    Petal(2f, 20f, 0.98f, 0.6f, Color(0xFFFBE0DB))
)

private val PETAL_EDGE = Color(0xFFC9665C)
private val SKIN = Color(0xFFE3A778)
private val SKIN_SHADE = Color(0xFFD99A6C)
private val HAIR = Color(0xFF3A2318)
private val FACE_LINE = Color(0xFF4A2A1A)
private val CHEEK = Color(0xB3E0877D)
private val WRAP = Color(0xFFE8A838)
private val WRAP_EDGE = Color(0xFFFCE9C5)
private val HEARTS = listOf(Offset(96f, 44f) to 1.1f, Offset(206f, 40f) to 1.3f, Offset(222f, 66f) to 0.8f)

/** What baby does once the lotus has opened. */
internal enum class BabyReaction { WAVE, SMILE, SLEEP }

private class BabyPaths {
    val petal = parse("M0 0C-34 -26 -30 -84 0 -112C30 -84 34 -26 0 0Z")
    val arm = parse("M172 124C190 122 204 112 211 98")
    val wrap = parse("M118 172C112 132 126 108 150 108C174 108 188 132 182 172Z")
    val wrapEdge = parse("M126 122C140 136 162 136 175 121")
    val hair = parse("M115 70C112 28 188 28 185 70C180 56 168 54 158 50C146 58 124 54 115 70Z")
    val curl = parse("M150 39C145 27 158 24 158 32")
    val eyes = parse("M132 74Q137 67 142 74M158 74Q163 67 168 74")
    val smile = parse("M140 85Q150 96 160 85")
    val bigSmile = parse("M137 83Q150 102 163 83Z")
    val sleepingEyes = parse("M132 71Q137 77 142 71M158 71Q163 77 168 71")
    val sleepingMouth = parse("M145 87Q150 91 155 87")
    val heart = parse("M0 7C-12 -1 -7 -10 0 -4C7 -10 12 -1 0 7Z")
    val snore = parse("M190 48H200L190 60H200M207 26H221L207 42H221")

    private fun parse(data: String): Path = PathParser().parsePathString(data).toPath()
}

/**
 * A lotus bud that opens to show baby, who then does [reaction]. Each change of [replay] opens it
 * again. If it is [open] from the start it is drawn still, so the show is not repeated on every visit.
 *
 * Every movement ends by itself, and Android skips them when animations are turned off.
 */
@Composable
internal fun BabyLotus(
    open: Boolean,
    reaction: BabyReaction,
    replay: Int,
    description: String,
    modifier: Modifier = Modifier
) {
    val paths = remember { BabyPaths() }
    val petals = remember { Animatable(if (open) 1f else 0f) }
    val baby = remember { Animatable(if (open) 1f else 0f) }
    val arm = remember { Animatable(0f) }
    val sway = remember { Animatable(0f) }

    LaunchedEffect(open, replay) {
        if (!open) {
            petals.snapTo(0f)
            baby.snapTo(0f)
            rock(sway, times = 4, millis = 1100)
            return@LaunchedEffect
        }
        if (replay == 0 && petals.value == 1f) return@LaunchedEffect

        sway.snapTo(0f)
        arm.snapTo(0f)
        if (petals.value > 0f) {
            coroutineScope {
                launch { baby.animateTo(0f, tween(250)) }
                launch { petals.animateTo(0f, tween(450)) }
            }
        }
        coroutineScope {
            launch { petals.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 60f)) }
            launch {
                delay(350)
                baby.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 90f))
            }
            launch {
                delay(1000)
                when (reaction) {
                    BabyReaction.WAVE -> {
                        repeat(3) {
                            arm.animateTo(22f, tween(400, easing = FastOutSlowInEasing))
                            arm.animateTo(-14f, tween(400, easing = FastOutSlowInEasing))
                        }
                        arm.animateTo(0f, tween(300))
                    }
                    BabyReaction.SMILE -> rock(sway, times = 2, millis = 500)
                    BabyReaction.SLEEP -> rock(sway, times = 2, millis = 1300)
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(184.dp)
            .semantics {
                role = Role.Image
                contentDescription = description
            }
    ) {
        val fit = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
        withTransform({
            translate((size.width - BOARD_WIDTH * fit) / 2f, (size.height - BOARD_HEIGHT * fit) / 2f)
            scale(fit, fit, Offset.Zero)
        }) {
            drawOval(Color(0x66C9835C), topLeft = Offset(58f, 171f), size = Size(184f, 18f))
            withTransform({ rotate(sway.value, ROOT) }) {
                PETALS_BEHIND.forEach { drawPetal(it, paths.petal, petals.value) }
                if (baby.value > 0.01f) {
                    withTransform({
                        translate(0f, 64f * (1f - baby.value))
                        scale(0.5f + 0.5f * baby.value, 0.5f + 0.5f * baby.value, Offset(150f, 170f))
                    }) {
                        drawBaby(paths, reaction, arm.value)
                    }
                }
                PETALS_IN_FRONT.forEach { drawPetal(it, paths.petal, petals.value) }
            }
        }
    }
}

private suspend fun rock(sway: Animatable<Float, AnimationVector1D>, times: Int, millis: Int) {
    repeat(times) {
        sway.animateTo(3f, tween(millis, easing = FastOutSlowInEasing))
        sway.animateTo(-3f, tween(millis, easing = FastOutSlowInEasing))
    }
    sway.animateTo(0f, tween(millis))
}

private fun DrawScope.drawPetal(petal: Petal, path: Path, progress: Float) {
    val angle = petal.shutAngle + (petal.openAngle - petal.shutAngle) * progress
    val size = petal.shutScale + (petal.openScale - petal.shutScale) * progress
    withTransform({
        translate(ROOT.x, ROOT.y)
        rotate(angle, Offset.Zero)
        scale(size, size, Offset.Zero)
    }) {
        drawPath(path, petal.color)
        drawPath(path, PETAL_EDGE, style = Stroke(width = 1.5f))
    }
}

private fun DrawScope.drawBaby(paths: BabyPaths, reaction: BabyReaction, armAngle: Float) {
    fun line(width: Float) = Stroke(width = width, cap = StrokeCap.Round)

    if (reaction == BabyReaction.WAVE) {
        withTransform({ rotate(armAngle, SHOULDER) }) {
            drawPath(paths.arm, SKIN_SHADE, style = line(13f))
            drawCircle(SKIN_SHADE, 10f, Offset(213f, 92f))
        }
    }
    drawPath(paths.wrap, WRAP)
    drawPath(paths.wrapEdge, WRAP_EDGE, style = line(4f))
    drawCircle(SKIN_SHADE, 7f, Offset(117f, 74f))
    drawCircle(SKIN_SHADE, 7f, Offset(183f, 74f))
    drawCircle(SKIN, 35f, Offset(150f, 72f))
    drawPath(paths.hair, HAIR)
    drawPath(paths.curl, HAIR, style = line(2.4f))
    when (reaction) {
        BabyReaction.WAVE -> {
            drawPath(paths.eyes, FACE_LINE, style = line(2.4f))
            drawPath(paths.smile, FACE_LINE, style = line(2.4f))
        }
        BabyReaction.SMILE -> {
            drawPath(paths.eyes, FACE_LINE, style = line(2.4f))
            drawPath(paths.bigSmile, FACE_LINE)
            HEARTS.forEach { (place, size) ->
                withTransform({
                    translate(place.x, place.y)
                    scale(size, size, Offset.Zero)
                }) {
                    drawPath(paths.heart, PETAL_EDGE)
                }
            }
        }
        BabyReaction.SLEEP -> {
            drawPath(paths.sleepingEyes, FACE_LINE, style = line(2.4f))
            drawPath(paths.sleepingMouth, FACE_LINE, style = line(2.4f))
            drawPath(paths.snore, PETAL_EDGE, style = line(2.4f))
        }
    }
    drawCircle(CHEEK, 5.5f, Offset(129f, 84f))
    drawCircle(CHEEK, 5.5f, Offset(171f, 84f))
}
