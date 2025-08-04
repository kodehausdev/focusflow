import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiPromptRequest(
    val contents: List<Content>
    // Add other parameters like generationConfig if needed
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String
)

@Serializable
data class GeminiResponse(
    val candidates: List<Candidate>?
    // Add error field if the API includes it
)

@Serializable
data class Candidate(
    val content: Content?,
    @SerialName("finishReason") val finishReason: String?,
    val index: Int?,
    @SerialName("safetyRatings") val safetyRatings: List<SafetyRating>?
)

@Serializable
data class SafetyRating(
    val category: String,
    val probability: String
)