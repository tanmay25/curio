package com.curio.app.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.curio.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onProviderConfig: () -> Unit,
    onSafetyConfig: () -> Unit,
    onConversationLog: () -> Unit,
    onChangePin: () -> Unit,
    onVoiceConfig: () -> Unit,
    onUsageConfig: () -> Unit,
    onChildProfile: () -> Unit,
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.chat_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SectionHeader(stringResource(R.string.admin_section_llm))

            ListItem(
                headlineContent = { Text(stringResource(R.string.admin_section_llm)) },
                supportingContent = { Text("Configure AI provider, API key, model") },
                leadingContent = { Icon(Icons.Default.Psychology, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onProviderConfig)
            )

            HorizontalDivider()
            SectionHeader(stringResource(R.string.admin_section_safety))

            ListItem(
                headlineContent = { Text(stringResource(R.string.admin_section_safety)) },
                supportingContent = { Text("Subjects, banned words, age group") },
                leadingContent = { Icon(Icons.Default.Security, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onSafetyConfig)
            )

            HorizontalDivider()
            SectionHeader("Session Controls")

            ListItem(
                headlineContent = { Text("Usage Timer") },
                supportingContent = { Text("Set daily screen-time limit") },
                leadingContent = { Icon(Icons.Default.Timer, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onUsageConfig)
            )

            ListItem(
                headlineContent = { Text("Voice Settings") },
                supportingContent = { Text("Speech speed, pitch, and language") },
                leadingContent = { Icon(Icons.Default.RecordVoiceOver, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onVoiceConfig)
            )

            HorizontalDivider()
            SectionHeader("Account")

            ListItem(
                headlineContent = { Text("Child Profile") },
                supportingContent = { Text("Set your child's name for personalized responses") },
                leadingContent = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onChildProfile)
            )

            ListItem(
                headlineContent = { Text(stringResource(R.string.admin_change_pin)) },
                supportingContent = { Text("Change the 6-digit admin PIN") },
                leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onChangePin)
            )

            HorizontalDivider()
            SectionHeader(stringResource(R.string.admin_section_logs))

            ListItem(
                headlineContent = { Text(stringResource(R.string.admin_section_logs)) },
                supportingContent = { Text("Review recent conversations") },
                leadingContent = { Icon(Icons.Default.Chat, contentDescription = null) },
                modifier = Modifier.clickable(onClick = onConversationLog)
            )

            ListItem(
                headlineContent = {
                    Text(
                        stringResource(R.string.admin_factory_reset),
                        color = MaterialTheme.colorScheme.error
                    )
                },
                supportingContent = { Text("Erase all data and settings") },
                leadingContent = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                modifier = Modifier.clickable { showResetDialog = true }
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.admin_factory_reset)) },
            text = { Text(stringResource(R.string.admin_factory_reset_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.factoryReset()
                    showResetDialog = false
                }) { Text(stringResource(R.string.dialog_yes), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
