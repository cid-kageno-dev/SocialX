package com.socialx.ai.ai

enum class ProviderId { GEMINI, OPENAI }

/** Only code in this module (the future privacy gate) can create one. */
class ApprovedPayload internal constructor(val text: String)

/** No implementation yet: network providers arrive in Milestone 4. */
interface AiProvider {
    val id: ProviderId
    suspend fun suggestReplies(payload: ApprovedPayload): Result<List<String>>
}
