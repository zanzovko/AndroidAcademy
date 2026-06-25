package hr.ferit.zanzovko.dz4.data.model

import kotlinx.serialization.Serializable

// POST /login  ->  šalje
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

// POST /login  ->  vraća (200)
@Serializable
data class LoginResponse(
    val token: String
)

// Jedan task (GET /tasks/{id} i element liste iz GET /tasks/all)
@Serializable
data class Task(
    val id: String,
    val title: String,
    val body: String
)

// GET /tasks/all  ->  vraća omotač { "tasks": [...] }
@Serializable
data class TasksResponse(
    val tasks: List<Task>
)

// POST /tasks/create i PUT /tasks/{id}  ->  šalju isti oblik
@Serializable
data class TaskRequest(
    val title: String,
    val body: String
)

// POST /tasks/create  ->  vraća samo { "id": ... } (201)
@Serializable
data class CreateTaskResponse(
    val id: String
)
