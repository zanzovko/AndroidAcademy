package hr.ferit.zanzovko.dz4.ui.tasklist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.model.Task
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskListViewModel(
    private val repository: TaskRepository,
    private val logger: AppLogger
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val tasks: StateFlow<List<Task>> = combine(
        repository.observeTasks(),
        searchQuery
    ) { allTasks, query ->
        if (query.isBlank()) {
            allTasks
        } else {
            allTasks.filter { it.title.contains(query, ignoreCase = true) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    var query by mutableStateOf("")
        private set

    var isSyncing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onQueryChange(value: String) {
        query = value
        searchQuery.value = value
    }

    fun clearQuery() {
        onQueryChange("")
    }

    fun sync() {
        viewModelScope.launch {
            isSyncing = true
            errorMessage = null
            repository.syncTasks()
                .onFailure {
                    logger.logE("sync: sinkronizacija nije uspjela", it)
                    errorMessage = "Sinkronizacija nije uspjela (offline?)"
                }
            isSyncing = false
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            logger.logD("deleteTask: $id")
            repository.deleteTask(id)
        }
    }
}