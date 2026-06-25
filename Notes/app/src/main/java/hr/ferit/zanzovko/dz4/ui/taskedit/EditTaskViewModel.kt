package hr.ferit.zanzovko.dz4.ui.taskedit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository
import kotlinx.coroutines.launch

class EditTaskViewModel(
    private val repository: TaskRepository,
    private val taskId: String?
) : ViewModel() {

    // Prazan / null id znači da kreiramo novi task (POST), inače uređujemo postojeći (PUT)
    val isNewTask: Boolean = taskId.isNullOrBlank()

    var title by mutableStateOf("")
        private set

    var body by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false) // dohvat postojećeg taska
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        if (!isNewTask) {
            loadTask()
        }
    }

    private fun loadTask() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getTask(taskId!!)
                .onSuccess {
                    title = it.title
                    body = it.body
                }
                .onFailure { errorMessage = "Greška pri dohvaćanju taska" }
            isLoading = false
        }
    }

    fun onTitleChange(value: String) {
        title = value
    }

    fun onBodyChange(value: String) {
        body = value
    }

    fun save(onSuccess: () -> Unit) {
        if (title.isBlank()) {
            errorMessage = "Naslov ne smije biti prazan"
            return
        }
        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            val result = if (isNewTask) {
                repository.createTask(title, body).map { } // Result<String> -> Result<Unit>
            } else {
                repository.updateTask(taskId!!, title, body)
            }
            isSaving = false
            result
                .onSuccess { onSuccess() }
                .onFailure { errorMessage = "Spremanje nije uspjelo" }
        }
    }
}

class EditTaskViewModelFactory(
    private val repository: TaskRepository,
    private val taskId: String?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return EditTaskViewModel(repository, taskId) as T
    }
}
