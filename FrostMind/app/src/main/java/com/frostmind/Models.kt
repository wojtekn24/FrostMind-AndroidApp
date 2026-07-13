package com.frostmind

import androidx.compose.ui.graphics.Color

enum class Rarity(val color: Color, val displayName: String) {
    COMMON(Color.White, "COMMON"),
    UNCOMMON(Color(0xFF4ADE80), "UNCOMMON"), // Green
    RARE(Color(0xFF3B82F6), "RARE"), // Blue
    EPIC(Color(0xFFA855F7), "EPIC"), // Purple
    LEGENDARY(Color(0xFFFACC15), "LEGENDARY"), // Yellow
    MYTHIC(Color(0xFFEF4444), "MYTHIC") // Red
}

enum class Difficulty(val color: Color) {
    EASY(Color(0xFF4ADE80)),
    MEDIUM(Color(0xFFF97316)), // Orange
    HARD(Color(0xFFEF4444)), // Red
    IMPOSSIBLE(Color(0xFF000000)) // Deep Black
}

data class Achievement(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val difficulty: Difficulty = Difficulty.EASY,
    val xpReward: Int = 0,
    val dustReward: Int = 0,
    val requirementType: String = "", // "STREAK", "QUIZ_COUNT", "TOPIC_COUNT", "DUST_TOTAL", "LEVEL", "RANK", "SCULPTURE_COUNT"
    val requirementValue: Int = 0
)

data class IslandInfo(
    var id: String = "",
    var title: String = "",
    var growthProgress: Float = 0f,
    var crystalType: CrystalType = CrystalType.DEFAULT,
    var rarity: Rarity = Rarity.COMMON,
    var description: String = "",
    var dueDate: String = "",
    var startDate: String = "",
    var startTime: String = "",
    var completionDate: String = "",
    var completionTime: String = "",
    var sessionHistory: List<SessionRecord> = emptyList(),
    var placedSlotIndex: Int? = null,
    var cachedQuestions: List<QuizQuestion> = emptyList()
)

data class QuizQuestion(
    var question: String = "",
    var options: List<String> = emptyList(),
    var correctIndex: Int = 0
)

data class SessionRecord(
    var date: String = "",
    var time: String = "",
    var durationMinutes: Int = 0
)

data class UserData(
    var uid: String = "",
    var displayName: String = "FROST SEEKER",
    var frostDust: Int = 1000,
    var totalDustEarned: Int = 1000,
    var dailyStreak: Int = 0,
    var currentLevel: Int = 1,
    var currentXp: Int = 0,
    var currentRank: String = "Snowflake",
    var lastSessionDate: String = "",
    var fcmToken: String = "",
    var activeIslands: List<IslandInfo> = emptyList(),
    var inventory: List<IslandInfo> = emptyList(),
    var completedIslands: List<IslandInfo> = emptyList(),
    var globalSessionHistory: List<SessionRecord> = emptyList(),
    var totalQuizzesCompleted: Int = 0,
    var completedAchievementIds: List<String> = emptyList(),
    var claimedAchievementIds: List<String> = emptyList(),
    var legendaryUnlocked: Boolean = false,
    var totalCrystalsGrown: Int = 0,
    var avatarId: String = DEFAULT_AVATAR_ID
)

data class RankInfo(
    val name: String,
    val description: String,
    val levelRange: String
)

val rankList = listOf(
    RankInfo("Snowflake", "The starting point. Delicate, unique, and just beginning to fall.", "1-10"),
    RankInfo("Frost Wanderer", "You’ve started your journey and are leaving your first tracks in the snow.", "11-20"),
    RankInfo("Winter Scout", "You’re learning to navigate the frozen terrain and finding your way.", "21-30"),
    RankInfo("Ice Carver", "You are no longer just observing; you are starting to shape your own progress.", "31-40"),
    RankInfo("Blizzard Soul", "You’ve embraced the storm. Your energy is as unstoppable as a winter gale.", "41-50"),
    RankInfo("Glacier Titan", "A massive force of nature. Your progress is heavy, steady, and permanent.", "51-60"),
    RankInfo("Aurora Knight", "An elite rank. You shine with the ethereal glow of the northern lights.", "61-70"),
    RankInfo("Frostborn Overlord", "Total mastery. The icy elements are yours to command.", "71-80"),
    RankInfo("Absolute Zero", "The ultimate peak. At this level, you’ve reached the state of perfect, frozen stillness.", "81+")
)

