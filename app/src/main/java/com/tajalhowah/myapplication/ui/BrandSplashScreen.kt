package com.tajalhowah.myapplication.ui

import android.graphics.Path as AndroidPath
import android.graphics.PathMeasure
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.tajalhowah.myapplication.ui.components.LocaleHelper
import com.tajalhowah.myapplication.ui.theme.IBMPlexSansArabicFamily
import com.tajalhowah.myapplication.ui.theme.PlusJakartaSansFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tajalhowah.myapplication.R
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.pow

private const val HERO_W = 768f
private const val HERO_H = 1376f
private const val CYCLE_MS = 1500

private val TealPrimary = Color(0xFF0F5E68)
private val TealLight = Color(0xFF9AD1D9)
private val TealSoft = Color(0xFFC7E7EC)
private val AmberGlow = Color(0xFFFFB77A)
private val DarkInk = Color(0xFF081414)
private val TrailerWhite = Color(0xFFF6FAF9)
private val TrailerPanel = Color(0xFFDCE7E5)

@Composable
fun BrandSplashScreen(
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val density = LocalDensity.current

    val infinite = rememberInfiniteTransition(label = "SawtSplash")

    // Master 1.5-second cycle driving both roads, upper truck, title shimmer & progress bar
    val cycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "MasterCycle",
    )

    // Flashing headlights & alternating roof beacons
    val headlightPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 540, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "HeadlightPulse",
    )
    val beaconPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 320, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "BeaconPhase",
    )
    val leftBeaconAlpha = if (beaconPhase < 0.5f) 1f else 0.22f
    val rightBeaconAlpha = if (beaconPhase < 0.5f) 0.22f else 1f
    val headlightAlpha = 0.2f + headlightPulse * 0.7f

    // Build exact highway curves once (matching bg_splash_hero.jpg 768x1376)
    val roadData = remember {
        val road1Android = AndroidPath().apply {
            moveTo(768f, 912f)
            cubicTo(618f, 916f, 462f, 936f, 330f, 980f)
            cubicTo(194f, 1026f, 170f, 1114f, 240f, 1200f)
            cubicTo(304f, 1280f, 426f, 1334f, 518f, 1378f)
        }
        val road2Android = AndroidPath().apply {
            moveTo(44f, 920f)
            cubicTo(188f, 924f, 344f, 942f, 468f, 986f)
            cubicTo(606f, 1036f, 654f, 1126f, 598f, 1212f)
            cubicTo(542f, 1296f, 442f, 1340f, 358f, 1378f)
        }
        val m1 = PathMeasure(road1Android, false)
        val m2 = PathMeasure(road2Android, false)
        Triple(
            Pair(road1Android.asComposePath(), m1),
            Pair(road2Android.asComposePath(), m2),
            Pair(m1.length, m2.length),
        )
    }
    val (road1Pair, road2Pair, roadLengths) = roadData
    val (road1Compose, road1Measure) = road1Pair
    val (road2Compose, road2Measure) = road2Pair
    val (len1, len2) = roadLengths
    val pos = remember { FloatArray(2) }
    val tan = remember { FloatArray(2) }

    // Synchronized upper approaching truck keyframes (5s loop)
    val upperTruckAlpha = sampleKeyframes(
        cycle,
        floatArrayOf(0f, 0.10f, 0.42f, 0.50f, 0.62f, 1f),
        floatArrayOf(0f, 1f, 1f, 0.94f, 1f, 1f),
    )
    val upperTruckScale = sampleKeyframes(
        cycle,
        floatArrayOf(0f, 0.26f, 0.42f, 0.50f, 0.72f, 0.90f, 1f),
        floatArrayOf(0.22f, 1f, 1.06f, 0.95f, 1.02f, 1.08f, 1f),
    )
    val upperTruckOffsetY = with(density) {
        sampleKeyframes(
            cycle,
            floatArrayOf(0f, 0.26f, 0.42f, 0.50f, 0.72f, 0.90f, 1f),
            floatArrayOf(-42f, 0f, 4f, -8f, 0f, 5f, 0f),
        ).dp.toPx()
    }

    // Synchronized title & tagline keyframes (no letterSpacing animation for Arabic safety)
    val titleAlpha = sampleKeyframes(
        cycle,
        floatArrayOf(0f, 0.14f, 0.40f, 0.50f, 0.68f, 1f),
        floatArrayOf(0f, 1f, 1f, 0.90f, 1f, 1f),
    )
    val titleScale = sampleKeyframes(
        cycle,
        floatArrayOf(0f, 0.14f, 0.40f, 0.50f, 0.68f, 0.90f, 1f),
        floatArrayOf(0.93f, 1f, 1.03f, 0.98f, 1f, 1.03f, 1f),
    )
    val titleOffsetY = with(density) {
        sampleKeyframes(
            cycle,
            floatArrayOf(0f, 0.14f, 0.40f, 0.50f, 0.68f, 0.90f, 1f),
            floatArrayOf(16f, 0f, -2f, 2f, 0f, -2f, 0f),
        ).dp.toPx()
    }
    val sloganAlpha = sampleKeyframes(
        cycle,
        floatArrayOf(0f, 0.06f, 0.20f, 0.42f, 0.50f, 0.62f, 1f),
        floatArrayOf(0f, 0f, 1f, 1f, 0.72f, 1f, 0.95f),
    )
    val sloganOffsetY = with(density) {
        sampleKeyframes(
            cycle,
            floatArrayOf(0f, 0.06f, 0.20f, 0.42f, 0.50f, 0.62f, 1f),
            floatArrayOf(12f, 12f, 0f, -1f, 3f, 0f, 0f),
        ).dp.toPx()
    }

    // Diagonal amber-teal shimmer sweeping across the title twice per 5s
    val shimmerT = when {
        cycle < 0.44f -> cycle / 0.44f
        cycle < 0.50f -> 0f
        cycle < 0.94f -> (cycle - 0.50f) / 0.44f
        else -> 1f
    }
    val shimmerX = -260f + shimmerT * 820f
    val titleBrush = Brush.linearGradient(
        colors = listOf(Color.White, Color.White, AmberGlow, TealSoft, Color.White, Color.White),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 260f, 60f),
    )

    val scrimBrush = Brush.verticalGradient(
        colorStops = if (isDark) {
            arrayOf(
                0f to DarkInk.copy(alpha = 0.60f),
                0.55f to TealPrimary.copy(alpha = 0.18f),
                1f to DarkInk.copy(alpha = 0.45f),
            )
        } else {
            arrayOf(
                0f to TealPrimary.copy(alpha = 0.72f),
                0.55f to TealPrimary.copy(alpha = 0.24f),
                1f to Color(0xFF083238).copy(alpha = 0.55f),
            )
        },
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) DarkInk else TealPrimary),
    ) {
        // Backdrop highway image
        Image(
            painter = painterResource(id = R.drawable.bg_splash_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Contrast scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush),
        )

        // Layer A: Two-road moving cargo truck locked 1:1 to bg_splash_hero.jpg
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cropScale = max(size.width / HERO_W, size.height / HERO_H)
            val dx = (size.width - HERO_W * cropScale) / 2f
            val dy = (size.height - HERO_H * cropScale) / 2f

            withTransform({
                translate(left = dx, top = dy)
                scale(scaleX = cropScale, scaleY = cropScale, pivot = Offset.Zero)
            }) {
                // Subtle animated road pulses
                val pulse1 = (cycle * 2f) % 1f
                val pulse2 = (cycle * 2f + 0.5f) % 1f
                drawPath(
                    path = road1Compose,
                    color = AmberGlow.copy(alpha = 0.50f),
                    style = Stroke(
                        width = 4.5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(220f, 1180f),
                            phase = 1400f * (1f - pulse1),
                        ),
                    ),
                )
                drawPath(
                    path = road2Compose,
                    color = TealLight.copy(alpha = 0.50f),
                    style = Stroke(
                        width = 4.5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(200f, 1200f),
                            phase = 1400f * (1f - pulse2),
                        ),
                    ),
                )

                // Determine active road & truck pose
                val activeRoad = when {
                    cycle < 0.47f -> 1
                    cycle in 0.50f..0.97f -> 2
                    else -> 0
                }
                if (activeRoad != 0) {
                    val rawT = if (activeRoad == 1) {
                        (cycle / 0.47f).coerceIn(0f, 1f)
                    } else {
                        ((cycle - 0.50f) / 0.47f).coerceIn(0f, 1f)
                    }
                    val eased = rawT.pow(1.38f)
                    val measure = if (activeRoad == 1) road1Measure else road2Measure
                    val length = if (activeRoad == 1) len1 else len2
                    measure.getPosTan(eased * length, pos, tan)
                    val angleDeg = Math.toDegrees(atan2(tan[1].toDouble(), tan[0].toDouble())).toFloat()
                    val truckScale = 0.22f + eased * 1.05f

                    var truckAlpha = when {
                        rawT < 0.08f -> rawT / 0.08f
                        rawT > 0.91f -> (1f - rawT) / 0.09f
                        else -> 1f
                    }
                    // Subtle 3D dip as Road 2 passes under the overpass deck
                    if (activeRoad == 2 && rawT in 0.30f..0.44f) {
                        val depth = 1f - abs(rawT - 0.37f) / 0.07f
                        truckAlpha *= (1f - depth * 0.72f)
                    }

                    withTransform({
                        translate(left = pos[0], top = pos[1])
                        rotate(degrees = angleDeg, pivot = Offset.Zero)
                        scale(scaleX = truckScale, scaleY = truckScale, pivot = Offset.Zero)
                    }) {
                        drawHighwayCargoTruck(
                            alpha = truckAlpha,
                            leftBeaconAlpha = leftBeaconAlpha,
                            rightBeaconAlpha = rightBeaconAlpha,
                        )
                    }
                }
            }
        }

        // Layers B & C: Upper front-facing approaching truck + synced title/tagline
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 84.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(
                modifier = Modifier
                    .size(144.dp)
                    .graphicsLayer {
                        alpha = upperTruckAlpha
                        scaleX = upperTruckScale
                        scaleY = upperTruckScale
                        translationY = upperTruckOffsetY
                    },
            ) {
                val s = size.minDimension / 108f
                drawFrontApproachingTruck(
                    s = s,
                    headlightAlpha = headlightAlpha,
                    leftBeaconAlpha = leftBeaconAlpha,
                    rightBeaconAlpha = rightBeaconAlpha,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(id = R.string.app_name),
                style = TextStyle(
                    brush = titleBrush,
                    fontFamily = if (LocaleHelper.isArabicLocale()) IBMPlexSansArabicFamily else PlusJakartaSansFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha
                    scaleX = titleScale
                    scaleY = titleScale
                    translationY = titleOffsetY
                },
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.app_slogan),
                color = TealSoft,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = sloganAlpha
                    translationY = sloganOffsetY
                },
            )
        }

        // Layer D: 1.5-second bottom progress bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp, start = 48.dp, end = 48.dp)
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.20f), shape = RoundedCornerShape(50)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(cycle.coerceIn(0f, 1f))
                    .background(AmberGlow, shape = RoundedCornerShape(50)),
            )
        }
    }
}

