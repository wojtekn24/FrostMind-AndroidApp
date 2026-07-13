package com.frostmind

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.FrostBlue

@Composable
fun AvatarDisplay(
    avatarId: String,
    modifier: Modifier = Modifier,
    imageSize: Dp = 76.dp,
    borderColor: Color = FrostBlue,
    backgroundColor: Color = Color(0xFF1C2533),
    showBorder: Boolean = true
) {
    val avatarRes = avatarDrawableResForId(avatarId)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (showBorder) Modifier.border(2.dp, borderColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (avatarRes != null) {
            Image(
                painter = painterResource(id = avatarRes),
                contentDescription = "Avatar",
                modifier = Modifier.size(imageSize),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Default avatar",
                tint = CrystalCyan.copy(alpha = 0.9f),
                modifier = Modifier.size(imageSize * 0.58f)
            )
        }
    }
}
