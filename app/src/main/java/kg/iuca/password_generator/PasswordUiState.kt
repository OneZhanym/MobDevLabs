package kg.iuca.password_generator

enum class PasswordStrength(val label: String, val progress: Float) {
    NONE("Не определена", 0f),
    WEAK("Слабый", 0.33f),
    MEDIUM("Средний", 0.66f),
    STRONG("Надёжный", 1f)
}

data class PasswordUiState(
    val password: String = "",
    val length: Int = 12,
    val includeLowercase: Boolean = true,
    val includeUppercase: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSpecial: Boolean = false,
    val strength: PasswordStrength = PasswordStrength.NONE,
    val errorMessage: String? = null
)