fun getRankForLevel(level: Int): String {
    return when {
        level <= 10 -> "Snowflake"
        level <= 20 -> "Frost Wanderer"
        level <= 30 -> "Winter Scout"
        level <= 40 -> "Ice Carver"
        level <= 50 -> "Blizzard Soul"
        level <= 60 -> "Glacier Titan"
        level <= 70 -> "Aurora Knight"
        level <= 80 -> "Frostborn Overlord"
        else -> "Absolute Zero"
    }
}

val achievementList = listOf(
    // Streak Achievements
    Achievement("streak_5", "Frost Initiate", "Reach a 5 day streak", Difficulty.EASY, 50, 100, "STREAK", 5),
    Achievement("streak_10", "Winter Regular", "Reach a 10 day streak", Difficulty.EASY, 100, 200, "STREAK", 10),
    Achievement("streak_30", "Glacial Constant", "Reach a 30 day streak", Difficulty.MEDIUM, 400, 500, "STREAK", 30),
    Achievement("streak_60", "Ever-Frost", "Reach a 60 day streak", Difficulty.MEDIUM, 800, 1000, "STREAK", 60),
    Achievement("streak_90", "Permafrost Soul", "Reach a 90 day streak", Difficulty.HARD, 1500, 2000, "STREAK", 90),
    Achievement("streak_180", "Ice Guardian", "Reach a 180 day streak", Difficulty.HARD, 3000, 5000, "STREAK", 180),
    Achievement("streak_365", "Eternal Winter", "Reach a 365 day streak", Difficulty.IMPOSSIBLE, 10000, 10000, "STREAK", 365),

    // Topic/Crystal Completion
    Achievement("topics_5", "Knowledge Seeker", "Complete 5 topics", Difficulty.EASY, 100, 200, "TOPIC_COUNT", 5),
    Achievement("topics_20", "Frost Scholar", "Complete 20 topics", Difficulty.MEDIUM, 600, 800, "TOPIC_COUNT", 20),
    Achievement("topics_50", "Ice Sage", "Complete 50 topics", Difficulty.HARD, 2000, 2000, "TOPIC_COUNT", 50),
    Achievement("topics_100", "Crystal Archmage", "Complete 100 topics", Difficulty.IMPOSSIBLE, 5000, 5000, "TOPIC_COUNT", 100),

    // Ice Sculptures obtained
    Achievement("sculptures_5", "Collector of Cold", "Obtain 5 ice sculptures", Difficulty.EASY, 100, 100, "SCULPTURE_COUNT", 5),
    Achievement("sculptures_20", "Gallery of Glaciers", "Obtain 20 ice sculptures", Difficulty.MEDIUM, 500, 500, "SCULPTURE_COUNT", 20),
    Achievement("sculptures_50", "The Great Freeze", "Obtain 50 ice sculptures", Difficulty.HARD, 1500, 1500, "SCULPTURE_COUNT", 50),

    // Quiz Completion
    Achievement("quizzes_10", "Quick Learner", "Complete 10 quizzes", Difficulty.EASY, 150, 150, "QUIZ_COUNT", 10),
    Achievement("quizzes_50", "Quiz Master", "Complete 50 quizzes", Difficulty.MEDIUM, 750, 750, "QUIZ_COUNT", 50),
    Achievement("quizzes_200", "Omniscient Frost", "Complete 200 quizzes", Difficulty.HARD, 2500, 2500, "QUIZ_COUNT", 200),

    // Dust Collection
    Achievement("dust_5000", "Dust Gatherer", "Obtain 5,000 total Frost Dust", Difficulty.EASY, 100, 100, "DUST_TOTAL", 5000),
    Achievement("dust_50000", "Hoarding Blizzard", "Obtain 50,000 total Frost Dust", Difficulty.MEDIUM, 500, 500, "DUST_TOTAL", 50000),
    Achievement("dust_250000", "Treasure of the North", "Obtain 250,000 total Frost Dust", Difficulty.HARD, 2000, 2000, "DUST_TOTAL", 250000),

    // Level/Rank
    Achievement("level_20", "Growing Cold", "Reach Level 20", Difficulty.EASY, 200, 200, "LEVEL", 20),
    Achievement("level_50", "Deep Freeze", "Reach Level 50", Difficulty.MEDIUM, 1000, 1000, "LEVEL", 50),
    Achievement("rank_aurora", "Aurora Ascended", "Reach Aurora Knight rank", Difficulty.HARD, 2000, 2000, "RANK", 61),
    Achievement("rank_zero", "Absolute Mastery", "Reach Absolute Zero rank", Difficulty.IMPOSSIBLE, 20000, 10000, "RANK", 81)
)
