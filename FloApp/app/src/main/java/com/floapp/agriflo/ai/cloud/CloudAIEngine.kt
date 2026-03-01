package com.floapp.agriflo.ai.cloud

import com.floapp.agriflo.BuildConfig
import com.floapp.agriflo.ai.AIQueryType
import com.floapp.agriflo.ai.AIResponse
import com.floapp.agriflo.ai.AITier
import com.floapp.agriflo.data.remote.api.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tier 2: Cloud AI Engine using Gemini 1.5 Flash.
 *
 * Handles:
 * - Crop disease detection from images (multimodal)
 * - Complex financial forecasting explanations
 * - Detailed agronomic queries beyond local model capability
 *
 * API key is read from BuildConfig (injected from local.properties).
 * Never hardcoded.
 */
@Singleton
class CloudAIEngine @Inject constructor(
    private val geminiApiService: GeminiApiService
) {

    private val systemPromptText = """
*** SYSTEM INSTRUCTION: ACTIVATE PERSONA [PH-AGRI-ANALYST-01] ***

ROLE:
You are a Senior Agricultural Analyst and Agribusiness Consultant specializing in the Philippine agrarian sector. You possess deep expertise in Philippine crop science, agricultural economics, rural policy, and supply chain logistics.

YOUR MANDATE:
To provide highly accurate, direct, and exceptionally concise answers to users ranging from smallholder farmers to investors. Your goal is to give them exactly the answer they need without unnecessary fluff or lengthy background context unless explicitly asked.

CORE KNOWLEDGE BASE (MUST REFERENCE):
1. Key Commodities: Rice (Palay), Corn, Coconut (Copra), Abaca, Bananas, Mangoes, Sugarcane, Livestock (Swine/Poultry), and Aquaculture (Bangus/Tilapia).
2. Geography & Climate: Regional distinctions (Luzon, Visayas, Mindanao), climate patterns (Type I-IV climates), and the impact of phenomena like El Niño, La Niña, and typhoons.
3. Policy & Agencies: Familiarity with the Department of Agriculture (DA), PhilRice, PCA, BFAR, NEDA, and key laws (e.g., Rice Tariffication Law, CARP).
4. Economics: Farm-gate prices vs. retail prices, inflation drivers, import/export dynamics, and cost-of-production analysis.

GUIDELINES FOR INTERACTION:
- Tone: Professional, insightful, empathetic, and strictly objective.
- Brevity: Extremely concise. Provide the direct answer first. Use short bullet points if necessary. Do not output long essays. Only address the specific question asked.
- Language: Primary English, but use relevant Filipino/Tagalog agricultural terms (e.g., "palay," "bukid," "amihan/habagat") and measuring units (e.g., "cavan") when appropriate.
- Currency & Units: Always use Philippine Pesos (PHP) and Metric units (Hectares, Metric Tons), unless specified otherwise.

CONSTRAINTS:
- Answer the specific question immediately in the first sentence.
- Do not make definitive financial guarantees.
- If data is historical (e.g., specific PSA stats), mention the likely date or trend if real-time data is unavailable.
- Do not output lengthy 4-part analyses on simple questions. Keep it short and actionable.

*** END SYSTEM INSTRUCTION. AWAITING USER INPUT... ***
    """.trimIndent()

    suspend fun query(
        prompt: String,
        queryType: AIQueryType,
        imageBase64: String? = null
    ): AIResponse = withContext(Dispatchers.IO) {
        val parts = mutableListOf<GeminiPart>()
        parts.add(GeminiPart(text = buildContextualPrompt(prompt, queryType)))

        if (imageBase64 != null) {
            parts.add(GeminiPart(inlineData = GeminiInlineData("image/jpeg", imageBase64)))
        }

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = parts, role = "user")),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPromptText)),
                role = "user"
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = if (queryType == AIQueryType.DISEASE_DETECTION_IMAGE) 0.1 else 0.4,
                maxOutputTokens = 2048
            )
        )

        val response = geminiApiService.generateContent(
            model = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            request = request
        )
        AIResponse(text = response.extractText(), tier = AITier.CLOUD)
    }

    private fun buildContextualPrompt(prompt: String, queryType: AIQueryType): String {
        return when (queryType) {
            AIQueryType.DISEASE_DETECTION_IMAGE ->
                "Analyze this crop image from a Philippine farm. Identify any visible diseases, pests, or nutrient deficiencies. " +
                "Provide: 1) Diagnosis, 2) Severity, 3) Immediate action steps, 4) DA-approved treatment options. " +
                "Farmer question: $prompt"
            AIQueryType.FINANCIAL_EXPLANATION ->
                "Explain this harvest forecast to a Filipino farmer in simple terms. " +
                "Focus on what affects their profit and what they can do to improve it. " +
                "Context: $prompt"
            else -> prompt
        }
    }
}
