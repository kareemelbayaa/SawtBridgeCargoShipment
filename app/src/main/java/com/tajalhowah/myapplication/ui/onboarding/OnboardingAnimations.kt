package com.tajalhowah.myapplication.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

private val PetrolTeal = Color(0xFF0F5E68)
private val PetrolTealLight = Color(0xFF9AD1D9)
private val DarkSurface = Color(0xFF0F2122)
private val Amber = Color(0xFFB86A0A)
private val AmberGlow = Color(0xFFFFB77A)
private val White = Color(0xFFFFFFFF)

/** Slide 1: Load & Compare Bids — worker carries boxes into a teal truck bed; amber offer cards pop up with a check. */
@Composable
fun OnboardingSceneLoadAndCompareBids(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val boxPhase by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(900, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "LoadBox",
    )
    val offerPop by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(700, delayMillis = 700, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)),
        label = "OfferPop",
    )
    val checkDraw by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(600, delayMillis = 1300, easing = FastOutLinearInEasing),
        label = "CheckDraw",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val groundY = h * 0.82f

        drawRect(color = DarkSurface, topLeft = Offset(0f, groundY), size = Size(w, h - groundY))

        val truckX = centerX - 60f
        val truckY = groundY - 70f
        drawRoundRect(
            color = PetrolTeal,
            topLeft = Offset(truckX, truckY),
            size = Size(120f, 70f),
            cornerRadius = CornerRadius(10f),
        )
        drawRoundRect(
            color = PetrolTeal.copy(alpha = 0.3f),
            topLeft = Offset(truckX, truckY - 10f),
            size = Size(120f, 10f),
            cornerRadius = CornerRadius(4f),
        )
        drawCircle(Color(0xFF121212), 12f, Offset(truckX + 22f, groundY - 6f))
        drawCircle(Color(0xFF121212), 12f, Offset(truckX + 98f, groundY - 6f))

        translate(truckX + 10f + boxPhase * 90f, groundY - 40f) {
            val workerScale = 1f - (boxPhase * 0.5f)
            scale(workerScale, pivot = Offset.Zero) {
                drawRect(color = Amber, topLeft = Offset(0f, 0f), size = Size(20f, 30f))
                drawRect(color = White, topLeft = Offset(4f, 4f), size = Size(6f, 6f))
                drawRect(color = White, topLeft = Offset(12f, 4f), size = Size(6f, 6f))
            }
        }

        val boxY = groundY - 60f + (1f - boxPhase) * 40f
        drawRect(color = AmberGlow, topLeft = Offset(truckX + 40f, boxY), size = Size(24f, 24f))
        drawRect(color = White.copy(alpha = 0.4f), topLeft = Offset(truckX + 46f, boxY + 6f), size = Size(12f, 12f))

        repeat(3) { i ->
            val cardX = centerX - 50f + (i * 52f)
            val cardY = groundY - 110f + (1f - offerPop.coerceIn(0f, 1f)) * 120f
            translate(cardX, cardY) {
                val cardScale = offerPop
                scale(cardScale, pivot = Offset.Zero) {
                    drawRoundRect(
                        color = White,
                        topLeft = Offset(0f, 0f),
                        size = Size(44f, 60f),
                        cornerRadius = CornerRadius(10f),
                    )
                    drawRect(color = Amber, topLeft = Offset(6f, 8f), size = Size(32f, 26f))
                    drawRoundRect(
                        color = PetrolTeal,
                        topLeft = Offset(14f, 42f),
                        size = Size(16f, 12f),
                        cornerRadius = CornerRadius(3f),
                    )
                    val checkProgress = checkDraw.coerceIn(0f, 1f)
                    if (checkProgress > 0f) {
                        val check = Path().apply {
                            moveTo(20f, 34f)
                            lineTo(27f, 43f)
                            lineTo(36f, 26f)
                        }
                        val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), -checkProgress * 8f)
                        drawPath(
                            path = check,
                            color = PetrolTeal,
                            style = Stroke(width = 3f, pathEffect = dash),
                        )
                    }
                }
            }
        }
    }
}

