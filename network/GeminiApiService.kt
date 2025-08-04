package com.fatokifury.focusflow.network // Or your chosen package

import com.fatokifury.focusflow.model.GeminiPromptRequest // Make sure this import is correct
import com.fatokifury.focusflow.model.GeminiResponse      // You'll need a response data class too
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiApiService {
    @POST("v1beta/models/gemini-pro:generateContent") // Example endpoint, adjust if needed
    suspend fun generatePlan(
        @Query("AIzaSyA_8xPVxRBZ1drKqRzJiK9j6YfF9J4YHwE") apiKey: String, // If API key is passed as a query parameter
        @Body request: GeminiPromptRequest
    ): GeminiResponse // Or a more specific response type like Response<GeminiResponse> if you need headers/status
}