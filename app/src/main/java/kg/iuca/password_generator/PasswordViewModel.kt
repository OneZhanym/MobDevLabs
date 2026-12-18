package kg.iuca.password_generator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class PasswordViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordUiState())
    val uiState: StateFlow<PasswordUiState> = _uiState.asStateFlow()

    private val lowercaseChars = "abcdefghijklmnopqrstuvwxyz"
    private val uppercaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val digitChars = "0123456789"
    private val specialChars = "!@#$%^&*()-_=+[]{}|;:,.<>?"

    fun onEvent(event: PasswordEvent) {
        when (event) {
            is PasswordEvent.LengthChanged -> {
                _uiState.update { it.copy(length = event.newLength.coerceIn(4, 32)) }
            }
            is PasswordEvent.ToggleLowercase -> {
                _uiState.update { it.copy(includeLowercase = event.enabled, errorMessage = null) }
            }
            is PasswordEvent.ToggleUppercase -> {
                _uiState.update { it.copy(includeUppercase = event.enabled, errorMessage = null) }
            }
            is PasswordEvent.ToggleDigits -> {
                _uiState.update { it.copy(includeDigits = event.enabled, errorMessage = null) }
            }
            is PasswordEvent.ToggleSpecial -> {
                _uiState.update { it.copy(includeSpecial = event.enabled, errorMessage = null) }
            }
            PasswordEvent.GeneratePassword -> generatePassword()
            PasswordEvent.ClearPassword -> clearPassword()
        }
    }

    private fun generatePassword() {
        val currentState = _uiState.value

        val charPool = buildString {
            if (currentState.includeLowercase) append(lowercaseChars)
            if (currentState.includeUppercase) append(uppercaseChars)
            if (currentState.includeDigits) append(digitChars)
            if (currentState.includeSpecial) append(specialChars)
        }

        // Проверка: должен быть выбран хотя бы один тип символов
        if (charPool.isEmpty()) {
            _uiState.update {
                it.copy(
                    password = "",
                    strength = PasswordStrength.NONE,
                    errorMessage = "Выберите хотя бы один тип символов для генерации!"
                )
            }
            return
        }

        val generated = buildString {
            repeat(currentState.length) {
                val randomIndex = Random.nextInt(charPool.length)
                append(charPool[randomIndex])
            }
        }

        val strength = calculateStrength(currentState)

        _uiState.update {
            it.copy(
                password = generated,
                strength = strength,
                errorMessage = null
            )
        }
    }

    private fun clearPassword() {
        _uiState.update {
            it.copy(
                password = "",
                strength = PasswordStrength.NONE,
                errorMessage = null
            )
        }
    }

    private fun calculateStrength(state: PasswordUiState): PasswordStrength {
        var score = 0
        if (state.length >= 8) score++
        if (state.length >= 12) score++
        if (state.includeLowercase) score++
        if (state.includeUppercase) score++
        if (state.includeDigits) score++
        if (state.includeSpecial) score++

        return when {
            score <= 2 -> PasswordStrength.WEAK
            score <= 4 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.STRONG
        }
    }
}