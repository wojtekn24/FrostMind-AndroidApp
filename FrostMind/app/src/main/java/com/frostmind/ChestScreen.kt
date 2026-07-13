package com.frostmind

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.frostmind.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class LootItem(
    val name: String,
    val rarity: Rarity,
    val crystalType: CrystalType,
    val description: String
)

val chestLootPool = listOf(
    // Common (35%)
    LootItem("Frost Pebble", Rarity.COMMON, CrystalType.DEFAULT, "A small, cold stone."),
    LootItem("Snow Flake", Rarity.COMMON, CrystalType.WIDE, "A delicate piece of snow."),
    LootItem("Ice Sliver", Rarity.COMMON, CrystalType.SHARP, "A tiny shard of ice."),
    LootItem("Mist Grain", Rarity.COMMON, CrystalType.DEFAULT, "Condensed mountain air."),
    LootItem("Cold Dust", Rarity.COMMON, CrystalType.WIDE, "Sparkling frozen particles."),

    // Uncommon (25%)
    LootItem("Glacier Spike", Rarity.UNCOMMON, CrystalType.SHARP, "A sharp spike from a glacier."),
    LootItem("Winter Root", Rarity.UNCOMMON, CrystalType.FADE_TWIST, "A frozen plant root."),
    LootItem("Frost Bud", Rarity.UNCOMMON, CrystalType.WIDE, "A flower that never blooms."),
    LootItem("Ice Helix", Rarity.UNCOMMON, CrystalType.FADE_TWIST, "A naturally twisted ice formation."),

    // Rare (20%)
    LootItem("Azure Crystal", Rarity.RARE, CrystalType.REFLECTING_BLUE, "A deep blue crystal of pure energy."),
    LootItem("Emerald Shard", Rarity.RARE, CrystalType.EMERALD_BLOCK, "Green ice from the deep caves."),
    LootItem("Pink Spike", Rarity.RARE, CrystalType.PINK_SPIKE, "A glowing pink formation."),
    LootItem("Tidal Ice", Rarity.RARE, CrystalType.REFLECTING_BLUE, "Shaped by the frozen ocean."),

    // Epic (12%)
    LootItem("Golden Pillar", Rarity.EPIC, CrystalType.GOLDEN, "Radiates warmth despite being ice."),
    LootItem("Void Column", Rarity.EPIC, CrystalType.TALL, "Absorbs all nearby light."),
    LootItem("Sunken Relic", Rarity.EPIC, CrystalType.EMERALD_BLOCK, "An artifact from a lost age."),

    // Legendary (7.9%)
    LootItem("Aurora Soul", Rarity.LEGENDARY, CrystalType.LEGENDARY_AURORA, "Captured lights of the north."),
    LootItem("Frost Heart", Rarity.LEGENDARY, CrystalType.LEGENDARY_HEART, "The beating core of the winter."),
    LootItem("Stellar Ice", Rarity.LEGENDARY, CrystalType.LEGENDARY_STAR, "Fell from the stars long ago."),

    // Mythic (0.1%)
    LootItem("Universal Tear", Rarity.MYTHIC, CrystalType.LEGENDARY_AURORA, "A shard that contains a galaxy."),
    LootItem("Chrono Frost", Rarity.MYTHIC, CrystalType.FADE_TWIST, "Freezes time itself."),
)

@Composable
fun ChestScreen(
    frostDust: Int,
    onOpenChest: (LootItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isOpening by remember { mutableStateOf(false) }
    var droppedItem by remember { mutableStateOf<LootItem?>(null) }
    var showChances by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val chestCost = 1000

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = IceWhite)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "FROZEN TREASURE",
                    color = IceWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showChances = true }) {
                    Icon(Icons.Default.Info, "Chances", tint = CrystalCyan)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Dust display
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.3f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    frostDust.toString(),
                    color = CrystalCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("DUST", color = IceWhite.copy(alpha = 0.6f), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Chest Area
            ChestVisuals(isOpening = isOpening)

            Spacer(modifier = Modifier.weight(1f))

            // Open Button
            Button(
                onClick = {
                    if (frostDust >= chestCost && !isOpening) {
                        isOpening = true
                        scope.launch {
                            delay(2500) // Animation time
                            val result = rollChest()
                            droppedItem = result
                            isOpening = false
                        }
                    }
                },
                enabled = frostDust >= chestCost && !isOpening,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrystalCyan,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
                    .height(56.dp)
            ) {
                Text(
                    if (isOpening) "OPENING..." else "OPEN CHEST (1000 DUST)",
                    color = if (frostDust >= chestCost) DeepNavy else Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(64.dp))
        }

        // Drop Result Pop-up
        if (droppedItem != null) {
            DropResultDialog(
                item = droppedItem!!,
                onDismiss = {
                    onOpenChest(droppedItem!!)
                    droppedItem = null
                }
            )
        }

        if (showChances) {
            ChancesDialog(onDismiss = { showChances = false })
        }
    }
}

