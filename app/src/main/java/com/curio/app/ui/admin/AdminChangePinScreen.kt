package com.curio.app.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.curio.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminChangePinScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    var currentPinError by remember { mutableStateOf<String?>(null) }
    var newPinError by remember { mutableStateOf<String?>(null) }
    var confirmPinError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        currentPinError = if (currentPin != settings.adminPin) "Incorrect current PIN" else null
        newPinError = if (newPin.length != 6) "New PIN must be 6 digits" else null
        confirmPinError = if (newPin != confirmPin) "PINs do not match" else null
        return currentPinError == null && newPinError == null && confirmPinError == null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Change Admin PIN") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.chat_back))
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
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter your current PIN, then choose a new 6-digit PIN.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = currentPin,
                onValueChange = {
                    if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                        currentPin = it
                        currentPinError = null
                    }
                },
                label = { Text("Current PIN") },
                singleLine = true,
                isError = currentPinError != null,
                supportingText = currentPinError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = newPin,
                onValueChange = {
                    if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                        newPin = it
                        newPinError = null
                    }
                },
                label = { Text("New PIN") },
                singleLine = true,
                isError = newPinError != null,
                supportingText = newPinError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmPin,
                onValueChange = {
                    if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                        confirmPin = it
                        confirmPinError = null
                    }
                },
                label = { Text("Confirm New PIN") },
                singleLine = true,
                isError = confirmPinError != null,
                supportingText = confirmPinError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (validate()) {
                        viewModel.saveSettings(settings.copy(adminPin = newPin))
                        currentPin = ""
                        newPin = ""
                        confirmPin = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Change PIN")
            }
        }
    }

    val saveStatus by viewModel.saveStatus.collectAsState()
    LaunchedEffect(saveStatus) {
        if (saveStatus == "saved") {
            snackbarHostState.showSnackbar("PIN changed successfully!")
            viewModel.clearSaveStatus()
        }
    }
}
