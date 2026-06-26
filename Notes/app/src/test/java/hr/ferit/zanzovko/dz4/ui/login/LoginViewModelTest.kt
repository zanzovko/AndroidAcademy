package hr.ferit.zanzovko.dz4.ui.login

import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: TaskRepository
    private lateinit var logger: AppLogger
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        logger = mockk(relaxed = true)
        viewModel = LoginViewModel(repository, logger)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `prazna polja postavljaju gresku i ne zovu repository`() = runTest(testDispatcher) {
        viewModel.login { }

        assertNotNull(viewModel.errorMessage)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun `uspjesna prijava poziva onSuccess i ne postavlja gresku`() = runTest(testDispatcher) {
        coEvery { repository.login("marko", "tajna") } returns Result.success(Unit)
        viewModel.onUsernameChange("marko")
        viewModel.onPasswordChange("tajna")

        var success = false
        viewModel.login { success = true }
        advanceUntilIdle()

        assertTrue(success)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `neuspjesna prijava postavlja poruku o gresci`() = runTest(testDispatcher) {
        coEvery { repository.login(any(), any()) } returns Result.failure(RuntimeException("nope"))
        viewModel.onUsernameChange("marko")
        viewModel.onPasswordChange("krivaLozinka")

        var success = false
        viewModel.login { success = true }
        advanceUntilIdle()

        assertNotNull(viewModel.errorMessage)
        assertFalse(success)
    }
}