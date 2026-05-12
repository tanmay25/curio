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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.curio.app.R
import com.curio.app.domain.model.AgeGroup
import com.curio.app.domain.model.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyConfigScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val saveStatus by viewModel.saveStatus.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var ageGroup by remember(settings) { mutableStateOf(settings.ageGroup) }
    var enabledSubjects by remember(settings) { mutableStateOf(settings.enabledSubjects.toMutableSet()) }
    var bannedWordsText by remember(settings) {
        mutableStateOf(settings.bannedWords.joinToString(", "))
    }
    var ageDropdownExpanded by remember { mutableStateOf(false) }

    val doSave = {
        val newBannedWords = bannedWordsText
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet()
        viewModel.saveSettings(
            settings.copy(
                ageGroup = ageGroup,
                enabledSubjects = enabledSubjects,
                bannedWords = newBannedWords
            )
        )
    }

    LaunchedEffect(saveStatus) {
        if (saveStatus == "saved") {
            snackbarHostState.showSnackbar("Safety settings saved!")
            viewModel.clearSaveStatus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_section_safety)) },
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

            // Age group
            ExposedDropdownMenuBox(
                expanded = ageDropdownExpanded,
                onExpandedChange = { ageDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = "${ageGroup.label} (${ageGroup.range})",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.admin_age_group_label)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ageDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = ageDropdownExpanded,
                    onDismissRequest = { ageDropdownExpanded = false }
                ) {
                    AgeGroup.entries.forEach { ag ->
                        DropdownMenuItem(
                            text = { Text("${ag.label} (${ag.range})") },
                            onClick = {
                                ageGroup = ag
                                ageDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Text(
                text = "Age group controls built-in content filters. Ages 6–8 has the strictest filtering.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            // Subjects
            Text(
                text = stringResource(R.string.admin_subjects_label),
                style = MaterialTheme.typography.bodyMedium
            )
            Subject.entries.forEach { subject ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(subject.displayName, style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = enabledSubjects.contains(subject.name),
                        onCheckedChange = { checked ->
                            enabledSubjects = enabledSubjects.toMutableSet().apply {
                                if (checked) add(subject.name) else remove(subject.name)
                            }
                        }
                    )
                }
            }

            Text(
                text = "Disabled subjects are blocked in Curio's responses.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            // Banned words
            OutlinedTextField(
                value = bannedWordsText,
                onValueChange = { bannedWordsText = it },
                label = { Text(stringResource(R.string.admin_banned_words_label)) },
                placeholder = { Text(stringResource(R.string.admin_banned_words_hint)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Separate words or phrases with commas. Applied to both questions and answers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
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
