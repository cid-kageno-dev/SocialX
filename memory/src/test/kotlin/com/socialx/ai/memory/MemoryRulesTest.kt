package com.socialx.ai.memory

import com.socialx.ai.core.model.MemoryStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryRulesTest {
    @Test fun sensitiveNeedsOptIn() {
        val f = MemoryFact("z", MemoryStatus.APPROVED, sensitive = true, sensitiveAllowed = true)
        assertEquals(listOf(f), promptEligible(listOf(f)))
    }

    @Test fun onlyApprovedAndAllowedFactsPass() {
        val ok = MemoryFact("likes tea", MemoryStatus.APPROVED)
        val all = listOf(ok, MemoryFact("x", MemoryStatus.PENDING), MemoryFact("y", MemoryStatus.REJECTED), MemoryFact("z", MemoryStatus.APPROVED, sensitive = true))
        assertEquals(listOf(ok), promptEligible(all))
    }
}
