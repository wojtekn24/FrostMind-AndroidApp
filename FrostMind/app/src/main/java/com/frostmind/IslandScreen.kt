package com.frostmind

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import kotlin.math.roundToInt

@Composable
fun IslandScreen(
    completedIslands: List<IslandInfo>,
    onIslandPlaced: (IslandInfo, Int?) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEquipmentExpanded by remember { mutableStateOf(false) }
    
    // Global dragging state
    var draggingIsland by remember { mutableStateOf<IslandInfo?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    
    // Coordinates for hit testing
    val slotPositions = remember { mutableStateMapOf<Int, LayoutCoordinates>() }
    var trayCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val placedIslandsMap by remember {
        derivedStateOf {
            completedIslands.filter { it.placedSlotIndex != null }
                .associateBy { it.placedSlotIndex!! }
        }
    }

    val unplacedIslands by remember {
        derivedStateOf {
            completedIslands.filter { it.placedSlotIndex == null }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 24.dp, end = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            "FROZEN GARDEN",
                            color = IceWhite,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 4.sp
                        )
                        Text(
                            "SANCTUARY OF KNOWLEDGE",
                            color = CrystalCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }
                
                // Garden Stats Mini-Card
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Color.Yellow, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "${placedIslandsMap.size}/${completedIslands.size}",
                            color = IceWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Garden Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                // Scena Frozen Garden: zamiast pól 3x3 używamy realnego lodowego tła z miejscami na kryształy.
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

                    val anchors = remember {
                        // Rozstawione po realnych punktach na lodowym tle, bez nakładania się kryształów.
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

                    anchors.forEachIndexed { slotIndex, anchor ->
                        val isThisDragging = draggingIsland?.id == placedIslandsMap[slotIndex]?.id
                        GardenAnchor(
                            placedIsland = placedIslandsMap[slotIndex],
                            isBeingDragged = isThisDragging,
                            anchorX = anchor.first,
                            anchorY = anchor.second,
                            onDragStart = { offset ->
                                placedIslandsMap[slotIndex]?.let {
                                    draggingIsland = it
                                    dragPosition = offset
                                }
                            },
                            onDrag = { delta -> dragPosition += delta },
                            onDragEnd = {
                                handleDrop(draggingIsland, dragPosition, slotPositions, trayCoordinates, onIslandPlaced)
                                draggingIsland = null
                            },
                            onPositioned = { coords ->
                                slotPositions[slotIndex] = coords
                            }
                        )
                    }
                }
            }
            
            // Info Text
            Text(
                text = "Drag your completed crystals from the equipment tray to arrange them in your garden.",
                color = IceWhite.copy(alpha = 0.4f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Equipment tray
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .onGloballyPositioned { trayCoordinates = it }
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(DeepNavy.copy(alpha = 0.98f))
                    .border(1.dp, CrystalCyan.copy(alpha = 0.3f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isEquipmentExpanded = !isEquipmentExpanded }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(IceWhite.copy(alpha = 0.2f))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "COMPLETED CRYSTALS", 
                                color = FrostBlue, 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.ExtraBold, 
                                letterSpacing = 2.sp
                            )
                            Icon(
                                if (isEquipmentExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp, 
                                null, 
                                tint = CrystalCyan, 
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isEquipmentExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Box(modifier = Modifier.height(160.dp).fillMaxWidth()) {
                        if (unplacedIslands.isEmpty()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Info, null, tint = IceWhite.copy(alpha = 0.2f))
                                Text("ALL CRYSTALS PLACED", color = IceWhite.copy(alpha = 0.4f), fontSize = 12.sp)
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(unplacedIslands, key = { it.id }) { island ->
                                    val isThisDragging = draggingIsland?.id == island.id
                                    DraggableGardenItem(
                                        island = island,
                                        isVisible = !isThisDragging,
                                        onDragStart = { pos ->
                                            draggingIsland = island
                                            dragPosition = pos
                                        },
                                        onDrag = { delta -> dragPosition += delta },
                                        onDragEnd = {
                                            handleDrop(draggingIsland, dragPosition, slotPositions, trayCoordinates, onIslandPlaced)
                                            draggingIsland = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Global Drag Image
        draggingIsland?.let { island ->
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .offset { IntOffset(dragPosition.x.roundToInt() - 50.dp.toPx().toInt(), dragPosition.y.roundToInt() - 50.dp.toPx().toInt()) }
                    .zIndex(1000f),
                contentAlignment = Alignment.Center
            ) {
                CrystalComponent(
                    Modifier.fillMaxSize(), 
                    growthProgress = 1f, 
                    showPlatform = false, 
                    type = island.crystalType
                )
            }
        }
    }
}


@Composable
private fun FrostGardenSceneBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "garden_scene")
    val auroraShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_shift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF06101F), Color(0xFF0B1C31), Color(0xFF112D42))
            )
        )

        // aurora in the far background
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(CrystalCyan.copy(alpha = 0.20f), Color(0xFF7DD3FC).copy(alpha = 0.06f), Color.Transparent),
                center = Offset(w * (0.35f + auroraShift * 0.18f), h * 0.14f),
                radius = w * 0.72f
            ),
            topLeft = Offset(-w * 0.20f, -h * 0.12f),
            size = Size(w * 1.25f, h * 0.45f)
        )

        // distant ice cliffs / mountains
        val backMountains = Path().apply {
            moveTo(0f, h * 0.48f)
            lineTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.25f, h * 0.43f)
            lineTo(w * 0.38f, h * 0.27f)
            lineTo(w * 0.55f, h * 0.45f)
            lineTo(w * 0.74f, h * 0.30f)
            lineTo(w, h * 0.44f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backMountains, color = Color(0xFF0A1628).copy(alpha = 0.95f))

        val midMountains = Path().apply {
            moveTo(0f, h * 0.58f)
            lineTo(w * 0.16f, h * 0.43f)
            lineTo(w * 0.31f, h * 0.56f)
            lineTo(w * 0.49f, h * 0.38f)
            lineTo(w * 0.66f, h * 0.57f)
            lineTo(w * 0.84f, h * 0.43f)
            lineTo(w, h * 0.57f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(midMountains, color = Color(0xFF102136).copy(alpha = 0.92f))

        // icy main island, drawn as an isometric floating platform
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(CrystalCyan.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.66f),
                radius = w * 0.62f
            ),
            topLeft = Offset(w * 0.04f, h * 0.43f),
            size = Size(w * 0.92f, h * 0.46f)
        )

        val islandTop = Path().apply {
            moveTo(w * 0.14f, h * 0.62f)
            lineTo(w * 0.32f, h * 0.47f)
            lineTo(w * 0.57f, h * 0.42f)
            lineTo(w * 0.86f, h * 0.58f)
            lineTo(w * 0.70f, h * 0.78f)
            lineTo(w * 0.35f, h * 0.82f)
            close()
        }
        drawPath(
            islandTop,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE4FBFF).copy(alpha = 0.70f), Color(0xFF7DD3FC).copy(alpha = 0.40f), Color(0xFF1E3A5F).copy(alpha = 0.82f)),
                start = Offset(w * 0.25f, h * 0.43f),
                end = Offset(w * 0.78f, h * 0.80f)
            )
        )
        val islandSide = Path().apply {
            moveTo(w * 0.14f, h * 0.62f)
            lineTo(w * 0.35f, h * 0.82f)
            lineTo(w * 0.70f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.58f)
            lineTo(w * 0.78f, h * 0.78f)
            lineTo(w * 0.48f, h * 0.91f)
            lineTo(w * 0.18f, h * 0.75f)
            close()
        }
        drawPath(
            islandSide,
            brush = Brush.verticalGradient(listOf(Color(0xFF1B4965), Color(0xFF07111E)))
        )

        // paths and stairs on the island
        repeat(4) { i ->
            val y = h * (0.55f + i * 0.055f)
            drawLine(
                color = IceWhite.copy(alpha = 0.13f),
                start = Offset(w * (0.34f + i * 0.03f), y),
                end = Offset(w * (0.58f + i * 0.025f), y + h * 0.018f),
                strokeWidth = 1.dp.toPx()
            )
        }
        drawLine(CrystalCyan.copy(alpha = 0.18f), Offset(w * 0.23f, h * 0.65f), Offset(w * 0.78f, h * 0.60f), 1.dp.toPx())
        drawLine(IceWhite.copy(alpha = 0.11f), Offset(w * 0.34f, h * 0.78f), Offset(w * 0.60f, h * 0.46f), 1.dp.toPx())

        // warm lantern accents from the presentation moodboard
        listOf(Offset(w * 0.18f, h * 0.66f), Offset(w * 0.79f, h * 0.61f), Offset(w * 0.61f, h * 0.82f)).forEach { lamp ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFC46B).copy(alpha = 0.42f), Color.Transparent),
                    center = lamp,
                    radius = w * 0.075f
                ),
                center = lamp,
                radius = w * 0.075f
            )
            drawCircle(color = Color(0xFFFFE3A3).copy(alpha = 0.65f), center = lamp, radius = 2.dp.toPx())
        }

        // foreground mist/snow layer
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFFBDEFFF).copy(alpha = 0.05f))
            )
        )
    }
}

