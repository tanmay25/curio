package com.curio.app.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.curio.app.R
import com.curio.app.domain.model.AppSettings
import com.curio.app.domain.model.LlmConfig
import com.curio.app.domain.model.LlmProviderType
import com.curio.app.domain.prompt.SocraticSystemPrompt
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderConfigScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val saveStatus by viewModel.saveStatus.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var provider by remember(settings) { mutableStateOf(settings.llmConfig.providerType) }
    var apiKey by remember(settings) { mutableStateOf(settings.llmConfig.apiKey) }
    var modelName by remember(settings) { mutableStateOf(settings.llmConfig.modelName) }
    var baseUrl by remember(settings) { mutableStateOf(settings.llmConfig.baseUrl) }
    var temperature by remember(settings) { mutableStateOf(settings.llmConfig.temperature) }
    var maxTokens by remember(settings) { mutableStateOf(settings.llmConfig.maxTokens) }
    var systemPrompt by remember(settings) { mutableStateOf(settings.llmConfig.systemPrompt.ifBlank { SocraticSystemPrompt.DEFAULT }) }
    var showApiKey by remember { mutableStateOf(false) }
    var providerDropdownExpanded by remember { mutableStateOf(false) }

    val doSave = {
        viewModel.saveSettings(
            settings.copy(
                llmConfig = LlmConfig(
                    providerType = provider,
                    apiKey = apiKey.trim(),
                    modelName = modelName.trim(),
                    baseUrl = baseUrl.trim(),
                    temperature = temperature,
                    maxTokens = maxTokens,
                    systemPrompt = systemPrompt
                )
            )
        )
    }

    LaunchedEffect(saveStatus) {
        if (saveStatus == "saved") {
            snackbarHostState.showSnackbar("Settings saved!")
            viewModel.clearSaveStatus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_section_llm)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.chat_back))
                    }
                },
                actions = {
                    IconButton(onClick = doSave) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = stringResource(R.string.admin_save),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Provider dropdown
            ExposedDropdownMenuBox(
                expanded = providerDropdownExpanded,
                onExpandedChange = { providerDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = provider.displayName(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.admin_provider_label)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = providerDropdownExpanded,
                    onDismissRequest = { providerDropdownExpanded = false }
                ) {
                    LlmProviderType.entries.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p.displayName()) },
                            onClick = {
                                provider = p
                                providerDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // API Key
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text(stringResource(R.string.admin_api_key_label)) },
                placeholder = { Text(stringResource(R.string.admin_api_key_hint)) },
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showApiKey = !showApiKey }) {
                        Icon(
                            if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Model name
            OutlinedTextField(
                value = modelName,
                onValueChange = { modelName = it },
                label = { Text(stringResource(R.string.admin_model_label)) },
                placeholder = { Text(stringResource(R.string.admin_model_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Base URL (for Ollama / custom)
            if (provider == LlmProviderType.OLLAMA) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text(stringResource(R.string.admin_base_url_label)) },
                    placeholder = { Text(stringResource(R.string.admin_base_url_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Temperature slider
            Column {
                Text(
                    text = stringResource(R.string.admin_temperature_label, "%.2f".format(temperature)),
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = temperature,
                    onValueChange = { temperature = it },
                    valueRange = 0f..1f,
                    steps = 9,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Max tokens slider
            Column {
                Text(
                    text = stringResource(R.string.admin_max_tokens_label, maxTokens),
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = maxTokens.toFloat(),
                    onValueChange = { maxTokens = it.roundToInt() },
                    valueRange = 128f..2048f,
                    steps = 14,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // System prompt
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.admin_system_prompt_label),
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = { systemPrompt = SocraticSystemPrompt.DEFAULT }) {
                    Text(stringResource(R.string.admin_reset_prompt))
                }
            }
            OutlinedTextField(
                value = systemPrompt,
                onValueChange = { systemPrompt = it },
                placeholder = { Text(stringResource(R.string.admin_system_prompt_hint)) },
                minLines = 6,
                maxLines = 15,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = doSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.admin_save))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun LlmProviderType.displayName(): String = when (this) {
    LlmProviderType.ANTHROPIC -> "Anthropic (Claude)"
    LlmProviderType.OPENAI -> "OpenAI (GPT)"
    LlmProviderType.GEMINI -> "Google Gemini"
    LlmProviderType.OLLAMA -> "Ollama / Custom"
}
