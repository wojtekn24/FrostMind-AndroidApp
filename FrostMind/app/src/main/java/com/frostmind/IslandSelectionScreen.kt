package com.frostmind

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.FrostMindTheme
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.CrystalCyan
import kotlin.math.absoluteValue
import com.frostmind.ui.theme.DeepNavy

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IslandSelectionScreen(
    onIslandSelected: (String) -> Unit = {},
    onNavClick: (Int) -> Unit = {},
    onAddClick: () -> Unit = {},
    onQuiz: (String) -> Unit = {},
    customIslands: List<IslandInfo> = emptyList(),
    modifier: Modifier = Modifier
) {
    // 2x2 grid per page
    val itemsPerPage = 4
    val totalItems = customIslands.size + 1
    val pageCount = (totalItems + itemsPerPage - 1) / itemsPerPage
    val pagerState = rememberPagerState(pageCount = { pageCount })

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
                text = "SELECT CRYSTAL",
                color = IceWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 6.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 16.dp
            ) { page ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val pageOffset = (
                                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            ).absoluteValue

                            alpha = lerp(
                                start = 0.5f,
                                stop = 1f,
                                fraction = 1f - pageOffset.coerceIn(0f, 1f)
                            )

                            scaleX = lerp(
                                start = 0.95f,
                                stop = 1f,
                                fraction = 1f - pageOffset.coerceIn(0f, 1f)
                            )
                            scaleY = lerp(
                                start = 0.95f,
                                stop = 1f,
                                fraction = 1f - pageOffset.coerceIn(0f, 1f)
                            )
                        },
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val startIndex = page * itemsPerPage

                    for (row in 0 until 2) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            for (col in 0 until 2) {
                                val itemIndex = startIndex + row * 2 + col
                                if (itemIndex < totalItems) {
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        if (itemIndex < customIslands.size) {
                                            IslandGridItem(
                                                island = customIslands[itemIndex],
                                                onExplore = { onIslandSelected(customIslands[itemIndex].id) },
                                                onQuiz = { onQuiz(customIslands[itemIndex].id) }
                                            )
                                        } else {
                                            NewJourneyGridItem(onClick = onAddClick)
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            BottomNavBar(
                modifier = Modifier.fillMaxWidth(),
                onIconClick = onNavClick
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun IslandGridItem(
    island: IslandInfo,
    onExplore: () -> Unit,
    onQuiz: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = island.title,
            color = IceWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            textAlign = TextAlign.Center
        )

        Text(
            text = island.rarity.displayName,
            color = island.rarity.color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            MiniIslandPreview(
                island = island,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        FrostProgressBar(
            progress = island.growthProgress,
            modifier = Modifier.fillMaxWidth().height(8.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GridButton(
                text = "EXPLORE",
                containerColor = CrystalCyan,
                contentColor = DeepNavy,
                onClick = onExplore,
                modifier = Modifier.weight(1f)
            )
            GridButton(
                text = "QUIZ",
                containerColor = FrostBlue,
                contentColor = Color.White,
                onClick = onQuiz,
                modifier = Modifier.weight(1f)
            )
        }
    }
}


@Composable
fun MiniIslandPreview(
    island: IslandInfo,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.64f)

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        island.rarity.color.copy(alpha = 0.28f),
                        CrystalCyan.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = w * 0.55f
                ),
                topLeft = Offset(w * 0.08f, h * 0.45f),
                size = Size(w * 0.84f, h * 0.42f)
            )

            val base = Path().apply {
                moveTo(w * 0.14f, h * 0.62f)
                lineTo(w * 0.27f, h * 0.49f)
                lineTo(w * 0.58f, h * 0.42f)
                lineTo(w * 0.86f, h * 0.56f)
                lineTo(w * 0.74f, h * 0.78f)
                lineTo(w * 0.43f, h * 0.86f)
                lineTo(w * 0.18f, h * 0.75f)
                close()
            }
            drawPath(
                path = base,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFBDEFFF).copy(alpha = 0.75f), Color(0xFF24435D), Color(0xFF0A1320))
                )
            )
            // Removed decorative diagonal strokes from the small selection card.
            // They looked like a random stick next to the crystal on emulator previews.
        }

        CrystalComponent(
            modifier = Modifier
                .fillMaxSize(0.78f)
                .graphicsLayer { translationY = -4.dp.toPx() },
            growthProgress = island.growthProgress,
            showPlatform = false,
            type = island.crystalType
        )
    }
}

@Composable
fun NewJourneyGridItem(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(FrostBlue.copy(alpha = 0.05f))
            .border(2.dp, CrystalCyan.copy(alpha = 0.2f), RoundedCornerShape(28.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = CrystalCyan,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "NEW JOURNEY",
                color = IceWhite.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun GridButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}