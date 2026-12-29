package com.socialx.ai.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import java.util.Base64
import javax.crypto.SecretKey
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import java.security.GeneralSecurityException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val Context.secrets by preferencesDataStore(
    "secrets", corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
private val keyLock = Any()

private fun keystoreKey(): SecretKey = synchronized(keyLock) {
    val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (store.getKey("socialx", null) as SecretKey?) ?: run {
        val spec = KeyGenParameterSpec.Builder("socialx", KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()
        KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply { init(spec) }.generateKey()
    }
}

fun deviceFieldCipher(): FieldCipher = FieldCipher(keystoreKey())

/** Keyed hash, so stored name hashes cannot be guessed without this device's key. */
fun deviceNameHasher(): (String) -> String {
    val key = synchronized(keyLock) {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey("socialx-hash", null) as SecretKey?) ?: KeyGenerator
            .getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore")
            .apply { init(KeyGenParameterSpec.Builder("socialx-hash", KeyProperties.PURPOSE_SIGN).build()) }
            .generateKey()
    }
    return { value ->
        val mac = Mac.getInstance("HmacSHA256").apply { init(key) }
        Base64.getEncoder().encodeToString(mac.doFinal(value.toByteArray()))
    }
}

/** Holds keys typed in at runtime. Nothing is bundled in the APK. */
class ApiKeyStore(private val context: Context) {
    private val cipher by lazy { FieldCipher(keystoreKey()) }

    suspend fun save(provider: String, apiKey: String): Unit = withContext(Dispatchers.IO) {
        val value = cipher.encrypt(apiKey, "apikey:$provider")
        context.secrets.edit { it[stringPreferencesKey(provider)] = value }
    }

    /** Null means no usable key: ask the person to enter it again. */
    suspend fun read(provider: String): String? = withContext(Dispatchers.IO) {
        val stored = context.secrets.data.first()[stringPreferencesKey(provider)] ?: return@withContext null
        try {
            cipher.decrypt(stored, "apikey:$provider")
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    suspend fun clear() { context.secrets.edit { it.clear() } }
}
