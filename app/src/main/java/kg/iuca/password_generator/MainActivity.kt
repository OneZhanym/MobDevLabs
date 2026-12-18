package kg.iuca.password_generator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kg.iuca.password_generator.ui.theme.Password_GeneratorTheme // Укажи название своей темы из ui/theme/Theme.kt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Password_GeneratorTheme {
                PasswordScreen()
            }
        }
    }
}