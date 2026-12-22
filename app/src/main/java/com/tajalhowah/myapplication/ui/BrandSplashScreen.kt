package com.tajalhowah.myapplication.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tajalhowah.myapplication.R

@Composable
fun BrandSplashScreen(
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "SplashInfinite")

    // Bridge streak animations
    val midStreakPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(760, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "MidStreak"
    )

    val innerStreakPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "InnerStreak"
    )

    // Headlight pulse
    val headlightAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HeadlightPulse"
    )

    // Beacon alternation
    val beaconState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(320, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "BeaconSwap"
    )
    val leftBeaconAlpha = if (beaconState < 0.5f) 1f else 0.22f
    val rightBeaconAlpha = if (beaconState >= 0.5f) 1f else 0.22f

    // Entrance animations
    var startEntrance by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        startEntrance = true
    }

    val truckAnimProgress by animateFloatAsState(
        targetValue = if (startEntrance) 1f else 0f,
        animationSpec = tween(1350, easing = CubicBezierEasing(0.22f, 0.85f, 0.32f, 1f)),
        label = "TruckEntrance"
    )

    val truckScale = 0.18f + (1.18f - 0.18f) * truckAnimProgress
    val truckOffset = (-30).dp + (10.dp - (-30).dp) * truckAnimProgress
    val truckAlpha = truckAnimProgress

    val nameAlpha by animateFloatAsState(
        targetValue = if (startEntrance) 1f else 0f,
        animationSpec = tween(500, delayMillis = 760, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
        label = "NameFade"
    )
    val nameOffsetPx = with(density) { (10.dp * (1f - nameAlpha)).toPx() }

    val sloganAlpha by animateFloatAsState(
        targetValue = if (startEntrance) 1f else 0f,
        animationSpec = tween(500, delayMillis = 920, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
        label = "SloganFade"
    )
    val sloganOffsetPx = with(density) { (10.dp * (1f - sloganAlpha)).toPx() }

    val progressSweep by animateFloatAsState(
        targetValue = if (startEntrance) 1f else 0f,
        animationSpec = tween(1800, delayMillis = 180, easing = LinearEasing),
        label = "ProgressSweep"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isSystemInDarkTheme()) Color(0xFF081414) else Color(0xFF0F5E68)),
        contentAlignment = Alignment.Center
    ) {
        // Hero Background
        Image(
            painter = painterResource(id = R.drawable.bg_splash_hero),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(0.9f),
            contentScale = ContentScale.Crop
        )

        // Gradient Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x000F5E68),
                            Color(0xFF0F5E68).copy(alpha = 0.8f)
                        )
                    )
                )
        )

        // Bridge Triangle at the bottom
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                val w = size.width
                val h = size.height
                val centerX = w / 2f

                val outerPath = Path().apply {
                    moveTo(centerX - w * 0.45f, h)
                    lineTo(centerX, h * 0.25f)
                    lineTo(centerX + w * 0.45f, h)
                    close()
                }

                val midPath = Path().apply {
                    moveTo(centerX - w * 0.35f, h)
                    lineTo(centerX, h * 0.35f)
                    lineTo(centerX + w * 0.35f, h)
                    close()
                }

                val innerPath = Path().apply {
                    moveTo(centerX - w * 0.25f, h)
                    lineTo(centerX, h * 0.45f)
                    lineTo(centerX + w * 0.25f, h)
                    close()
                }

                // Draw outer
                drawPath(
                    path = outerPath,
                    color = Color(0xFF9AD1D9).copy(alpha = 0.4f),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Draw mid (animated dashed)
                val midDash = PathEffect.dashPathEffect(floatArrayOf(40f, 140f), midStreakPhase * 180f)
                drawPath(
                    path = midPath,
                    color = Color(0xFFFFB77A),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = midDash)
                )

                // Draw inner (animated dashed)
                val innerDash = PathEffect.dashPathEffect(floatArrayOf(32f, 148f), innerStreakPhase * 180f)
                drawPath(
                    path = innerPath,
                    color = Color.White,
                    style = Stroke(width = 1.6f.dp.toPx(), pathEffect = innerDash)
                )

                // Support cables (4 subtle)
                val cableColor = Color(0xFF9AD1D9).copy(alpha = 0.24f)
                val cableStroke = Stroke(width = 1.dp.toPx())

                drawLine(cableColor, Offset(centerX - w * 0.4f, h), Offset(centerX - w * 0.15f, h * 0.65f), strokeWidth = cableStroke.width)
                drawLine(cableColor, Offset(centerX - w * 0.3f, h), Offset(centerX - w * 0.1f, h * 0.75f), strokeWidth = cableStroke.width)
                drawLine(cableColor, Offset(centerX + w * 0.4f, h), Offset(centerX + w * 0.15f, h * 0.65f), strokeWidth = cableStroke.width)
                drawLine(cableColor, Offset(centerX + w * 0.3f, h), Offset(centerX + w * 0.1f, h * 0.75f), strokeWidth = cableStroke.width)
            }
        }

        // Center content: Truck in middle, App Name below truck, Slogan below app name
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Truck
            Canvas(
                modifier = Modifier
                    .size(160.dp)
                    .graphicsLayer {
                        scaleX = truckScale
                        scaleY = truckScale
                        alpha = truckAlpha
                        translationY = with(density) { truckOffset.toPx() }
                    }
            ) {
                val scale = size.width / 108f

                // Cab
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(33f * scale, 40f * scale),
                    size = Size(42f * scale, 34f * scale),
                    cornerRadius = CornerRadius(x = 7f * scale, y = 7f * scale)
                )

                // Windshield
                drawRoundRect(
                    color = Color(0xFF0F5E68),
                    topLeft = Offset(38f * scale, 45f * scale),
                    size = Size(32f * scale, 14f * scale),
                    cornerRadius = CornerRadius(x = 3f * scale, y = 3f * scale)
                )

                // Tires
                drawRoundRect(
                    color = Color(0xFF081414),
                    topLeft = Offset(36f * scale, 74f * scale),
                    size = Size(9f * scale, 8f * scale),
                    cornerRadius = CornerRadius(x = 3f * scale, y = 3f * scale)
                )
                drawRoundRect(
                    color = Color(0xFF081414),
                    topLeft = Offset(63f * scale, 74f * scale),
                    size = Size(9f * scale, 8f * scale),
                    cornerRadius = CornerRadius(x = 3f * scale, y = 3f * scale)
                )

                // Beacons
                drawRoundRect(
                    color = Color(0xFFFFB77A).copy(alpha = leftBeaconAlpha),
                    topLeft = Offset(42f * scale, 33f * scale),
                    size = Size(10f * scale, 5.5f * scale),
                    cornerRadius = CornerRadius(2.2f * scale)
                )
                drawRoundRect(
                    color = Color(0xFFFFB77A).copy(alpha = rightBeaconAlpha),
                    topLeft = Offset(56f * scale, 33f * scale),
                    size = Size(10f * scale, 5.5f * scale),
                    cornerRadius = CornerRadius(2.2f * scale)
                )

                // Headlight cones
                val beamColor = Color.White.copy(alpha = headlightAlpha)
                val leftBeam = Path().apply {
                    moveTo(40f * scale, 65f * scale)
                    lineTo(12f * scale, 96f * scale)
                    lineTo(44f * scale, 86f * scale)
                    close()
                }
                val rightBeam = Path().apply {
                    moveTo(68f * scale, 65f * scale)
                    lineTo(96f * scale, 96f * scale)
                    lineTo(64f * scale, 86f * scale)
                    close()
                }
                drawPath(leftBeam, beamColor)
                drawPath(rightBeam, beamColor)

                // Lenses
                drawCircle(Color(0xFFFFB77A), 4f * scale, Offset(40f * scale, 65f * scale))
                drawCircle(Color(0xFFFFB77A), 4f * scale, Offset(68f * scale, 65f * scale))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App Name
            Text(
                text = stringResource(id = R.string.app_name),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = nameAlpha
                        translationY = nameOffsetPx
                    }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Slogan
            Text(
                text = stringResource(id = R.string.app_slogan),
                color = Color(0xFFC7E7EC),
                fontSize = 13.sp,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = sloganAlpha
                        translationY = sloganOffsetPx
                    }
            )
        }

        // Progress Bar (3.dp height, rounded, 48.dp horizontal padding)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .padding(horizontal = 48.dp)
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressSweep)
                    .background(Color(0xFFFFB77A), shape = RoundedCornerShape(50))
            )
        }
    }
}
