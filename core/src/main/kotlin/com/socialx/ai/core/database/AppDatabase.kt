package com.socialx.ai.core.database

import android.content.Context
import androidx.room3.*
import com.socialx.ai.core.model.MemoryStatus
import kotlinx.coroutines.Dispatchers
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.Flow

// Columns ending in Enc hold FieldCipher output only.
@Entity(tableName = "contacts", indices = [Index("nameHash")])
data class ContactEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val nameEnc: String, val nameHash: String, val createdAt: Long,
    val updatedAt: Long = createdAt, val relationshipEnc: String? = null, val notesEnc: String? = null, val aiSharingBlocked: Boolean = false)

@Entity(
    tableName = "memories",
    foreignKeys = [ForeignKey(entity = ContactEntity::class, parentColumns = ["id"], childColumns = ["contactId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("contactId", "status")],
)
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val contactId: Long, val contentEnc: String,
    val status: MemoryStatus = MemoryStatus.PENDING, val isSensitive: Boolean = false, val createdAt: Long,
    val sensitiveAllowed: Boolean = false, val category: String = "GENERAL", val confidence: Float? = null, val reviewedAt: Long? = null,
)

@Dao
interface ContactDao {
    @Insert suspend fun insert(contact: ContactEntity): Long
    @Query("SELECT * FROM contacts") fun observeAll(): Flow<List<ContactEntity>>
    @Query("DELETE FROM contacts WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface MemoryDao {
    @Insert suspend fun insert(memory: MemoryEntity): Long
    @Query("SELECT * FROM memories WHERE contactId = :contactId") fun observe(contactId: Long): Flow<List<MemoryEntity>>
    @Query("UPDATE memories SET status = :status WHERE id = :id") suspend fun setStatus(id: Long, status: MemoryStatus)
    @Query("DELETE FROM memories WHERE id = :id") suspend fun delete(id: Long)
}

@Database(entities = [ContactEntity::class, MemoryEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contacts(): ContactDao
    abstract fun memories(): MemoryDao

    companion object {
        /** Call once and keep the instance. */
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder<AppDatabase>(context.applicationContext, context.getDatabasePath("socialx.db").absolutePath)
                .setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO).build()
    }
}
