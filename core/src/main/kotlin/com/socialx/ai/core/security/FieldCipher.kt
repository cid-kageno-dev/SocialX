package com.socialx.ai.core.security

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** AES-GCM. "v1:" + Base64(IV, ciphertext). [context] binds a value to its field. */
class FieldCipher(private val key: SecretKey) {
    fun encrypt(plain: String, context: String): String {
        val c = Cipher.getInstance(MODE).apply { init(Cipher.ENCRYPT_MODE, key); updateAAD(context.toByteArray()) }
        return "v1:" + Base64.getEncoder().encodeToString(c.iv + c.doFinal(plain.toByteArray()))
    }

    fun decrypt(encoded: String, context: String): String {
        require(encoded.startsWith("v1:")) { "Unknown format" }
        val data = Base64.getDecoder().decode(encoded.substring(3))
        val c = Cipher.getInstance(MODE).apply { init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, data, 0, 12)); updateAAD(context.toByteArray()) }
        return String(c.doFinal(data, 12, data.size - 12))
    }

    private companion object { const val MODE = "AES/GCM/NoPadding" }
}
