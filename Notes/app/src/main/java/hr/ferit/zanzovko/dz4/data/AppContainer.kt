package hr.ferit.zanzovko.dz4.data

import hr.ferit.zanzovko.dz4.data.network.RetrofitInstance
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository

/**
 * Jednostavan ručni DI (kao u pokaznom projektu).
 * Svi dijele isti TokenProvider, pa token spremljen pri loginu
 * automatski koristi svaki kasniji API poziv.
 */
object AppContainer {
    private val tokenProvider: TokenProvider by lazy { TokenProvider() }
    private val apiService by lazy { RetrofitInstance.create(tokenProvider) }
    val taskRepository: TaskRepository by lazy { TaskRepository(apiService, tokenProvider) }
}
