package hr.ferit.zanzovko.dz4.data.network

import hr.ferit.zanzovko.dz4.data.model.CreateTaskResponse
import hr.ferit.zanzovko.dz4.data.model.LoginRequest
import hr.ferit.zanzovko.dz4.data.model.LoginResponse
import hr.ferit.zanzovko.dz4.data.model.Task
import hr.ferit.zanzovko.dz4.data.model.TaskRequest
import hr.ferit.zanzovko.dz4.data.model.TasksResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TaskApiService {

    // Login ne traži token
    @POST("login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // Svi pozivi ispod traže Authorization: Bearer <token> (dodaje ga interceptor)
    @GET("tasks/all")
    suspend fun getAllTasks(): TasksResponse

    @GET("tasks/{id}")
    suspend fun getTask(@Path("id") id: String): Task

    @POST("tasks/create")
    suspend fun createTask(@Body request: TaskRequest): CreateTaskResponse

    // PUT i DELETE vraćaju 204 (bez tijela) -> Response<Unit>
    @PUT("tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body request: TaskRequest
    ): Response<Unit>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<Unit>
}
