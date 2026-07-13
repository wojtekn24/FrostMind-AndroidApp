package com.frostmind

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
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
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.DeepNavy
import com.frostmind.ui.theme.FrostBlue
import com.frostmind.ui.theme.IceWhite
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun RankingScreen(
    onBackClick: () -> Unit,
    onVisitUser: (String, String) -> Unit, // userId, userName
    modifier: Modifier = Modifier
) {
    val database = FirebaseDatabase.getInstance("https://frostmind-73e70-default-rtdb.europe-west1.firebasedatabase.app/").reference
    val usersList = remember { mutableStateListOf<UserData>() }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        database.child("users").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<UserData>()
                snapshot.children.forEach { child ->
                    val user = child.getValue(UserData::class.java)
                    if (user != null) {
                        user.uid = child.key ?: ""
                        list.add(user)
                    }
                }
                // Sort by level descending
                usersList.clear()
                usersList.addAll(list.sortedByDescending { it.currentLevel })
                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        })
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostBackground()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    "GLOBAL RANKING",
                    color = IceWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CrystalCyan)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(usersList) { index, user ->
                        RankingItem(
                            rank = index + 1,
                            user = user,
                            onVisitClick = { onVisitUser(user.uid, user.displayName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RankingItem(
    rank: Int,
    user: UserData,
    onVisitClick: () -> Unit
) {
    val isTop3 = rank <= 3
    val rankColor = when (rank) {
        1 -> Color(0xFFFACC15) // Gold
        2 -> Color(0xFF94A3B8) // Silver
        3 -> Color(0xFFB45309) // Bronze
        else -> CrystalCyan.copy(alpha = 0.5f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                1.dp, 
                if (isTop3) rankColor.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f), 
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar + rank badge
        Box(contentAlignment = Alignment.BottomEnd) {
            AvatarDisplay(
                avatarId = user.avatarId,
                modifier = Modifier.size(46.dp),
                imageSize = 40.dp,
                borderColor = rankColor,
                backgroundColor = rankColor.copy(alpha = 0.16f)
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(rankColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rank.toString(),
                    color = DeepNavy,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // User Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.displayName,
                color = IceWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "LEVEL ${user.currentLevel}",
                color = FrostBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Visit Button
        Button(
            onClick = onVisitClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier
                .height(36.dp)
                .border(1.dp, CrystalCyan, RoundedCornerShape(18.dp)),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        ) {
            Text(
                "VISIT",
                color = CrystalCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}
