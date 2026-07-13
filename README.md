# ❄️ FrostMind

FrostMind is a gamified study and focus-tracking app for Android. It turns studying into a frost/ice-themed progression game: users create "islands" for the topics they're learning, grow crystals by completing focus sessions, and test their knowledge with AI-generated quizzes — all while earning currency, leveling up, and climbing a global rank.

## Concept

Instead of a plain to-do list, FrostMind frames studying as an expedition:

- **Islands** represent topics or subjects the user wants to learn. Each island tracks a due date, session history, and growth progress.
- **Crystallization** sessions are focused study/timer sessions that grow a crystal on an island — the core "focus timer" loop of the app.
- **Quizzes**, generated on demand by **Google Gemini**, test what the user actually learned on a given topic, based on the topic name and description they provide.
- Completing sessions and quizzes earns **Frost Dust** (in-app currency) and **XP**, which drives **levels** and a themed **rank** progression (Snowflake → Frost Wanderer → ... → Absolute Zero).
- **Chests** can be opened with Frost Dust to obtain ice sculptures of varying rarity (Common → Mythic).
- A **Shop** lets users spend Frost Dust on cosmetics and avatars.
- A **Visitor Garden** lets users view other players' collections/progress, and a **Ranking** screen shows a global leaderboard.
- **Achievements** reward milestones across streaks, completed topics, quiz counts, dust collected, and more.
- **Daily streaks** are tracked, with scheduled push notifications reminding users when their streak is at risk of resetting.

## Features

- 🔐 Authentication (Firebase Auth, incl. Google Sign-In via Credential Manager)
- 🏝️ Create and manage study "islands" with due dates and descriptions
- 🧊 Crystallization (focus session) flow tied to topic progress
- 🤖 AI-generated quizzes per topic via Google Gemini (`gemini-2.5-flash`)
- 📊 Statistics screen for session history and study activity
- 🏆 Achievement system with difficulty tiers and dust/XP rewards
- 🎁 Chest-opening mechanic with rarity tiers (Common, Uncommon, Rare, Epic, Legendary, Mythic)
- 🛒 In-app shop and avatar customization
- 🌍 Visitor garden to browse other users' collections
- 📈 Global ranking / leaderboard
- 🔥 Daily streak tracking with scheduled "streak at risk" push notifications
- 🔔 Firebase Cloud Messaging for reminders

## Tech Stack

**Android app**
- Kotlin, Jetpack Compose (Material 3)
- Navigation Compose
- Firebase Authentication, Realtime Database, Cloud Messaging, Analytics
- Credential Manager / Google Sign-In
- Google Generative AI SDK (Gemini) for on-device quiz generation

**Backend**
- Firebase Cloud Functions (Node.js), including:
  - `generateQuiz` — callable function that generates quiz questions via the Gemini API server-side
  - `checkStreakAtRisk` — scheduled function (hourly) that notifies users close to losing their daily streak

## Project Structure

```
FrostMind-master/
├── app/
│   └── src/main/java/com/frostmind/
│       ├── MainActivity.kt              # App entry point, navigation graph
│       ├── AuthScreen.kt                # Login / sign-up
│       ├── DashboardScreen.kt           # Home / overview
│       ├── CreateIslandScreen.kt        # Create a new study topic
│       ├── IslandScreen.kt / IslandSelectionScreen.kt
│       ├── CrystallizationScreen.kt     # Focus session flow
│       ├── QuizSetupScreen.kt / QuizScreen.kt / QuizResultScreen.kt
│       ├── GeminiQuizService.kt         # Gemini AI quiz generation (client-side)
│       ├── ChestScreen.kt               # Loot chest mechanic
│       ├── ShopScreen.kt                # In-app store
│       ├── CollectionScreen.kt          # Ice sculpture collection
│       ├── AvatarDisplay.kt / AvatarResources.kt / ProfileScreen.kt
│       ├── VisitorGardenScreen.kt       # Browse other users
│       ├── RankingScreen.kt             # Leaderboard
│       ├── StatisticsScreen.kt          # Session stats
│       ├── StreakReminderReceiver.kt / FrostMessagingService.kt
│       ├── FirebaseManager.kt           # Firebase Realtime Database access
│       └── Models.kt                    # Data models (UserData, IslandInfo, Achievement, ...)
└── functions/
    └── index.js                         # Cloud Functions: quiz generation, streak notifications
```

![](screenshots/frost2.png)
![](screenshots/frost3.png)
![](screenshots/frost1.png)
