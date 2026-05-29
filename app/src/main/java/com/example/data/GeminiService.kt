package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request / Response models using Moshi ---

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content?
)

// --- Custom Structured Outputs of our AI Tools ---

@JsonClass(generateAdapter = true)
data class PhotoAdjustmentResponse(
    @Json(name = "brightness") val brightness: Float, // around 0.5 to 1.5
    @Json(name = "contrast") val contrast: Float,     // around 0.5 to 1.5
    @Json(name = "saturation") val saturation: Float, // around 0.5 to 1.5
    @Json(name = "vignette") val vignette: Float,     // 0.0 to 1.0
    @Json(name = "filterName") val filterName: String,
    @Json(name = "analysis") val analysis: String     // AI explanation of what it did
)

@JsonClass(generateAdapter = true)
data class SubtitleItem(
    @Json(name = "time") val time: String, // e.g. "0:02"
    @Json(name = "seconds") val seconds: Int, // e.g. 2
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class SubtitleListResponse(
    @Json(name = "subtitles") val subtitles: List<SubtitleItem>
)

@JsonClass(generateAdapter = true)
data class VoiceEnhancementResponse(
    @Json(name = "optimizedScript") val optimizedScript: String,
    @Json(name = "voiceToneRecommendation") val voiceToneRecommendation: String,
    @Json(name = "suggestedFilters") val suggestedFilters: List<String>
)

// --- Retrofit Interface ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// --- Retrofit Client & Services ---

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    /**
     * Checks if API key matches placeholder or is empty
     */
    fun isApiKeyAvailable(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && key != "PLACEHOLDER"
    }

    /**
     * Sends prompt to Gemini API with optional system instructions and response mode
     */
    suspend fun generateWithGemini(
        prompt: String,
        systemInstruction: String? = null,
        responseJson: Boolean = false
    ): String? {
        val key = BuildConfig.GEMINI_API_KEY
        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = if (responseJson) GenerationConfig(responseMimeType = "application/json", temperature = 0.2f) else null,
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = apiService.generateContent(key, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --- High Level API Helpers ---

    suspend fun promptToPhotoSliders(prompt: String): PhotoAdjustmentResponse? {
        if (!isApiKeyAvailable()) return null
        val systemMessage = """
            You are a master professional photo editor. Translate the user's creative prompt or description into exactly five visual attributes represented as a JSON object matching this schema:
            {
               "brightness": float (between 0.5 and 1.5, regular/neutral is 1.0),
               "contrast": float (between 0.5 and 1.5, regular/neutral is 1.0),
               "saturation": float (between 0.0 and 2.0, regular/neutral is 1.0),
               "vignette": float (between 0.0 and 1.0, none is 0.0),
               "filterName": string (a short clean name representing this filter style, e.g. "Cyberpunk Dream", "Classic Film", "Moody Noir"),
               "analysis": string (a precise professional critique explaining how this edit matches the aesthetic)
            }
            Do not include any Markdown backticks or wrapping formatting. Just return the pure JSON.
        """.trimIndent()

        val jsonResult = generateWithGemini(prompt, systemMessage, responseJson = true) ?: return null
        return try {
            moshi.adapter(PhotoAdjustmentResponse::class.java).fromJson(jsonResult)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun scriptToSubtitles(script: String): List<SubtitleItem>? {
        if (!isApiKeyAvailable()) return null
        val prompt = "Generate a JSON list of timed captions or subtitles for this video concept/script: \"$script\". Try to spread them evenly over a 15-second timeline (max 15 seconds) where each item has an exact digital display timestamp (e.g. \"0:02\" and \"0:06\"), a 'seconds' count integer (e.g. 2 and 6 respectively), and a short caption string."
        val systemMessage = """
            You are an expert video subtitler. Format the result strictly as a JSON object matching this schema:
            {
              "subtitles": [
                 { "time": "0:01", "seconds": 1, "text": "Subtitles text 1" },
                 { "time": "0:04", "seconds": 4, "text": "Subtitles text 2" }
              ]
            }
            Do not wrap in Markdown formatting. Just return the raw JSON object.
        """.trimIndent()

        val jsonResult = generateWithGemini(prompt, systemMessage, responseJson = true) ?: return null
        return try {
            val response = moshi.adapter(SubtitleListResponse::class.java).fromJson(jsonResult)
            response?.subtitles
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun enhanceVoiceScript(transcript: String): VoiceEnhancementResponse? {
        if (!isApiKeyAvailable()) return null
        val systemMessage = """
            You are a professional audio script enhancer and sound engineer. Boost the vocal script content to make it engaging, clean, and catchy. Choose sound adjustments and return exactly as this JSON schema:
            {
              "optimizedScript": "Optimized, catchy version of the raw transcript with suggestions for sound pauses",
              "voiceToneRecommendation": "Professional tone recommendation (e.g. Crisp Studio, Deep Radio, Warm podcast)",
              "suggestedFilters": [ "Filter names to optimize voice quality, e.g. Ambient Gate, Treble Enhancer, Bass Expander" ]
            }
            Do not wrap in Markdown. Return the pure JSON.
        """.trimIndent()

        val jsonResult = generateWithGemini(transcript, systemMessage, responseJson = true) ?: return null
        return try {
            moshi.adapter(VoiceEnhancementResponse::class.java).fromJson(jsonResult)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
