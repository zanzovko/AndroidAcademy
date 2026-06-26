package hr.ferit.zanzovko.dz4.data.repository

import hr.ferit.zanzovko.dz4.data.TokenProvider
import hr.ferit.zanzovko.dz4.data.local.TaskDao
import hr.ferit.zanzovko.dz4.data.local.TaskEntity
import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.model.CreateTaskResponse
import hr.ferit.zanzovko.dz4.data.model.LoginResponse
import hr.ferit.zanzovko.dz4.data.model.Task
import hr.ferit.zanzovko.dz4.data.network.TaskApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class TaskRepositoryTest {

    private lateinit var api: TaskApiService
    private lateinit var dao: TaskDao
    private lateinit var tokenProvider: TokenProvider
    private lateinit var logger: AppLogger
    private lateinit var repository: TaskRepository

    @Before
    fun setup() {
        api = mockk()
        dao = mockk(relaxed = true)
        tokenProvider = TokenProvider()
        logger = mockk(relaxed = true)
        repository = TaskRepository(api, dao, tokenProvider, logger)
    }

    @Test
    fun `login sprema token kad je odgovor uspjesan`() = runTest {
        coEvery { api.login(any()) } returns LoginResponse(token = "abc123")

        val result = repository.login("marko", "tajna")

        assertTrue(result.isSuccess)
        assertEquals("abc123", tokenProvider.token)
    }

    @Test
    fun `login vraca neuspjeh kad api baci gresku`() = runTest {
        coEvery { api.login(any()) } throws RuntimeException("401 Unauthorized")

        val result = repository.login("marko", "krivaLozinka")

        assertTrue(result.isFailure)
    }

    @Test
    fun `observeTasks mapira entitete u domenske taskove`() = runTest {
        every { dao.observeAllTasks() } returns flowOf(
            listOf(
                TaskEntity(id = "1", title = "Naslov", body = "Opis", isSynced = true)
            )
        )

        val tasks = repository.observeTasks().first()

        assertEquals(listOf(Task(id = "1", title = "Naslov", body = "Opis")), tasks)
    }

    @Test
    fun `createTask sprema lokalno pa salje na server`() = runTest {
        coEvery { api.createTask(any()) } returns CreateTaskResponse(id = "server-1")

        val result = repository.createTask("Novi task", "Tekst")

        assertTrue(result.isSuccess)
        coVerify { dao.insert(any()) }
        coVerify { api.createTask(any()) }
    }

    @Test
    fun `deleteTask brise lokalno i poziva api`() = runTest {
        coEvery { api.deleteTask(any()) } returns Response.success(Unit)

        val result = repository.deleteTask("1")

        assertTrue(result.isSuccess)
        coVerify { dao.deleteById("1") }
        coVerify { api.deleteTask("1") }
    }
}