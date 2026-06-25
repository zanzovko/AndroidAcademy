package hr.ferit.zanzovko.dz4.data.repository

import hr.ferit.zanzovko.dz4.data.TokenProvider
import hr.ferit.zanzovko.dz4.data.local.TaskDao
import hr.ferit.zanzovko.dz4.data.local.TaskEntity
import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.model.LoginRequest
import hr.ferit.zanzovko.dz4.data.model.Task
import hr.ferit.zanzovko.dz4.data.model.TaskRequest
import hr.ferit.zanzovko.dz4.data.network.TaskApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class TaskRepository(
    private val api: TaskApiService,
    private val dao: TaskDao,
    private val tokenProvider: TokenProvider,
    private val logger: AppLogger
) {

    private fun TaskEntity.toTask() = Task(id = id, title = title, body = body)

    suspend fun login(username: String, password: String): Result<Unit> = runCatching {
        logger.logD("login: pokušaj prijave za $username")
        val response = api.login(LoginRequest(username, password))
        tokenProvider.token = response.token
        logger.logI("login: prijava uspjela")
    }.onFailure { logger.logE("login: prijava nije uspjela", it) }

    fun observeTasks(): Flow<List<Task>> =
        dao.observeAllTasks().map { list -> list.map { it.toTask() } }

    suspend fun syncTasks(): Result<Unit> = runCatching {
        logger.logD("syncTasks: dohvat sa servera")
        val serverTasks = api.getAllTasks().tasks.map {
            TaskEntity(id = it.id, title = it.title, body = it.body, isSynced = true)
        }
        val unsynced = dao.getUnsyncedTasks()
        dao.deleteAll()
        dao.insertAll(serverTasks)
        dao.insertAll(unsynced)
    }.onFailure { logger.logE("syncTasks: greška pri sinkronizaciji", it) }

    suspend fun getTask(id: String): Result<Task> = runCatching {
        dao.getTaskById(id)?.toTask() ?: error("Task nije pronađen")
    }

    suspend fun createTask(title: String, body: String): Result<Unit> = runCatching {
        val localId = UUID.randomUUID().toString()
        dao.insert(TaskEntity(id = localId, title = title, body = body, isSynced = false))
        logger.logD("createTask: spremljeno lokalno ($localId)")

        runCatching {
            val serverId = api.createTask(TaskRequest(title, body)).id
            dao.deleteById(localId)
            dao.insert(TaskEntity(id = serverId, title = title, body = body, isSynced = true))
            logger.logI("createTask: sinkronizirano ($serverId)")
        }
    }

    suspend fun updateTask(id: String, title: String, body: String): Result<Unit> = runCatching {
        dao.insert(TaskEntity(id = id, title = title, body = body, isSynced = false))
        runCatching {
            val response = api.updateTask(id, TaskRequest(title, body))
            if (response.isSuccessful) {
                dao.insert(TaskEntity(id = id, title = title, body = body, isSynced = true))
                logger.logI("updateTask: sinkronizirano ($id)")
            }
        }
    }

    suspend fun deleteTask(id: String): Result<Unit> = runCatching {
        dao.deleteById(id)
        logger.logD("deleteTask: obrisano lokalno ($id)")
        runCatching { api.deleteTask(id) }
    }
}