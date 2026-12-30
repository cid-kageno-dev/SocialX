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
data class ContactDetails(val id: Long, val name: String, val relationship: String?, val notes: String?, val aiSharingBlocked: Boolean)

class ContactRepository(
    private val dao: ContactDao,
    private val cipher: Lazy<FieldCipher>,
    private val hash: Lazy<(String) -> String>,
) {
    private val lock = Mutex()

    val contacts: Flow<List<Contact>> = dao.observeAll().map { rows ->
        rows.map { Contact(it.id, decrypt(it.nameEnc)) }.sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.IO)

    fun details(id: Long): Flow<ContactDetails?> = dao.observe(id).map { row ->
        row?.let {
            ContactDetails(
                id = it.id,
                name = decrypt(it.nameEnc),
                relationship = it.relationshipEnc?.let { value -> decrypt(value, RELATIONSHIP_FIELD) },
                notes = it.notesEnc?.let { value -> decrypt(value, NOTES_FIELD) },
                aiSharingBlocked = it.aiSharingBlocked,
            )
        }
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

    suspend fun updateDetails(id: Long, relationship: String?, notes: String?, aiSharingBlocked: Boolean) {
        withContext(Dispatchers.IO) {
            dao.updateDetails(
                id = id,
                relationshipEnc = relationship?.trim()?.takeIf(String::isNotEmpty)?.let { cipher.value.encrypt(it, RELATIONSHIP_FIELD) },
                notesEnc = notes?.trim()?.takeIf(String::isNotEmpty)?.let { cipher.value.encrypt(it, NOTES_FIELD) },
                aiSharingBlocked = aiSharingBlocked,
                updatedAt = System.currentTimeMillis(),
            )
        }
    }

    private fun decrypt(value: String, field: String = FIELD): String = try {
        cipher.value.decrypt(value, field)
    } catch (e: GeneralSecurityException) {
        UNREADABLE
    } catch (e: IllegalArgumentException) {
        UNREADABLE
    }

    private companion object {
        const val FIELD = "contact.name"
        const val RELATIONSHIP_FIELD = "contact.relationship"
        const val NOTES_FIELD = "contact.notes"
        const val UNREADABLE = "(unreadable contact)"
    }
}
