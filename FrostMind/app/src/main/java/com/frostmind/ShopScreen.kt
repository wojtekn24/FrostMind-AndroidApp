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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy

data class ShopItem(
    val id: String,
    val title: String,
    val price: Int,
    val crystalType: CrystalType,
    val rarity: Rarity,
    val description: String
)

val availableShopItems = listOf(
    ShopItem("shard_1", "FROST SHARD", 250, CrystalType.DEFAULT, Rarity.COMMON, "A basic fragment of frozen energy."),
    ShopItem("shard_2", "ICE CHUNK", 300, CrystalType.DEFAULT, Rarity.COMMON, "Common ice found in the valleys."),
    ShopItem("shard_3", "SNOW CORE", 450, CrystalType.WIDE, Rarity.COMMON, "A dense core of packed snow."),
    ShopItem("uncommon_1", "MIST CRYSTAL", 600, CrystalType.WIDE, Rarity.UNCOMMON, "Formed within the mountain mists."),
    ShopItem("uncommon_2", "PALE TWIST", 750, CrystalType.FADE_TWIST, Rarity.UNCOMMON, "A subtle shifting shape."),
    ShopItem("uncommon_3", "GLACIER EDGE", 850, CrystalType.SHARP, Rarity.UNCOMMON, "Sharp as a winter's wind."),
    ShopItem("rare_1", "CELESTIAL BLUE", 1100, CrystalType.REFLECTING_BLUE, Rarity.RARE, "Reflects the deep winter sky."),
    ShopItem("rare_2", "EMERALD PRISM", 1300, CrystalType.EMERALD_BLOCK, Rarity.RARE, "A rare green gemstone from the deep ice."),
    ShopItem("epic_1", "SOLAR ANCHOR", 1800, CrystalType.GOLDEN, Rarity.EPIC, "An ancient artifact glowing with trapped light."),
    ShopItem("epic_2", "VOID PILLAR", 1950, CrystalType.TALL, Rarity.EPIC, "A towering structure of dark energy.")
)

val legendaryShopItems = listOf(
    ShopItem("legend_1", "ETERNAL HEART", 10000, CrystalType.SHARP, Rarity.LEGENDARY, "A magnificent artifact that never thaws."),
    ShopItem("legend_2", "AURORA SPIRE", 10000, CrystalType.TALL, Rarity.LEGENDARY, "A breathtaking tower of light."),
    ShopItem("legend_3", "FROST GOD SHARD", 10000, CrystalType.GOLDEN, Rarity.LEGENDARY, "A fragment of the original ice.")
)

@Composable
fun ShopScreen(
    frostDust: Int,
    legendaryUnlocked: Boolean = false,
    onBuyClick: (ShopItem) -> Unit,
    onChestClick: () -> Unit,
    onBackClick: () -> Unit = {},
    onNavClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showRarityInfo by remember { mutableStateOf(false) }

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = IceWhite)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "FROST SHOP",
                    color = IceWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                
                IconButton(onClick = { showRarityInfo = true }) {
                    Icon(Icons.Default.Info, "Rarity Info", tint = CrystalCyan)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = frostDust.toString(),
                        color = CrystalCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mystery Chest Button at the top for visibility
                item {
                    ChestPromoCard(onChestClick = onChestClick)
                }

                item {
                    Text(
                        text = "REGULAR STOCK",
                        color = IceWhite.copy(alpha = 0.4f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(availableShopItems) { item ->
                    ShopCard(
                        item = item,
                        canAfford = frostDust >= item.price,
                        onBuy = { onBuyClick(item) }
                    )
                }
                
                if (legendaryUnlocked) {
                    item {
                        Text(
                            text = "LEGENDARY COLLECTION",
                            color = Rarity.LEGENDARY.color,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(legendaryShopItems) { item ->
                        ShopCard(
                            item = item,
                            canAfford = frostDust >= item.price,
                            onBuy = { onBuyClick(item) }
                        )
                    }
                } else {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Lock, "Locked", tint = IceWhite.copy(alpha = 0.2f), modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("LEGENDARY ITEMS LOCKED", color = IceWhite.copy(alpha = 0.4f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Complete an Impossible Challenge to unlock", color = IceWhite.copy(alpha = 0.2f), fontSize = 10.sp)
                        }
                    }
                }
            }

            BottomNavBar(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                onIconClick = onNavClick
            )
        }

        if (showRarityInfo) {
            RarityInfoDialog(onDismiss = { showRarityInfo = false })
        }
    }
}

@Composable
fun ChestPromoCard(onChestClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))
                )
            )
            .clickable { onChestClick() }
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Star, "Chest", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("MYSTERY CHEST", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("Roll for exclusive sculptures!", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            Text("1000 DUST →", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun ShopCard(item: ShopItem, canAfford: Boolean, onBuy: () -> Unit) {
    val isLegendary = item.rarity == Rarity.LEGENDARY
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isLegendary) Color(0xFF2D240B).copy(alpha = 0.7f) else Color(0xFF1C2533).copy(alpha = 0.7f))
            .border(1.dp, if (isLegendary) Rarity.LEGENDARY.color.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            CrystalComponent(modifier = Modifier.size(78.dp), growthProgress = 1f, showPlatform = false, type = item.crystalType)
            Box(modifier = Modifier.align(Alignment.TopStart).padding(4.dp).size(8.dp).clip(CircleShape).background(item.rarity.color))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, color = IceWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(item.rarity.displayName, color = item.rarity.color, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
            Text(item.description, color = IceWhite.copy(alpha = 0.6f), fontSize = 11.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (canAfford) (if (isLegendary) Rarity.LEGENDARY.color else FrostBlue) else Color.Gray.copy(alpha = 0.3f))
                    .clickable(enabled = canAfford) { onBuy() }
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text("BUY: ${item.price} DUST", color = if (canAfford) (if (isLegendary) DeepNavy else Color.White) else Color.White.copy(alpha = 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RarityInfoDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(DeepNavy)
                .border(1.dp, CrystalCyan.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = IceWhite.copy(alpha = 0.5f))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "ICE RARITY",
                    color = IceWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Rarity.entries.forEach { rarity ->
                    RarityDetailRow(rarity)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun RarityDetailRow(rarity: Rarity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(rarity.color)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = rarity.displayName,
            color = rarity.color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = when(rarity) {
                Rarity.COMMON -> "Found everywhere"
                Rarity.UNCOMMON -> "Requires effort"
                Rarity.RARE -> "Deep ice treasure"
                Rarity.EPIC -> "Ancient artifact"
                Rarity.LEGENDARY -> "Mythical presence"
                Rarity.MYTHIC -> "Universal shard"
            },
            color = IceWhite.copy(alpha = 0.5f),
            fontSize = 12.sp
        )
    }
}
