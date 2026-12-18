package kg.iuca.password_generator

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreen(
    viewModel: PasswordViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    PasswordScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onCopyClick = {
            if (uiState.password.isNotEmpty()) {
                clipboardManager.setText(AnnotatedString(uiState.password))
                Toast.makeText(context, "Пароль скопирован", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreenContent(
    uiState: PasswordUiState,
    onEvent: (PasswordEvent) -> Unit,
    onCopyClick: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Генератор паролей",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Карточка отображения пароля (пустое состояние / результат / ошибка)
            PasswordDisplayCard(
                password = uiState.password,
                errorMessage = uiState.errorMessage,
                onCopyClick = onCopyClick
            )

            // Индикатор надёжности
            StrengthIndicator(strength = uiState.strength)

            // Выбор длины пароля
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Длина пароля",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${uiState.length} симв.",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = uiState.length.toFloat(),
                        onValueChange = { onEvent(PasswordEvent.LengthChanged(it.toInt())) },
                        valueRange = 4f..32f,
                        steps = 27
                    )
                }
            }

            // Переключатели типов символов
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    OptionSwitchRow(
                        title = "Строчные буквы",
                        subtitle = "a-z",
                        checked = uiState.includeLowercase,
                        onCheckedChange = { onEvent(PasswordEvent.ToggleLowercase(it)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    OptionSwitchRow(
                        title = "Заглавные буквы",
                        subtitle = "A-Z",
                        checked = uiState.includeUppercase,
                        onCheckedChange = { onEvent(PasswordEvent.ToggleUppercase(it)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    OptionSwitchRow(
                        title = "Цифры",
                        subtitle = "0-9",
                        checked = uiState.includeDigits,
                        onCheckedChange = { onEvent(PasswordEvent.ToggleDigits(it)) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    OptionSwitchRow(
                        title = "Специальные символы",
                        subtitle = "!@#$%^&*()",
                        checked = uiState.includeSpecial,
                        onCheckedChange = { onEvent(PasswordEvent.ToggleSpecial(it)) }
                    )
                }
            }

            // Кнопки действий
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onEvent(PasswordEvent.ClearPassword) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Очистить", fontSize = 15.sp)
                }

                Button(
                    onClick = { onEvent(PasswordEvent.GeneratePassword) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.password.isEmpty()) "Сгенерировать" else "Обновить",
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Сгенерированный пароль")
@Composable
fun PasswordScreenResultPreview() {
    MaterialTheme {
        PasswordScreenContent(
            uiState = PasswordUiState(
                password = "K9#mP2!xQ7@z",
                length = 12,
                includeLowercase = true,
                includeUppercase = true,
                includeDigits = true,
                includeSpecial = true,
                strength = PasswordStrength.STRONG
            ),
            onEvent = {},
            onCopyClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Ошибка валидации")
@Composable
fun PasswordScreenErrorPreview() {
    MaterialTheme {
        PasswordScreenContent(
            uiState = PasswordUiState(
                includeLowercase = false,
                includeUppercase = false,
                includeDigits = false,
                includeSpecial = false,
                errorMessage = "Выберите хотя бы один тип символов для генерации!"
            ),
            onEvent = {},
            onCopyClick = {}
        )
    }
}