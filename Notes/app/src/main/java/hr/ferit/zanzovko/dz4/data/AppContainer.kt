package hr.ferit.zanzovko.dz4.data

import android.content.Context
import androidx.room.Room
import hr.ferit.zanzovko.dz4.data.local.TaskDatabase
import hr.ferit.zanzovko.dz4.data.network.RetrofitInstance
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository

object AppContainer {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val tokenProvider: TokenProvider by lazy { TokenProvider() }

    private val apiService by lazy { RetrofitInstance.create(tokenProvider) }

    private val database by lazy {
        Room.databaseBuilder(
            appContext,
            TaskDatabase::class.java,
            "notes-database"
        ).build()
    }

    val taskRepository: TaskRepository by lazy {
        TaskRepository(apiService, database.taskDao(), tokenProvider)
    }
}
