package com.example.taskflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.taskflow.data.Stage
import com.example.taskflow.data.TaskItem
import com.example.taskflow.data.TaskStore
import com.example.taskflow.util.Deadline
import kotlinx.coroutines.flow.StateFlow

class TaskFlowViewModel(app: Application) : AndroidViewModel(app) {

    private val store = TaskStore(app)
    val tasks: StateFlow<List<TaskItem>> = store.tasks

    fun quickAdd(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        store.save(TaskItem(title = clean, deadline = Deadline.todayAt(18, 0)))
    }

    fun save(id: String?, title: String, notes: String, deadline: Long, stage: Stage) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val base = id?.let { key -> tasks.value.firstOrNull { it.id == key } }
        val updated = base?.copy(
            title = clean,
            notes = notes.trim(),
            deadline = deadline,
            stage = stage
        ) ?: TaskItem(
            title = clean,
            notes = notes.trim(),
            deadline = deadline,
            stage = stage
        )
        store.save(updated)
    }

    fun remove(id: String) = store.delete(id)

    fun toggle(item: TaskItem) {
        val next = if (item.stage.isDone) Stage.BACKLOG else Stage.COMPLETE
        store.save(item.copy(stage = next))
    }
}
