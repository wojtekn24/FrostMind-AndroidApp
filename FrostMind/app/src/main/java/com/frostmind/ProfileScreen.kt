package com.frostmind

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import com.frostmind.ui.theme.FrostMindTheme

@Composable
fun ProfileScreen(
    userName: String = "FROST SEEKER",
    frostDust: Int = 0,
    dailyStreak: Int = 0,
    currentLevel: Int = 1,
    currentXp: Int = 0,
    currentRank: String = "Snowflake",
    selectedAvatarId: String = DEFAULT_AVATAR_ID,
    onBackClick: () -> Unit = {},
    onAvatarSelected: (String) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onGardenClick: () -> Unit = {},
    onRankingClick: () -> Unit = {},
    onTestNotificationClick: () -> Unit = {},
    onNavClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showRanksDialog by remember { mutableStateOf(false) }
    var showAvatarDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = { onBackClick() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = IceWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Profile Avatar
            AvatarDisplay(
                avatarId = selectedAvatarId,
                modifier = Modifier
                    .size(108.dp)
                    .clickable { showAvatarDialog = true },
                imageSize = 94.dp,
                borderColor = FrostBlue
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "CHANGE AVATAR",
                color = CrystalCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.clickable { showAvatarDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = userName,
                color = IceWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Level and XP Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LEVEL $currentLevel",
                        color = CrystalCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "$currentXp / 1000 XP",
                        color = IceWhite.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                // XP Progress Bar
                FrostProgressBar(
                    progress = currentXp.toFloat() / 1000f,
                    modifier = Modifier.fillMaxWidth().height(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Global Ranking Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF334155))
                        )
                    )
                    .border(1.dp, FrostBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable { onRankingClick() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = null,
                    tint = FrostBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "GLOBAL RANKING",
                    color = IceWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Frozen Garden Entry Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0F172A), DeepNavy)
                        )
                    )
                    .border(1.dp, CrystalCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable { onGardenClick() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = CrystalCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "FROZEN GARDEN",
                    color = IceWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats
            ProfileStatItem(label = "FROST DUST", value = String.format("%, d", frostDust))
            Spacer(modifier = Modifier.height(12.dp))
            
            // Rank with Info Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C2533).copy(alpha = 0.7f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RANK",
                    color = IceWhite.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentRank.uppercase(),
                        color = FrostBlue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(onClick = { showRanksDialog = true }, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Rank info",
                            tint = CrystalCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logout Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFB71C1C).copy(alpha = 0.2f))
                    .border(1.dp, Color(0xFFB71C1C).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable { onLogoutClick() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = Color(0xFFEF5350),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LOGOUT",
                    color = Color(0xFFEF5350),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Streak Section at the bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "DAILY STREAK: $dailyStreak DAYS",
                    color = IceWhite.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                IceStreakBar(progress = (dailyStreak.toFloat() / 30f).coerceIn(0f, 1f))
            }
            
            BottomNavBar(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                onIconClick = onNavClick
            )
        }

        if (showAvatarDialog) {
            AvatarSelectionDialog(
                selectedAvatarId = selectedAvatarId,
                onSelect = { avatarId ->
                    onAvatarSelected(avatarId)
                    showAvatarDialog = false
                },
                onDismiss = { showAvatarDialog = false }
            )
        }

        if (showRanksDialog) {
            RanksInfoDialog(onDismiss = { showRanksDialog = false })
        }
    }
}

@Composable
fun RanksInfoDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .clip(RoundedCornerShape(28.dp))
                .background(DeepNavy)
                .border(1.dp, CrystalCyan.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-12).dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = IceWhite.copy(alpha = 0.5f))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "FROST RANKS",
                    color = IceWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(rankList) { rank ->
                        RankDetailItem(rank)
                    }
                }
            }
        }
    }
}

@Composable
fun RankDetailItem(rank: RankInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rank.name.uppercase(),
                color = CrystalCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "LVL ${rank.levelRange}",
                color = FrostBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = rank.description,
            color = IceWhite.copy(alpha = 0.7f),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun IceStreakBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFE0F2FE),
                            FrostBlue,
                            CrystalCyan
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    if (w > 0) {
                        repeat(6) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.3f),
                                start = Offset(w * (0.15f * it), 0f),
                                end = Offset(w * (0.15f * it + 0.1f), h),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        val shardPath = Path().apply {
                            moveTo(w * 0.1f, h * 0.2f)
                            lineTo(w * 0.15f, h * 0.5f)
                            lineTo(w * 0.12f, h * 0.8f)
                            close()
                        }
                        drawPath(shardPath, Color.White.copy(alpha = 0.2f))
                        val shardPath2 = Path().apply {
                            moveTo(w * 0.6f, h * 0.1f)
                            lineTo(w * 0.65f, h * 0.4f)
                            lineTo(w * 0.58f, h * 0.3f)
                            close()
                        }
                        drawPath(shardPath2, Color.White.copy(alpha = 0.2f))
                    }
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.15f),
                        0.4f to Color.Transparent
                    )
                )
        )
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1C2533).copy(alpha = 0.7f))
            .padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = IceWhite.copy(alpha = 0.7f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            color = FrostBlue,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
private fun AvatarSelectionDialog(
    selectedAvatarId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DeepNavy.copy(alpha = 0.98f),
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CHOOSE AVATAR",
                    color = IceWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(18.dp))

                val topRow = avatarOptions.take(3)
                val bottomRow = avatarOptions.drop(3)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    topRow.forEach { avatar ->
                        AvatarOptionItem(avatar = avatar, selected = selectedAvatarId == avatar.id) {
                            onSelect(avatar.id)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    bottomRow.forEach { avatar ->
                        AvatarOptionItem(avatar = avatar, selected = selectedAvatarId == avatar.id) {
                            onSelect(avatar.id)
                        }
                    }
                    repeat((3 - bottomRow.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.size(86.dp))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                TextButton(onClick = onDismiss) {
                    Text("CLOSE", color = CrystalCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AvatarOptionItem(
    avatar: AvatarOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AvatarDisplay(
            avatarId = avatar.id,
            modifier = Modifier
                .size(78.dp)
                .clickable(onClick = onClick),
            imageSize = 66.dp,
            borderColor = if (selected) CrystalCyan else Color.White.copy(alpha = 0.12f),
            backgroundColor = Color.White.copy(alpha = 0.05f),
            showBorder = true
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = avatar.label.uppercase(),
            color = if (selected) CrystalCyan else IceWhite.copy(alpha = 0.8f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview
@Composable
fun ProfileScreenPreview() {
    FrostMindTheme {
        ProfileScreen(frostDust = 1250)
    }
}
