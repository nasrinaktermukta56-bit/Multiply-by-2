package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

// Upgraded Retro Cyber Punk/Neuro Sci-fi Color Palette
private val CyberBackground = Color(0xFF0A0C14)
private val CyberDeepBlack = Color(0xFF040509)
private val CardBackground = Color(0xFF121626)
private val GlassCardBackground = Color(0xAA161C33)
private val CyberCyan = Color(0xFF00E5FF)
private val CyberPurple = Color(0xFFB5179E)
private val CyberGreen = Color(0xFF00F5D4)
private val CyberRed = Color(0xFFFF206E)
private val CyberAmber = Color(0xFFF72585)
private val SlateText = Color(0xFF9EADBD)

@Composable
fun GameScreen(viewModel: GameViewModel, modifier: Modifier = Modifier) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val isCorrectFlash by viewModel.isAnswerCorrectFlash.collectAsStateWithLifecycle()

    // Smooth color change background on success flash
    val animatedBackgroundBrush = animateColorAsState(
        targetValue = when (isCorrectFlash) {
            true -> CyberGreen.copy(alpha = 0.20f)
            else -> Color.Transparent
        },
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        label = "BgFlash"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
            .background(animatedBackgroundBrush.value)
            .safeDrawingPadding()
    ) {
        // Step 1: Cinematic continuous moving sci-fi cyber matrix grid in the background
        GridBackgroundEffect()

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Upgraded Sci-Fi Header with integrated neon status bars
            HeaderBlock(
                gameState = gameState,
                onBack = {
                    viewModel.navigateToMenu()
                }
            )

            // Dynamic view routing with animated transitions
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (gameState) {
                    GameState.MENU -> MainMenuBlock(viewModel)
                    GameState.PLAYING -> PlayingBlock(viewModel)
                    GameState.GAMEOVER -> GameOverBlock(viewModel)
                    GameState.LEADERBOARD -> LeaderboardBlock(viewModel)
                }
            }
        }
    }
}

// Draw dynamic vector lines representing a sliding brain grid
@Composable
fun GridBackgroundEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_grid")
    
    // Smooth grid shift coordinate animation
    val gridYOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gridY"
    )

    val gridXOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 90f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gridX"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Subtle central gradient background ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyberPurple.copy(alpha = 0.15f), Color.Transparent),
                        radius = size.width * 0.9f
                    ),
                    center = center
                )
            }
    ) {
        val width = size.width
        val height = size.height
        val lineSpacing = 60.dp.toPx()
        val accentLight = 0.05f

        // 1. Draw horizontal flowing cyber wires
        var currentY = (gridYOffset % lineSpacing)
        while (currentY < height) {
            val progressFactor = 1f - (currentY / height)
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        CyberCyan.copy(alpha = accentLight * progressFactor),
                        CyberPurple.copy(alpha = accentLight * progressFactor * 1.5f),
                        CyberCyan.copy(alpha = accentLight * progressFactor)
                    )
                ),
                start = Offset(0f, currentY),
                end = Offset(width, currentY),
                strokeWidth = 1.2.dp.toPx()
            )
            currentY += lineSpacing
        }

        // 2. Draw vertical grid perspectives (angled slightly at corners for sci-fi look)
        var currentX = (gridXOffset % lineSpacing)
        while (currentX < width) {
            drawLine(
                color = CyberPurple.copy(alpha = accentLight * 0.7f),
                start = Offset(currentX, 0f),
                end = Offset(currentX + (currentX - width / 2) * 0.12f, height),
                strokeWidth = 1.dp.toPx()
            )
            currentX += lineSpacing
        }
    }
}

@Composable
fun HeaderBlock(gameState: GameState, onBack: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (gameState != GameState.MENU) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .testTag("back_button")
                        .size(46.dp)
                        .background(
                            brush = Brush.radialGradient(listOf(CardBackground, CyberDeepBlack)),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Menu",
                        tint = CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                // High-tech active token icon
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(GlassCardBackground, RoundedCornerShape(10.dp))
                        .drawBehind {
                            drawRect(
                                color = CyberCyan,
                                topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                                size = size.copy(width = 4.dp.toPx(), height = 4.dp.toPx())
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×2",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "BRAIN MULTIPLIER",
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 3.sp
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(6.dp)
                            .background(CyberGreen, CircleShape)
                    )
                    Text(
                        text = "STABLE NEURAL SYNC",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        letterSpacing = 1.sp
                    )
                }
            }

            // High-tech glowing clock/level battery display at top right
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(GlassCardBackground, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "System UI",
                    tint = CyberPurple,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (gameState == GameState.PLAYING) 45f else 0f)
                )
            }
        }
        
        // Cyber divider light ray
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            CyberCyan,
                            CyberPurple,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
