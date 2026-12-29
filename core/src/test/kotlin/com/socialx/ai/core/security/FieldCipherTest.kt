package com.socialx.ai.core.security

import javax.crypto.AEADBadTagException
import javax.crypto.KeyGenerator
import org.junit.Assert.*
import org.junit.Test

class FieldCipherTest {
    private val cipher = FieldCipher(KeyGenerator.getInstance("AES").apply { init(256) }.generateKey())

    @Test fun roundTripsBangla() = assertEquals("কি অবস্থা ভাই", cipher.decrypt(cipher.encrypt("কি অবস্থা ভাই", "f"), "f"))
    @Test fun usesFreshIv() = assertNotEquals(cipher.encrypt("a", "f"), cipher.encrypt("a", "f"))
    @Test fun rejectsOtherField() { val v = cipher.encrypt("a", "f"); assertThrows(AEADBadTagException::class.java) { cipher.decrypt(v, "g") } }
    @Test fun rejectsUnknownFormat() { assertThrows(IllegalArgumentException::class.java) { cipher.decrypt("abc", "f") } }
}
