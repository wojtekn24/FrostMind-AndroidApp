package com.frostmind

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CreateIslandScreen(
    availableCrystals: List<IslandInfo>,
    onCreateClick: (String, String, String, CrystalType) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    
    val sortedCrystals = remember(availableCrystals) {
        availableCrystals.sortedByDescending { it.rarity.ordinal }
    }
    
    var selectedIslandId by remember { 
        mutableStateOf(sortedCrystals.firstOrNull()?.id) 
    }

    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    // 3x3 Grid Pager Setup (9 items per page)
    val columns = 3
    val rows = 3
    val itemsPerPage = columns * rows
    val pageCount = if (sortedCrystals.isEmpty()) 1 else (sortedCrystals.size + itemsPerPage - 1) / itemsPerPage
    val pagerState = rememberPagerState(pageCount = { pageCount })

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        dueDate = formatter.format(Date(it))
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = CrystalCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("CANCEL", color = IceWhite.copy(alpha = 0.6f))
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = Color(0xFF1C2533)
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    titleContentColor = IceWhite,
                    headlineContentColor = IceWhite,
                    weekdayContentColor = IceWhite.copy(alpha = 0.6f),
                    subheadContentColor = IceWhite.copy(alpha = 0.6f),
                    yearContentColor = IceWhite.copy(alpha = 0.6f),
                    currentYearContentColor = CrystalCyan,
                    selectedYearContentColor = Color.Black,
                    selectedYearContainerColor = CrystalCyan,
                    dayContentColor = IceWhite,
                    selectedDayContentColor = Color.Black,
                    selectedDayContainerColor = CrystalCyan,
                    todayContentColor = CrystalCyan,
                    todayDateBorderColor = CrystalCyan,
                    containerColor = Color(0xFF1C2533)
                )
            )
        }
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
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
                    text = "NEW JOURNEY",
                    color = IceWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FrostTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "TOPIC NAME",
                    icon = Icons.Default.Edit
                )

                FrostTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "DESCRIPTION",
                    icon = Icons.Default.Info
                )

                Box(modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                ) {
                    FrostTextField(
                        value = dueDate,
                        onValueChange = { },
                        label = "EXAM DATE",
                        icon = Icons.Default.DateRange,
                        enabled = false
                    )
                }

                Text(
                    text = "SELECT CRYSTAL STYLE",
                    color = IceWhite.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                if (sortedCrystals.isEmpty()) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Go to Shop to buy crystal styles!",
                            color = Color.Yellow.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        pageSpacing = 12.dp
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
                                },
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val startIndex = page * itemsPerPage
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (c in 0 until columns) {
                                        val itemIndex = startIndex + r * columns + c
                                        if (itemIndex < sortedCrystals.size) {
                                            val crystal = sortedCrystals[itemIndex]
                                            SelectionGridItem(
                                                island = crystal,
                                                isSelected = selectedIslandId == crystal.id,
                                                onSelect = { selectedIslandId = it.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FrostButton(
                text = "CREATE",
                onClick = {
                    val selectedCrystal = sortedCrystals.find { it.id == selectedIslandId }
                    if (name.isNotBlank() && selectedCrystal != null) {
                        onCreateClick(name, description, dueDate, selectedCrystal.crystalType)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SelectionGridItem(
    island: IslandInfo,
    isSelected: Boolean,
    onSelect: (IslandInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) CrystalCyan.copy(alpha = 0.15f) 
                else Color.Black.copy(alpha = 0.2f)
            )
            .border(
                1.5.dp,
                if (isSelected) CrystalCyan else Color.White.copy(alpha = 0.05f),
                RoundedCornerShape(16.dp)
            )
            .clickable { onSelect(island) }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            CrystalComponent(
                modifier = Modifier.fillMaxSize().padding(2.dp),
                growthProgress = 1f,
                showPlatform = false,
                type = island.crystalType
            )
        }
        
        Text(
            text = island.rarity.displayName,
            color = island.rarity.color,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}
