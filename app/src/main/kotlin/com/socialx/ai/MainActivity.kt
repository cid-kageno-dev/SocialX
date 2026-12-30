package com.socialx.ai

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.socialx.ai.ui.SocialXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            SocialXTheme {
                val stack = rememberSaveable(saver = listSaver<SnapshotStateList<String>, String>(save = { it.toList() }, restore = { it.toMutableStateList() })) {
                    listOf("Home").toMutableStateList()
                }
                Scaffold { padding ->
                    NavDisplay(
                        backStack = stack,
                        modifier = Modifier.padding(padding),
                        onBack = { if (stack.size > 1) stack.removeLastOrNull() },
                        entryProvider = { key ->
                            NavEntry(key) {
                                Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.spacedBy(12.dp)) {
                                    Text(if (key == "Home") "SocialX AI" else key, style = MaterialTheme.typography.headlineMedium)
                                    if (key == "Home") listOf("Contacts", "Settings").forEach {
                                        Button(onClick = { if (stack.last() != it) stack.add(it) }, Modifier.fillMaxWidth()) { Text(it) }
                                    } else if (key == "Contacts") {
                                        ContactsScreen(contactRepository(this@MainActivity)) { contact ->
                                            if (stack.last() != "Contact:${contact.id}") stack.add("Contact:${contact.id}")
                                        }
                                    } else if (key.startsWith("Contact:")) {
                                        val contactId = key.substringAfter("Contact:").toLongOrNull()
                                        if (contactId == null) Text("Unknown contact.")
                                        else ContactDetailScreen(
                                            contactId,
                                            contactRepository(this@MainActivity),
                                            memoryRepository(this@MainActivity),
                                        )
                                    } else Text("Not built yet.")
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}
