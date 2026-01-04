package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoapp.ui.theme.ToDoAppTheme
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.compose.ui.platform.LocalContext
import com.example.todoapp.ui.theme.ToDoAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ToDoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TodoScreen()
                }
            }
        }
    }
}


fun saveTasks(context: Context, tasks: List<Task>) {
    val prefs = context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
    val json = Gson().toJson(tasks)
    prefs.edit().putString("tasks", json).apply()
}

fun loadTasks(context: Context): List<Task> {
    val prefs = context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
    val json = prefs.getString("tasks", null) ?: return emptyList()
    val type = object : TypeToken<List<Task>>() {}.type
    return Gson().fromJson(json, type)
}

// новый тип данных
data class Task(
    val text: String,
    val isCompleted: Boolean
)

// основной интерфейс
@Composable
fun TodoScreen() {
    val context = LocalContext.current
    var tasks by remember { mutableStateOf(loadTasks(context)) }
    var taskText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {

        // пропуск под камеру
        Spacer(modifier = Modifier.height(60.dp))

        // поле ввода
        OutlinedTextField(
            value = taskText,
            onValueChange = { taskText = it },
            label = { Text("Введите задачу") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // кнопка добавить
        Button(
            onClick = {
                if (taskText.isNotEmpty()) {
                    tasks = tasks + Task(text = taskText, isCompleted = false)
                    saveTasks(context, tasks)
                    taskText = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(tasks) { index, task ->
                TaskItem(
                    task = task,
                    onToggle = {
                        tasks = tasks.mapIndexed { i, t ->
                            if (i == index) t.copy(isCompleted = !t.isCompleted)
                            else t
                        }
                        saveTasks(context, tasks)
                    },
                    onDelete = {
                        tasks = tasks.filterIndexed { i, _ -> i != index }
                        saveTasks(context, tasks)
                    }
                )
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggle() }
                )
                Text(
                    text = task.text,
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Button(onClick = onDelete) {
                Text("Удалить")
            }
        }
    }
}