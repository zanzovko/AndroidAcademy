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

    suspend fun login(username: String, password: String): Result<Unit> = runCatching {
        val response = api.login(LoginRequest(username, password))
        tokenProvider.token = response.token
    }

    suspend fun getAllTasks(): Result<List<Task>> = runCatching {
        api.getAllTasks().tasks
    }

    suspend fun getTask(id: String): Result<Task> = runCatching {
        api.getTask(id)
    }

    suspend fun createTask(title: String, body: String): Result<String> = runCatching {
        api.createTask(TaskRequest(title, body)).id
    }

    suspend fun updateTask(id: String, title: String, body: String): Result<Unit> = runCatching {
        val response = api.updateTask(id, TaskRequest(title, body))
        if (!response.isSuccessful) error("HTTP ${response.code()}")
    }

    suspend fun deleteTask(id: String): Result<Unit> = runCatching {
        val response = api.deleteTask(id)
        if (!response.isSuccessful) error("HTTP ${response.code()}")
    }
}
