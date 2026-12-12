package com.example.taskflow.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.taskflow.data.Stage
import com.example.taskflow.data.TaskItem
import com.example.taskflow.ui.components.ClockIcon
import com.example.taskflow.ui.components.EditorTextField
import com.example.taskflow.ui.components.FieldLabel
import com.example.taskflow.ui.components.PickerTile
import com.example.taskflow.ui.components.StageOption
import com.example.taskflow.util.Deadline
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initial: TaskItem?,
    onClose: () -> Unit,
    onSave: (String, String, Long, Stage) -> Unit
) {
    val context = LocalContext.current
    var title by rememberSaveable(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var notes by rememberSaveable(initial?.id) { mutableStateOf(initial?.notes.orEmpty()) }
    var deadline by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.deadline ?: Deadline.todayAt(18, 0))
    }
    var stageName by rememberSaveable(initial?.id) {
        mutableStateOf((initial?.stage ?: Stage.BACKLOG).name)
    }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    val stage = Stage.valueOf(stageName)

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Fermer"
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onClose) {
                    Text(text = "Annuler")
                }
            }

            Text(
                text = if (initial == null) "Nouvelle tâche" else "Modifier la tâche",
                style = MaterialTheme.typography.displaySmall
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Organisez votre journée en quelques mots.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))
            FieldLabel("TITRE")
            EditorTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = "Ex. Préparer la réunion de lundi"
            )
            Spacer(modifier = Modifier.height(16.dp))
            FieldLabel("NOTES")
            EditorTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Détails, liens, points à ne pas oublier…",
                minLines = 4
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PickerTile(
                    icon = Icons.Filled.DateRange,
                    label = "DATE",
                    value = Deadline.shortDay(deadline),
                    onClick = { showDate = true },
                    modifier = Modifier.weight(1f)
                )
                PickerTile(
                    icon = ClockIcon,
                    label = "HEURE",
                    value = Deadline.time(deadline),
                    onClick = { showTime = true },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            FieldLabel("STATUT")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Stage.entries.forEach { option ->
                    StageOption(
                        stage = option,
                        selected = option == stage,
                        onClick = { stageName = option.name },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
            Button(
                onClick = { onSave(title, notes, deadline, stage) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.width(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (initial == null) "Créer la tâche" else "Enregistrer les modifications"
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDate) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = Deadline.toUtcDate(deadline)
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { chosen ->
                            deadline = Deadline.withDate(deadline, chosen)
                        }
                        showDate = false
                    }
                ) {
                    Text(text = "Valider")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) {
                    Text(text = "Annuler")
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTime) {
        val base = remember(deadline) {
            Calendar.getInstance().apply { timeInMillis = deadline }
        }
        DisposableEffect(Unit) {
            val dialog = TimePickerDialog(
                context,
                { _, hour, minute ->
                    deadline = Deadline.withTime(deadline, hour, minute)
                    showTime = false
                },
                base.get(Calendar.HOUR_OF_DAY),
                base.get(Calendar.MINUTE),
                true
            )
            dialog.setOnDismissListener { showTime = false }
            dialog.show()
            onDispose { dialog.dismiss() }
        }
    }
}
