package com.frostmind

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import kotlin.random.Random

fun Modifier.frostBackground(): Modifier = this.drawBehind {
    val random = Random(42)

    // Deep Arctic Night gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF050B14), DeepNavy, Color(0xFF0D1B2E), Color(0xFF132B42))
        )
    )

    // Soft aurora bands and premium glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.18f), Color(0xFF67E8F9).copy(alpha = 0.05f), Color.Transparent),
            center = Offset(size.width * 0.78f, size.height * 0.16f),
            radius = size.width * 0.68f
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFA78BFA).copy(alpha = 0.10f), Color.Transparent),
            center = Offset(size.width * 0.18f, size.height * 0.40f),
            radius = size.width * 0.55f
        )
    )

    val auroraPath = Path().apply {
        moveTo(-size.width * 0.10f, size.height * 0.18f)
        cubicTo(size.width * 0.18f, size.height * 0.08f, size.width * 0.34f, size.height * 0.24f, size.width * 0.60f, size.height * 0.13f)
        cubicTo(size.width * 0.78f, size.height * 0.06f, size.width * 0.93f, size.height * 0.12f, size.width * 1.10f, size.height * 0.08f)
        lineTo(size.width * 1.10f, size.height * 0.18f)
        cubicTo(size.width * 0.78f, size.height * 0.24f, size.width * 0.45f, size.height * 0.22f, -size.width * 0.10f, size.height * 0.30f)
        close()
    }
    drawPath(
        path = auroraPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, CrystalCyan.copy(alpha = 0.10f), FrostBlue.copy(alpha = 0.07f), Color.Transparent)
        )
    )

    // Stars/Particles
    repeat(150) {
        val r = random.nextFloat() * 2.3f
        drawCircle(
            color = Color.White.copy(alpha = 0.08f + random.nextFloat() * 0.36f),
            radius = r,
            center = Offset(
                x = random.nextFloat() * size.width,
                y = random.nextFloat() * size.height * 0.86f
            )
        )
    }

    // Distant mountains / icy cliffs
    val farMountains = Path().apply {
        moveTo(0f, size.height * 0.82f)
        lineTo(size.width * 0.18f, size.height * 0.68f)
        lineTo(size.width * 0.42f, size.height * 0.80f)
        lineTo(size.width * 0.68f, size.height * 0.62f)
        lineTo(size.width, size.height * 0.76f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path = farMountains, color = Color(0xFF0B1728).copy(alpha = 0.92f))

    val mountainPath = Path().apply {
        moveTo(0f, size.height * 0.90f)
        lineTo(size.width * 0.24f, size.height * 0.72f)
        lineTo(size.width * 0.50f, size.height * 0.86f)
        lineTo(size.width * 0.76f, size.height * 0.66f)
        lineTo(size.width, size.height * 0.82f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path = mountainPath, color = Color(0xFF101D2D))

    // Frozen foreground haze
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0xFFBDEFFF).copy(alpha = 0.035f)),
            startY = size.height * 0.55f,
            endY = size.height
        )
    )
}

@Composable
fun FrostProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1500),
        label = "progress"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.7f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(FrostBlue, CrystalCyan, Color.White.copy(alpha = 0.8f), CrystalCyan)
                        ),
                        shape = RoundedCornerShape(50)
                    )
            )
            
            // Subtle shine overlay
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.3f), Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
fun FrostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(40.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(FrostBlue, CrystalCyan)
                )
            )
            .border(1.dp, IceWhite.copy(alpha = 0.3f), RoundedCornerShape(40.dp))
            .clickable { onClick() }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun NavIcon(
    resId: Int? = null,
    imageVector: ImageVector? = null,
    contentDescription: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (resId != null) {
        Icon(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            tint = IceWhite.copy(alpha = 0.9f),
            modifier = modifier
                .size(36.dp)
                .clickable { onClick() }
        )
    } else if (imageVector != null) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = IceWhite.copy(alpha = 0.9f),
            modifier = modifier
                .size(36.dp)
                .clickable { onClick() }
        )
    }
}

@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    onIconClick: (Int) -> Unit = {}
) {
    Row(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavIcon(
            resId = R.drawable.ic_mountain,
            contentDescription = stringResource(R.string.content_desc_mountains),
            onClick = { onIconClick(0) }
        )
        NavIcon(
            resId = R.drawable.ic_book,
            contentDescription = stringResource(R.string.content_desc_book),
            onClick = { onIconClick(1) }
        )
        NavIcon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = "Shop icon",
            onClick = { onIconClick(4) }
        )
        NavIcon(
            resId = R.drawable.ic_star,
            contentDescription = stringResource(R.string.content_desc_star),
            onClick = { onIconClick(2) }
        )
        NavIcon(
            resId = R.drawable.ic_profile,
            contentDescription = stringResource(R.string.content_desc_profile),
            onClick = { onIconClick(3) }
        )
    }
}
