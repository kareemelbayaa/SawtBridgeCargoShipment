package com.tajalhowah.myapplication.ui.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tajalhowah.myapplication.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OnboardingViewModel = hiltViewModel()
    val completed by viewModel.completed.collectAsStateWithLifecycle()

    val totalPages = 5
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    val illustrations = listOf(
        R.drawable.illu_onboard_cargo_bids,
        R.drawable.illu_onboard_winch_rescue,
        R.drawable.illu_onboard_verified_kyc,
        R.drawable.illu_onboard_live_tracking,
        R.drawable.illu_onboard_smart_control,
    )

    val titles = listOf(
        R.string.onboarding_scene_1_title,
        R.string.onboarding_scene_2_title,
        R.string.onboarding_scene_3_title,
        R.string.onboarding_scene_4_title,
        R.string.onboarding_scene_5_title,
    )

    val descriptions = listOf(
        R.string.onboarding_scene_1_desc,
        R.string.onboarding_scene_2_desc,
        R.string.onboarding_scene_3_desc,
        R.string.onboarding_scene_4_desc,
        R.string.onboarding_scene_5_desc,
    )

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF081414))
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = Color(0xFF081414),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top overlay bar: counter + Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / $totalPages",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9AD1D9),
                )
                if (pagerState.currentPage < totalPages - 1) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(totalPages - 1)
                            }
                        },
                    ) {
                        Text(
                            text = stringResource(R.string.skip),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFBAC9C7),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }

            // Top hero HorizontalPager (weight 0.54f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(illustrations[page]),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        // Smooth bottom vertical gradient fade into #081414
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.4f)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xFF081414))
                                    )
                                ),
                        )
                    }
                }
            }

            // Bottom panel (weight 0.46f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Bold title
                    Text(
                        text = stringResource(titles[pagerState.currentPage]),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF0F7F6),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )

                    // Detailed feature description
                    Text(
                        text = stringResource(descriptions[pagerState.currentPage]),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp,
                        ),
                        color = Color(0xFFBAC9C7),
                        textAlign = TextAlign.Center,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Animated expanding pill dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(totalPages) { index ->
                            val isSelected = pagerState.currentPage == index
                            val dotWidth by animateDpAsState(
                                targetValue = if (isSelected) 30.dp else 8.dp,
                                animationSpec = tween(300),
                                label = "DotWidth",
                            )
                            Box(
                                modifier = Modifier
                                    .width(dotWidth)
                                    .height(8.dp)
                                    .background(
                                        color = if (isSelected) Color(0xFFFFB77A) else Color(0xFF9AD1D9).copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(50.dp),
                                    ),
                            )
                        }
                    }

                    // Bottom action buttons: Back (on slides 2-5) + Next / Get Started
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                modifier = Modifier
                                    .weight(0.35f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF9AD1D9)),
                            ) {
                                Text(
                                    text = stringResource(R.string.back),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (pagerState.currentPage < totalPages - 1) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                } else {
                                    viewModel.complete()
                                    onComplete()
                                }
                            },
                            modifier = Modifier
                                .weight(if (pagerState.currentPage > 0) 0.65f else 1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9AD1D9),
                                contentColor = Color(0xFF00363B),
                            ),
                        ) {
                            Text(
                                text = if (pagerState.currentPage < totalPages - 1) stringResource(R.string.next) else stringResource(R.string.get_started),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
