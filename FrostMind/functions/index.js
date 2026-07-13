const { onSchedule } = require("firebase-functions/v2/scheduler");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { defineString } = require("firebase-functions/params");
const admin = require("firebase-admin");
const { GoogleGenerativeAI } = require("@google/generative-ai");

admin.initializeApp();

const geminiApiKey = defineString("GEMINI_API_KEY");

/**
 * Callable function to generate quiz questions using Gemini AI.
 * Requires authenticated user.
 */
exports.generateQuiz = onCall({ region: "europe-west1" }, async (request) => {
    // Require authentication
    if (!request.auth) {
        throw new HttpsError("unauthenticated", "Musisz być zalogowany, aby wygenerować quiz.");
    }

    const { topic, description, count } = request.data;

    if (!topic || typeof topic !== "string" || topic.trim().length === 0) {
        throw new HttpsError("invalid-argument", "Temat (topic) jest wymagany.");
    }

    const questionCount = typeof count === "number" && count >= 1 && count <= 20 ? count : 5;
    const desc = typeof description === "string" ? description.trim() : "";

    const descLine = desc.length === 0
        ? "OPIS: (brak — generuj na podstawie samego tematu)"
        : `OPIS: ${desc}`;

    const prompt = `Jesteś generatorem quizów edukacyjnych. Wygeneruj DOKŁADNIE ${questionCount} pytań w języku polskim na podstawie tematu i opisu wyspy nauki użytkownika. Każde pytanie ma 4 opcje (A, B, C, D), z dokładnie jedną poprawną odpowiedzią. Pytania powinny sprawdzać zrozumienie i być zróżnicowane (definicje, daty, fakty, zastosowania). Unikaj pytań trywialnych typu "co oznacza ta nazwa".

TEMAT: ${topic.trim()}
${descLine}

Zwróć WYŁĄCZNIE poprawny JSON, bez komentarzy, bez markdown, bez tekstu wstępnego, w schemacie:
{
  "questions": [
    {
      "question": "treść pytania",
      "options": ["opcja A", "opcja B", "opcja C", "opcja D"],
      "correctIndex": 0
    }
  ]
}

Wymagania:
- "questions" zawiera dokładnie ${questionCount} elementów.
- "options" zawsze 4 elementy, krótkie (do ~80 znaków).
- "correctIndex" to 0,1,2 lub 3 i odpowiada poprawnej opcji.
- Bez pól dodatkowych, bez wyjaśnień.`;

    try {
        const genAI = new GoogleGenerativeAI(geminiApiKey.value());
        const model = genAI.getGenerativeModel({
            model: "gemini-1.5-flash",
            generationConfig: {
                responseMimeType: "application/json",
                temperature: 0.7,
            },
        });

        const result = await model.generateContent(prompt);
        const text = result.response.text();

        if (!text) {
            throw new HttpsError("internal", "Pusta odpowiedź od Gemini.");
        }

        // Strip potential markdown fences
        let jsonStr = text.trim();
        const fenceMatch = jsonStr.match(/```(?:json)?\s*([\s\S]*?)```/);
        if (fenceMatch) {
            jsonStr = fenceMatch[1].trim();
        }

        const parsed = JSON.parse(jsonStr);

        if (!parsed.questions || !Array.isArray(parsed.questions) || parsed.questions.length < 1) {
            throw new HttpsError("internal", "Niepoprawny format odpowiedzi: brak pytań.");
        }

        // Validate and sanitize each question
        const questions = parsed.questions.slice(0, questionCount).map((q, i) => {
            if (!q.question || !Array.isArray(q.options) || q.options.length !== 4) {
                throw new HttpsError("internal", `Niepoprawny format pytania ${i + 1}.`);
            }
            const correctIndex = typeof q.correctIndex === "number" ? q.correctIndex : 0;
            if (correctIndex < 0 || correctIndex > 3) {
                throw new HttpsError("internal", `correctIndex poza zakresem w pytaniu ${i + 1}.`);
            }
            return {
                question: String(q.question).trim(),
                options: q.options.map((o) => String(o).trim()),
                correctIndex: correctIndex,
            };
        });

        return { questions };
    } catch (error) {
        if (error instanceof HttpsError) throw error;
        console.error("Gemini quiz generation error:", error);
        throw new HttpsError("internal", "Błąd generowania quizu: " + (error.message || "nieznany błąd"));
    }
});

/**
 * Scheduled function to check for users whose daily streak is at risk.
 * Runs every hour using Firebase Functions v2 syntax.
 */
exports.checkStreakAtRisk = onSchedule("every 1 hours", async (event) => {
    const now = new Date();
    const currentHour = now.getHours();

    // We only send notification if it's 21:00 (3 hours before midnight)
    // Note: Cloud Functions use UTC time by default.
    if (currentHour !== 21) {
        return null;
    }

    const todayStr = now.toISOString().split("T")[0];
    const db = admin.database();
    const usersSnapshot = await db.ref("users").once("value");

    const notifications = [];

    usersSnapshot.forEach((userSnapshot) => {
        const userData = userSnapshot.val();
        const lastSessionDate = userData.lastSessionDate;
        const fcmToken = userData.fcmToken;

        // If user hasn't done a session today and has a token
        if (lastSessionDate !== todayStr && fcmToken) {
            const message = {
                notification: {
                    title: "Frost Streak at Risk! ❄️",
                    body: "Only 3 hours left to maintain your daily streak. Don't let your progress melt!",
                },
                token: fcmToken,
            };
            notifications.push(admin.messaging().send(message).catch(err => {
                console.error("Error sending notification to token:", fcmToken, err);
            }));
        }
    });

    return Promise.all(notifications);
});
