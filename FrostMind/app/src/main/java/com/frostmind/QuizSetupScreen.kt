package com.frostmind

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
fun QuizSetupScreen(
    island: IslandInfo,
    hasCachedQuiz: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onStartCached: () -> Unit,
    onGenerateNew: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = IceWhite
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "QUIZ",
                    color = IceWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 6.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1C2533).copy(alpha = 0.7f))
                    .border(1.dp, CrystalCyan.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = island.title,
                        color = IceWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    if (island.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = island.description,
                            color = IceWhite.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (hasCachedQuiz) {
                Text(
                    text = "MASZ ZAPISANY QUIZ Z POPRZEDNIEJ SESJI",
                    color = CrystalCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = "Wygeneruj quiz na podstawie tytułu i opisu wyspy",
                    color = FrostBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isLoading) {
                CircularProgressIndicator(
                    color = CrystalCyan,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "GENEROWANIE PYTAŃ…",
                    color = IceWhite.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    letterSpacing = 2.sp
                )
            } else {
                if (hasCachedQuiz) {
                    FrostButton(
                        text = "ROZPOCZNIJ QUIZ",
                        onClick = onStartCached,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                FrostButton(
                    text = if (hasCachedQuiz) "WYGENERUJ NOWY QUIZ" else "WYGENERUJ QUIZ",
                    onClick = onGenerateNew,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (hasCachedQuiz) 56.dp else 64.dp)
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage,
                    color = Color(0xFFE57373),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