/** Slide 2: 3-Tap Urgent Winch — tilted flatbed winch with alternating amber beacons, cable pulling a sedan into cyan radar rings. */
@Composable
fun OnboardingSceneUrgentWinch(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val beacon by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "WinchBeacon",
    )
    val cableOut by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(1000, delayMillis = 300, easing = FastOutSlowInEasing),
        label = "CableOut",
    )
    val carUp by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(1000, delayMillis = 900, easing = FastOutSlowInEasing),
        label = "CarUp",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val groundY = h * 0.82f

        translate(centerX, groundY - 30f) {
            val ringRadius = 60f + (1f - carUp) * 40f
            drawCircle(
                color = PetrolTealLight.copy(alpha = 0.35f * (1f - carUp)),
                center = Offset.Zero,
                radius = ringRadius,
                style = Stroke(width = 2f),
            )
            drawCircle(
                color = PetrolTealLight.copy(alpha = 0.2f * (1f - carUp)),
                center = Offset.Zero,
                radius = ringRadius * 0.6f,
                style = Stroke(width = 2f),
            )
        }

        translate(centerX - 70f, groundY - 55f) {
            rotate(12f, pivot = Offset.Zero) {
                drawRoundRect(
                    color = PetrolTeal,
                    topLeft = Offset(0f, 0f),
                    size = Size(110f, 45f),
                    cornerRadius = CornerRadius(8f),
                )
                val leftAlpha = if (beacon < 0.5f) 1f else 0.25f
                val rightAlpha = if (beacon >= 0.5f) 1f else 0.25f
                drawRoundRect(
                    color = Amber.copy(alpha = leftAlpha),
                    topLeft = Offset(14f, -10f),
                    size = Size(14f, 8f),
                    cornerRadius = CornerRadius(3f),
                )
                drawRoundRect(
                    color = Amber.copy(alpha = rightAlpha),
                    topLeft = Offset(82f, -10f),
                    size = Size(14f, 8f),
                    cornerRadius = CornerRadius(3f),
                )
                drawCircle(Color(0xFF121212), 8f, Offset(18f, 42f))
                drawCircle(Color(0xFF121212), 8f, Offset(92f, 42f))
            }
        }

        val cableStart = Offset(centerX - 20f, groundY - 50f)
        val cableEnd = Offset(centerX + 30f + cableOut * 20f, groundY - 30f - carUp * 30f)
        drawLine(color = Amber, start = cableStart, end = cableEnd, strokeWidth = 2f)

        translate(centerX + 20f + cableOut * 15f, groundY - 38f - carUp * 34f) {
            drawRoundRect(
                color = AmberGlow,
                topLeft = Offset(0f, 0f),
                size = Size(44f, 22f),
                cornerRadius = CornerRadius(6f),
            )
            drawCircle(Color(0xFF121212), 5f, Offset(8f, 20f))
            drawCircle(Color(0xFF121212), 5f, Offset(34f, 20f))
        }
    }
}