private fun DrawScope.drawHighwayCargoTruck(
    alpha: Float,
    leftBeaconAlpha: Float,
    rightBeaconAlpha: Float,
) {
    // Trailing amber highway light streaks
    val trailBrush = Brush.horizontalGradient(
        colors = listOf(Color.Transparent, AmberGlow.copy(alpha = 0.8f * alpha)),
        startX = -118f,
        endX = -28f,
    )
    drawRoundRect(trailBrush, Offset(-118f, -12f), Size(90f, 4f), CornerRadius(2f))
    drawRoundRect(trailBrush, Offset(-102f, 8f), Size(74f, 4f), CornerRadius(2f))

    // Forward headlight beam cones
    val beamBrush = Brush.horizontalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.78f * alpha),
            AmberGlow.copy(alpha = 0.28f * alpha),
            Color.Transparent,
        ),
        startX = 30f,
        endX = 124f,
    )
    drawPath(
        Path().apply {
            moveTo(30f, -11f); lineTo(124f, -34f); lineTo(124f, -2f); close()
        },
        brush = beamBrush,
    )
    drawPath(
        Path().apply {
            moveTo(30f, 11f); lineTo(124f, 2f); lineTo(124f, 34f); close()
        },
        brush = beamBrush,
    )

    // Soft ground shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f * alpha),
        topLeft = Offset(-32f, -14f),
        size = Size(66f, 32f),
        cornerRadius = CornerRadius(8f),
    )

    // Cargo trailer
    drawRoundRect(TrailerWhite.copy(alpha = alpha), Offset(-34f, -15f), Size(44f, 30f), CornerRadius(5f))
    drawRoundRect(TrailerPanel.copy(alpha = alpha), Offset(-30f, -10f), Size(36f, 20f), CornerRadius(2f))
    drawLine(TealPrimary.copy(alpha = alpha), Offset(-26f, 0f), Offset(2f, 0f), strokeWidth = 3.5f, cap = StrokeCap.Round)

    // Cab
    drawRoundRect(TealPrimary.copy(alpha = alpha), Offset(11f, -13f), Size(21f, 26f), CornerRadius(6f))
    drawRoundRect(
        color = Color.White.copy(alpha = alpha),
        topLeft = Offset(11f, -13f),
        size = Size(21f, 26f),
        cornerRadius = CornerRadius(6f),
        style = Stroke(width = 2f),
    )
    drawRoundRect(TealLight.copy(alpha = alpha), Offset(20f, -9.5f), Size(8f, 19f), CornerRadius(2.5f))

    // Alternating amber beacons
    drawCircle(AmberGlow.copy(alpha = leftBeaconAlpha * alpha), 2.6f, Offset(17f, -5f))
    drawCircle(AmberGlow.copy(alpha = rightBeaconAlpha * alpha), 2.6f, Offset(17f, 5f))

    // Headlights & taillights
    drawCircle(Color.White.copy(alpha = alpha), 2.8f, Offset(31.5f, -8.5f))
    drawCircle(Color.White.copy(alpha = alpha), 2.8f, Offset(31.5f, 8.5f))
    drawRoundRect(AmberGlow.copy(alpha = alpha), Offset(-36f, -11f), Size(3f, 6f), CornerRadius(1f))
    drawRoundRect(AmberGlow.copy(alpha = alpha), Offset(-36f, 5f), Size(3f, 6f), CornerRadius(1f))
}

