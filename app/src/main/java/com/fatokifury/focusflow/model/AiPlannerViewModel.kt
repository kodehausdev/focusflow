package com.fatokifury.focusflow.model

import android.R.attr.level
import android.R.attr.prompt
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.IOException
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

// --- Data Models ---


@Serializable
data class GenerationConfig(
    val temperature: Float? = null,
    val topK: Int? = null,
    val topP: Float? = null,
    val candidateCount: Int? = null,
    val maxOutputTokens: Int? = null,
    val stopSequences: List<String>? = null
)

@Serializable
data class GeminiPromptRequest(
    val contents: List<ContentBlock>,
    val generationConfig: GenerationConfig? = null
)

@Serializable
data class ContentBlock(
    val parts: List<PartData>? = null,
    val role : String? = null
)

@Serializable
data class PartData(
    val text: String? = null
)

@Serializable
data class GeminiResponse(
    val candidates: List<Candidate>? = null,
    @SerialName("promptFeedback")
    val promptFeedback: PromptFeedback? = null
)

@Serializable
data class Candidate(
    val content: ContentBlock? = null,
    val finishReason: String? = null,
    val index: Int? = null,
    val safetyRatings: List<SafetyRating>? = null,
)

@Serializable
data class SafetyRating(
    val category: String? = null,
    val probability: String? = null
)

@Serializable
data class PromptFeedback(
    @SerialName("safetyRatings")
    val feedbackSafetyRatings: List<SafetyRating>? = null
)

@Serializable
data class AiTask(
    val task: String?,
    val details: String? = null
)

// --- UI State ---

// --- UI State ---

sealed class AiPlannerUiState {
    object Idle : AiPlannerUiState()
    object Loading : AiPlannerUiState()
    data class Success(val tasks: List<AiTask>) : AiPlannerUiState()
    data class Error(val message: String) : AiPlannerUiState()
}

// --- Gemini Retrofit Interface ---

interface GeminiApiService {
    @POST("models/gemini-1.5-flash:generateContent")
    suspend fun generatePlan(
        @Query("key") apiKey: String,
        @Body request: GeminiPromptRequest
    ): GeminiResponse
}

// --- ViewModel ---

class AiPlannerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AiPlannerUiState>(AiPlannerUiState.Idle)
    val uiState: StateFlow<AiPlannerUiState> = _uiState.asStateFlow()

    companion object {
        private const val GEMINI_API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"
        private const val TAG = "AiPlannerViewModel"
    }


    private val hardcodedApiKey = "AIzaSyA_8xPVxRBZ1drKqRzJiK9j6YfF9J4YHwE"
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

// Inside AiPlannerViewModel.kt

// ... (other properties like TAG, hardcodedApiKey, json) ...

    // 1. DEFINE the Logging Interceptor FIRST
    private val loggingInterceptor =
        HttpLoggingInterceptor().apply { // This should be defined before line 132/133
            level = HttpLoggingInterceptor.Level.BODY
        }

    // 2. THEN, DEFINE OkHttpClient using the interceptor
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor) // << NOW loggingInterceptor is known here (your line 132/133)
        .connectTimeout(15, TimeUnit.SECONDS) // Your existing timeout
        .readTimeout(15, TimeUnit.SECONDS)    // Your existing timeout
        .writeTimeout(15, TimeUnit.SECONDS)   // Your existing timeout
        .build()

    // 3. THEN, DEFINE Retrofit using your OkHttpClient
    private val retrofit = Retrofit.Builder()
        .baseUrl(GEMINI_API_BASE_URL)
        .client(okHttpClient) // Use the OkHttpClient
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val geminiApiService: GeminiApiService = retrofit.create(GeminiApiService::class.java)

