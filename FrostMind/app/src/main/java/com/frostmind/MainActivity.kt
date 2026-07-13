package com.frostmind

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.frostmind.ui.theme.FrostMindTheme
import com.frostmind.ui.theme.DeepNavy
import com.frostmind.ui.theme.CrystalCyan
import com.frostmind.ui.theme.FrostBlue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        setContent {
            FrostMindTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FrostMindApp()
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Streak Reminders"
            val descriptionText = "Notifications to remind you to maintain your frost streak"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("streak_reminder_channel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

@Composable
fun AchievementNotification(
    title: String,
    onClose: () -> Unit,
    onViewChallenges: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(top = 32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DeepNavy.copy(alpha = 0.95f))
            .border(1.dp, CrystalCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable { onViewChallenges() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CrystalCyan.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("❄", color = CrystalCyan, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "CHALLENGE COMPLETED!",
                    color = CrystalCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun FrostMindApp() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance("https://frostmind-73e70-default-rtdb.europe-west1.firebasedatabase.app/").reference
    val context = LocalContext.current

    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    var displayName by remember { mutableStateOf("FROST SEEKER") }
    var frostDust by remember { mutableIntStateOf(0) }
    var totalDustEarned by remember { mutableIntStateOf(0) }
    var dailyStreak by remember { mutableIntStateOf(0) }
    var currentLevel by remember { mutableIntStateOf(1) }
    var currentXp by remember { mutableIntStateOf(0) }
    var currentRank by remember { mutableStateOf("Snowflake") }
    var selectedAvatarId by remember { mutableStateOf(DEFAULT_AVATAR_ID) }
    val activeIslands = remember { mutableStateListOf<IslandInfo>() }
    val inventory = remember { mutableStateListOf<IslandInfo>() }
    val completedIslands = remember { mutableStateListOf<IslandInfo>() }
    val globalSessionHistory = remember { mutableStateListOf<SessionRecord>() }
    var lastSessionDate by remember { mutableStateOf("") }
    var selectedIslandId by remember { mutableStateOf<String?>(null) }
    var isDataLoaded by remember { mutableStateOf(false) }

    var totalQuizzesCompleted by remember { mutableIntStateOf(0) }
    var totalCrystalsGrown by remember { mutableIntStateOf(0) }
    val completedAchievementIds = remember { mutableStateListOf<String>() }
    val claimedAchievementIds = remember { mutableStateListOf<String>() }
    var legendaryUnlocked by remember { mutableStateOf(false) }

    var showIslandCompletionDialog by remember { mutableStateOf(false) }
    var completedIslandInfoForDialog by remember { mutableStateOf<IslandInfo?>(null) }
    var showStreakDialog by remember { mutableStateOf(false) }

    // Achievement Notification State
    var activeAchievementNotification by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    var quizQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var quizLoading by remember { mutableStateOf(false) }
    var quizError by remember { mutableStateOf<String?>(null) }
    var lastQuizScore by remember { mutableIntStateOf(0) }
    var lastQuizDust by remember { mutableIntStateOf(0) }
    var lastQuizXp by remember { mutableIntStateOf(0) }

    val selectedIsland = activeIslands.find { it.id == selectedIslandId }

    fun saveUserData() {
        if (!isDataLoaded || currentUser == null) return
        val userData = UserData(
            uid = currentUser!!.uid,
            displayName = displayName,
            frostDust = frostDust,
            totalDustEarned = totalDustEarned,
            dailyStreak = dailyStreak,
            currentLevel = currentLevel,
            currentXp = currentXp,
            currentRank = currentRank,
            lastSessionDate = lastSessionDate,
            avatarId = selectedAvatarId,
            activeIslands = activeIslands.toList(),
            inventory = inventory.toList(),
            completedIslands = completedIslands.toList(),
            globalSessionHistory = globalSessionHistory.toList(),
            totalQuizzesCompleted = totalQuizzesCompleted,
            totalCrystalsGrown = totalCrystalsGrown,
            completedAchievementIds = completedAchievementIds.toList(),
            claimedAchievementIds = claimedAchievementIds.toList(),
            legendaryUnlocked = legendaryUnlocked
        )
        database.child("users").child(currentUser!!.uid).setValue(userData)
    }

    fun addXp(amount: Int) {
        var newXp = currentXp + amount
        var newLevel = currentLevel
        while (newXp >= 1000) {
            newXp -= 1000
            newLevel++
        }
        currentXp = newXp
        if (newLevel != currentLevel) {
            currentLevel = newLevel
            currentRank = getRankForLevel(newLevel)
        }
    }

    fun addDust(amount: Int) {
        frostDust += amount
        totalDustEarned += amount
    }

    fun checkAchievements() {
        var changed = false
        achievementList.forEach { achievement ->
            if (!completedAchievementIds.contains(achievement.id)) {
                val isMet = when (achievement.requirementType) {
                    "STREAK" -> dailyStreak >= achievement.requirementValue
                    "TOPIC_COUNT" -> totalCrystalsGrown >= achievement.requirementValue
                    "QUIZ_COUNT" -> totalQuizzesCompleted >= achievement.requirementValue
                    "DUST_TOTAL" -> totalDustEarned >= achievement.requirementValue
                    "LEVEL" -> currentLevel >= achievement.requirementValue
                    "RANK" -> currentLevel >= achievement.requirementValue
                    "SCULPTURE_COUNT" -> (inventory.size + completedIslands.size) >= achievement.requirementValue
                    else -> false
                }

                if (isMet) {
                    completedAchievementIds.add(achievement.id)
                    changed = true
                    // Show Notification
                    activeAchievementNotification = achievement.title
                    coroutineScope.launch {
                        delay(6000)
                        if (activeAchievementNotification == achievement.title) {
                            activeAchievementNotification = null
                        }
                    }
                }
            }
        }
        if (changed) saveUserData()
    }

    fun claimAchievementReward(achievementId: String) {
        val achievement = achievementList.find { it.id == achievementId }
        if (achievement != null && completedAchievementIds.contains(achievementId) && !claimedAchievementIds.contains(achievementId)) {
            addDust(achievement.dustReward)
            addXp(achievement.xpReward)
            claimedAchievementIds.add(achievementId)
            if (achievement.difficulty == Difficulty.IMPOSSIBLE) {
                legendaryUnlocked = true
            }
            saveUserData()
            Toast.makeText(context, "REWARD CLAIMED: +${achievement.dustReward} DUST!", Toast.LENGTH_SHORT).show()
        }
    }

    fun scheduleStreakReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, StreakReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + (20 * 60 * 60 * 1000)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } catch (e: Exception) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    fun cacheQuizForIsland(islandId: String, questions: List<QuizQuestion>) {
        val idx = activeIslands.indexOfFirst { it.id == islandId }
        if (idx >= 0) {
            activeIslands[idx] = activeIslands[idx].copy(cachedQuestions = questions)
            saveUserData()
        }
    }

    fun startQuizGeneration(island: IslandInfo) {
        quizLoading = true
        quizError = null
        coroutineScope.launch {
            val res = GeminiQuizService.generateQuiz(island.title, island.description)
            quizLoading = false
            res.onSuccess { qs ->
                quizQuestions = qs
                cacheQuizForIsland(island.id, qs)
                navController.navigate("quiz") {
                    popUpTo("quiz_setup") { inclusive = false }
                }
            }.onFailure { e ->
                quizError = e.message ?: "Nieznany błąd generowania quizu"
            }
        }
    }

    fun awardQuizRewards(score: Int, total: Int): Pair<Int, Int> {
        val dust = 20 * score
        val xp = 10 * score + if (score == total && total > 0) 20 else 0
        addDust(dust)
        addXp(xp)
        totalQuizzesCompleted++
        checkAchievements()
        saveUserData()
        return dust to xp
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser != null) {
            navController.navigate("dashboard") {
                popUpTo("auth") { inclusive = true }
            }
        }
    }

    DisposableEffect(currentUser) {
        val user = currentUser
        isDataLoaded = false
        displayName = "FROST SEEKER"
        frostDust = 0
        totalDustEarned = 0
        dailyStreak = 0
        currentLevel = 1
        currentXp = 0
        currentRank = "Snowflake"
        selectedAvatarId = DEFAULT_AVATAR_ID
        activeIslands.clear()
        inventory.clear()
        completedIslands.clear()
        globalSessionHistory.clear()
        lastSessionDate = ""
        selectedIslandId = null
        totalQuizzesCompleted = 0
        totalCrystalsGrown = 0
        completedAchievementIds.clear()
        claimedAchievementIds.clear()
        legendaryUnlocked = false

        if (user != null) {
            val userRef = database.child("users").child(user.uid)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val userData = snapshot.getValue(UserData::class.java)
                        if (userData != null) {
                            var tempXp = userData.currentXp
                            var tempLevel = userData.currentLevel
                            
                            while (tempXp >= 1000) {
                                tempXp -= 1000
                                tempLevel++
                            }
                            
                            val correctedRank = getRankForLevel(tempLevel)
                            
                            // Handle Display Name Migration
                            var currentDisplayName = userData.displayName
                            if (currentDisplayName == "FROST SEEKER" || currentDisplayName.isEmpty()) {
                                val emailName = user.email?.split("@")?.firstOrNull()?.uppercase() ?: "FROST SEEKER"
                                currentDisplayName = emailName
                            }
                            
                            displayName = currentDisplayName
                            frostDust = userData.frostDust
                            totalDustEarned = userData.totalDustEarned
                            dailyStreak = userData.dailyStreak
                            currentLevel = tempLevel
                            currentXp = tempXp
                            currentRank = correctedRank
                            selectedAvatarId = if (userData.avatarId.isBlank()) DEFAULT_AVATAR_ID else userData.avatarId
                            lastSessionDate = userData.lastSessionDate
                            totalQuizzesCompleted = userData.totalQuizzesCompleted
                            totalCrystalsGrown = userData.totalCrystalsGrown
                            legendaryUnlocked = userData.legendaryUnlocked
                            
                            activeIslands.clear()
                            activeIslands.addAll(userData.activeIslands)
                            
                            inventory.clear()
                            inventory.addAll(userData.inventory)
                            
                            completedIslands.clear()
                            completedIslands.addAll(userData.completedIslands)
                            
                            globalSessionHistory.clear()
                            globalSessionHistory.addAll(userData.globalSessionHistory)
                            
                            completedAchievementIds.clear()
                            completedAchievementIds.addAll(userData.completedAchievementIds)

                            claimedAchievementIds.clear()
                            claimedAchievementIds.addAll(userData.claimedAchievementIds)
                            
                            if (selectedIslandId == null && activeIslands.isNotEmpty()) {
                                selectedIslandId = activeIslands.first().id
                            }

                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            if (lastSessionDate.isNotEmpty() && lastSessionDate != today) {
                                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                try {
                                    val lastDate = sdf.parse(lastSessionDate)
                                    val currentDate = sdf.parse(today)
                                    if (lastDate != null && currentDate != null) {
                                        val diff = currentDate.time - lastDate.time
                                        val daysDiff = TimeUnit.MILLISECONDS.toDays(diff)
                                        if (daysDiff > 1) {
                                            dailyStreak = 0
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.e("Streak", "Error parsing date", e)
                                }
                            }
                            
                            // Check if anything needs updating in DB
                            if (tempLevel != userData.currentLevel || 
                                tempXp != userData.currentXp || 
                                correctedRank != userData.currentRank || 
                                userData.displayName != currentDisplayName || 
                                userData.uid != user.uid) {
                                saveUserData()
                            }
                        }
                        isDataLoaded = true
                    } else {
                        val emailName = user.email?.split("@")?.firstOrNull()?.uppercase() ?: "FROST SEEKER"
                        val initialData = UserData(uid = user.uid, displayName = emailName, frostDust = 1000, totalDustEarned = 1000, avatarId = DEFAULT_AVATAR_ID)
                        userRef.setValue(initialData).addOnSuccessListener {
                            displayName = emailName
                            frostDust = 1000
                            totalDustEarned = 1000
                            currentLevel = 1
                            currentXp = 0
                            currentRank = "Snowflake"
                            selectedAvatarId = DEFAULT_AVATAR_ID
                            isDataLoaded = true
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    Log.e("Firebase", "Sync cancelled: ${error.message}")
                }
            }
            userRef.addValueEventListener(listener)
            onDispose {
                userRef.removeEventListener(listener)
            }
        } else {
            onDispose {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = "auth") {
            composable("auth") {
                AuthScreen(onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("auth") { inclusive = true }
                    }
                })
            }
            composable("dashboard") {
                if (isDataLoaded) {
                    DashboardScreen(
                        islandTitle = selectedIsland?.title ?: "NO ACTIVE TOPIC",
                        growthProgress = selectedIsland?.growthProgress ?: 0f,
                        crystalType = selectedIsland?.crystalType ?: CrystalType.DEFAULT,
                        hasActiveIsland = selectedIsland != null,
                        hasInventory = inventory.isNotEmpty(),
                        onFrostMindClick = {
                            if (selectedIsland != null) {
                                navController.navigate("crystallization")
                            } else {
                                navController.navigate("islands")
                            }
                        },
                        onNavClick = { index ->
                            when (index) {
                                0 -> navController.navigate("islands")
                                1 -> navController.navigate("collection")
                                2 -> navController.navigate("statistics")
                                3 -> navController.navigate("profile")
                                4 -> navController.navigate("shop")
                            }
                        }
                    )
                }
            }
            composable("crystallization") {
                if (selectedIsland != null) {
                    CrystallizationScreen(
                        islandTitle = selectedIsland.title,
                        crystalType = selectedIsland.crystalType,
                        currentProgress = selectedIsland.growthProgress,
                        onSessionComplete = { durationMinutes ->
                            val sessionProgressIncrease = 0.2f
                            val newProgress = (selectedIsland.growthProgress + sessionProgressIncrease).coerceAtMost(1.0f)
                            
                            scheduleStreakReminder(context)

                            val index = activeIslands.indexOfFirst { it.id == selectedIsland.id }
                            if (index != -1) {
                                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                val nowTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                                val newSession = SessionRecord(date = today, time = nowTime, durationMinutes = durationMinutes)
                                
                                var updatedIsland = activeIslands[index].copy(
                                    growthProgress = newProgress,
                                    sessionHistory = activeIslands[index].sessionHistory + newSession
                                )
                                
                                if (updatedIsland.startDate.isEmpty()) {
                                    updatedIsland.startDate = today
                                    updatedIsland.startTime = nowTime
                                }
                                
                                if (newProgress >= 1.0f) {
                                    updatedIsland = updatedIsland.copy(
                                        completionDate = today,
                                        completionTime = nowTime
                                    )
                                    completedIslandInfoForDialog = updatedIsland
                                    showIslandCompletionDialog = true
                                    addDust(300)
                                    addXp(100)
                                    totalCrystalsGrown++
                                    
                                    completedIslands.add(updatedIsland)
                                    activeIslands.removeAt(index)
                                    selectedIslandId = null
                                } else {
                                    addDust(50)
                                    addXp(25)
                                    activeIslands[index] = updatedIsland
                                }
                                
                                globalSessionHistory.add(newSession)

                                if (lastSessionDate != today) {
                                    dailyStreak++
                                    lastSessionDate = today
                                    showStreakDialog = true
                                }
                                checkAchievements()
                                saveUserData()

                                if (newProgress >= 1.0f) {
                                    navController.navigate("islands") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            }
                        },
                        onBackClick = {
                            saveUserData()
                            navController.popBackStack()
                        }
                    )
                }
            }
            composable("islands") {
                 IslandSelectionScreen(
                    customIslands = activeIslands,
                    onIslandSelected = { id ->
                        selectedIslandId = id
                        navController.navigate("dashboard") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    },
                    onAddClick = { navController.navigate("create_island") },
                    onQuiz = { islandId ->
                        selectedIslandId = islandId
                        quizQuestions = emptyList()
                        quizError = null
                        navController.navigate("quiz_setup")
                    },
                    onNavClick = { index ->
                        when (index) {
                            0 -> {}
                            1 -> navController.navigate("collection")
                            2 -> navController.navigate("statistics")
                            3 -> navController.navigate("profile")
                            4 -> navController.navigate("shop")
                            else -> navController.navigate("dashboard")
                        }
                    }
                )
                
                if (showIslandCompletionDialog && completedIslandInfoForDialog != null) {
                    Dialog(onDismissRequest = { showIslandCompletionDialog = false }) {
                        val fullDuration = calculateFullDuration(
                            completedIslandInfoForDialog!!.startDate, 
                            completedIslandInfoForDialog!!.startTime,
                            completedIslandInfoForDialog!!.completionDate,
                            completedIslandInfoForDialog!!.completionTime
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(DeepNavy)
                                .border(1.dp, CrystalCyan.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                                .padding(24.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "COMPLETED!",
                                    color = CrystalCyan,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "The ice sculpture for \"${completedIslandInfoForDialog!!.title}\" is fully grown!",
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Journey Time: $fullDuration",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Reward: +300 Frost Dust & +100 XP",
                                    color = Color.Yellow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    "You can now select another sculpture or create a new journey.",
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = { showIslandCompletionDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrystalCyan),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("CONFIRM", color = DeepNavy, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            composable("frozen_island") {
                IslandScreen(
                    completedIslands = completedIslands,
                    onIslandPlaced = { island, slot ->
                        val sourceSlot = island.placedSlotIndex
                        val index = completedIslands.indexOfFirst { it.id == island.id }
                        if (index != -1) {
                            // If the target slot is already occupied, swap crystals instead of blocking the move.
                            if (slot != null) {
                                val occupiedIndex = completedIslands.indexOfFirst {
                                    it.id != island.id && it.placedSlotIndex == slot
                                }
                                if (occupiedIndex != -1) {
                                    completedIslands[occupiedIndex] = completedIslands[occupiedIndex].copy(
                                        placedSlotIndex = sourceSlot
                                    )
                                }
                            }

                            // slot == null means return to equipment/inventory.
                            completedIslands[index] = completedIslands[index].copy(placedSlotIndex = slot)
                            saveUserData()
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("profile") {
                if (isDataLoaded) {
                    ProfileScreen(
                        userName = displayName,
                        frostDust = frostDust,
                        dailyStreak = dailyStreak,
                        currentLevel = currentLevel,
                        currentXp = currentXp,
                        currentRank = currentRank,
                        selectedAvatarId = selectedAvatarId,
                        onBackClick = { navController.popBackStack() },
                        onAvatarSelected = { avatarId ->
                            selectedAvatarId = avatarId
                            saveUserData()
                        },
                        onLogoutClick = {
                            auth.signOut()
                            navController.navigate("auth") {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onGardenClick = { navController.navigate("frozen_island") },
                        onRankingClick = { navController.navigate("ranking") },
                        onTestNotificationClick = {
                            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                            val intent = Intent(context, StreakReminderReceiver::class.java)
                            val pendingIntent = PendingIntent.getBroadcast(
                                context, 1234, 
                                intent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            val triggerTime = System.currentTimeMillis() + 5000 
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    if (alarmManager.canScheduleExactAlarms()) {
                                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                                    } else {
                                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                                    }
                                } else {
                                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                                }
                                Toast.makeText(context, "Test notification scheduled for 5s. Please minimize app.", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                            }
                        },
                        onNavClick = { index ->
                            when (index) {
                                3 -> {}
                                0 -> navController.navigate("islands")
                                1 -> navController.navigate("collection")
                                2 -> navController.navigate("statistics")
                                4 -> navController.navigate("shop")
                                else -> navController.navigate("dashboard")
                            }
                        }
                    )
                }
            }
            composable("ranking") {
                // Force name update when entering ranking to be safe
                if (displayName == "FROST SEEKER" || displayName.isBlank()) {
                    val emailName = currentUser?.email?.split("@")?.firstOrNull()?.uppercase() ?: "FROST SEEKER"
                    displayName = emailName
                    saveUserData()
                }
                RankingScreen(
                    onBackClick = { navController.popBackStack() },
                    onVisitUser = { userId, visitorName ->
                        navController.navigate("visitor_garden/$userId/$visitorName")
                    }
                )
            }
            composable(
                route = "visitor_garden/{userId}/{userName}",
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("userName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val visitorId = backStackEntry.arguments?.getString("userId") ?: ""
                val visitorName = backStackEntry.arguments?.getString("userName") ?: ""
                VisitorGardenScreen(
                    userId = visitorId,
                    userName = visitorName,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("statistics") {
                StatisticsScreen(
                    dailyStreak = dailyStreak,
                    completedAchievementIds = completedAchievementIds.toList(),
                    claimedAchievementIds = claimedAchievementIds.toList(),
                    totalCrystalsGrown = totalCrystalsGrown,
                    totalQuizzesCompleted = totalQuizzesCompleted,
                    sculptureCount = inventory.size + completedIslands.size,
                    totalDustEarned = totalDustEarned,
                    currentLevel = currentLevel,
                    globalSessionHistory = globalSessionHistory,
                    onClaimReward = { claimAchievementReward(it) },
                    onBackClick = { navController.popBackStack() },
                    onNavClick = { index ->
                        when (index) {
                            0 -> navController.navigate("islands")
                            1 -> navController.navigate("collection")
                            2 -> {}
                            3 -> navController.navigate("profile")
                            4 -> navController.navigate("shop")
                            else -> navController.navigate("dashboard")
                        }
                    }
                )
            }
            composable("collection") {
                CollectionScreen(
                    customIslands = activeIslands + completedIslands,
                    onNavClick = { index ->
                        when (index) {
                            1 -> {}
                            0 -> navController.navigate("islands")
                            2 -> navController.navigate("statistics")
                            3 -> navController.navigate("profile")
                            4 -> navController.navigate("shop")
                            else -> navController.navigate("dashboard")
                        }
                    }
                )
            }
            composable("shop") {
                ShopScreen(
                    frostDust = frostDust,
                    legendaryUnlocked = legendaryUnlocked,
                    onBuyClick = { item ->
                        if (frostDust >= item.price) {
                            frostDust -= item.price
                            inventory.add(
                                IslandInfo(
                                    id = "inv_" + item.id + System.currentTimeMillis(),
                                    title = item.title,
                                    growthProgress = 0f,
                                    crystalType = item.crystalType,
                                    rarity = item.rarity
                                )
                            )
                            checkAchievements()
                            saveUserData()
                        }
                    },
                    onChestClick = { navController.navigate("chest") },
                    onBackClick = { navController.popBackStack() },
                    onNavClick = { index ->
                        when (index) {
                            4 -> {}
                            0 -> navController.navigate("islands")
                            1 -> navController.navigate("collection")
                            2 -> navController.navigate("statistics")
                            3 -> navController.navigate("profile")
                            else -> navController.navigate("dashboard")
                        }
                    }
                )
            }
            composable("chest") {
                ChestScreen(
                    frostDust = frostDust,
                    onOpenChest = { loot ->
                        frostDust -= 1000
                        inventory.add(
                            IslandInfo(
                                id = "chest_" + loot.name + System.currentTimeMillis(),
                                title = loot.name.uppercase(),
                                growthProgress = 0f,
                                crystalType = loot.crystalType,
                                rarity = loot.rarity,
                                description = loot.description
                            )
                        )
                        checkAchievements()
                        saveUserData()
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("quiz_setup") {
                val island = activeIslands.find { it.id == selectedIslandId }
                if (island == null) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                } else {
                    QuizSetupScreen(
                        island = island,
                        hasCachedQuiz = island.cachedQuestions.size == 5,
                        isLoading = quizLoading,
                        errorMessage = quizError,
                        onStartCached = {
                            quizQuestions = island.cachedQuestions
                            navController.navigate("quiz")
                        },
                        onGenerateNew = { startQuizGeneration(island) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("quiz") {
                QuizScreen(
                    questions = quizQuestions,
                    onFinished = { score ->
                        lastQuizScore = score
                        val total = quizQuestions.size
                        val (d, x) = awardQuizRewards(score, total)
                        lastQuizDust = d
                        lastQuizXp = x
                        navController.navigate("quiz_result") {
                            popUpTo("quiz_setup") { inclusive = false }
                        }
                    },
                    onAbort = { navController.popBackStack("quiz_setup", false) }
                )
            }
            composable("quiz_result") {
                QuizResultScreen(
                    correct = lastQuizScore,
                    total = quizQuestions.size.coerceAtLeast(1),
                    dustReward = lastQuizDust,
                    xpReward = lastQuizXp,
                    onPlayAgain = {
                        navController.navigate("quiz_setup") {
                            popUpTo("quiz_setup") { inclusive = true }
                        }
                    },
                    onBackToIsland = {
                        navController.navigate("islands") {
                            popUpTo("islands") { inclusive = true }
                        }
                    }
                )
            }
            composable("create_island") {
                CreateIslandScreen(
                    availableCrystals = inventory,
                    onCreateClick = { name, desc, date, crystalType ->
                        val invItem = inventory.find { it.crystalType == crystalType }
                        if (invItem != null) {
                            inventory.remove(invItem)
                        }
                        val newIsland = IslandInfo(
                            id = "island_" + System.currentTimeMillis(),
                            title = name.uppercase(),
                            growthProgress = 0f,
                            crystalType = crystalType,
                            rarity = invItem?.rarity ?: Rarity.COMMON,
                            description = desc,
                            dueDate = date
                        )
                        activeIslands.add(newIsland)
                        selectedIslandId = newIsland.id
                        saveUserData()
                        navController.navigate("dashboard") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Animated Notification at the top
        AnimatedVisibility(
            visible = activeAchievementNotification != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            activeAchievementNotification?.let { title ->
                AchievementNotification(
                    title = title,
                    onClose = { activeAchievementNotification = null },
                    onViewChallenges = {
                        activeAchievementNotification = null
                        navController.navigate("statistics")
                    }
                )
            }
        }
    }
    
    if (showStreakDialog) {
        DailyStreakDialog(
            streakValue = dailyStreak,
            onDismiss = { showStreakDialog = false }
        )
    }
}

@Composable
fun DailyStreakDialog(streakValue: Int, onDismiss: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "streak")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(DeepNavy)
                .border(2.dp, CrystalCyan.copy(alpha = 0.6f), RoundedCornerShape(32.dp))
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "STREAK INCREASED!",
                    color = CrystalCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            rotationZ = rotation
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CrystalComponent(
                        modifier = Modifier.fillMaxSize(),
                        growthProgress = 1f,
                        showPlatform = false,
                        type = CrystalType.SHARP
                    )
                    
                    repeat(8) {
                        val angle = it * 45f
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .offset(x = (60 * cos(Math.toRadians(angle.toDouble()))).dp, 
                                        y = (60 * sin(Math.toRadians(angle.toDouble()))).dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.5f))
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = streakValue.toString(),
                    color = Color.White,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black
                )
                
                Text(
                    text = "DAYS FROZEN",
                    color = FrostBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CrystalCyan),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("KEEP FREEZING", color = DeepNavy, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun calculateFullDuration(startDate: String, startTime: String, endDate: String, endTime: String): String {
    if (startDate.isEmpty() || startTime.isEmpty() || endDate.isEmpty() || endTime.isEmpty()) return "Unknown"
    
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return try {
        val start = sdf.parse("$startDate $startTime")
        val end = sdf.parse("$endDate $endTime")
        
        if (start != null && end != null) {
            val diffInMillies = end.time - start.time
            val days = TimeUnit.MILLISECONDS.toDays(diffInMillies)
            val hours = TimeUnit.MILLISECONDS.toHours(diffInMillies) % 24
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillies) % 60
            
            buildString {
                if (days > 0) append("${days}d ")
                if (hours > 0) append("${hours}h ")
                append("${minutes}m")
            }
        } else "Unknown"
    } catch (e: Exception) {
        "Unknown"
    }
}
