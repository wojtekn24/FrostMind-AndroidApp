package com.frostmind

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object GeminiQuizService {

    private val model: GenerativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.7f
            }
        )
    }

    suspend fun generateQuiz(
        topic: String,
        description: String,
        count: Int = 5
    ): Result<List<QuizQuestion>> = withContext(Dispatchers.IO) {
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Brak klucza API. Ustaw gemini.api.key w local.properties")
            )
        }
        runCatching {
            val response = model.generateContent(buildPrompt(topic, description, count))
            val text = response.text
                ?: throw IllegalStateException("Pusta odpowiedź od Gemini")
            parseQuestions(extractJson(text), count)
        }
    }

    private fun buildPrompt(topic: String, description: String, count: Int): String {
        val descLine = if (description.isBlank()) {
            "OPIS: (brak — generuj na podstawie samego tematu)"
        } else {
            "OPIS: $description"
        }
        return """
            Jesteś generatorem quizów edukacyjnych. Wygeneruj DOKŁADNIE $count pytań w języku polskim na podstawie tematu i opisu wyspy nauki użytkownika. Każde pytanie ma 4 opcje (A, B, C, D), z dokładnie jedną poprawną odpowiedzią. Pytania powinny sprawdzać zrozumienie i być zróżnicowane (definicje, daty, fakty, zastosowania). Unikaj pytań trywialnych typu "co oznacza ta nazwa".

            TEMAT: $topic
            $descLine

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
            - "questions" zawiera dokładnie $count elementów.
            - "options" zawsze 4 elementy, krótkie (do ~80 znaków).
            - "correctIndex" to 0,1,2 lub 3 i odpowiada poprawnej opcji.
            - Bez pól dodatkowych, bez wyjaśnień.
        """.trimIndent()
    }

    private fun extractJson(raw: String): String {
        val trimmed = raw.trim()
        val fence = Regex("```(?:json)?\\s*([\\s\\S]*?)```")
        return fence.find(trimmed)?.groupValues?.get(1)?.trim() ?: trimmed
    }

    private fun parseQuestions(json: String, expectedCount: Int): List<QuizQuestion> {
        val root = JSONObject(json)
        val arr = root.getJSONArray("questions")
        if (arr.length() < 1) {
            throw IllegalStateException("Niepoprawny format odpowiedzi: brak pytań")
        }
        val out = ArrayList<QuizQuestion>(arr.length())
        for (i in 0 until arr.length()) {
            val q = arr.getJSONObject(i)
            val text = q.getString("question").trim()
            val optionsArr = q.getJSONArray("options")
            if (optionsArr.length() != 4) {
                throw IllegalStateException("Niepoprawny format odpowiedzi: pytanie ${i + 1} ma ${optionsArr.length()} opcji")
            }
            val options = (0 until 4).map { optionsArr.getString(it).trim() }
            val correctIndex = q.getInt("correctIndex")
            if (correctIndex !in 0..3) {
                throw IllegalStateException("Niepoprawny format odpowiedzi: correctIndex poza zakresem")
            }
            out.add(QuizQuestion(question = text, options = options, correctIndex = correctIndex))
        }
        return out.take(expectedCount)
    }
}
