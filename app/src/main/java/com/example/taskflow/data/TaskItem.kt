package com.example.taskflow.data

import java.util.UUID

/** Les trois étapes possibles d'une tâche. */
enum class Stage(val label: String) {
    BACKLOG("À faire"),
    ACTIVE("En cours"),
    COMPLETE("Terminé");

    val isDone: Boolean
        get() = this == COMPLETE
}

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val deadline: Long,
    val stage: Stage = Stage.BACKLOG
)
