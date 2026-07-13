package com.frostmind

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun VisitorGardenScreen(
    userId: String,
    userName: String,
    onBackClick: () -> Unit
) {
    val database = FirebaseDatabase.getInstance("https://frostmind-73e70-default-rtdb.europe-west1.firebasedatabase.app/").reference
    var completedIslands by remember { mutableStateOf<List<IslandInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        database.child("users").child(userId).child("completedIslands")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<IslandInfo>()
                    snapshot.children.forEach { child ->
                        val island = child.getValue(IslandInfo::class.java)
                        if (island != null) list.add(island)
                    }
                    completedIslands = list
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                }
            })
    }

    val placedIslandsMap = remember(completedIslands) {
        val map = mutableMapOf<Int, IslandInfo>()
        completedIslands.forEachIndexed { index, island ->
            val slot = island.placedSlotIndex ?: index
            if (slot in 0..8 && !map.containsKey(slot)) {
                map[slot] = island
            }
        }
        map
    }

    val anchors = remember {
        listOf(
            Pair(0.18f, 0.31f),
            Pair(0.47f, 0.30f),
            Pair(0.75f, 0.31f),
            Pair(0.27f, 0.47f),
            Pair(0.56f, 0.47f),
            Pair(0.84f, 0.51f),
            Pair(0.22f, 0.67f),
            Pair(0.50f, 0.70f),
            Pair(0.76f, 0.72f)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "${userName.uppercase()}'S GARDEN",
                        color = IceWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "FROZEN SANCTUARY",
                        color = CrystalCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CrystalCyan)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.78f)
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color(0xFF07111F))
                        .border(1.2.dp, CrystalCyan.copy(alpha = 0.34f), RoundedCornerShape(34.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lodowawyspa_app),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color(0xFF08213A).copy(alpha = 0.05f),
                                    Color.White.copy(alpha = 0.02f),
                                    Color(0xFF04101D).copy(alpha = 0.16f)
                                )
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(CrystalCyan.copy(alpha = 0.22f), IceWhite.copy(alpha = 0.07f), Color.Transparent),
                                center = Offset(size.width * 0.50f, size.height * 0.52f),
                                radius = size.width * 0.82f
                            )
                        )
                    }

                    anchors.forEachIndexed { slotIndex, anchor ->
                        GardenAnchor(
                            placedIsland = placedIslandsMap[slotIndex],
                            anchorX = anchor.first,
                            anchorY = anchor.second,
                            onDragStart = {},
                            onDrag = {},
                            onDragEnd = {}
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Total Crystals Grown: ${completedIslands.size}",
                    color = FrostBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
