package com.kogen.money.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kogen.money.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsState,
    action: (SettingsAction) -> Unit,
) {
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_title)) }) },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.settings_salary_description), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.salaryInput,
                onValueChange = { action(SettingsAction.SalaryChanged(it)) },
                label = { Text(stringResource(R.string.settings_salary_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = stringResource(R.string.settings_description),
                modifier = Modifier.padding(top = 12.dp),
            )

            OutlinedTextField(
                value = state.weekdayInput,
                onValueChange = { action(SettingsAction.WeekdayChanged(it)) },
                label = { Text(stringResource(R.string.settings_weekday_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.saturdayInput,
                onValueChange = { action(SettingsAction.SaturdayChanged(it)) },
                label = { Text(stringResource(R.string.settings_saturday_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.sundayInput,
                onValueChange = { action(SettingsAction.SundayChanged(it)) },
                label = { Text(stringResource(R.string.settings_sunday_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { action(SettingsAction.Save) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                Text(stringResource(R.string.settings_save))
            }

            Text(
                text = stringResource(R.string.settings_hint),
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedButton(
                onClick = { action(SettingsAction.SignOut(context)) },
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            ) {
                Text(stringResource(R.string.settings_sign_out))
            }
        }
    }
}