// ... (rest of your ViewModel)

    fun generatePlanFromPrompt(userPromptInput: String) {
        Log.e("AI_PLANNER_DEBUG", "generatePlanFromPrompt CALLED with: $prompt") // Use a unique tag
        val userPrompt = userPromptInput.trim()

        if (userPrompt.isBlank()) {
            _uiState.value = AiPlannerUiState.Error("Please enter something to plan.")
            return
        }

        _uiState.value = AiPlannerUiState.Loading

        Log.d(TAG, "Current hardcodedApiKey value: '$hardcodedApiKey'")
        if (hardcodedApiKey.isBlank() || hardcodedApiKey == "abcd") {
            _uiState.value =
                AiPlannerUiState.Error("API key is not configured. Please set it in AiPlannerViewModel.")
            Log.e(
                TAG,
                "API Key is missing or is still the placeholder value. Key checked: '$hardcodedApiKey'"
            )
            return
        }

        viewModelScope.launch {
            try {
                val promptText = """
                You are an AI assistant that only outputs JSON.
                Convert the user's text into a valid JSON array of tasks.
                Each object in the array must have a "task" field (string) and may optionally have a "details" field (string).
                Do not include any explanations, apologies, or any text outside the JSON array itself.
                If no tasks can be extracted, output an empty JSON array: []

                User text: "$userPrompt"
                JSON Output:
            """.trimIndent()

                val request = GeminiPromptRequest(
                    contents = listOf(ContentBlock(parts = listOf(PartData(text = promptText)))),
                    generationConfig = GenerationConfig(
                        temperature = 0.1f,
                        maxOutputTokens = 1500,
                        candidateCount = 1
                    )
                )

                Log.d(TAG, "Sending request to Gemini. User prompt: '$userPrompt'")
                val response = geminiApiService.generatePlan(hardcodedApiKey, request)

                val tasks = transformGeminiResponseToTasks(response)

                if (tasks.isEmpty()) {
                    Log.w(TAG, "Parsed task list is empty.")
                    _uiState.value =
                        AiPlannerUiState.Error("No specific tasks found in your input.")
                } else {
                    _uiState.value = AiPlannerUiState.Success(tasks)
                }

            } catch (e: HttpException) {
                Log.e(TAG, "HTTP error: ${e.code()} ${e.message()}", e) // Keep detailed log for yourself

                val userFriendlyMessage = when (e.code()) {
                    503 -> "Our AI assistant is a bit busy right now. Please try again in a few moments."
                    400 -> "Hmm, something wasn't quite right with that request. Could you try rephrasing?" // Example for Bad Request
                    401, 403 -> "There seems to be an issue accessing the AI service. We're looking into it." // Example for Unauthorized/Forbidden
                    in 400..499 -> "There was an issue with your request. Please check your input and try again." // General client-side error
                    in 500..599 -> "Our AI assistant is having some temporary trouble. Please try again a bit later." // General server-side error
                    else -> "An unexpected network issue occurred. Please check your connection and try again."
                }
                _uiState.value = AiPlannerUiState.Error(userFriendlyMessage)

            } catch (e: IOException) {
                Log.e(TAG, "I/O error (likely no internet)", e) // Keep detailed log
                // This usually means no network connectivity
                _uiState.value = AiPlannerUiState.Error("No internet connection. Please check your network and try again.")

            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error", e) // Keep detailed log
                // Generic fallback for other unexpected issues
                _uiState.value = AiPlannerUiState.Error("Oops! Something went wrong. Please try again.")
            }
        }
    }


    // --- Transformer Logic ---

    private fun transformGeminiResponseToTasks(response: GeminiResponse): List<AiTask> {
        Log.d(TAG, "FULL RESPONSE:\n$response")

        val rawPlanText = response.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?: return emptyList<AiTask>().also {
                Log.w(TAG, "No plan text found in response.")
            }

        Log.d(TAG, "RAW PLAN TEXT:\n$rawPlanText")

        val cleanJson = rawPlanText
            .replace("```json", "")
            .replace("```", "")
            .trim()

        val jsonArrayStart = cleanJson.indexOf("[")
        val jsonArrayEnd = cleanJson.lastIndexOf("]")

        val pureJson = if (jsonArrayStart != -1 && jsonArrayEnd != -1) {
            cleanJson.substring(jsonArrayStart, jsonArrayEnd + 1)
        } else cleanJson

        return try {
            json.decodeFromString<List<AiTask>>(pureJson)
                .filter { !it.task.isNullOrBlank() }
                .map { AiTask(task = it.task!!.trim(), details = it.details?.trim()) }
        } catch (e: SerializationException) {
            Log.e(TAG, "❌ JSON parsing failed. Check format:\n$pureJson", e)
            emptyList()
        }
    }
}

