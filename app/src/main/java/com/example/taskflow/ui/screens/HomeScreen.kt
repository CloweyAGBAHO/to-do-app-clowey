package com.example.taskflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.taskflow.data.Stage
import com.example.taskflow.data.TaskItem
import com.example.taskflow.ui.components.EmptyList
import com.example.taskflow.ui.components.FilterPill
import com.example.taskflow.ui.components.ProgressRing
import com.example.taskflow.ui.components.TaskRow
import com.example.taskflow.util.Deadline

enum class TaskFilter(val label: String) {
    ALL("Toutes"),
    BACKLOG("À faire"),
    ACTIVE("En cours"),
    DONE("Terminées")
}

@Composable
fun HomeScreen(
    tasks: List<TaskItem>,
    onOpen: (TaskItem) -> Unit,
    onToggle: (TaskItem) -> Unit,
    onQuickAdd: (String) -> Unit,
    onCreate: () -> Unit
) {
    var filterName by rememberSaveable { mutableStateOf(TaskFilter.ALL.name) }
    var draft by rememberSaveable { mutableStateOf("") }
    val filter = TaskFilter.valueOf(filterName)
    val visible = when (filter) {
        TaskFilter.ALL -> tasks
        TaskFilter.BACKLOG -> tasks.filter { it.stage == Stage.BACKLOG }
        TaskFilter.ACTIVE -> tasks.filter { it.stage == Stage.ACTIVE }
        TaskFilter.DONE -> tasks.filter { it.stage == Stage.COMPLETE }
    }
    val doneCount = tasks.count { it.stage.isDone }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
                text = { Text(text = "Nouvelle tâche") },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DayHeader(total = tasks.size, done = doneCount)
            }
            item {
                QuickComposer(
                    value = draft,
                    onValueChange = { draft = it },
                    onSubmit = {
                        if (draft.isNotBlank()) {
                            onQuickAdd(draft)
                            draft = ""
                        }
                    }
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskFilter.entries.forEach { option ->
                        FilterPill(
                            label = option.label,
                            selected = option == filter,
                            onClick = { filterName = option.name }
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mes tâches",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = countLabel(visible.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (visible.isEmpty()) {
                item { EmptyList(filter.label) }
            } else {
                items(visible, key = { it.id }) { item ->
                    TaskRow(
                        item = item,
                        onOpen = { onOpen(item) },
                        onToggle = { onToggle(item) }
                    )
                }
            }
        }
    }
}

private fun countLabel(count: Int): String {
    return if (count > 1) count.toString() + " tâches" else count.toString() + " tâche"
}

@Composable
private fun DayHeader(total: Int, done: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Bonjour 👋",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Ma journée",
                style = MaterialTheme.typography.displaySmall
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = Deadline.fullDay(System.currentTimeMillis()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        ProgressRing(done = done, total = total)
    }
}

@Composable
private fun QuickComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val enabled = value.isNotBlank()
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier
                    .padding(6.dp)
                    .size(20.dp),
                tint = MaterialTheme.colorScheme.secondary
            )
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Ajouter une tâche…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            IconButton(
                onClick = onSubmit,
                enabled = enabled,
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Ajouter",
                    modifier = Modifier.size(18.dp),
                    tint = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
