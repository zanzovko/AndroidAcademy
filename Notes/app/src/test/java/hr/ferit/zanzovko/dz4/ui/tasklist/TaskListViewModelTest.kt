package hr.ferit.zanzovko.dz4.ui.tasklist

import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.model.Task
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: TaskRepository
    private lateinit var logger: AppLogger
    private lateinit var viewModel: TaskListViewModel

    private val allTasks = listOf(
        Task(id = "1", title = "Kupiti mlijeko", body = ""),
        Task(id = "2", title = "Napisati izvještaj", body = ""),
        Task(id = "3", title = "Mljekarica zove", body = "")
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        logger = mockk(relaxed = true)
        every { repository.observeTasks() } returns MutableStateFlow(allTasks)
        coEvery { repository.syncTasks() } returns Result.success(Unit)
        viewModel = TaskListViewModel(repository, logger)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `bez upita prikazuju se svi taskovi`() = runTest(testDispatcher) {
        // Pokrećemo skupljanje flow-a u pozadini kako bi SharingStarted.WhileSubscribed proradio
        backgroundScope.launch { viewModel.tasks.collect {} }
        advanceUntilIdle()

        assertEquals(allTasks, viewModel.tasks.value)
    }

    @Test
    fun `pretraga filtrira taskove po naslovu bez obzira na velika i mala slova`() = runTest(testDispatcher) {
        backgroundScope.launch { viewModel.tasks.collect {} }

        viewModel.onQueryChange("mlij")
        advanceUntilIdle()

        val result = viewModel.tasks.value

        assertEquals(listOf(allTasks[0]), result)
    }

    @Test
    fun `pretraga koja ne pogada nista vraca praznu lista`() = runTest(testDispatcher) {
        backgroundScope.launch { viewModel.tasks.collect {} }

        viewModel.onQueryChange("nepostojeci task")
        advanceUntilIdle()

        assertEquals(emptyList<Task>(), viewModel.tasks.value)
    }

    @Test
    fun `clearQuery vraca sve taskove nazad`() = runTest(testDispatcher) {
        backgroundScope.launch { viewModel.tasks.collect {} }

        viewModel.onQueryChange("izvjestaj")
        advanceUntilIdle()

        viewModel.clearQuery()
        advanceUntilIdle()

        assertEquals(allTasks, viewModel.tasks.value)
        assertEquals("", viewModel.query)
    }
}