private fun handleDrop(
    island: IslandInfo?,
    pos: Offset,
    slots: Map<Int, LayoutCoordinates>,
    tray: LayoutCoordinates?,
    onPlaced: (IslandInfo, Int?) -> Unit
) {
    if (island == null) return

    // Slot collision first: when the user drops a crystal on a slot, it should be placed there
    // even if the equipment tray is expanded close to the bottom of the screen.
    slots.forEach { (idx, coords) ->
        if (coords.isAttached) {
            val rect = coords.positionInWindow()
            val margin = 18f
            if (pos.x in (rect.x - margin)..(rect.x + coords.size.width + margin) &&
                pos.y in (rect.y - margin)..(rect.y + coords.size.height + margin)
            ) {
                onPlaced(island, idx)
                return
            }
        }
    }

    // Tray collision: dragging a placed crystal back to the equipment area returns it to inventory.
    // A small margin above the tray makes the action easier and avoids the feeling that the item is locked.
    tray?.let {
        if (it.isAttached) {
            val rect = it.positionInWindow()
            val returnMargin = 90f
            if (pos.x in rect.x..rect.x + it.size.width &&
                pos.y in (rect.y - returnMargin)..(rect.y + it.size.height)
            ) {
                onPlaced(island, null)
                return
            }
        }
    }

    // Dropping outside a slot or the tray does nothing, so the crystal snaps back to its previous place.
}