private fun DrawScope.drawFrontApproachingTruck(
    s: Float,
    headlightAlpha: Float,
    leftBeaconAlpha: Float,
    rightBeaconAlpha: Float,
) {
    // Flashing headlight cones
    drawPath(
        Path().apply {
            moveTo(36f * s, 68f * s); lineTo(12f * s, 96f * s); lineTo(44f * s, 86f * s); close()
        },
        color = Color.White.copy(alpha = 0.32f * headlightAlpha),
    )
    drawPath(
        Path().apply {
            moveTo(72f * s, 68f * s); lineTo(96f * s, 96f * s); lineTo(64f * s, 86f * s); close()
        },
        color = Color.White.copy(alpha = 0.32f * headlightAlpha),
    )
    drawCircle(AmberGlow.copy(alpha = 0.38f * headlightAlpha), 9f * s, Offset(40f * s, 65f * s))
    drawCircle(AmberGlow.copy(alpha = 0.38f * headlightAlpha), 9f * s, Offset(68f * s, 65f * s))

    // Alternating amber roof beacons
    drawRoundRect(AmberGlow.copy(alpha = leftBeaconAlpha), Offset(42f * s, 33f * s), Size(10f * s, 5.5f * s), CornerRadius(2.2f * s))
    drawRoundRect(AmberGlow.copy(alpha = rightBeaconAlpha), Offset(56f * s, 33f * s), Size(10f * s, 5.5f * s), CornerRadius(2.2f * s))

    // Cab & windshield
    drawRoundRect(Color.White, Offset(33f * s, 40f * s), Size(42f * s, 34f * s), CornerRadius(7f * s))
    drawRoundRect(TealPrimary, Offset(38f * s, 45f * s), Size(32f * s, 14f * s), CornerRadius(3f * s))
    drawLine(TealLight.copy(alpha = 0.45f), Offset(40f * s, 48f * s), Offset(47f * s, 45f * s), strokeWidth = 1.5f * s, cap = StrokeCap.Round)

    // Grille
    drawRoundRect(DarkInk.copy(alpha = 0.22f), Offset(46f * s, 63f * s), Size(16f * s, 6f * s), CornerRadius(2f * s))
    drawLine(DarkInk.copy(alpha = 0.30f), Offset(49f * s, 66f * s), Offset(59f * s, 66f * s), strokeWidth = 1.2f * s, cap = StrokeCap.Round)

    // Headlight lenses
    drawCircle(AmberGlow, 4f * s, Offset(40f * s, 65f * s))
    drawCircle(AmberGlow, 4f * s, Offset(68f * s, 65f * s))
    drawCircle(Color.White.copy(alpha = headlightAlpha), 2f * s, Offset(40f * s, 65f * s))
    drawCircle(Color.White.copy(alpha = headlightAlpha), 2f * s, Offset(68f * s, 65f * s))

    // Tires
    drawRoundRect(DarkInk, Offset(36f * s, 74f * s), Size(9f * s, 8f * s), CornerRadius(3f * s))
    drawRoundRect(DarkInk, Offset(63f * s, 74f * s), Size(9f * s, 8f * s), CornerRadius(3f * s))
}

private fun sampleKeyframes(t: Float, stops: FloatArray, values: FloatArray): Float {
    if (t <= stops.first()) return values.first()
    if (t >= stops.last()) return values.last()
    for (i in 0 until stops.lastIndex) {
        val a = stops[i]
        val b = stops[i + 1]
        if (t in a..b) {
            val f = if (b > a) (t - a) / (b - a) else 0f
            return values[i] + (values[i + 1] - values[i]) * f
        }
    }
    return values.last()
}
