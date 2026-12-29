package com.socialx.ai.memory

import com.socialx.ai.core.model.MemoryStatus

data class MemoryFact(val text: String, val status: MemoryStatus, val sensitive: Boolean = false, val sensitiveAllowed: Boolean = false)

fun promptEligible(facts: List<MemoryFact>): List<MemoryFact> =
    facts.filter { it.status == MemoryStatus.APPROVED && (!it.sensitive || it.sensitiveAllowed) }