@Composable
fun ChestVisuals(isOpening: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "chest")
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    val shakeAnim by animateFloatAsState(
        targetValue = if (isOpening) 5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (isOpening) 1.2f else 1.0f,
        animationSpec = tween(2500, easing = FastOutSlowInEasing),
        label = "scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(280.dp)
            .offset(y = floatAnim.dp)
            .rotate(if (isOpening) shakeAnim else 0f)
            .scale(scaleAnim)
    ) {
        // Glow behind
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CrystalCyan.copy(alpha = 0.4f), Color.Transparent),
                    radius = size.minDimension / 1.5f
                )
            )
        }

        // Simple Icy Chest Shape
        Canvas(modifier = Modifier.size(180.dp)) {
            val w = size.width
            val h = size.height
            
            // Lid
            val lidPath = Path().apply {
                moveTo(w * 0.1f, h * 0.4f)
                lineTo(w * 0.9f, h * 0.4f)
                lineTo(w * 0.8f, h * 0.15f)
                lineTo(w * 0.2f, h * 0.15f)
                close()
            }
            
            // Base
            val basePath = Path().apply {
                moveTo(w * 0.15f, h * 0.45f)
                lineTo(w * 0.85f, h * 0.45f)
                lineTo(w * 0.8f, h * 0.85f)
                lineTo(w * 0.2f, h * 0.85f)
                close()
            }

            drawPath(basePath, Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF172554))))
            drawPath(lidPath, Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1E3A8A))))
            
            // Icy Highlights
            drawPath(
                Path().apply {
                    moveTo(w * 0.2f, h * 0.2f)
                    lineTo(w * 0.4f, h * 0.2f)
                    lineTo(w * 0.35f, h * 0.35f)
                    close()
                },
                Color.White.copy(alpha = 0.3f)
            )
        }
        
        if (isOpening) {
            CircularProgressIndicator(
                modifier = Modifier.size(220.dp),
                color = CrystalCyan,
                strokeWidth = 2.dp
            )
        }
    }
}

@Composable
fun DropResultDialog(item: LootItem, onDismiss: () -> Unit) {
    val rarityColor = item.rarity.color
    val isHighRarity = item.rarity.ordinal >= Rarity.EPIC.ordinal

    val infiniteTransition = rememberInfiniteTransition(label = "drop")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (item.rarity == Rarity.MYTHIC) 1000 else 5000, easing = LinearEasing),            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(DeepNavy)
                .border(2.dp, rarityColor.copy(alpha = 0.6f), RoundedCornerShape(32.dp))
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "NEW SCULPTURE!",
                    color = rarityColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .graphicsLayer(scaleX = scale, scaleY = scale),
                    contentAlignment = Alignment.Center
                ) {
                    // Radiant glow for high rarity
                    if (isHighRarity) {
                        Canvas(modifier = Modifier.fillMaxSize().rotate(rotation)) {
                            val count = when(item.rarity) {
                                Rarity.MYTHIC -> 12
                                Rarity.LEGENDARY -> 8
                                else -> 6
                            }
                            for (i in 0 until count) {
                                val angle = i * (360f / count)
                                val rad = Math.toRadians(angle.toDouble())
                                val start = center
                                val end = center + androidx.compose.ui.geometry.Offset(
                                    (size.width * 0.8f * cos(rad)).toFloat(),
                                    (size.width * 0.8f * sin(rad)).toFloat()
                                )
                                drawLine(
                                    brush = Brush.linearGradient(listOf(rarityColor, Color.Transparent)),
                                    start = start,
                                    end = end,
                                    strokeWidth = 4.dp.toPx()
                                )
                            }
                        }
                    }

                    CrystalComponent(
                        modifier = Modifier.size(160.dp),
                        growthProgress = 1f,
                        showPlatform = false,
                        type = item.crystalType
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    item.name.uppercase(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    item.rarity.displayName,
                    color = rarityColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    item.description,
                    color = IceWhite.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = rarityColor),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "COLLECT", 
                        color = if (rarityColor == Color.White) DeepNavy else Color.White, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ChancesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(DeepNavy)
                .border(1.dp, CrystalCyan.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(Icons.Default.Close, "Close", tint = IceWhite.copy(alpha = 0.5f))
            }

            Column {
                Text(
                    "CHEST DROP RATES",
                    color = IceWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                val rarityGroups = chestLootPool.groupBy { it.rarity }
                val rates = listOf(
                    Rarity.COMMON to "35.0%",
                    Rarity.UNCOMMON to "25.0%",
                    Rarity.RARE to "20.0%",
                    Rarity.EPIC to "12.0%",
                    Rarity.LEGENDARY to "7.9%",
                    Rarity.MYTHIC to "0.1%"
                )
                
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(rates) { (rarity, chance) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rarity.displayName, color = rarity.color, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text(chance, color = IceWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Show items of this rarity
                            val items = rarityGroups[rarity] ?: emptyList()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items.forEach { item ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CrystalComponent(
                                            modifier = Modifier.size(50.dp),
                                            growthProgress = 1f,
                                            showPlatform = false,
                                            type = item.crystalType
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun rollChest(): LootItem {
    val roll = Random.nextFloat() * 100
    val rarity = when {
        roll < 0.1f -> Rarity.MYTHIC
        roll < 8.0f -> Rarity.LEGENDARY
        roll < 20.0f -> Rarity.EPIC
        roll < 40.0f -> Rarity.RARE
        roll < 65.0f -> Rarity.UNCOMMON
        else -> Rarity.COMMON
    }
    
    val itemsOfRarity = chestLootPool.filter { it.rarity == rarity }
    return itemsOfRarity.random()
}
