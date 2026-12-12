package com.example.taskflow.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskflow.ui.screens.DetailsScreen
import com.example.taskflow.ui.screens.EditorScreen
import com.example.taskflow.ui.screens.HomeScreen

private enum class Screen {
    HOME,
    DETAIL,
    EDITOR
}

@Composable
fun TaskFlowApp(viewModel: TaskFlowViewModel = viewModel()) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var screenName by rememberSaveable { mutableStateOf(Screen.HOME.name) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val current = tasks.firstOrNull { it.id == openId }

    BackHandler(enabled = screenName != Screen.HOME.name) {
        if (screenName == Screen.EDITOR.name && current != null) {
            screenName = Screen.DETAIL.name
        } else {
            screenName = Screen.HOME.name
            openId = null
        }
    }

    when (screenName) {
        Screen.DETAIL.name -> {
            if (current == null) {
                LaunchedEffect(Unit) {
                    screenName = Screen.HOME.name
                    openId = null
                }
            } else {
                DetailsScreen(
                    task = current,
                    onBack = {
                        screenName = Screen.HOME.name
                        openId = null
                    },
                    onEdit = { screenName = Screen.EDITOR.name },
                    onToggle = { viewModel.toggle(current) },
                    onDelete = {
                        viewModel.remove(current.id)
                        screenName = Screen.HOME.name
                        openId = null
                    }
                )
            }
        }

        Screen.EDITOR.name -> {
            val editing = current
            EditorScreen(
                initial = editing,
                onClose = {
                    if (editing != null) {
                        screenName = Screen.DETAIL.name
                    } else {
                        screenName = Screen.HOME.name
                        openId = null
                    }
                },
                onSave = { title, notes, deadline, stage ->
                    viewModel.save(editing?.id, title, notes, deadline, stage)
                    if (editing != null) {
                        screenName = Screen.DETAIL.name
                    } else {
                        screenName = Screen.HOME.name
                        openId = null
                    }
                }
            )
        }

        else -> HomeScreen(
            tasks = tasks,
            onOpen = { item ->
                openId = item.id
                screenName = Screen.DETAIL.name
            },
            onToggle = viewModel::toggle,
            onQuickAdd = viewModel::quickAdd,
            onCreate = {
                openId = null
                screenName = Screen.EDITOR.name
            }
        )
    }
}
