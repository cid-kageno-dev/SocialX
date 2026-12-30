package com.socialx.ai

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.socialx.ai.contacts.ContactRepository
import com.socialx.ai.core.database.AppDatabase
import com.socialx.ai.core.model.MemoryStatus
import com.socialx.ai.core.security.deviceFieldCipher
import com.socialx.ai.memory.MemoryItem
import com.socialx.ai.memory.MemoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private var memoryRepository: MemoryRepository? = null

@Synchronized
fun memoryRepository(context: Context): MemoryRepository = memoryRepository ?: MemoryRepository(
    AppDatabase.create(context).memories(),
    lazy { deviceFieldCipher() },
).also { memoryRepository = it }

@Composable
fun ContactDetailScreen(contactId: Long, contacts: ContactRepository, memories: MemoryRepository) {
    val details by contacts.details(contactId).collectAsState(null)
    val memoryItems by memories.memories(contactId).collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var relationship by rememberSaveable(contactId) { mutableStateOf("") }
    var notes by rememberSaveable(contactId) { mutableStateOf("") }
    var sharingBlocked by rememberSaveable(contactId) { mutableStateOf(false) }
    var detailLoaded by remember(contactId) { mutableStateOf(false) }
    var memoryText by rememberSaveable(contactId) { mutableStateOf("") }
    var memorySensitive by rememberSaveable(contactId) { mutableStateOf(false) }
    var sensitiveAllowed by rememberSaveable(contactId) { mutableStateOf(false) }
    var editingMemory by rememberSaveable(contactId) { mutableStateOf<Long?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(details) {
        details?.let {
            if (!detailLoaded) {
                relationship = it.relationship ?: ""
                notes = it.notes ?: ""
                sharingBlocked = it.aiSharingBlocked
                detailLoaded = true
            }
        }
    }

    fun run(block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
                message = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "Something went wrong. Try again."
            }
        }
    }

    val contact = details
    if (contact == null) {
        Text("Loading contact...")
        return
    }

    Column(Modifier.fillMaxSize(), Arrangement.spacedBy(12.dp)) {
        Text(contact.name, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            relationship,
            { relationship = it },
            Modifier.fillMaxWidth(),
            label = { Text("Relationship") },
            singleLine = true,
        )
        OutlinedTextField(
            notes,
            { notes = it },
            Modifier.fillMaxWidth(),
            label = { Text("Notes") },
            minLines = 2,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(sharingBlocked, { sharingBlocked = it })
            Text("Block AI sharing", Modifier.padding(top = 12.dp))
        }
        Button(
            onClick = { run { contacts.updateDetails(contactId, relationship, notes, sharingBlocked) } },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save contact details") }

        HorizontalDivider()
        Text("Memories", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            memoryText,
            { memoryText = it; message = null },
            Modifier.fillMaxWidth(),
            label = { Text(if (editingMemory == null) "New memory" else "Edit memory") },
            minLines = 2,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(memorySensitive, {
                memorySensitive = it
                if (!it) sensitiveAllowed = false
            })
            Text("Sensitive", Modifier.padding(top = 12.dp))
        }
        if (memorySensitive) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(sensitiveAllowed, { sensitiveAllowed = it })
                Text("Allow this memory in prompts", Modifier.padding(top = 12.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val editId = editingMemory
                    run {
                        if (editId == null) {
                            memories.add(contactId, memoryText, memorySensitive, sensitiveAllowed)
                        } else {
                            memories.edit(editId, contactId, memoryText, memorySensitive, sensitiveAllowed)
                        }
                        memoryText = ""
                        memorySensitive = false
                        sensitiveAllowed = false
                        editingMemory = null
                    }
                },
                enabled = memoryText.isNotBlank(),
                modifier = Modifier.weight(1f),
            ) { Text(if (editingMemory == null) "Add memory" else "Save memory") }
            if (editingMemory != null) {
                TextButton(onClick = {
                    editingMemory = null
                    memoryText = ""
                    memorySensitive = false
                    sensitiveAllowed = false
                }) { Text("Cancel") }
            }
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        LazyColumn(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(memoryItems, key = { it.id }) { memory ->
                MemoryReviewCard(
                    memory = memory,
                    onEdit = {
                        editingMemory = memory.id
                        memoryText = memory.text
                        memorySensitive = memory.sensitive
                        sensitiveAllowed = memory.sensitiveAllowed
                    },
                    onApprove = { run { memories.setStatus(memory.id, MemoryStatus.APPROVED) } },
                    onReject = { run { memories.setStatus(memory.id, MemoryStatus.REJECTED) } },
                    onSensitivePermission = { allowed ->
                        run { memories.setSensitivePermission(memory.id, allowed) }
                    },
                    onDelete = { run { memories.delete(memory.id) } },
                )
            }
        }
    }
}

@Composable
private fun MemoryReviewCard(
    memory: MemoryItem,
    onEdit: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onSensitivePermission: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), Arrangement.spacedBy(6.dp)) {
            Text(memory.text)
            Text(
                "${memory.status.name.lowercase().replaceFirstChar { it.uppercase() }}${if (memory.sensitive) " - sensitive" else ""}",
                style = MaterialTheme.typography.labelMedium,
            )
            if (memory.sensitive) {
                Row {
                    Checkbox(memory.sensitiveAllowed, { onSensitivePermission(it) })
                    Text("Allow in prompts", Modifier.padding(top = 12.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onEdit) { Text("Edit") }
                if (memory.status != MemoryStatus.APPROVED) TextButton(onClick = onApprove) { Text("Approve") }
                if (memory.status != MemoryStatus.REJECTED) TextButton(onClick = onReject) { Text("Reject") }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
