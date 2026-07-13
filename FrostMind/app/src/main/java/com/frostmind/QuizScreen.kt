package com.frostmind

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import kotlinx.coroutines.delay

private val CorrectGreen = Color(0xFF4CAF87)
private val WrongRed = Color(0xFFE57373)

@Composable
fun QuizScreen(
    questions: List<QuizQuestion>,
    onFinished: (correctCount: Int) -> Unit,
    onAbort: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (questions.isEmpty()) {
        LaunchedEffect(Unit) { onAbort() }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableStateOf(false) }

    BackHandler { onAbort() }

    LaunchedEffect(selectedIndex) {
        val picked = selectedIndex ?: return@LaunchedEffect
        val question = questions[currentIndex]
        if (picked == question.correctIndex) correctCount++
        delay(1200)
        if (currentIndex >= questions.lastIndex) {
            onFinished(correctCount)
        } else {
            currentIndex++
            selectedIndex = null
            locked = false
        }
    }

    val current = questions[currentIndex]
    val progress = (currentIndex + 1f) / questions.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onAbort) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = IceWhite
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "PYTANIE ${currentIndex + 1}/${questions.size}",
                    color = IceWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            FrostProgressBar(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(10.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1C2533).copy(alpha = 0.85f))
                    .border(1.dp, CrystalCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = current.question,
                    color = IceWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 24.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            current.options.forEachIndexed { index, option ->
                AnswerOption(
                    label = option,
                    index = index,
                    selectedIndex = selectedIndex,
                    correctIndex = current.correctIndex,
                    locked = locked,
                    onClick = {
                        if (!locked) {
                            locked = true
                            selectedIndex = index
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AnswerOption(
    label: String,
    index: Int,
    selectedIndex: Int?,
    correctIndex: Int,
    locked: Boolean,
    onClick: () -> Unit
) {
    val borderColor: Color
    val tintBg: Color
    if (locked && selectedIndex != null) {
        when {
            index == correctIndex -> {
                borderColor = CorrectGreen
                tintBg = CorrectGreen.copy(alpha = 0.18f)
            }
            index == selectedIndex -> {
                borderColor = WrongRed
                tintBg = WrongRed.copy(alpha = 0.18f)
            }
            else -> {
                borderColor = Color.White.copy(alpha = 0.08f)
                tintBg = Color.Black.copy(alpha = 0.25f)
            }
        }
    } else {
        borderColor = FrostBlue.copy(alpha = 0.4f)
        tintBg = Color.Black.copy(alpha = 0.3f)
    }
    val letter = listOf("A", "B", "C", "D").getOrElse(index) { "?" }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tintBg)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = !locked, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = letter,
            color = CrystalCyan,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = label,
            color = IceWhite,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
