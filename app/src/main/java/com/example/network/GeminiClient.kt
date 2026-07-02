package com.example.network

import com.example.BuildConfig
import com.example.models.InsightCard
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponseCandidatePart(val text: String?)

@JsonClass(generateAdapter = true)
data class GeminiResponseCandidateContent(val parts: List<GeminiResponseCandidatePart>?)

@JsonClass(generateAdapter = true)
data class GeminiResponseCandidate(val content: GeminiResponseCandidateContent?)

@JsonClass(generateAdapter = true)
data class GeminiResponse(val candidates: List<GeminiResponseCandidate>?)

object GeminiClient {
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    suspend fun analyzeBusinessMetrics(
        revenue: Double,
        orders: Int,
        profit: Double,
        margin: Double,
        lowStock: Int,
        bestSellers: String
    ): List<InsightCard> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
            // Return highly realistic mock insights if API key is not set
            return@withContext MockDataGenerator.generateInsightsList()
        }

        val prompt = """
            Analyze these e-commerce business performance numbers and generate exactly 5-6 highly actionable, executive business insight cards.
            
            Metrics:
            - Monthly Revenue: $$revenue
            - Monthly Orders: $orders
            - Net Profit: $$profit
            - Net Profit Margin: $margin%
            - Low Stock Products: $lowStock
            - Top Products: $bestSellers
            
            Format your response strictly as a JSON array where each object has these fields:
            - "id": a unique string (e.g. "I1", "I2")
            - "title": a short punchy insight header (e.g. "Electronics Drop Detected", "Restock VoltGrid Power Bank")
            - "message": 1-2 sentences of professional analysis explaining the why and what to do next.
            - "type": one of "success", "warning", "info", "alert"
            - "category": one of "sales", "inventory", "customer", "finance"
            
            Do not include any markdown formatting (like ```json), just output the raw JSON array.
        """.trimIndent()

        val systemInstruction = "You are a world-class retail business analyst and chief operating officer. You provide crisp, highly quantitative, direct, actionable business recommendations."

        val requestBodyObj = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))),
            generationConfig = GeminiGenerationConfig(temperature = 0.2f, responseMimeType = "application/json"),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemInstruction)))
        )

        val requestAdapter = moshi.adapter(GeminiRequest::class.java)
        val jsonRequest = requestAdapter.toJson(requestBodyObj)

        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(jsonRequest.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext MockDataGenerator.generateInsightsList()
            }
            val responseBodyStr = response.body?.string() ?: return@withContext MockDataGenerator.generateInsightsList()
            val responseAdapter = moshi.adapter(GeminiResponse::class.java)
            val geminiResponse = responseAdapter.fromJson(responseBodyStr)
            val rawText = geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

            if (rawText != null) {
                // Parse the inner JSON array
                val type = Types.newParameterizedType(List::class.java, InsightCard::class.java)
                val listAdapter = moshi.adapter<List<InsightCard>>(type)
                val cleanText = cleanJsonText(rawText)
                listAdapter.fromJson(cleanText) ?: MockDataGenerator.generateInsightsList()
            } else {
                MockDataGenerator.generateInsightsList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            MockDataGenerator.generateInsightsList()
        }
    }

    private fun cleanJsonText(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.substringAfter("```json")
        }
        if (text.endsWith("```")) {
            text = text.substringBeforeLast("```")
        }
        return text.trim()
    }
}
