package com.example.autocallblocker.presentation.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.autocallblocker.R
import com.example.autocallblocker.domain.model.BlockingRule

@Composable
fun RulesScreen(
    state: RulesUiState,
    onInputChanged: (String) -> Unit,
    onAddPrefix: () -> Unit,
    onRemovePrefix: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.rules_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.input,
            onValueChange = onInputChanged,
            label = { Text(stringResource(R.string.rules_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        val errorText = when (state.errorMessage) {
            "invalid" -> stringResource(R.string.rules_error_invalid)
            "duplicate" -> stringResource(R.string.rules_error_duplicate)
            "empty" -> stringResource(R.string.rules_error_empty)
            else -> null
        }
        if (errorText != null) {
            Spacer(Modifier.height(6.dp))
            Text(text = errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        if (state.successMessage == "added") {
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(R.string.rules_added), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(10.dp))
        Button(onClick = onAddPrefix, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.rules_add))
        }

        Spacer(Modifier.height(16.dp))

        if (state.rules.isEmpty() && !state.isLoading) {
            Text(
                text = stringResource(R.string.rules_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.rules, key = { it.prefix }) { rule ->
                    RuleRow(rule = rule, onRemove = { onRemovePrefix(rule.prefix) })
                }
            }
        }
    }
}

@Composable
private fun RuleRow(rule: BlockingRule, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rule.prefix,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.rules_remove)
                )
            }
        }
    }
}