@Composable
fun GardenAnchor(
    placedIsland: IslandInfo?,
    isBeingDragged: Boolean = false,
    anchorX: Float,
    anchorY: Float,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
    onPositioned: (LayoutCoordinates) -> Unit = {}
) {
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val transition = rememberInfiniteTransition(label = "garden_anchor")
    val glowPulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "garden_anchor_glow"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val crystalScale = when {
            anchorY < 0.35f -> 0.54f
            anchorY < 0.55f -> 0.66f
            anchorY > 0.64f -> 0.78f
            else -> 0.70f
        }
        val visibleIsland = if (isBeingDragged) null else placedIsland

        Box(
            modifier = modifier
                .offset(
                    x = maxWidth * anchorX - 54.dp,
                    y = maxHeight * anchorY - 54.dp
                )
                .size(108.dp)
                .zIndex(anchorY * 10f)
                .onGloballyPositioned {
                    coords = it
                    onPositioned(it)
                }
                .pointerInput(placedIsland?.id) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (placedIsland != null) {
                                coords?.let { onDragStart(it.positionInWindow() + offset) }
                            }
                        },
                        onDrag = { change, dragAmount ->
                            if (placedIsland != null) {
                                change.consume()
                                onDrag(dragAmount)
                            }
                        },
                        onDragEnd = { if (placedIsland != null) onDragEnd() },
                        onDragCancel = { if (placedIsland != null) onDragEnd() }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseColor = visibleIsland?.rarity?.color ?: CrystalCyan
                val alphaBase = if (visibleIsland == null) 0.40f * glowPulse else 0.36f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            baseColor.copy(alpha = alphaBase),
                            CrystalCyan.copy(alpha = if (visibleIsland == null) 0.12f else 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.50f, size.height * 0.66f),
                        radius = size.width * 0.54f
                    ),
                    topLeft = Offset(size.width * 0.11f, size.height * 0.50f),
                    size = Size(size.width * 0.78f, size.height * 0.30f)
                )
                drawOval(
                    color = IceWhite.copy(alpha = if (visibleIsland == null) 0.30f * glowPulse else 0.12f),
                    topLeft = Offset(size.width * 0.20f, size.height * 0.56f),
                    size = Size(size.width * 0.60f, size.height * 0.18f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
                if (visibleIsland == null) {
                    drawCircle(
                        color = CrystalCyan.copy(alpha = 0.30f * glowPulse),
                        radius = size.width * 0.055f,
                        center = Offset(size.width * 0.50f, size.height * 0.63f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = IceWhite.copy(alpha = 0.22f * glowPulse),
                        radius = size.width * 0.020f,
                        center = Offset(size.width * 0.50f, size.height * 0.63f)
                    )
                }
            }

            if (visibleIsland != null) {
                CrystalComponent(
                    Modifier
                        .size((68 * crystalScale).dp)
                        .graphicsLayer { translationY = (-7 * crystalScale).dp.toPx() },
                    growthProgress = 1f,
                    showPlatform = false,
                    type = visibleIsland.crystalType
                )
            }
        }
    }
}

