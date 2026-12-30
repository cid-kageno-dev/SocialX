package com.socialx.ai

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.socialx.ai.contacts.Contact
import com.socialx.ai.contacts.ContactRepository
import com.socialx.ai.core.database.AppDatabase
import com.socialx.ai.core.security.deviceFieldCipher
import com.socialx.ai.core.security.deviceNameHasher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private var repository: ContactRepository? = null

/** One database per process, so rotation does not reopen it. */
@Synchronized
fun contactRepository(context: Context): ContactRepository = repository ?: ContactRepository(
    AppDatabase.create(context).contacts(), lazy { deviceFieldCipher() }, lazy { deviceNameHasher() },
).also { repository = it }

@Composable
fun ContactsScreen(repo: ContactRepository, onOpen: (Contact) -> Unit) {
    val contacts by remember(repo) { repo.contacts }.collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf<Contact?>(null) }

    fun run(block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "Something went wrong. Try again."
            }
        }
    }

    OutlinedTextField(name, { name = it; message = null }, Modifier.fillMaxWidth(), label = { Text("Name") }, singleLine = true)
    Button(
        onClick = { run { if (repo.add(name)) name = "" else message = "That name is already saved." } },
        modifier = Modifier.fillMaxWidth(),
        enabled = name.isNotBlank(),
    ) { Text("Add contact") }
    message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    if (contacts.isEmpty()) Text("No contacts yet.")
    LazyColumn(Modifier.fillMaxWidth()) {
        items(contacts, key = { it.id }) { contact ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onOpen(contact) }, modifier = Modifier.weight(1f)) { Text(contact.name) }
                TextButton(onClick = { deleting = contact }) { Text("Delete") }
            }
        }
    }
    deleting?.let { contact ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${contact.name}?") },
            text = { Text("This also deletes their saved memories.") },
            confirmButton = { TextButton(onClick = { deleting = null; run { repo.delete(contact.id) } }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}
