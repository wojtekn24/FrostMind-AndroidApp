package com.frostmind

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.frostmind.ui.theme.FrostMindTheme
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.DeepNavy
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun CollectionScreen(
    onNavClick: (Int) -> Unit = {},
    customIslands: List<IslandInfo> = emptyList(),
    modifier: Modifier = Modifier
) {
    var selectedIslandForDetails by remember { mutableStateOf<IslandInfo?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))
            
            Text(
                text = "CRYSTAL GALLERY",
                color = IceWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 6.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(customIslands) { island ->
                    CrystalCollectionItem(
                        island = island,
                        onClick = {
                            if (island.growthProgress >= 1.0f) {
                                selectedIslandForDetails = island
                            }
                        }
                    )
                }
            }

            BottomNavBar(
                modifier = Modifier.fillMaxWidth(),
                onIconClick = onNavClick
            )
            Spacer(modifier = Modifier.height(32.dp))
        }

        selectedIslandForDetails?.let { island ->
            CrystalDetailsDialog(
                island = island,
                onDismiss = { selectedIslandForDetails = null }
            )
        }
    }
}

@Composable
fun CrystalCollectionItem(
    island: IslandInfo,
    onClick: () -> Unit
) {
    val isCompleted = island.growthProgress >= 1.0f
    
    val borderBrush = if (isCompleted) {
        Brush.linearGradient(listOf(island.rarity.color, CrystalCyan, island.rarity.color))
    } else {
        Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    }

    val backgroundAlpha = if (isCompleted) 0.8f else 0.6f

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C2533).copy(alpha = backgroundAlpha))
            .then(
                if (isCompleted) Modifier.border(2.dp, borderBrush, RoundedCornerShape(16.dp))
                else Modifier.border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            )
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            CrystalComponent(
                modifier = Modifier.size(120.dp),
                growthProgress = island.growthProgress,
                showPlatform = true,
                type = island.crystalType
            )
            
            // Rarity dot
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(island.rarity.color)
                    .border(1.dp, Color.Black.copy(alpha = 0.3f), CircleShape)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = island.title,
            color = IceWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = island.rarity.displayName,
            color = island.rarity.color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        
        if (isCompleted) {
            Text(
                text = "COMPLETED",
                color = CrystalCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        } else {
            Text(
                text = "${(island.growthProgress * 100).toInt()}% GROWN",
                color = Color(0xFF4FACFE),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun CrystalDetailsDialog(
    island: IslandInfo,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(DeepNavy)
                .border(2.dp, island.rarity.color.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            // Close button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 12.dp, y = (-12).dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = IceWhite.copy(alpha = 0.5f)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = island.title,
                    color = IceWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = island.rarity.displayName,
                    color = island.rarity.color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                CrystalComponent(
                    modifier = Modifier.size(160.dp),
                    growthProgress = 1.0f,
                    showPlatform = true,
                    type = island.crystalType
                )

                Spacer(modifier = Modifier.height(32.dp))

                DetailRow(label = "RARITY", value = island.rarity.displayName, valueColor = island.rarity.color)
                DetailRow(label = "START", value = "${island.startDate} ${island.startTime}")
                DetailRow(label = "COMPLETED", value = "${island.completionDate} ${island.completionTime}")
                
                val duration = calculateDetailedDuration(
                    island.startDate, island.startTime, 
                    island.completionDate, island.completionTime
                )
                DetailRow(label = "TOTAL TIME", value = duration)

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "This ${island.rarity.displayName.lowercase()} sculpture stands as a testament to your focus and determination.",
                    color = IceWhite.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, valueColor: Color = IceWhite) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = FrostBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End
        )
    }
}

fun calculateDetailedDuration(startDate: String, startTime: String, endDate: String, endTime: String): String {
    if (startDate.isEmpty() || startTime.isEmpty() || endDate.isEmpty() || endTime.isEmpty()) return "Unknown"
    
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return try {
        val start = sdf.parse("$startDate $startTime")
        val end = sdf.parse("$endDate $endTime")
        
        if (start != null && end != null) {
            val diffInMillies = end.time - start.time
            val days = TimeUnit.MILLISECONDS.toDays(diffInMillies)
            val hours = TimeUnit.MILLISECONDS.toHours(diffInMillies) % 24
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillies) % 60
            
            buildString {
                if (days > 0) append("${days}d ")
                if (hours > 0) append("${hours}h ")
                append("${minutes}m")
            }
        } else "Unknown"
    } catch (e: Exception) {
        "Unknown"
    }
}

@Preview
@Composable
fun CollectionScreenPreview() {
    FrostMindTheme {
        CollectionScreen()
    }
}
