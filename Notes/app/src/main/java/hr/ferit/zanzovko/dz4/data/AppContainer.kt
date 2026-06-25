package hr.ferit.zanzovko.dz4.data

import hr.ferit.zanzovko.dz4.data.network.RetrofitInstance
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository

object AppContainer {
    private val tokenProvider: TokenProvider by lazy { TokenProvider() }
    private val apiService by lazy { RetrofitInstance.create(tokenProvider) }
    val taskRepository: TaskRepository by lazy { TaskRepository(apiService, tokenProvider) }
}
