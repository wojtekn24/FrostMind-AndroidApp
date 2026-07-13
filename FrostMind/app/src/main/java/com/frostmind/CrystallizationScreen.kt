package com.frostmind

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import kotlinx.coroutines.delay

@Composable
fun CrystallizationScreen(
    islandTitle: String = "TOPIC",
    crystalType: CrystalType = CrystalType.DEFAULT,
    currentProgress: Float = 0f,
    onSessionComplete: (Int) -> Unit = {},
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sessionOptions = listOf(10, 25, 45, 60)
    val recoveryOptions = listOf(3, 5, 10, 15)

    var selectedSessionMinutes by remember { mutableIntStateOf(25) }
    var selectedRecoveryMinutes by remember { mutableIntStateOf(5) }

    val sessionDuration = selectedSessionMinutes * 60
    val breakDuration = selectedRecoveryMinutes * 60

    var timeLeft by remember { mutableIntStateOf(sessionDuration) }
    var isRunning by remember { mutableStateOf(false) }
    var isBreakMode by remember { mutableStateOf(false) }
    
    // Local progress to prevent flicker during parent state updates
    var localBaseProgress by remember { mutableFloatStateOf(currentProgress) }
    
    // Dialog states
    var showExitDialog by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    // Intercept back press
    BackHandler {
        if (isRunning || isBreakMode || timeLeft < sessionDuration) {
            showExitDialog = true
        } else {
            onBackClick()
        }
    }

    LaunchedEffect(sessionDuration) {
        if (!isRunning && !isBreakMode) {
            timeLeft = sessionDuration
        }
    }

    // Progress within the current session
    val currentSessionMax = if (isBreakMode) breakDuration else sessionDuration
    val sessionProgress = (currentSessionMax - timeLeft).toFloat() / currentSessionMax.toFloat()
    
    // Total crystal progress: base + what's earned in current study session (20% max)
    val totalProgress = if (isBreakMode) {
        localBaseProgress
    } else {
        (localBaseProgress + (sessionProgress * 0.2f)).coerceAtMost(1.0f)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = totalProgress,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "crystalGrowth"
    )

    LaunchedEffect(isRunning, isBreakMode) {
        if (isRunning) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            isRunning = false
            
            if (!isBreakMode) {
                // Study Session finished!
                localBaseProgress = (localBaseProgress + 0.2f).coerceAtMost(1.0f)
                showCompletionDialog = true
            } else {
                // Break finished!
                isBreakMode = false
                timeLeft = sessionDuration
            }
        }
    }

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val timeString = "%02d:%02d".format(minutes, seconds)

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (isRunning || isBreakMode || timeLeft < sessionDuration) {
                        showExitDialog = true
                    } else {
                        onBackClick()
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = IceWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                FrostProgressBar(
                    progress = animatedProgress,
                    modifier = Modifier
                        .width(180.dp)
                        .height(14.dp)
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Box(modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = if (isBreakMode) "RECOVERY" else "CRYSTALLIZING",
                color = if (isBreakMode) CrystalCyan else FrostBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = timeString,
                color = IceWhite,
                fontSize = 84.sp,
                fontWeight = FontWeight.ExtraLight,
                letterSpacing = 4.sp
            )

            if (!isRunning && !isBreakMode && timeLeft == sessionDuration) {
                DurationSelector(
                    title = "FROST MIND",
                    options = sessionOptions,
                    selected = selectedSessionMinutes,
                    suffix = "MIN",
                    onSelected = { selectedSessionMinutes = it },
                    modifier = Modifier.padding(top = 8.dp)
                )
                DurationSelector(
                    title = "RECOVERY",
                    options = recoveryOptions,
                    selected = selectedRecoveryMinutes,
                    suffix = "MIN",
                    onSelected = { selectedRecoveryMinutes = it },
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Growing Crystal
            CrystalComponent(
                modifier = Modifier.size(410.dp),
                growthProgress = animatedProgress,
                showPlatform = false,
                type = crystalType
            )

            Spacer(modifier = Modifier.weight(1f))

            FrostButton(
                text = when {
                    isRunning -> "PAUSE"
                    isBreakMode -> "START BREAK"
                    else -> "START SESSION"
                },
                onClick = { isRunning = !isRunning },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(64.dp)
            )
        }

        // --- Dialogs ---

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                containerColor = DeepNavy,
                title = { Text("ABANDON SESSION?", color = IceWhite, fontWeight = FontWeight.Bold) },
                text = { 
                    Text(
                        "You haven't completed your session yet. If you leave now, your current session progress will be lost.",
                        color = IceWhite.copy(alpha = 0.7f)
                    ) 
                },
                confirmButton = {
                    TextButton(onClick = onBackClick) {
                        Text("LEAVE", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("STAY", color = CrystalCyan)
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }

        if (showCompletionDialog) {
            AlertDialog(
                onDismissRequest = { /* Prevent dismiss without confirm */ },
                containerColor = DeepNavy,
                title = { 
                    Text(
                        "CONGRATULATIONS!", 
                        color = CrystalCyan, 
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) 
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("You finished your study session for:", color = IceWhite.copy(alpha = 0.7f), fontSize = 14.sp)
                        Text(islandTitle, color = IceWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Growth: +20%", color = FrostBlue, fontWeight = FontWeight.Medium)
                        Text("Reward: +50 Frost Dust & +25 XP", color = Color.Yellow.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showCompletionDialog = false
                            onSessionComplete(selectedSessionMinutes) // Trigger DB save and rewards
                            isBreakMode = true
                            timeLeft = breakDuration
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrystalCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    ) {
                        Text("CONFIRM", color = DeepNavy, fontWeight = FontWeight.Bold)
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}


@Composable
private fun DurationSelector(
    title: String,
    options: List<Int>,
    selected: Int,
    suffix: String,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = IceWhite.copy(alpha = 0.55f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { value ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            if (isSelected) CrystalCyan.copy(alpha = 0.24f)
                            else Color.White.copy(alpha = 0.045f)
                        )
                        .border(
                            1.dp,
                            if (isSelected) CrystalCyan.copy(alpha = 0.75f)
                            else IceWhite.copy(alpha = 0.12f),
                            RoundedCornerShape(50.dp)
                        )
                        .clickable { onSelected(value) }
                        .padding(horizontal = 13.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$value $suffix",
                        color = if (isSelected) IceWhite else IceWhite.copy(alpha = 0.62f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
