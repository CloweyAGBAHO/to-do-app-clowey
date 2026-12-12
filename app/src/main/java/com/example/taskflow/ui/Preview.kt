package com.example.taskflow.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.taskflow.data.Stage
import com.example.taskflow.data.TaskItem
import com.example.taskflow.ui.screens.HomeScreen
import com.example.taskflow.ui.theme.TaskFlowTheme
import com.example.taskflow.util.Deadline

@Preview(showBackground = true, backgroundColor = 0xFFF7F4EC)
@Composable
private fun HomePreview() {
    TaskFlowTheme {
        HomeScreen(
            tasks = listOf(
                TaskItem(
                    title = "Réviser le chapitre 4",
                    notes = "Exercices 12 à 18.",
                    deadline = Deadline.todayAt(18, 30),
                    stage = Stage.ACTIVE
                ),
                TaskItem(
                    title = "Préparer la présentation de vendredi",
                    deadline = Deadline.tomorrowAt(9, 0)
                ),
                TaskItem(
                    title = "Appeler le cabinet dentaire",
                    deadline = Deadline.todayAt(8, 15),
                    stage = Stage.COMPLETE
                )
            ),
            onOpen = {},
            onToggle = {},
            onQuickAdd = {},
            onCreate = {}
        )
    }
}
