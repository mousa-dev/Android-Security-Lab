package com.mahmoud.securitylab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmoud.securitylab.data.local.NoteDatabase
import com.mahmoud.securitylab.data.local.SecretNoteEntity
import com.mahmoud.securitylab.data.local.SessionPrefs
import com.mahmoud.securitylab.ui.theme.AmberWarn
import com.mahmoud.securitylab.ui.theme.CyanAccent
import com.mahmoud.securitylab.ui.theme.EmeraldSecure
import com.mahmoud.securitylab.ui.theme.RoseVulnerable
import com.mahmoud.securitylab.ui.theme.SlateSurface
import kotlinx.coroutines.launch

@Composable
fun NotesStorageScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { SessionPrefs(context) }
    val dao = remember { NoteDatabase.getInstance(context).noteDao() }
    val notes by dao.observeNotes().collectAsState(initial = emptyList())

    var tokenInput by remember { mutableStateOf(prefs.getAuthToken()) }
    var savedToken by remember { mutableStateOf(prefs.getAuthToken()) }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Plain SharedPreferences Token Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Session 4 Lab: Plain SharedPreferences & Logcat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmberWarn
                )
                Text(
                    text = "Saves token to unencrypted user_session_prefs.xml & logs it via Log.d (no FLAG_SECURE).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("User Auth Token (e.g. eyJhbGci...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            prefs.saveAuthToken(tokenInput)
                            savedToken = prefs.getAuthToken()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = Color(0xFF0F172A))
                    ) {
                        Text("Save Token", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = {
                        prefs.clear()
                        tokenInput = ""
                        savedToken = ""
                    }) {
                        Text("Clear")
                    }
                }
                if (savedToken.isNotBlank()) {
                    Text(
                        text = "Stored in plain XML: $savedToken",
                        fontFamily = FontFamily.Monospace,
                        color = RoseVulnerable,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Plain Room SQLite Database Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Session 4 Lab: Unencrypted Room DB (notes_plain.db)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    label = { Text("Secret Note Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteBody,
                    onValueChange = { noteBody = it },
                    label = { Text("Sensitive Content (PIN, Recovery Code, etc.)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (noteTitle.isNotBlank() || noteBody.isNotBlank()) {
                                scope.launch {
                                    dao.insert(
                                        SecretNoteEntity(
                                            title = noteTitle.ifBlank { "Untitled" },
                                            content = noteBody
                                        )
                                    )
                                    noteTitle = ""
                                    noteBody = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecure, contentColor = Color(0xFF0F172A))
                    ) {
                        Text("Save to Room DB", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { scope.launch { dao.clearAll() } }) {
                        Text("Clear DB")
                    }
                }

                if (notes.isEmpty()) {
                    Text(
                        text = "No saved notes yet. Add one, then open Database Inspector in Android Studio!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                } else {
                    notes.forEach { note ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text(note.title, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(note.content, color = Color(0xFFCBD5E1), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
