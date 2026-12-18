package kg.iuca.password_generator

sealed interface PasswordEvent {
    data class LengthChanged(val newLength: Int) : PasswordEvent
    data class ToggleLowercase(val enabled: Boolean) : PasswordEvent
    data class ToggleUppercase(val enabled: Boolean) : PasswordEvent
    data class ToggleDigits(val enabled: Boolean) : PasswordEvent
    data class ToggleSpecial(val enabled: Boolean) : PasswordEvent
    data object GeneratePassword : PasswordEvent
    data object ClearPassword : PasswordEvent
}