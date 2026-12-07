package com.franlop.android_firebase.ui.screens.db

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.franlop.android_firebase.model.Note
import com.franlop.android_firebase.utils.FirestoreManager
import kotlinx.coroutines.launch

@Composable
fun NotesScreen() {
    val firestore = remember { FirestoreManager() }
    val notes by remember { firestore.getNotesFlow() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    // null = cerrado; Note() = nueva; con id = edición
    var editing by remember { mutableStateOf<Note?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (notes.isEmpty()) {
            Text("No hay notas", Modifier.align(Alignment.Center))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
                items(notes, key = { it.id ?: it.hashCode() }) { note ->
                    Card(Modifier.fillMaxWidth().padding(4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(note.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(note.content)
                            }
                            IconButton(onClick = { editing = note }) { Icon(Icons.Default.Edit, contentDescription = "Editar") }
                            IconButton(onClick = {
                                note.id?.let { scope.launch { firestore.deleteNote(it) } }
                            }) { Icon(Icons.Default.Delete, contentDescription = "Borrar") }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { editing = Note() },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Agregar nota") }
    }

    editing?.let { current ->
        var title by remember(current) { mutableStateOf(current.title) }
        var content by remember(current) { mutableStateOf(current.content) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (current.id == null) "Nueva nota" else "Editar nota") },
            text = {
                Column {
                    OutlinedTextField(title, { title = it }, label = { Text("Título") })
                    OutlinedTextField(content, { content = it }, label = { Text("Contenido") })
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        val note = current.copy(title = title.trim(), content = content.trim())
                        scope.launch {
                            if (note.id == null) firestore.addNote(note) else firestore.updateNote(note)
                        }
                        editing = null
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancelar") } }
        )
    }
}
