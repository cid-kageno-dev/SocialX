package com.socialx.ai.memory

import com.socialx.ai.core.database.MemoryDao
import com.socialx.ai.core.database.MemoryEntity
import com.socialx.ai.core.model.MemoryStatus
import com.socialx.ai.core.security.FieldCipher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.GeneralSecurityException

data class MemoryItem(
    val id: Long,
    val contactId: Long,
    val text: String,
    val status: MemoryStatus,
    val sensitive: Boolean,
    val sensitiveAllowed: Boolean,
)

class MemoryRepository(
    private val dao: MemoryDao,
    private val cipher: Lazy<FieldCipher>,
) {
    fun memories(contactId: Long): Flow<List<MemoryItem>> = dao.observe(contactId).map { rows ->
        rows.map { row ->
            MemoryItem(
                id = row.id,
                contactId = row.contactId,
                text = decrypt(row.contentEnc, row.contactId),
                status = row.status,
                sensitive = row.isSensitive,
                sensitiveAllowed = row.sensitiveAllowed,
            )
        }.sortedByDescending { it.status == MemoryStatus.PENDING }
    }.flowOn(Dispatchers.IO)

    suspend fun add(contactId: Long, text: String, sensitive: Boolean, sensitiveAllowed: Boolean) {
        withContext(Dispatchers.IO) {
            val clean = text.trim()
            require(clean.isNotEmpty())
            require(!sensitiveAllowed || sensitive) { "Sensitive permission requires a sensitive memory." }
            dao.insert(
                MemoryEntity(
                    contactId = contactId,
                    contentEnc = cipher.value.encrypt(clean, field(contactId)),
                    status = MemoryStatus.PENDING,
                    isSensitive = sensitive,
                    sensitiveAllowed = if (sensitive) sensitiveAllowed else false,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun edit(id: Long, contactId: Long, text: String, sensitive: Boolean, sensitiveAllowed: Boolean) {
        withContext(Dispatchers.IO) {
            val clean = text.trim()
            require(clean.isNotEmpty())
            require(!sensitiveAllowed || sensitive) { "Sensitive permission requires a sensitive memory." }
            dao.update(
                id = id,
                contentEnc = cipher.value.encrypt(clean, field(contactId)),
                isSensitive = sensitive,
                sensitiveAllowed = if (sensitive) sensitiveAllowed else false,
                category = "GENERAL",
            )
        }
    }

    suspend fun setStatus(id: Long, status: MemoryStatus) {
        dao.setStatus(id, status, System.currentTimeMillis())
    }

    suspend fun setSensitivePermission(id: Long, allowed: Boolean) {
        dao.setSensitiveAllowed(id, allowed, System.currentTimeMillis())
    }

    suspend fun delete(id: Long) = dao.delete(id)

    private fun decrypt(value: String, contactId: Long): String = try {
        cipher.value.decrypt(value, field(contactId))
    } catch (e: GeneralSecurityException) {
        UNREADABLE
    } catch (e: IllegalArgumentException) {
        UNREADABLE
    }

    private fun field(contactId: Long): String = "memory.$contactId"

    private companion object {
        const val UNREADABLE = "(unreadable memory)"
    }
}
