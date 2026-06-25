package hr.ferit.zanzovko.dz4.data.repository

import hr.ferit.zanzovko.dz4.data.TokenProvider
import hr.ferit.zanzovko.dz4.data.model.LoginRequest
import hr.ferit.zanzovko.dz4.data.model.Task
import hr.ferit.zanzovko.dz4.data.model.TaskRequest
import hr.ferit.zanzovko.dz4.data.network.TaskApiService

class TaskRepository(
    private val api: TaskApiService,
    private val tokenProvider: TokenProvider
) {

    // 1. LOGIN -> sprema token za sve daljnje pozive
    suspend fun login(username: String, password: String): Result<Unit> = runCatching {
        val response = api.login(LoginRequest(username, password))
        tokenProvider.token = response.token
    }

    // 2. Dohvat svih taskova
    suspend fun getAllTasks(): Result<List<Task>> = runCatching {
        api.getAllTasks().tasks
    }

    // 4. Dohvat jednog taska po ID-u (za prefill Edit ekrana)
    suspend fun getTask(id: String): Result<Task> = runCatching {
        api.getTask(id)
    }

    // 3. Kreiranje (POST) -> vraća id novog taska
    suspend fun createTask(title: String, body: String): Result<String> = runCatching {
        api.createTask(TaskRequest(title, body)).id
    }

    // 4. Ažuriranje (PUT) -> 204 bez tijela
    suspend fun updateTask(id: String, title: String, body: String): Result<Unit> = runCatching {
        val response = api.updateTask(id, TaskRequest(title, body))
        if (!response.isSuccessful) error("HTTP ${response.code()}")
    }

    // 5. Brisanje (DELETE) -> 204 bez tijela
    suspend fun deleteTask(id: String): Result<Unit> = runCatching {
        val response = api.deleteTask(id)
        if (!response.isSuccessful) error("HTTP ${response.code()}")
    }
}