fun MainMenuBlock(viewModel: GameViewModel) {
    val maxUnlocked by viewModel.maxUnlockedLevel.collectAsStateWithLifecycle()
    val startLevel by viewModel.startLevel.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    // continuous scaling transitions for center engine
    val infiniteTransition = rememberInfiniteTransition(label = "glow_ring")
    val engineScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "engineScale"
    )
    val spinRotate by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "engineSpin"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // High-tech Neuro Engine Core Visualizer
        Box(
            modifier = Modifier
                .size(170.dp)
                .scale(engineScale),
            contentAlignment = Alignment.Center
        ) {
            // Neon rotating bracket circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(CyberCyan, CyberPurple, CyberCyan)),
                    startAngle = spinRotate,
                    sweepAngle = 320f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx()),
                    alpha = 0.8f
                )
                
                // Outer subtle circle ticks
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.15f),
                    radius = size.minDimension / 2.0f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Surface(
                modifier = Modifier.size(118.dp),
                shape = CircleShape,
                color = GlassCardBackground,
                border = BorderStroke(1.5.dp, Brush.verticalGradient(listOf(CyberCyan, CyberPurple)))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "×2",
                            fontSize = 46.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = CyberCyan,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "CORE INIT",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberPurple,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // Modern Cyber HUD Rules Panel
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            border = BorderStroke(1.dp, Color(0xFF1E2644)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "▲ CRITICAL LOGS",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SlateText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "SYS: ACTIVE",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF1E2644), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                RuleItem(icon = Icons.Default.PlayArrow, title = "MATH OPERATOR", desc = "Start from 1, multiply correct state by 2 recursively")
                RuleItem(icon = Icons.Default.DateRange, title = "REACTION RANGE", desc = "Calculate & submit before the 5.00s cycle expires")
                RuleItem(icon = Icons.Default.Lock, title = "STAGE RESISTANCE", desc = "Every correct answer immediately unlocks a matching level")
                RuleItem(icon = Icons.Default.Star, title = "SCORE ACCELERATOR", desc = "Speed bonuses multiply based on quick solver ticks")
            }
        }

        // LEVEL UNLOCK PROGRESS SYSTEM (Highly visual cyberpunk slider)
        if (maxUnlocked > 1) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                border = BorderStroke(1.dp, CyberPurple.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "NEURAL GAP ACCESS",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = CyberPurple,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "MAX LEVEL: $maxUnlocked",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text(
                        text = "CHOSEN DECK LEVEL: $startLevel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Slider(
                        value = startLevel.toFloat(),
                        onValueChange = { viewModel.setStartLevel(it.roundToInt()) },
                        valueRange = 1f..maxUnlocked.toFloat(),
                        steps = if (maxUnlocked > 2) maxUnlocked - 2 else 0,
                        modifier = Modifier
                            .testTag("start_level_slider")
                            .fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = CyberCyan,
                            activeTrackColor = CyberCyan,
                            inactiveTrackColor = Color(0xFF1E2644),
                            activeTickColor = CyberCyan,
                            inactiveTickColor = Color(0xFF13172E)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "Seed Multiplier: 2^${startLevel - 1} = ${if (startLevel == 1) "1" else "2^${startLevel - 1}"}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SlateText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Play Button with breathing glow border
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.startGame()
            },
            modifier = Modifier
                .testTag("start_training_button")
                .fillMaxWidth()
                .height(60.dp)
                .drawBehind {
                    drawRoundRect(
                        color = CyberCyan.copy(alpha = 0.3f),
                        topLeft = Offset(-4.dp.toPx(), -4.dp.toPx()),
                        size = size.copy(width = size.width + 8.dp.toPx(), height = size.height + 8.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                },
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "ACCESS COGNITION GRID",
                fontSize = 17.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = CyberBackground,
                letterSpacing = 1.sp
            )
        }

        // Leaderboard Button
        OutlinedButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.navigateToLeaderboard()
            },
            modifier = Modifier
                .testTag("view_leaderboard_button")
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
            border = BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List, 
                contentDescription = null, 
                modifier = Modifier.size(20.dp), 
                tint = CyberCyan
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "NEURAL DATABASE (HALL)",
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun RuleItem(icon: ImageVector, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(24.dp)
                .background(CyberPurple.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(14.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(14.dp))
        
        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = SlateText,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun PlayingBlock(viewModel: GameViewModel) {
    val level by viewModel.currentLevel.collectAsStateWithLifecycle()
    val score by viewModel.score.collectAsStateWithLifecycle()
    val timeRemaining by viewModel.timeRemaining.collectAsStateWithLifecycle()
    val currentNumber by viewModel.currentNumber.collectAsStateWithLifecycle()
    val userInput by viewModel.userInput.collectAsStateWithLifecycle()

    // Dynamic warning color ticks
    val warningFactor = (1f - (timeRemaining / 5f)).coerceIn(0f, 1f)
    val animatedTimerColor by animateColorAsState(
        targetValue = when {
            timeRemaining > 3.0f -> CyberGreen
            timeRemaining > 1.5f -> CyberPurple
            else -> CyberRed
        },
        animationSpec = spring(),
        label = "TimerColorAnim"
    )

    val timerProgress = (timeRemaining / 5.0f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP SCORE & LEVEL SCORE BOARD WITH COGNITIVE DIAGNOSTIC LOOK
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Level Block
            Box(
                modifier = Modifier
                    .background(GlassCardBackground, RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, CyberPurple.copy(alpha = 0.4f)), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "NEURO LEVEL",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SlateText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = level.toString(),
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // Upgraded Circular Speed Timer Ring (Pulsates on time running out!)
            val scaleFactor = if (timeRemaining <= 1.5f) {
                val infiniteTick = rememberInfiniteTransition(label = "panic")
                infiniteTick.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.15f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(250, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "tickPulse"
                ).value
            } else 1.0f

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(76.dp)
                    .scale(scaleFactor)
            ) {
                CircularProgressIndicator(
                    progress = { timerProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = animatedTimerColor,
                    strokeWidth = 6.dp,
                    trackColor = Color(0xFF1A1F38),
                )
                // Outer circle glowing edge
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = animatedTimerColor.copy(alpha = 0.15f * warningFactor),
                        radius = size.minDimension / 1.7f,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.2f".format(timeRemaining),
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "SEC",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = animatedTimerColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Score Block
            Box(
                modifier = Modifier
                    .background(GlassCardBackground, RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TOTAL SYNC",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SlateText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = score.toString(),
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = CyberCyan
                    )
                }
            }
        }

        // PROBLEM CONTAINER (Beautiful Glass sci-fi frame with brackets!)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            border = BorderStroke(
                1.3.dp, 
                Brush.verticalGradient(listOf(CyberCyan.copy(alpha = 0.5f), CyberPurple.copy(alpha = 0.3f)))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // High-End Cyber aesthetic corners
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val frameLength = 16.dp.toPx()
                    val frameThickness = 2.dp.toPx()
                    // Top Left Bracket
                    drawLine(CyberCyan, Offset(0f, 0f), Offset(frameLength, 0f), frameThickness)
                    drawLine(CyberCyan, Offset(0f, 0f), Offset(0f, frameLength), frameThickness)
                    // Top Right Bracket
                    drawLine(CyberCyan, Offset(size.width, 0f), Offset(size.width - frameLength, 0f), frameThickness)
                    drawLine(CyberCyan, Offset(size.width, 0f), Offset(size.width, frameLength), frameThickness)
                    // Bottom Left Bracket
                    drawLine(CyberPurple, Offset(0f, size.height), Offset(frameLength, size.height), frameThickness)
                    drawLine(CyberPurple, Offset(0f, size.height), Offset(0f, size.height - frameLength), frameThickness)
                    // Bottom Right Bracket
                    drawLine(CyberPurple, Offset(size.width, size.height), Offset(size.width - frameLength, size.height), frameThickness)
                    drawLine(CyberPurple, Offset(size.width, size.height), Offset(size.width, size.height - frameLength), frameThickness)
                }

                // Cyber metadata texts in corners
                Text(
                    text = "[ SYS_NODE_X2_ALPHA ]",
                    color = CyberCyan.copy(alpha = 0.6f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 10.dp, start = 14.dp)
                )

                Text(
                    text = "MEM_ST: INFINITE",
                    color = CyberPurple.copy(alpha = 0.6f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 14.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "MULTIPLY WITH 2",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SlateText,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    
                    Spacer(modifier = Modifier.height(18.dp))

                    // Calculation value container (Angled background plate, dynamic scroll for infinity)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberDeepBlack.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                            .border(BorderStroke(1.dp, Color(0xFF1E2644)), RoundedCornerShape(8.dp))
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = currentNumber.toString(),
                                fontSize = 34.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "🔻",
                        fontSize = 20.sp,
                        color = CyberCyan,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // INPUT TERMINAL VIEW (Cyber neon input console box)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CyberDeepBlack),
                        border = BorderStroke(1.5.dp, animatedTimerColor.copy(alpha = 0.8f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp)
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (userInput.isEmpty()) {
                                Text(
                                    text = "TAP NEURAL CODE ABOVE",
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = SlateText.copy(alpha = 0.35f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            } else {
                                Text(
                                    text = userInput,
                                    modifier = Modifier.testTag("calculation_input_digit"),
                                    fontSize = 32.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                // flashing futuristic typing cursor bar
                                Box(
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .width(6.dp)
                                        .height(28.dp)
                                        .background(
                                            color = CyberCyan,
                                            shape = RoundedCornerShape(1.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // COGNITIVE KEYPAD
        CyberKeyboardBlock(viewModel)
    }
}

@Composable
fun CyberKeyboardBlock(viewModel: GameViewModel) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("⌫", "0", "✓")
    )
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val isAction = key == "⌫" || key == "✓"
                    val buttonBg = when (key) {
                        "✓" -> CyberGreen
                        "⌫" -> CyberRed.copy(alpha = 0.85f)
                        else -> CardBackground
                    }
                    val textColor = when (key) {
                        "✓" -> CyberDeepBlack
                        "⌫" -> Color.White
                        else -> CyberCyan
                    }

                    Box(
                        modifier = Modifier
                            .testTag("keypad_$key")
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(buttonBg)
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (isAction) Color.Transparent else Color(0xFF232A46)
                                ),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.handleInput(key)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            fontSize = 22.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverBlock(viewModel: GameViewModel) {
    val level by viewModel.currentLevel.collectAsStateWithLifecycle()
    val score by viewModel.score.collectAsStateWithLifecycle()
    val reason by viewModel.gameOverReason.collectAsStateWithLifecycle()
    val wrongAnswer by viewModel.lastWrongAnswer.collectAsStateWithLifecycle()
    val correctValue by viewModel.lastCorrectAnswer.collectAsStateWithLifecycle()
    val questionNum by viewModel.lastQuestion.collectAsStateWithLifecycle()
    val emailName by viewModel.playerName.collectAsStateWithLifecycle()

    var nameInput by remember { mutableStateOf(emailName) }
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Red flashing high-tech error icon
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(CyberRed.copy(alpha = 0.15f), CircleShape)
                .border(BorderStroke(2.dp, CyberRed), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = CyberRed,
                modifier = Modifier.size(36.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "NEURAL SYNC BREAKPOINT",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberRed,
                letterSpacing = 2.sp
            )
            
            Text(
                text = reason,
                fontSize = 28.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        // EXPLANATORY CYBER CONTEXT GRID FOR WRONG CALCULATIONS
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "NODE REPORT MATRIX",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = CyberRed,
                    letterSpacing = 1.sp
                )

                HorizontalDivider(color = Color(0xFF2C324D))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Unworked equation:", fontSize = 12.sp, color = SlateText, fontFamily = FontFamily.Monospace)
                    Text(text = "$questionNum × 2", fontSize = 13.sp, color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Your computation:", fontSize = 12.sp, color = SlateText, fontFamily = FontFamily.Monospace)
                    Text(text = wrongAnswer, fontSize = 13.sp, color = CyberRed, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Target alignment:", fontSize = 12.sp, color = SlateText, fontFamily = FontFamily.Monospace)
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Text(
                                text = correctValue,
                                fontSize = 13.sp,
                                color = CyberGreen,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // LEVEL UNLOCKED SUMMARY PANEL
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "FINAL LEVEL", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = SlateText)
                    Text(text = "Lvl $level", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CyberCyan, fontFamily = FontFamily.Monospace)
                }
                
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color(0xFF2C324D)))
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "FINAL SCORE", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = SlateText)
                    Text(text = "$score pts", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CyberPurple, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // EXQUISITE CYBER SAVE HIGHSCORE BLOCK
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "STORE HIGH-VALUE COGNITION RECORD",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        if (it.length <= 15) {
                            nameInput = it
                            viewModel.setPlayerName(it)
                        }
                    },
                    modifier = Modifier
                        .testTag("player_name_input")
                        .fillMaxWidth(),
                    placeholder = { Text("Profile Identifier Code", color = Color(0xFF4C567A)) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = Color(0xFF202741),
                        focusedContainerColor = CyberDeepBlack,
                        unfocusedContainerColor = CyberDeepBlack
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.setPlayerName(nameInput)
                        viewModel.saveCurrentScoreToLeaderboard()
                        viewModel.navigateToLeaderboard()
                    },
                    modifier = Modifier
                        .testTag("save_leaderboard_button")
                        .fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "REGISTER GRID DENSITIES",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CyberDeepBlack
                    )
                }
            }
        }

        // DECISION SYSTEM HUB
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.startGame()
                },
                modifier = Modifier
                    .testTag("play_again_button")
                    .weight(1f)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "REINITIALIZE",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.navigateToMenu()
                },
                modifier = Modifier
                    .testTag("home_button")
                    .weight(1f)
                    .height(52.dp),
                border = BorderStroke(1.3.dp, Color(0xFF4C567A)),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text(
                    text = "ABORT SYS",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LeaderboardBlock(viewModel: GameViewModel) {
    val scores by viewModel.leaderboardScores.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var secureClearClickCount by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🏆 NEURAL RECORD INTEGRATIONS 🏆",
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "GLOBAL LOCAL TIME RETRIEVALS",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = SlateText,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (scores.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFF161F38), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info, 
                                contentDescription = null, 
                                modifier = Modifier.size(28.dp), 
                                tint = SlateText
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Awaiting first synchronization.", 
                            color = SlateText, 
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Please complete a math wave!", 
                            color = CyberCyan, 
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .testTag("leaderboard_list")
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(scores) { index, item ->
                        val itemRank = index + 1
                        val medalColor = when (itemRank) {
                            1 -> Color(0xFFFFD700) 
                            2 -> Color(0xFFC5C9D6) 
                            3 -> Color(0xFFCD7F32) 
                            else -> CyberCyan.copy(alpha = 0.5f)
                        }

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = GlassCardBackground),
                            border = BorderStroke(
                                1.dp,
                                if (itemRank <= 3) medalColor else Color(0xFF232A46)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Futuristic holographic rank circle
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(medalColor.copy(alpha = 0.12f), CircleShape)
                                        .border(BorderStroke(1.5.dp, medalColor), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#$itemRank",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = medalColor
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                // Player Info
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.playerName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                        Text(
                                            text = "Final Limit: ${item.finalNumber}",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = SlateText
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Level & Score value block
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Lvl ${item.level}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "${item.scoreValue} pts",
                                        fontSize = 11.sp,
                                        color = CyberPurple,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // FOOTER MANAGEMENT SYSTEM
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.navigateToMenu()
                },
                modifier = Modifier
                    .testTag("leaderboard_back_to_menu")
                    .weight(1.2f)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "COGNITIVE CONTROL MENU",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberDeepBlack,
                    fontWeight = FontWeight.Bold
                )
            }

            // High intelligence clear sequence
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (secureClearClickCount < 2) {
                        secureClearClickCount++
                    } else {
                        viewModel.clearLeaderboard()
                        secureClearClickCount = 0
                    }
                },
                modifier = Modifier
                    .testTag("clear_leaderboard")
                    .weight(0.8f)
                    .height(52.dp),
                border = BorderStroke(1.dp, if (secureClearClickCount > 0) CyberRed else Color(0xFF4C567A)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (secureClearClickCount > 0) CyberRed else Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = when (secureClearClickCount) {
                        0 -> "PURGE DAT"
                        1 -> "SURE?"
                        else -> "PURGING..."
                    },
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
