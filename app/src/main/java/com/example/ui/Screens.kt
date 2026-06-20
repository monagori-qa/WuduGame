package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TinyLearnersMainContent(
    viewModel: TinyLearnersViewModel,
    modifier: Modifier = Modifier
) {
    val routineState by viewModel.routineState.collectAsState()
    val activeStep by viewModel.activeStep.collectAsState()
    val attemptCount by viewModel.currentAttemptCount.collectAsState()
    val stats by viewModel.userStats.collectAsState()
    val systemDialogMessage by viewModel.showFeedbackDialog.collectAsState()
    val stickers by viewModel.unlockedStickers.collectAsState()

    // Screen tab selection state for Bottom NavBar navigation inside "WELCOME" view mode
    // 0: Home/Dashboard, 1: ABC/Lessons, 2: Calculate/Puzzle, 3: Palette/Stickers
    var selectedTab by remember { mutableStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Main Screen routing based on course flow step
        AnimatedContent(
            targetState = routineState,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "ScreenTransition"
        ) { state ->
            when (state) {
                "WELCOME" -> {
                    when (selectedTab) {
                        0 -> DashboardScreen(
                            stats = stats,
                            onStartRoutine = { viewModel.startHeroRoutine() },
                            onGoToStickers = { selectedTab = 3 }
                        )
                        1 -> EducationScreen()
                        2 -> CalculationScreen(viewModel = viewModel)
                        3 -> StickerGalleryScreen(
                            stickers = stickers,
                            onReset = { viewModel.resetStickers() },
                            stats = stats
                        )
                    }
                }
                "ROUTINE" -> {
                    RoutineStepScreen(
                        step = activeStep,
                        attemptCount = attemptCount,
                        stats = stats,
                        routineStepsCount = viewModel.routineStepsCount,
                        onBack = { viewModel.goBackToWelcome() },
                        onSwipeSuccess = { viewModel.performSwipeSuccess() }
                    )
                }
                "SUCCESS" -> {
                    RoutineSuccessScreen(
                        stats = stats,
                        onClaimReward = {
                            viewModel.claimCelebrationReward()
                            selectedTab = 3 // Route direct to Sticker Gallery to visual view rewards!
                        }
                    )
                }
            }
        }

        // Floating dynamic feedback popup toast
        systemDialogMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIndigo),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 96.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 20.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = msg,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.dismissFeedback() },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryContainerColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Shared Playful Kids bottom navigation tabs
        // Suppress bottom bar during active sub-routines to maximize screen space and avoid clumsy kid touches
        if (routineState == "WELCOME") {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                CustomBottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ==========================================
// SCREEN 1: Splash / Routine Selector Screen
// ==========================================
@Composable
fun DashboardScreen(
    stats: UserStats?,
    onStartRoutine: () -> Unit,
    onGoToStickers: () -> Unit
) {
    val currentStars = stats?.stars ?: 12

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Brand Header with Points Tracker and Panda Avatar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Left Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryContainerColor)
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuAu5dwJgeRQM0tdGHBvzoQOVZdBYy1L0j7hbWO4pAvNWq3VP-Anj5LzUL77Mqy_6_WLqRYr--525PfgfmYgvhOCCqqfvSIcDm-w5EHkVupAqxwqhsSDfSQiUATYrkmNdogsYdeJZZKADgGSDtj3xZOYeQgUqcdXWgjw03sl3e26R4m7PYIkQeoEn2Z5LRRkeUj_LgqaCiWYFvzBMiLb504p3ejmj4orRte96bq-qc9WWwdo9zNE6U7yoxeutD-oHmfOiDOjm3VGOhU",
                            contentDescription = "Panda Character Badge",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Text(
                        text = "TINY LEARNERS",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        letterSpacing = (-0.5).sp,
                        color = OnSurface
                    )
                }

                // Top Right Gold Star Indicator & Mute Control Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var isCurrentlyMuted by remember { mutableStateOf(PlayroomSoundManager.isMuted) }
                    IconButton(
                        onClick = {
                            PlayroomSoundManager.isMuted = !PlayroomSoundManager.isMuted
                            isCurrentlyMuted = PlayroomSoundManager.isMuted
                            PlayroomSoundManager.playButtonPop()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(SurfaceContainerHigh, CircleShape)
                            .border(2.dp, SurfaceContainerHighest, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isCurrentlyMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Toggle Mute Playroom Sounds",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(SurfaceContainerHigh, RoundedCornerShape(99.dp))
                            .border(3.dp, SurfaceContainerHighest, RoundedCornerShape(99.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star Reward Point",
                            tint = SecondaryContainerColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$currentStars",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = OnSurface
                        )
                    }
                }
            }
        }

        // Welcome Hero Banner Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(4.dp, SurfaceContainerHighest, RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Daily Hero Routines!",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = DeepIndigo,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Play through daily steps to collect stars and award badges!",
                        fontSize = 15.sp,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(SurfaceContainerLow),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = "https://lh3.googleusercontent.com/aida/AP1WRLvNFM8NhkxkyApequWaMLPpGLSQ9hOJTl_lJYkvLP5g-1wlc_cI03PkYbudPIC37T5CPmBH4R20Ocx4QicoyVmUbCQvN8vanWg5wfJEjInNKc9oBf_n-ZItyrnsfKViIf1GJeccpbMj6SIkcMJlc5o4OdLT6GhAwJyBFVR8adWDTv2l7PCIV0MUp0l5DZOIXWgZBZ3L3K-9nnbxatc6LcB8K5RUHCp4ijNdK6XxeUIgxLiHBTornmbFng",
                            contentDescription = "Kid Superhero Hero Poster",
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(12.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bouncy Start Button
                    ChunkyButton(
                        text = "PLAY HERO ROUTINE",
                        backgroundColor = SecondaryContainerColor,
                        shadowColor = SecondaryBrown,
                        textColor = Color.White,
                        onClick = onStartRoutine,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_hero_routine_button")
                    )
                }
            }
        }

        // Daily Tracker statistics bento card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(3.dp, SurfaceContainer, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = "Streak Count",
                            tint = SecondaryContainerColor,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${stats?.streakDays ?: 1} Days",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = DeepIndigo
                        )
                        Text(
                            text = "Active Streak",
                            fontSize = 12.sp,
                            color = OnSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(3.dp, SurfaceContainer, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Completed Routines",
                            tint = MeadowGreen,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${stats?.completedRoutines ?: 0}",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = DeepIndigo
                        )
                        Text(
                            text = "Routines Done",
                            fontSize = 12.sp,
                            color = OnSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Additional mini games selector panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .border(3.dp, SurfaceContainerHighest, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onGoToStickers() }
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(OnTertiaryContainerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Sticker collection book sticker badge",
                            tint = TertiaryPink,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your Sticker Book",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DeepIndigo
                        )
                        Text(
                            text = "Tap to view unlocked hygiene medals!",
                            fontSize = 13.sp,
                            color = OnSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Book",
                        tint = OutlineColor
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: Active Routines Interactive Flow
// ==========================================
@Composable
fun RoutineStepScreen(
    step: RoutineStep,
    attemptCount: Int,
    stats: UserStats?,
    routineStepsCount: Int,
    onBack: () -> Unit,
    onSwipeSuccess: () -> Unit
) {
    val progressPercent = (step.stepIndex.toFloat() / routineStepsCount.toFloat())
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Appbar: back gesture, star meter, panda badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .statusBarsPadding(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerLow),
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .border(2.dp, SurfaceContainer, CircleShape),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Top Brand title
            Text(
                text = "TINY LEARNERS",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = SecondaryBrown
            )

            // Right Control Group (Mute + Stars)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                var isCurrentlyMuted by remember { mutableStateOf(PlayroomSoundManager.isMuted) }
                IconButton(
                    onClick = {
                        PlayroomSoundManager.isMuted = !PlayroomSoundManager.isMuted
                        isCurrentlyMuted = PlayroomSoundManager.isMuted
                        PlayroomSoundManager.playButtonPop()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(SurfaceContainerLow, CircleShape)
                        .border(1.5.dp, SurfaceContainer, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isCurrentlyMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Toggle Mute Playroom Sounds",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(OnTertiaryContainerColor, RoundedCornerShape(99.dp))
                        .border(2.dp, TertiaryPink, RoundedCornerShape(99.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star Points",
                        tint = SecondaryContainerColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${stats?.stars ?: 12}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = OnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Step Tracker Label + Progress Bar Section
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${step.stepIndex} of $routineStepsCount",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = PrimaryPurple
                )
                Text(
                    text = "${(progressPercent * 100).roundToInt()}% Completed",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MeadowGreen
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(SurfaceContainerHighest)
                    .border(3.dp, SurfaceContainer, RoundedCornerShape(99.dp))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressPercent)
                        .clip(RoundedCornerShape(99.dp))
                        .background(MeadowGreen)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Instructional Headers
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = step.title,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                color = DeepIndigo,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .background(SecondaryContainerColor, RoundedCornerShape(99.dp))
                    .border(3.dp, OnSecondaryContainerColor, RoundedCornerShape(99.dp))
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (step.totalTimes > 1) "DO IT ${step.totalTimes} TIMES" else "DO IT 1 TIME",
                    color = OnSecondaryContainerColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3D Illustration visual region within white cards
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White)
                .border(4.dp, SurfaceContainer, RoundedCornerShape(32.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Hotlinked 3D claymation images loaded dynamically via Coil AsyncImage
            AsyncImage(
                model = step.imageUrl,
                contentDescription = step.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic floating ambient water droplet bubbles decorator elements
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.5f))
                        .border(2.dp, Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = "Splash droplet decoration",
                        tint = SkyBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.5f))
                        .border(2.dp, Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Opacity,
                        contentDescription = "Soapy wash decoration",
                        tint = SkyBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Interactive step completion tracking stars indicators at the lower center
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..step.totalTimes).forEach { i ->
                        val active = i <= attemptCount
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (active) MeadowGreen else SurfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Attempt Done",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // PUSH ME! ➔ helper tooltip for step 7
            if (step.stepIndex == 7 && attemptCount < step.totalTimes) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 60.dp, end = 20.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .rotate((-12).toFloat())
                            .background(PrimaryContainerColor, RoundedCornerShape(12.dp))
                            .clickable { onSwipeSuccess() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "PUSH ME! ➔",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large rounded swipe handle bar slider game field
        SwipeToCompleteTrack(
            hintText = step.promptText,
            handleIcon = step.handleIcon,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .testTag("swipe_wash_track"),
            onSuccess = onSwipeSuccess
        )
    }
}

// Custom interactive drag tracker component
@Composable
fun SwipeToCompleteTrack(
    hintText: String,
    handleIcon: String,
    modifier: Modifier = Modifier,
    onSuccess: () -> Unit
) {
    var dragOffset by remember { mutableStateOf(0f) }
    val maxDragPx = with(LocalDensity.current) { 220.dp.toPx() }
    var reachedEnd by remember { mutableStateOf(false) }

    // Spring trigger back to starting point animation when child drops touch too early
    val animatedOffset by animateFloatAsState(
        targetValue = if (reachedEnd) maxDragPx else dragOffset,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        finishedListener = { finalVal ->
            if (finalVal >= maxDragPx && reachedEnd) {
                onSuccess()
                // Auto reset state for subsequent attempts
                dragOffset = 0f
                reachedEnd = false
            }
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(SurfaceContainer)
            .border(4.dp, SurfaceContainerHighest, RoundedCornerShape(99.dp))
            .padding(8.dp)
    ) {
        // Tracker trace indicator glows as swipe bar slider moves forward
        val progressFraction = (animatedOffset / maxDragPx).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progressFraction)
                .clip(RoundedCornerShape(99.dp))
                .background(MeadowGreen.copy(alpha = 0.25f))
        )

        // Center slider prompt letters
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hintText,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                fontSize = 18.sp,
                letterSpacing = 1.sp,
                color = DeepIndigo.copy(alpha = 0.35f)
            )
        }

        // Draggable bubble orb child handle
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .size(72.dp)
                .clip(CircleShape)
                .background(PrimaryPurple)
                .border(2.dp, PrimaryContainerColor, CircleShape)
                .pointerInput(reachedEnd) {
                    detectDragGestures(
                        onDragEnd = {
                            if (dragOffset >= maxDragPx * 0.82f) {
                                reachedEnd = true
                            } else {
                                dragOffset = 0f
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset = (dragOffset + dragAmount.x).coerceIn(0f, maxDragPx)
                            if (dragOffset >= maxDragPx * 0.95f) {
                                reachedEnd = true
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (handleIcon) {
                    "back_hand" -> Icons.Default.BackHand
                    "water_drop" -> Icons.Default.WaterDrop
                    "soap" -> Icons.Default.Soap
                    else -> Icons.Default.ChevronRight
                },
                contentDescription = "Swipe slider lock handle icon",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// ==========================================
// SCREEN 3: Routine Complete / Success Layout
// ==========================================
@Composable
fun RoutineSuccessScreen(
    stats: UserStats?,
    onClaimReward: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var showStarsBadge by remember { mutableStateOf(false) }

    // Simple delay trigger to pop-up golden badge medal of honor
    LaunchedEffect(Unit) {
        delay(600)
        showStarsBadge = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Ambient falling colorful confetti simulation background
        ConfettiAtmosphereEffect()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Upper celebrations
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    text = "HERO ROUTINE COMPLETE!",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = DeepIndigo,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "YOU DID IT!",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 36.sp,
                    letterSpacing = 1.sp,
                    color = SecondaryBrown,
                    textAlign = TextAlign.Center
                )
            }

            // Big 3D superhero kid wrapper with bath blanket
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
                    .border(4.dp, SurfaceContainer, RoundedCornerShape(32.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida/AP1WRLvt8-MtbTr9xo89WG07uAxZ5r3dIHpNmVbfeG_0Qma4yfVj34lMXaASGw0uAfUSTG4q2G3EoxkOTG_XYOfqgHvLx3aO7zKn_OvptuIxzKSuZWjHrsDO41V0PmHvEDJCcoXRLjScKkCE6o0bkfEYz1ZFmi3mhmtYF7fz6lSsHfKI2jupqvq6Hhf7hkx61-DMqdX9TN4colnwn7Cezezt2gaP8dWuy9DuYcjyoKDT5se0HTs9RQprGm0fnQ",
                    contentDescription = "Fluffy superhero panda routine complete",
                    modifier = Modifier.fillMaxSize()
                )

                // Overlapping glowing golden medal star stickers
                androidx.compose.animation.AnimatedVisibility(
                    visible = showStarsBadge,
                    enter = scaleIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 4.dp, end = 4.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(3.dp, SecondaryContainerColor, CircleShape)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = "https://lh3.googleusercontent.com/aida/AP1WRLsgUPAnzKBt5gM170aCBh7r8NR-zUWlWYeZ_bNdEeRnmUO6vKGKsKBRN3R8XuzuHz-Q9EhorQ-hwArm4HUEsYiPFqfQvUgLVBPkZTQsuSvGblZLhG7s9Ewh9mDRkdMjK7EkQ7PYfVC1KUF0kO6gY9fyS5IXdupOja6GICK0ybvrCWH8lf0aqKXQfj3nXfq864z_oylct4qSb9pglDM-CDC74A0b58g9plBfpQYChGEmgxTPVpS1pDUwvPo",
                                contentDescription = "Golden Star Medal Award"
                            )
                        }
                    }
                }
            }

            // Lower unlocked stickers notifications card
            Card(
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.SecondaryFixedDim.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, OnSecondaryContainerColor.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(3.dp, SecondaryContainerColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "New sticker box unlocked",
                            tint = SecondaryContainerColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "New Sticker Unlocked!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = OnSecondaryContainerColor
                        )
                        Text(
                            text = "Open gold chest to earn your card!",
                            fontSize = 13.sp,
                            color = OnSecondaryContainerColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // GET REWARD bouncy button
            ChunkyButton(
                text = "GET REWARD",
                backgroundColor = SecondaryContainerColor,
                shadowColor = SecondaryBrown,
                textColor = Color.White,
                onClick = onClaimReward,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .testTag("claim_rewards_button")
            )
        }
    }
}

// ==========================================
// SCREEN 4: ABC Reading flashcards lesson screen
// ==========================================
@Composable
fun EducationScreen() {
    val items = listOf(
        Pair("Water", "🧼 Soap & wash clean to splash!"),
        Pair("Smile", "🪥 Brush those sparkly teeth!"),
        Pair("Rest", "😴 Sleep tight under snug warm stars!"),
        Pair("Towel", "🧣 Wipe dry and stay cozy!")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)) {
                Text(
                    text = "Tiny Vocabulary!",
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = DeepIndigo
                )
                Text(
                    text = "Unlock healthy terms and sounds!",
                    fontSize = 15.sp,
                    color = OnSurfaceVariant
                )
            }
        }

        items(items) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, SurfaceContainer, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(OnPrimaryContainerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.first.take(1),
                            fontSize = 28.sp,
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = item.first,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = DeepIndigo
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.second,
                            fontSize = 14.sp,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: Numbers Puzzle/Calculate screen
// ==========================================
@Composable
fun CalculationScreen(viewModel: TinyLearnersViewModel) {
    var starCountInput by remember { mutableStateOf("") }
    val starsAwarded by viewModel.userStats.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Playroom Puzzles",
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = DeepIndigo
                )
                Text(
                    text = "Key in the magic word code to earn bonus gold stars!",
                    fontSize = 15.sp,
                    color = OnSurfaceVariant
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, SurfaceContainer, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Enter Magic Code Word!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DeepIndigo
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = starCountInput,
                        onValueChange = { starCountInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Secret magic keyword...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = OutlineColor
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ChunkyButton(
                        text = "UNLOCK CODE",
                        backgroundColor = PrimaryContainerColor,
                        shadowColor = PrimaryPurple,
                        textColor = Color.White,
                        onClick = {
                            viewModel.claimCustomCode(starCountInput)
                            starCountInput = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, SurfaceContainer, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Hint info icon",
                        tint = PrimaryPurple,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = "Playroom Tip:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DeepIndigo
                        )
                        Text(
                            text = "Hint: Type \"magic\" into the text field above for a happy present!",
                            fontSize = 13.sp,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: Sticker Collection Screen
// ==========================================
@Composable
fun StickerGalleryScreen(
    stickers: List<UnlockedSticker>,
    stats: UserStats?,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Hero Medals Book",
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = DeepIndigo
                )
                Text(
                    text = "${stickers.size} stickers saved",
                    fontSize = 15.sp,
                    color = OnSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }

            // Clear database rewards option
            IconButton(
                onClick = onReset,
                modifier = Modifier
                    .background(OnTertiaryContainerColor, CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = "Reset sticker medals collection list",
                    tint = TertiaryPink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (stickers.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Empty Rewards Room Chest icon",
                        tint = OutlineColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sticker Album is Empty!",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepIndigo,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Finish the Hero Routine to win custom shiny toy badges!",
                        color = OnSurfaceVariant,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(stickers) { sticker ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(3.dp, SurfaceContainer, RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLow)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = sticker.imageUrl,
                                    contentDescription = sticker.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = sticker.name,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = DeepIndigo,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = sticker.description,
                                fontSize = 11.sp,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center,
                                minLines = 2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// REUSABLE PILL COMPONENTS
// ==========================================

// Bouncy kiddo button with physical offset 3D shadow boundaries
@Composable
fun ChunkyButton(
    text: String,
    backgroundColor: Color,
    shadowColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val verticalOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh)
    )
    val shadowOffset by animateDpAsState(
        targetValue = if (isPressed) 0.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh)
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isPressed = true },
                    onDragEnd = {
                        isPressed = false
                        onClick()
                    },
                    onDragCancel = { isPressed = false },
                    onDrag = { _, _ -> }
                )
            }
            .clickable { onClick() }
    ) {
        // Bottom Offset dark shadow layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = shadowOffset)
                .clip(RoundedCornerShape(20.dp))
                .background(shadowColor)
        )

        // Top Interactive Front Plane
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = verticalOffset)
                .clip(RoundedCornerShape(20.dp))
                .background(backgroundColor)
                .border(2.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                .padding(vertical = 14.dp, horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Customized Toddler Play NavBar using full rounded pills layout
@Composable
fun CustomBottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .border(4.dp, SurfaceContainerHighest, RoundedCornerShape(32.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Home tab
            NavBarItem(
                badgeChar = "H",
                icon = Icons.Default.Home,
                label = "Home",
                isActive = selectedTab == 0,
                onClick = { onTabSelected(0) },
                activeColor = SecondaryContainerColor,
                modifier = Modifier.weight(1f)
            )

            // ABC Vocabulary tab
            NavBarItem(
                badgeChar = "A",
                icon = Icons.Default.Abc,
                label = "ABC",
                isActive = selectedTab == 1,
                onClick = { onTabSelected(1) },
                activeColor = PrimaryContainerColor,
                modifier = Modifier.weight(1f)
            )

            // Puzzle calculate tab
            NavBarItem(
                badgeChar = "+",
                icon = Icons.Default.Calculate,
                label = "Count",
                isActive = selectedTab == 2,
                onClick = { onTabSelected(2) },
                activeColor = PrimaryContainerColor,
                modifier = Modifier.weight(1f)
            )

            // Stickers chest gallery tab
            NavBarItem(
                badgeChar = "P",
                icon = Icons.Default.Palette,
                label = "Badge",
                isActive = selectedTab == 3,
                onClick = { onTabSelected(3) },
                activeColor = SecondaryContainerColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun NavBarItem(
    badgeChar: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable {
                PlayroomSoundManager.playButtonPop()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        if (isActive) {
            // Shiny Active orb container
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(activeColor)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            // Idle state
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = PrimaryContainerColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

// Exploding confetti visual system simulation draw
@Composable
fun ConfettiAtmosphereEffect() {
    val infiniteTransition = rememberInfiniteTransition()

    // We can animate standard float angles and offsets to simulate rain falling
    val offset1 by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Confetti1"
    )

    val offset2 by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(3300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Confetti2"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Particle dots definitions
        val colors = listOf(PrimaryPurple, SecondaryContainerColor, MeadowGreen, SkyBlue, TertiaryPink)

        // Column 1
        drawCircle(
            color = colors[0],
            radius = 12f,
            center = Offset(x = width * 0.15f, y = (offset1 + 100f) % height)
        )

        // Column 2
        drawCircle(
            color = colors[1],
            radius = 16f,
            center = Offset(x = width * 0.35f, y = (offset2 + 250f) % height)
        )

        // Column 3
        drawCircle(
            color = colors[2],
            radius = 10f,
            center = Offset(x = width * 0.55f, y = (offset1 + 50f) % height)
        )

        // Column 4
        drawCircle(
            color = colors[3],
            radius = 14f,
            center = Offset(x = width * 0.75f, y = (offset2 + 400f) % height)
        )

        // Column 5
        drawCircle(
            color = colors[4],
            radius = 12f,
            center = Offset(x = width * 0.90f, y = (offset1 + 150f) % height)
        )
    }
}
