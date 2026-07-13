package com.frostmind

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite

@Composable
fun QuizResultScreen(
    correct: Int,
    total: Int,
    dustReward: Int,
    xpReward: Int,
    onPlayAgain: () -> Unit,
    onBackToIsland: () -> Unit,
    modifier: Modifier = Modifier
) {
    val perfect = total > 0 && correct == total
    val tagline = when {
        perfect -> "MISTRZ LODU"
        correct >= (total + 1) / 2 -> "DOBRA ROBOTA"
        correct > 0 -> "MOŻE BYĆ LEPIEJ"
        else -> "SPRÓBUJ JESZCZE RAZ"
    }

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
            Spacer(modifier = Modifier.height(56.dp))

            Text(
                text = "WYNIK QUIZU",
                color = IceWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 6.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(110.dp))
                    .background(Color(0xFF1C2533).copy(alpha = 0.7f))
                    .border(2.dp, CrystalCyan.copy(alpha = 0.5f), RoundedCornerShape(110.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$correct / $total",
                        color = IceWhite,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tagline,
                        color = if (perfect) Color.Yellow else FrostBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RewardLine(label = "FROST DUST", value = "+$dustReward")
                RewardLine(label = "XP", value = "+$xpReward")
            }

            Spacer(modifier = Modifier.weight(1f))

            FrostButton(
                text = "ZAGRAJ PONOWNIE",
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            FrostButton(
                text = "POWRÓT",
                onClick = onBackToIsland,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RewardLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.3f))
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = IceWhite.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = CrystalCyan,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
