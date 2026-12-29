package com.socialx.ai.contacts

import com.socialx.ai.core.database.ContactDao
import com.socialx.ai.core.database.ContactEntity
import com.socialx.ai.core.security.FieldCipher
import java.security.GeneralSecurityException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class Contact(val id: Long, val name: String)

class ContactRepository(
    private val dao: ContactDao,
    private val cipher: Lazy<FieldCipher>,
    private val hash: Lazy<(String) -> String>,
) {
    private val lock = Mutex()

    val contacts: Flow<List<Contact>> = dao.observeAll().map { rows ->
        rows.map { Contact(it.id, decrypt(it.nameEnc)) }.sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.IO)

    /** False means that name is already saved. */
    suspend fun add(raw: String): Boolean = withContext(Dispatchers.IO) {
        val name = raw.trim().replace(Regex("\\s+"), " ")
        val key = normalizeName(name)
        require(key.isNotEmpty())
        lock.withLock {
            if (contacts.first().any { normalizeName(it.name) == key }) return@withLock false
            dao.insert(ContactEntity(nameEnc = cipher.value.encrypt(name, FIELD), nameHash = hash.value(key), createdAt = System.currentTimeMillis()))
            true
        }
    }

    suspend fun delete(id: Long) = dao.delete(id)

    private fun decrypt(value: String): String = try {
        cipher.value.decrypt(value, FIELD)
    } catch (e: GeneralSecurityException) {
        UNREADABLE
    } catch (e: IllegalArgumentException) {
        UNREADABLE
    }

    private companion object {
        const val FIELD = "contact.name"
        const val UNREADABLE = "(unreadable contact)"
    }
}
