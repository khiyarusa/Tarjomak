package com.tarjomak.app.beta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BetaReviewTest {
    @Test
    fun noOpenBlockerOrHighIssues() {
        assertTrue(BetaReview.allBlockerHighFixed())
        assertEquals(emptyList<BetaIssue>(), BetaReview.openBlockersOrHigh())
        assertEquals(BetaReview.issues.size, BetaReview.issues.map { it.id }.toSet().size)
        BetaReview.issues.filter { it.status == BetaStatus.FIXED }.forEach {
            assertTrue(it.fix.isNotBlank())
        }
    }
}
