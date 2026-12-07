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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.franlop.android_firebase.model.Contact
import com.franlop.android_firebase.utils.RealtimeManager

@Composable
fun ContactsScreen() {
    val realtime = remember { RealtimeManager() }
    val contacts by remember { realtime.getContactsFlow() }.collectAsState(initial = emptyList())
    // null = cerrado; Contact() = nuevo; con key = edición
    var editing by remember { mutableStateOf<Contact?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (contacts.isEmpty()) {
            Text("No hay contactos", Modifier.align(Alignment.Center))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
                items(contacts, key = { it.key ?: it.hashCode() }) { contact ->
                    ContactItem(
                        contact = contact,
                        onEdit = { editing = contact },
                        onDelete = { contact.key?.let(realtime::deleteContact) }
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = { editing = Contact() },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Agregar contacto") }
    }

    editing?.let { current ->
        ContactDialog(
            initial = current,
            onDismiss = { editing = null },
            onSave = { contact ->
                val key = current.key
                if (key == null) realtime.addContact(contact) else realtime.updateContact(key, contact)
                editing = null
            }
        )
    }
}

@Composable
private fun ContactItem(contact: Contact, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(4.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(contact.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(contact.phoneNumber)
                Text(contact.email, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Borrar") }
        }
    }
}

@Composable
private fun ContactDialog(initial: Contact, onDismiss: () -> Unit, onSave: (Contact) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var phone by remember { mutableStateOf(initial.phoneNumber) }
    var email by remember { mutableStateOf(initial.email) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.key == null) "Nuevo contacto" else "Editar contacto") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") })
                OutlinedTextField(phone, { phone = it }, label = { Text("Teléfono") })
                OutlinedTextField(email, { email = it }, label = { Text("Correo") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(Contact(name = name.trim(), phoneNumber = phone.trim(), email = email.trim())) },
                enabled = name.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