/** Slide 3: Verified & Certified Trust — ID & License silhouettes behind glowing teal shield, self-drawing checkmark, amber Certified star crest. */
@Composable
fun OnboardingSceneVerifiedAndCertified(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val shieldGlow by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "ShieldGlow",
    )
    val checkDraw by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(900, delayMillis = 500, easing = FastOutLinearInEasing),
        label = "CheckDraw",
    )
    val starGlow by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(700, delayMillis = 1100, easing = FastOutSlowInEasing),
        label = "StarGlow",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        repeat(2) { i ->
            val x = centerX - 30f + (i * 60f)
            translate(x, centerY - 20f) {
                drawRoundRect(
                    color = PetrolTeal.copy(alpha = 0.35f * shieldGlow),
                    topLeft = Offset(0f, 0f),
                    size = Size(22f, 34f),
                    cornerRadius = CornerRadius(4f),
                )
                drawCircle(
                    color = PetrolTeal.copy(alpha = 0.3f * shieldGlow),
                    center = Offset(11f, 6f),
                    radius = 8f,
                )
            }
        }

        translate(centerX, centerY) {
            val shieldSize = 70f + shieldGlow * 10f
            val shieldPath = Path().apply {
                moveTo(0f, -shieldSize * 0.35f)
                lineTo(-shieldSize * 0.5f, -shieldSize * 0.1f)
                lineTo(-shieldSize * 0.5f, shieldSize * 0.35f)
                cubicTo(-shieldSize * 0.5f, shieldSize * 0.75f, 0f, shieldSize * 0.9f, 0f, shieldSize * 0.9f)
                cubicTo(0f, shieldSize * 0.9f, shieldSize * 0.5f, shieldSize * 0.75f, shieldSize * 0.5f, shieldSize * 0.35f)
                lineTo(shieldSize * 0.5f, -shieldSize * 0.1f)
                close()
            }
            drawCircle(
                color = PetrolTeal.copy(alpha = 0.25f * shieldGlow),
                center = Offset.Zero,
                radius = shieldSize * 0.6f,
            )
            drawPath(
                path = shieldPath,
                color = PetrolTeal,
                style = Stroke(width = 3f),
            )
        }

        translate(centerX, centerY - 8f) {
            val check = Path().apply {
                moveTo(-12f, 4f)
                lineTo(-2f, 14f)
                lineTo(16f, -16f)
            }
            val measure = PathMeasure().apply { setPath(check, false) }
            val length = measure.length
            val dash = PathEffect.dashPathEffect(floatArrayOf(length, length), -checkDraw * length * 2f)
            drawPath(
                path = check,
                color = AmberGlow,
                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash),
            )
        }

        translate(centerX, centerY + 34f - starGlow * 6f) {
            val starSize = 18f + starGlow * 6f
            drawCircle(
                color = Amber.copy(alpha = 0.3f * starGlow),
                center = Offset.Zero,
                radius = starSize * 0.9f,
            )
            val star = Path().apply {
                moveTo(0f, -starSize)
                lineTo(starSize * 0.225f, -starSize * 0.309f)
                lineTo(starSize * 0.951f, -starSize * 0.309f)
                lineTo(starSize * 0.363f, starSize * 0.118f)
                lineTo(starSize * 0.588f, starSize * 0.809f)
                lineTo(0f, starSize * 0.382f)
                lineTo(-starSize * 0.588f, starSize * 0.809f)
                lineTo(-starSize * 0.363f, starSize * 0.118f)
                lineTo(-starSize * 0.951f, -starSize * 0.309f)
                lineTo(-starSize * 0.225f, -starSize * 0.309f)
                close()
            }
            drawPath(path = star, color = Amber)
            drawCircle(
                color = AmberGlow.copy(alpha = starGlow),
                center = Offset.Zero,
                radius = starSize * 0.15f,
            )
        }
    }
}

/** Slide 4: Live Map & Trip Control — glowing amber bezier route from pickup pin to dropoff flag; miniature truck drives along it with PathMeasure.getPosition. */
@Composable
fun OnboardingSceneLiveMapAndTripControl(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val routeDraw by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(1200, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "RouteDraw",
    )
    val truckProgress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(2400, delayMillis = 1000, easing = LinearEasing),
        label = "TruckProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f

        val pickup = Offset(centerX - 90f, h * 0.62f)
        translate(pickup.x, pickup.y - 24f) {
            drawCircle(color = Amber, center = Offset.Zero, radius = 10f)
            drawCircle(color = White, center = Offset.Zero, radius = 4f)
        }

        val dropoff = Offset(centerX + 90f, h * 0.42f)
        translate(dropoff.x, dropoff.y) {
            drawRect(color = AmberGlow, topLeft = Offset(-6f, -16f), size = Size(12f, 16f))
            drawRect(color = PetrolTeal, topLeft = Offset(-2f, -16f), size = Size(4f, 4f))
        }

        val route = Path().apply {
            moveTo(pickup.x, pickup.y)
            cubicTo(
                pickup.x + 60f, pickup.y - 40f,
                dropoff.x - 60f, dropoff.y + 40f,
                dropoff.x, dropoff.y,
            )
        }
        val measure = PathMeasure().apply { setPath(route, false) }
        val routeLength = measure.length
        drawPath(
            path = route,
            color = Amber,
            style = Stroke(width = 3f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(routeLength, routeLength), -routeDraw * routeLength * 2f)),
        )
        drawPath(
            path = route,
            color = Amber.copy(alpha = 0.25f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )

        val pos = measure.getPosition(routeLength * truckProgress)
        translate(pos.x, pos.y) {
            rotate(45f, pivot = Offset.Zero) {
                drawRoundRect(
                    color = PetrolTeal,
                    topLeft = Offset(-10f, -6f),
                    size = Size(20f, 12f),
                    cornerRadius = CornerRadius(3f),
                )
                drawCircle(Color(0xFF121212), 3f, Offset(-6f, 4f))
                drawCircle(Color(0xFF121212), 3f, Offset(6f, 4f))
            }
        }
    }
}

