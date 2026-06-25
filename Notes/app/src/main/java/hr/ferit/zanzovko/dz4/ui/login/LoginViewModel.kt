package hr.ferit.zanzovko.dz4.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: TaskRepository,
    private val logger: AppLogger
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onUsernameChange(value: String) {
        username = value
        errorMessage = null
    }

    fun onPasswordChange(value: String) {
        password = value
        errorMessage = null
    }

    fun login(onSuccess: () -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            errorMessage = "Unesite korisničko ime i lozinku"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.login(username, password)
                .onSuccess {
                    logger.logI("login: korisnik prijavljen")
                    onSuccess()
                }
                .onFailure {
                    logger.logE("login: prijava nije uspjela", it)
                    errorMessage = "Prijava nije uspjela. Provjerite podatke."
                }
            isLoading = false
        }
    }
}