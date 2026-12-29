package com.socialx.ai.contacts

import org.junit.Assert.assertEquals
import org.junit.Test

class ContactNamesTest {
    @Test fun composesBanglaVowel() = assertEquals(normalizeName("\u0995\u09CB"), normalizeName("\u0995\u09C7\u09BE"))
    @Test fun collapsesSpaceAndCase() = assertEquals("rafi ahmed", normalizeName("  Rafi   AHMED "))
}