@Composable
fun GardenSlot(
    placedIsland: IslandInfo?,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val borderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .size(92.dp)
            .onGloballyPositioned { coords = it }
            .clip(RoundedCornerShape(28.dp))
            .background(if (placedIsland == null) Color.White.copy(alpha = 0.015f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (placedIsland == null) CrystalCyan.copy(alpha = borderAlpha * 0.75f) else Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(28.dp)
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> 
                        if (placedIsland != null) {
                            coords?.let { onDragStart(it.positionInWindow() + offset) } 
                        }
                    },
                    onDrag = { change, dragAmount -> 
                        if (placedIsland != null) {
                            change.consume()
                            onDrag(dragAmount) 
                        }
                    },
                    onDragEnd = { if (placedIsland != null) onDragEnd() },
                    onDragCancel = { if (placedIsland != null) onDragEnd() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (placedIsland != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            placedIsland.rarity.color.copy(alpha = 0.30f),
                            CrystalCyan.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.50f, h * 0.70f),
                        radius = w * 0.58f
                    ),
                    topLeft = Offset(w * 0.12f, h * 0.48f),
                    size = Size(w * 0.76f, h * 0.35f)
                )

                val islandBase = Path().apply {
                    moveTo(w * 0.18f, h * 0.64f)
                    lineTo(w * 0.34f, h * 0.53f)
                    lineTo(w * 0.61f, h * 0.50f)
                    lineTo(w * 0.84f, h * 0.62f)
                    lineTo(w * 0.72f, h * 0.78f)
                    lineTo(w * 0.42f, h * 0.86f)
                    lineTo(w * 0.20f, h * 0.74f)
                    close()
                }
                drawPath(
                    path = islandBase,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFBDEFFF).copy(alpha = 0.62f), Color(0xFF1E3A52), Color(0xFF07101D))
                    )
                )
                drawLine(
                    color = IceWhite.copy(alpha = 0.33f),
                    start = Offset(w * 0.31f, h * 0.55f),
                    end = Offset(w * 0.78f, h * 0.63f),
                    strokeWidth = 1.dp.toPx()
                )
            }

            CrystalComponent(
                Modifier
                    .size(78.dp)
                    .graphicsLayer { translationY = -6.dp.toPx() },
                growthProgress = 1f,
                showPlatform = false,
                type = placedIsland.crystalType
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(CrystalCyan.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.62f),
                        radius = w * 0.48f
                    ),
                    topLeft = Offset(w * 0.20f, h * 0.54f),
                    size = Size(w * 0.60f, h * 0.24f)
                )
                drawLine(
                    color = IceWhite.copy(alpha = 0.10f),
                    start = Offset(w * 0.30f, h * 0.62f),
                    end = Offset(w * 0.70f, h * 0.62f),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

@Composable
fun DraggableGardenItem(
    island: IslandInfo,
    isVisible: Boolean,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Column(
        modifier = Modifier
            .width(110.dp)
            .onGloballyPositioned { coords = it }
            .alpha(if (isVisible) 1f else 0.3f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> coords?.let { onDragStart(it.positionInWindow() + offset) } },
                    onDrag = { change, dragAmount -> 
                        change.consume()
                        onDrag(dragAmount) 
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            CrystalComponent(Modifier.size(50.dp), growthProgress = 1f, showPlatform = false, type = island.crystalType)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            island.title, 
            color = IceWhite, 
            fontSize = 10.sp, 
            maxLines = 1,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = island.rarity.displayName,
            color = island.rarity.color,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black
        )
    }
}
