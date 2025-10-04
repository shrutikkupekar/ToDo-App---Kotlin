package com.example.composetodo

import android.os.Bundle
import android.os.Parcelable
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.unit.dp
import kotlinx.parcelize.Parcelize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    TodoScreen()
                }
            }
        }
    }
}

/** ---------------------- Model ---------------------- **/

@Parcelize
data class TodoItem(
    val id: Long,
    val label: String,
    val done: Boolean
) : Parcelable

// Saver to persist a SnapshotStateList<TodoItem> across configuration changes
private val ItemsSaver = listSaver<SnapshotStateList<TodoItem>, TodoItem>(
    save = { stateList -> stateList.toList() },
    restore = { restoredList -> restoredList.toMutableStateList() }
)

/** ---------------------- Top-level Screen (state owner) ---------------------- **/

@Composable
fun TodoScreen() {
    // Session persistence: survives rotation
    val items = rememberSaveable(saver = ItemsSaver) { mutableStateListOf<TodoItem>() }

    var input by rememberSaveable { mutableStateOf("") }
    var nextId by rememberSaveable { mutableLongStateOf(0L) }
    var showEmptyError by rememberSaveable { mutableStateOf(false) }

    val activeItems = items.filter { !it.done }
    val completedItems = items.filter { it.done }

    val onAdd: () -> Unit = {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            showEmptyError = true
        } else {
            items.add(TodoItem(id = nextId++, label = trimmed, done = false))
            input = ""
            showEmptyError = false
        }
    }

    val onToggle: (Long) -> Unit = { id ->
        val idx = items.indexOfFirst { it.id == id }
        if (idx >= 0) items[idx] = items[idx].copy(done = !items[idx].done)
    }

    val onDelete: (Long) -> Unit = { id ->
        items.removeAll { it.id == id }
    }

    TodoScaffold(
        input = input,
        onInputChange = { input = it },
        onAdd = onAdd,
        showEmptyError = showEmptyError,
        active = activeItems,
        completed = completedItems,
        onToggle = onToggle,
        onDelete = onDelete
    )
}

/** ---------------------- Stateless UI ---------------------- **/

@Composable
fun TodoScaffold(
    input: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    showEmptyError: Boolean,
    active: List<TodoItem>,
    completed: List<TodoItem>,
    onToggle: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .semantics { contentDescription = "Todo screen" },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("To-Do", style = MaterialTheme.typography.headlineMedium)

        // Input Row
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                label = { Text("Add a task") },
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "Add task text field" },
                singleLine = true,
                supportingText = {
                    if (showEmptyError) Text("Please enter something 🙂")
                },
                isError = showEmptyError,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onAdd()
                        focusManager.clearFocus()
                    }
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    onAdd()
                    focusManager.clearFocus()
                },
                modifier = Modifier.semantics { contentDescription = "Add button" }
            ) {
                Text("Add")
            }
        }

        // Active section
        if (active.isNotEmpty()) {
            Text("Items", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                items(active, key = { it.id }) { item ->
                    TodoRow(item = item, onToggle = { onToggle(item.id) }, onDelete = { onDelete(item.id) })
                }
            }
        } else {
            EmptyStateBox("No items yet")
        }

        // Completed section
        if (completed.isNotEmpty()) {
            Text("Completed Items", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                items(completed, key = { it.id }) { item ->
                    TodoRow(item = item, onToggle = { onToggle(item.id) }, onDelete = { onDelete(item.id) })
                }
            }
        } else {
            EmptyStateBox("Nothing completed yet")
        }
    }
}

@Composable
fun EmptyStateBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics { contentDescription = "Empty state: $message" },
        contentAlignment = Alignment.Center
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TodoRow(
    item: TodoItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .semantics { contentDescription = "Todo row ${item.label}" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.done,
            onCheckedChange = { onToggle() },
            modifier = Modifier.semantics { contentDescription = "Toggle ${item.label}" }
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = item.label,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            style = MaterialTheme.typography.bodyLarge
        )

        IconButton(
            onClick = onDelete,
            modifier = Modifier.semantics { contentDescription = "Delete ${item.label}" }
        ) {
            Text("✕")
        }
    }
}
