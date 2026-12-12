package com.example.taskflow.data

import android.content.Context
import com.example.taskflow.util.Deadline
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Sauvegarde locale des tâches (JSON dans SharedPreferences). */
class TaskStore(context: Context) {

    private val prefs = context.getSharedPreferences("taskflow_data", Context.MODE_PRIVATE)
    private val _tasks = MutableStateFlow(load())
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    private val order = compareBy<TaskItem> { it.stage.isDone }
        .thenBy { it.deadline }
        .thenBy { it.title.lowercase() }

    init {
        if (_tasks.value.isEmpty() && !prefs.getBoolean(KEY_SEEDED, false)) {
            seed()
            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
        }
    }

    fun save(item: TaskItem) {
        val next = _tasks.value.toMutableList()
        val index = next.indexOfFirst { it.id == item.id }
        if (index >= 0) next[index] = item else next.add(item)
        _tasks.value = next.sortedWith(order)
        persist()
    }

    fun delete(id: String) {
        _tasks.value = _tasks.value.filterNot { it.id == id }
        persist()
    }

    private fun seed() {
        _tasks.value = listOf(
            TaskItem(
                title = "Appeler le cabinet dentaire",
                notes = "Déplacer le rendez-vous de jeudi.",
                deadline = Deadline.todayAt(8, 15),
                stage = Stage.COMPLETE
            ),
            TaskItem(
                title = "Réviser le chapitre 4",
                notes = "Relire les démonstrations et refaire les exercices 12 à 18.",
                deadline = Deadline.todayAt(18, 30),
                stage = Stage.ACTIVE
            ),
            TaskItem(
                title = "Préparer la présentation de vendredi",
                notes = "Plan en trois parties, huit diapositives maximum.",
                deadline = Deadline.tomorrowAt(9, 0)
            ),
            TaskItem(
                title = "Déposer le rapport de stage",
                notes = "Version PDF et annexes sur la plateforme.",
                deadline = Deadline.inDaysAt(2, 12, 0)
            )
        ).sortedWith(order)
        persist()
    }

    private fun load(): List<TaskItem> {
        val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val stage = runCatching {
                        Stage.valueOf(obj.optString("stage", Stage.BACKLOG.name))
                    }.getOrDefault(Stage.BACKLOG)
                    add(
                        TaskItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            notes = obj.optString("notes"),
                            deadline = obj.getLong("deadline"),
                            stage = stage
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persist() {
        val array = JSONArray()
        _tasks.value.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("notes", item.notes)
                    put("deadline", item.deadline)
                    put("stage", item.stage.name)
                }
            )
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    private companion object {
        const val KEY_TASKS = "tasks_v1"
        const val KEY_SEEDED = "starter_added"
    }
}
