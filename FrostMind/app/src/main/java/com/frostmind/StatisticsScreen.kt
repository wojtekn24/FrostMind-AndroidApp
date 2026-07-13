package com.frostmind

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import com.frostmind.ui.theme.FrostMindTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StatisticsScreen(
    dailyStreak: Int = 0,
    completedAchievementIds: List<String> = emptyList(),
    claimedAchievementIds: List<String> = emptyList(),
    totalCrystalsGrown: Int = 0,
    totalQuizzesCompleted: Int = 0,
    sculptureCount: Int = 0,
    totalDustEarned: Int = 0,
    currentLevel: Int = 1,
    globalSessionHistory: List<SessionRecord> = emptyList(),
    onClaimReward: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onNavClick: (Int) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = IceWhite
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "FROST STATS",
                    color = IceWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(48.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Daily Streak Card
                item {
                    StreakCard(streakValue = dailyStreak)
                }

                // Heatmap Section
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(DeepNavy.copy(alpha = 0.5f))
                            .border(1.dp, FrostBlue.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        val currentMonthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date()).uppercase()
                        Text(
                            text = "ACTIVITY: $currentMonthName",
                            color = IceWhite.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        FrostHeatmap(sessionHistory = globalSessionHistory)
                    }
                }

                // Hourly Activity Section
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(DeepNavy.copy(alpha = 0.5f))
                            .border(1.dp, FrostBlue.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "PEAK FOCUS HOURS",
                            color = IceWhite.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        PeakHoursChart(sessionHistory = globalSessionHistory)
                        
                        Text(
                            text = "← SWIPE TO EXPLORE ALL HOURS →",
                            color = IceWhite.copy(alpha = 0.2f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Achievements Section
                item {
                    Text(
                        text = "FROST ACHIEVEMENTS",
                        color = IceWhite.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(achievementList) { achievement ->
                    val userValue = when (achievement.requirementType) {
                        "STREAK" -> dailyStreak
                        "TOPIC_COUNT" -> totalCrystalsGrown
                        "QUIZ_COUNT" -> totalQuizzesCompleted
                        "DUST_TOTAL" -> totalDustEarned
                        "LEVEL", "RANK" -> currentLevel
                        "SCULPTURE_COUNT" -> sculptureCount
                        else -> 0
                    }
                    
                    AchievementRow(
                        achievement = achievement,
                        userValue = userValue,
                        isMet = completedAchievementIds.contains(achievement.id),
                        isClaimed = claimedAchievementIds.contains(achievement.id),
                        onClaimReward = { onClaimReward(achievement.id) }
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            BottomNavBar(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                onIconClick = onNavClick
            )
        }
    }
}

@Composable
fun AchievementRow(
    achievement: Achievement, 
    userValue: Int, 
    isMet: Boolean, 
    isClaimed: Boolean,
    onClaimReward: () -> Unit
) {
    val progress = (userValue.toFloat() / achievement.requirementValue.toFloat()).coerceIn(0f, 1f)
    val isImpossible = achievement.difficulty == Difficulty.IMPOSSIBLE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                when {
                    isImpossible -> Color.Black.copy(alpha = 0.95f)
                    isClaimed -> Color(0xFF1E293B).copy(alpha = 0.8f) 
                    isMet -> Color(0xFF1E293B).copy(alpha = 0.5f)
                    else -> Color(0xFF1C2533).copy(alpha = 0.4f)
                }
            )
            .border(
                width = 1.dp,
                color = when {
                    isImpossible && !isClaimed -> Color.White.copy(alpha = 0.2f)
                    isClaimed -> achievement.difficulty.color.copy(alpha = 0.2f)
                    isMet -> achievement.difficulty.color.copy(alpha = 0.8f)
                    else -> Color.White.copy(alpha = 0.05f)
                },
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isImpossible) Color.White.copy(alpha = 0.1f) else achievement.difficulty.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = achievement.difficulty.name.take(1),
                    color = if (isImpossible) Color.White else achievement.difficulty.color,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = achievement.title,
                    color = if (isClaimed) IceWhite.copy(alpha = 0.5f) else IceWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = achievement.description,
                    color = IceWhite.copy(alpha = 0.4f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = achievement.difficulty.name,
                    color = if (isImpossible) Color.White else achievement.difficulty.color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "+${achievement.dustReward} DUST",
                    color = CrystalCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "+${achievement.xpReward} XP",
                    color = Color.Yellow.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        // Progress Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            FrostProgressBar(
                progress = progress,
                modifier = Modifier.weight(1f).height(10.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$userValue/${achievement.requirementValue}",
                color = if (isMet) achievement.difficulty.color else IceWhite.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (isMet || isClaimed) {
            Spacer(modifier = Modifier.height(12.dp))
            if (isClaimed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CLAIMED",
                        color = IceWhite.copy(alpha = 0.3f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onClaimReward,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isImpossible) Color.White else achievement.difficulty.color
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "CLAIM REWARD",
                        color = if (isImpossible) Color.Black else DeepNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun StreakCard(streakValue: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(DeepNavy.copy(alpha = 0.5f))
            .border(1.dp, FrostBlue.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = streakValue.toString(),
                color = CrystalCyan,
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "DAY STREAK",
                color = IceWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 4.sp
            )
        }
    }
}

@Composable
fun PeakHoursChart(sessionHistory: List<SessionRecord>) {
    val hourlyActivity = IntArray(24) { 0 }
    sessionHistory.forEach { record ->
        val hour = record.time.split(":").firstOrNull()?.toIntOrNull() ?: 0
        if (hour in 0..23) {
            hourlyActivity[hour]++
        }
    }

    val maxActivity = hourlyActivity.maxOrNull()?.coerceAtLeast(1) ?: 1
    val peakHour = hourlyActivity.indices.maxByOrNull { hourlyActivity[it] } ?: 12
    
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val itemWidthPx = with(density) { (32 + 16).dp.toPx() }

    LaunchedEffect(peakHour) {
        val scrollPosition = (peakHour * itemWidthPx).toInt()
        scrollState.animateScrollTo(scrollPosition)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        for (hour in 0..23) {
            val count = hourlyActivity[hour]
            val heightFactor = count.toFloat() / maxActivity.toFloat()
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.width(32.dp)
            ) {
                if (count > 0) {
                    Text(
                        text = count.toString(),
                        color = CrystalCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .height((120 * heightFactor).dp.coerceAtLeast(4.dp))
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            if (count > 0) CrystalCyan.copy(alpha = 0.4f + (0.6f * heightFactor))
                            else Color.White.copy(alpha = 0.05f)
                        )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "%02d".format(hour),
                    color = if (count > 0) IceWhite else IceWhite.copy(alpha = 0.3f),
                    fontSize = 10.sp,
                    fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun FrostHeatmap(sessionHistory: List<SessionRecord>) {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) 
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val offset = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2
    val currentMonthYear = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    
    val sessionCountMap = sessionHistory
        .filter { it.date.startsWith(currentMonthYear) }
        .groupBy { it.date }
        .mapValues { it.value.size }

    val columns = 7
    val rows = 6 

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val daysOfWeek = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    color = IceWhite.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (c in 0 until columns) {
                        val dayOfMonth = r * columns + c - offset + 1
                        
                        if (dayOfMonth in 1..daysInMonth) {
                            val dateString = "$currentMonthYear-${"%02d".format(dayOfMonth)}"
                            val sessions = sessionCountMap[dateString] ?: 0
                            
                            val color = when {
                                sessions == 0 -> Color.White.copy(alpha = 0.1f)
                                sessions >= 5 -> Color(0xFF0369A1) 
                                sessions >= 3 -> Color(0xFF0EA5E9) 
                                else -> Color(0xFFBAE6FD)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(color)
                                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                            )
                        } else {
                            Box(modifier = Modifier.size(36.dp))
                        }
                    }
                }
                if ((r + 1) * columns - offset >= daysInMonth) break
            }
        }
    }
}

@Preview
@Composable
fun StatisticsScreenPreview() {
    FrostMindTheme {
        StatisticsScreen()
    }
}
