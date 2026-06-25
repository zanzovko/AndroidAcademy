package hr.ferit.zanzovko.dz4.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String
)

@Serializable
data class Task(
    val id: String,
    val title: String,
    val body: String
)

@Serializable
data class TasksResponse(
    val tasks: List<Task>
)

@Serializable
data class TaskRequest(
    val title: String,
    val body: String
)

@Serializable
data class CreateTaskResponse(
    val id: String
)
