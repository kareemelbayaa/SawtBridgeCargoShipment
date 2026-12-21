@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandSplashScreen(
    showBrandSplash: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val showGlow = remember { mutableStateOf(true) }
    val listLauncher = rememberListUpdateLauncher { showGlow = !showGlow }

    // Background overlay with gradient
    Box(
        modifier = modifier
            .size(width = androidx.compose.ui unit.Dp(360))
            .height(240.dp)
            .fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Gradient background
        Canvas(
            modifier = Modifier.size(width = androidx.compose.ui unit.Dp(360), height = 240.dp),
            contentAlignment = Alignment.Center,
        ) {
            val isDark = isSystemInDarkTheme
            val bgColorDark = androidx.compose.ui.graphics.Color(0xff081414)
            val bgColorLight = androidx.compose.ui.graphics.Color(0xff0f5e68)
            val progress = if (showGlow) 0.65f else 0.75f

            val brush = if (isDark) {
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = intArrayOf(
                        androidx.compose.ui.graphics.Color(0xff081414),
                        androidx.compose.ui.graphics.Color(0xff0f5e68),
                        androidx.compose.ui.graphics.Color(0xff081414)
                    ),
                    positions = intArrayOf(0f, 0.65f, 0.9f)
                )
            } else {
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = intArrayOf(
                        androidx.compose.ui.graphics.Color(0xff0f5e68),
                        androidx.compose.ui.graphics.Color(0xff0f5e68),
                        androidx.compose.ui.graphics.Color(0xff083238)
                    ),
                    positions = intArrayOf(0f, 0.75f, 0.9f)
                )
            }

            // Draw the brush
            androidx.compose.ui.draw.Inspectableanvas(brush = brush) {
                drawRect(brush = brush, size = size)
            }
        }

        // Bottom progress sweep bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset { IntOffset(48, -40) }
                .padding(start = 48.dp, bottom = 40.dp),
        ) {
            androidx.compose.ui.draw.ClipRoundedRectangle(
                percent = if (showGlow) 0.15f else 0.15f,
                color = androidx.compose.ui.graphics.Color(0xffffffff15),
            )
            androidx.compose.ui.draw.Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = androidx.compose.ui unit.Dp(48), height = androidx.compose.ui unit.Dp(3)),
                color = androidx.compose.ui.graphics.Color(0xffffb77a),
            )
        }

        // Upright perspective bridge triangle underneath (Canvas anchored to bottom)
        Canvas(
            modifier = Modifier
                .align(Alignment.Bottom)
                .width(width = androidx.compose.ui unit.Dp(360))
                .height(androidx.compose.ui unit.Dp(240)),
        ) {
            // Outer converging triangle
            val outerPaint = androidx.compose.ui.graphics.Paint()
            outerPaint.color = androidx.compose.ui.graphics.Color(0x9ad1d926) // 40% alpha
            outerPaint.style = androidx.compose.ui.graphics.Paint.Style.Stroke
            outerPaint.strokeWidth = androidx.compose.ui unit.dp(2f)

            androidx.compose.ui.draw.Path().apply {
                moveTo(-10f, 260f)
                lineTo(132f, 76f)
                lineTo(274f, 260f)
                lineTo(-10f, 260f)
            }
            canvas.drawPath(path, outerPaint)

            // Mid amber light-streak triangle
            val midPaint = androidx.compose.ui.graphics.Paint()
            midPaint.color = androidx.compose.ui.graphics.Color(0xffffb77a)
            midPaint.style = androidx.compose.ui.graphics.Paint.Style.Stroke
            midPaint.strokeWidth = androidx.compose.ui unit.dp(2f)
            val midPathEffect = androidx.compose.ui.draw.PathEffect(
                floatArrayOf(40f, 140f),
                180f // phase
            )
            midPaint.pathEffect = midPathEffect

            androidx.compose.ui.draw.Path().apply {
                moveTo(36f, 260f)
                lineTo(132f, 88f)
                lineTo(228f, 260f)
                lineTo(36f, 260f)
            }
            canvas.drawPath(path, midPaint)

            // Inner white light-streak triangle
            val innerPaint = androidx.compose.ui.graphics.Paint()
            innerPaint.color = androidx.compose.ui.graphics.Color(0xffffffff)
            innerPaint.style = androidx.compose.ui.graphics.Paint.Style.Stroke
            innerPaint.strokeWidth = androidx.compose.ui unit.dp(1.6f)
            val innerPathEffect = androidx.compose.ui.draw.PathEffect(
                floatArrayOf(32f, 148f),
                180f // initial phase
            )
            innerPaint.pathEffect = innerPathEffect

            androidx.compose.ui.draw.Path().apply {
                moveTo(84f, 260f)
                lineTo(132f, 94f)
                lineTo(180f, 260f)
                lineTo(84f, 260f)
            }
            canvas.drawPath(path, innerPaint)

            // 4 support cables
            val cablePaint = androidx.compose.ui.graphics.Paint()
            cablePaint.color = androidx.compose.ui.graphics.Color(0x9ad1d91a) // 24% alpha
            cablePaint.strokeWidth = androidx.compose.ui unit.dp(1f)

            // Cable 1
            androidx.compose.ui.draw.Path().apply {
                moveTo(22f, 260f)
                lineTo(66f, 168f)
            }
            canvas.drawPath(path, cablePaint)

            // Cable 2
            androidx.compose.ui.draw.Path().apply {
                moveTo(58f, 260f)
                lineTo(90f, 142f)
            }
            canvas.drawPath(path, cablePaint)

            // Cable 3
            androidx.compose.ui.draw.Path().apply {
                moveTo(242f, 260f)
                lineTo(198f, 168f)
            }
            canvas.drawPath(path, cablePaint)

            // Cable 4
            androidx.compose.ui.draw.Path().apply {
                moveTo(206f, 260f)
                lineTo(174f, 142f)
            }
            canvas.drawPath(path, cablePaint)
        }

        // Upright approaching front-facing truck (144.dp Canvas in 108x108 space)
        Canvas(
            modifier = Modifier
                .align(Alignment.Bottom)
                .width(androidx.compose.ui unit.Dp(144))
                .height(androidx.compose.ui unit.Dp(144))
                .offset { IntOffset(-72, -72) }
        ) {
            // Truck shapes
            val cabPaint = androidx.compose.ui.graphics.Paint()
            cabPaint.color = androidx.compose.ui.graphics.Color(0xffffffff)
            cabPaint.style = androidx.compose.ui.graphics.Paint.Style.Fill
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Cab: rounded rect (33,40,42,34,rx=7)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(33f, 40f, 42f, 34f)
                    )
                },
                cabPaint
            )

            // Windshield
            val windshieldPaint = androidx.compose.ui.graphics.Paint()
            windshieldPaint.color = androidx.compose.ui.graphics.Color(0x0f5e68)
            windshieldPaint.style = androidx.compose.ui.graphics.Paint.Style.Fill
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Windshield: rounded rect (38,45,32,14,rx=3)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(38f, 45f, 32f, 14f)
                    )
                },
                windshieldPaint
            )

            // Windshield highlight
            val highlightPaint = androidx.compose.ui.graphics.Paint()
            highlightPaint.color = androidx.compose.ui.graphics.Color(0x9ad1d94d) // 45% alpha
            highlightPaint.style = androidx.compose.ui.graphics.Paint.Style.Stroke
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Highlight line (40,48)->(47,45)
                    moveTo(40f, 48f)
                    lineTo(47f, 45f)
                },
                highlightPaint
            )

            // Grille
            val grillePaint = androidx.compose.ui.graphics.Paint()
            grillePaint.color = androidx.compose.ui.graphics.Color(0x08141450) // 22% alpha
            grillePaint.style = androidx.compose.ui.graphics.Paint.Style.Fill
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Grille: rounded rect (46,63,16,6,rx=2)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(46f, 63f, 16f, 6f)
                    )
                },
                grillePaint
            )

            // Slat
            val slatPaint = androidx.compose.ui.graphics.Paint()
            slatPaint.color = androidx.compose.ui.graphics.Color(0x9ad1d9ff)
            slatPaint.style = androidx.compose.ui.graphics.Paint.Style.Stroke
            slatPaint.strokeWidth = androidx.compose.ui unit.dp(2f)
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    moveTo(49f, 66f)
                    lineTo(59f, 66f)
                },
                slatPaint
            )

            // Front tires
            val tirePaint = androidx.compose.ui.graphics.Paint()
            tirePaint.color = androidx.compose.ui.graphics.Color(0x081414ff)
            tirePaint.style = androidx.compose.ui.graphics.Paint.Style.Fill
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Tire 1: (36,74,9,8,rx=3)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(36f, 74f, 45f, 83f)
                    )
                },
                tirePaint
            )
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Tire 2: (63,74,9,8,rx=3)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(63f, 74f, 72f, 83f)
                    )
                },
                tirePaint
            )

            // Headlight lenses
            val headlightPaint = androidx.compose.ui.graphics.Paint()
            headlightPaint.color = androidx.compose.ui.graphics.Color(0xffb77a33) // with alpha
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Circle at (40,65) r=4
                    val r = 4f
                    val path = androidx.compose.ui.draw.Path()
                    path.addCircle(40f, 65f, r, androidx.compose.ui.draw.Path.Direction.Clockwise)
                    path
                },
                headlightPaint
            )
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Circle at (68,65) r=4
                    val r = 4f
                    val path = androidx.compose.ui.draw.Path()
                    path.addCircle(68f, 65f, r, androidx.compose.ui.draw.Path.Direction.Clockwise)
                    path
                },
                headlightPaint
            )

            // Flashing headlight beams (520ms infinite loop)
            val beamPaint = androidx.compose.ui.graphics.Paint()
            beamPaint.color = androidx.compose.ui.graphics.Color(0xffffffff33) // 32% alpha
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Left cone: (36,68)-(12,96)-(44,86)
                    moveTo(36f, 68f)
                    lineTo(12f, 96f)
                    lineTo(44f, 86f)
                    lineTo(36f, 68f)
                },
                beamPaint
            )
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Right cone: (72,68)-(96,96)-(64,86)
                    moveTo(72f, 68f)
                    lineTo(96f, 96f)
                    lineTo(64f, 86f)
                    lineTo(72f, 68f)
                },
                beamPaint
            )

            // Glow circles for headlights
            val glowPaint = androidx.compose.ui.graphics.Paint()
            glowPaint.color = androidx.compose.ui.graphics.Color(0xffb77a99) // 38% alpha
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Circle at (40,65) r=9
                    val r = 9f
                    val path = androidx.compose.ui.draw.Path()
                    path.addCircle(40f, 65f, r, androidx.compose.ui.draw.Path.Direction.Clockwise)
                    path
                },
                glowPaint
            )
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Circle at (68,65) r=9
                    val r = 9f
                    val path = androidx.compose.ui.draw.Path()
                    path.addCircle(68f, 65f, r, androidx.compose.ui.draw.Path.Direction.Clockwise)
                    path
                },
                glowPaint
            )

            // Alternating amber roof beacons (160ms swap)
            val beaconPaint = androidx.compose.ui.graphics.Paint()
            beaconPaint.color = androidx.compose.ui.graphics.Color(0xffffb77a)

            // Left beacon
            val leftBeaconPaint = androidx.compose.ui.graphics.Paint()
            leftBeaconPaint.color = if (showGlow) androidx.compose.ui.graphics.Color(0xffffb77a) else androidx.compose.ui.graphics.Color(0xffffb77a)
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Left beacon: rounded rect (42,33,10,5.5,rx=2.2)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(42f, 33f, 10f, 5.5f)
                    )
                },
                leftBeaconPaint
            )
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Right beacon: rounded rect (56,33,10,5.5,rx=2.2)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(56f, 33f, 10f, 5.5f)
                    )
                },
                if (showGlow) leftBeaconPaint else beigeBeaconPaint
            )

            // Right beacon (swap every 160ms)
            val rightBeaconPaint = androidx.compose.ui.graphics.Paint()
            rightBeaconPaint.color = beigeBeaconPaint
            canvas.drawPath(
                androidx.compose.ui.draw.Path().apply {
                    // Right beacon: rounded rect (56,33,10,5.5,rx=2.2)
                    rectangleToPath(
                        androidx.compose.ui.uiGeometry.Rect(56f, 33f, 10f, 5.5f)
                    )
                },
                rightBeaconPaint
            )
        }
    }
}