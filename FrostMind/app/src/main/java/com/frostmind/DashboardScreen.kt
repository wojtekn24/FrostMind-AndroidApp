package com.frostmind

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostmind.ui.theme.IceWhite
import com.frostmind.ui.theme.FrostMindTheme
import com.frostmind.ui.theme.FrostBlue

@Composable
fun DashboardScreen(
    onFrostMindClick: () -> Unit = {},
    onNavClick: (Int) -> Unit = {},
    islandTitle: String = "DASHBOARD",
    growthProgress: Float = 0f,
    crystalType: CrystalType = CrystalType.DEFAULT,
    hasActiveIsland: Boolean = false,
    hasInventory: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = islandTitle,
                color = IceWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Progress bar matches the crystal progress
            FrostProgressBar(
                progress = growthProgress,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(14.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            if (!hasActiveIsland) {
                val infoText = if (hasInventory) {
                    "You have crystals in your inventory! Go to the Islands screen to start a new journey."
                } else {
                    "No active topic. Visit the shop to buy a crystal and start your journey!"
                }
                Text(
                    text = infoText,
                    color = FrostBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }

            // Crystal and Island
            CrystalComponent(
                modifier = Modifier.size(390.dp),
                growthProgress = growthProgress,
                showPlatform = true,
                type = crystalType,
                heroNormalized = true
            )

            Spacer(modifier = Modifier.weight(1f))

            FrostButton(
                text = if (hasActiveIsland) stringResource(R.string.frost_mind_button) else "START NEW JOURNEY",
                onClick = onFrostMindClick,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(80.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            BottomNavBar(
                modifier = Modifier.fillMaxWidth(),
                onIconClick = onNavClick
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    FrostMindTheme {
        DashboardScreen(growthProgress = 0.65f, hasActiveIsland = true)
    }
}