/** Slide 5: One Screen, Smart Alerts — stacked cards settle in, pulsing bell with wave rings, phone shield-lock snaps closed for OTP sign-in. */
@Composable
fun OnboardingSceneSmartAlerts(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val cardsSettle by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(900, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "CardsSettle",
    )
    val bellPulse by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "BellPulse",
    )
    val lockClose by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(800, delayMillis = 1200, easing = FastOutSlowInEasing),
        label = "LockClose",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f

        repeat(3) { i ->
            translate(centerX - 55f, h * 0.55f - cardsSettle * 30f + (i * 14f)) {
                val cardScale = 0.85f + cardsSettle * 0.15f
                scale(cardScale, pivot = Offset.Zero) {
                    drawRoundRect(
                        color = DarkSurface.copy(alpha = 0.9f),
                        topLeft = Offset(0f, 0f),
                        size = Size(110f, 70f),
                        cornerRadius = CornerRadius(12f),
                    )
                    drawRoundRect(
                        color = PetrolTeal,
                        topLeft = Offset(10f, 10f),
                        size = Size(16f, 16f),
                        cornerRadius = CornerRadius(4f),
                    )
                    drawRect(color = Amber, topLeft = Offset(34f, 14f), size = Size(14f, 10f))
                    drawRect(color = Amber, topLeft = Offset(52f, 14f), size = Size(14f, 10f))
                    drawLine(
                        color = White.copy(alpha = 0.7f),
                        start = Offset(10f, 34f),
                        end = Offset(100f, 34f),
                        strokeWidth = 1.5f,
                    )
                }
            }
        }

        translate(centerX, h * 0.42f) {
            val bellAlpha = 0.7f + bellPulse * 0.3f
            val bellPath = Path().apply {
                moveTo(-12f, 0f)
                lineTo(-12f, -14f)
                cubicTo(-14f, -20f, -6f, -24f, 0f, -24f)
                cubicTo(6f, -24f, 14f, -20f, 12f, -14f)
                lineTo(12f, 0f)
                close()
            }
            drawPath(path = bellPath, color = Amber.copy(alpha = bellAlpha))
            drawCircle(
                color = Amber.copy(alpha = bellAlpha),
                center = Offset(0f, -4f),
                radius = 4f,
            )
            val waveRadius = 20f + bellPulse * 20f
            drawCircle(
                color = PetrolTeal.copy(alpha = 0.3f * (1f - bellPulse)),
                center = Offset.Zero,
                radius = waveRadius,
                style = Stroke(width = 2f),
            )
        }

        translate(centerX, h * 0.62f) {
            drawRoundRect(
                color = DarkSurface,
                topLeft = Offset(-22f, -14f),
                size = Size(44f, 28f),
                cornerRadius = CornerRadius(8f),
            )
            val lockWidth = 14f * lockClose
            drawRoundRect(
                color = PetrolTeal,
                topLeft = Offset(-lockWidth / 2f, -4f),
                size = Size(lockWidth, 8f),
                cornerRadius = CornerRadius(2f),
            )
            drawCircle(
                color = Amber,
                center = Offset(0f, -8f),
                radius = 4f,
            )
        }
    }
}
