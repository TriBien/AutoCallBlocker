package com.example.autocallblocker.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.autocallblocker.R

@Composable
fun HomeScreen(
    state: HomeUiState,
    onManageScreening: () -> Unit,
    onGrantContacts: () -> Unit,
    onManagePrefixes: () -> Unit,
    onViewHistory: () -> Unit,
    onAllowSavedContactsChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        StatusCard(
            title = stringResource(R.string.home_screening_status),
            status = when {
                !state.isRoleAvailable -> stringResource(R.string.status_not_available)
                state.isRoleHeld -> stringResource(R.string.status_enabled)
                else -> stringResource(R.string.status_disabled)
            },
            icon = { Icon(Icons.Default.Shield, contentDescription = null) },
            statusIsGood = state.isRoleHeld,
            action = {
                Button(
                    onClick = onManageScreening,
                    enabled = state.isRoleAvailable,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.home_manage_screening))
                }
                if (!state.isRoleAvailable) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.home_role_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )

        StatusCard(
            title = stringResource(R.string.home_contacts_permission),
            status = if (state.hasContactsPermission) {
                stringResource(R.string.status_granted)
            } else {
                stringResource(R.string.status_not_granted)
            },
            icon = { Icon(Icons.Default.Contacts, contentDescription = null) },
            statusIsGood = state.hasContactsPermission,
            action = {
                if (!state.hasContactsPermission) {
                    OutlinedButton(onClick = onGrantContacts, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.home_grant_contacts))
                    }
                }
            }
        )

        StatusCard(
            title = stringResource(R.string.home_blocking_rules),
            status = stringResource(R.string.home_active_prefixes, state.activePrefixCount),
            icon = { Icon(Icons.AutoMirrored.Filled.Rule, contentDescription = null) },
            statusIsGood = state.activePrefixCount > 0,
            action = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = state.allowSavedContacts,
                            role = Role.Checkbox,
                            onValueChange = onAllowSavedContactsChanged
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = state.allowSavedContacts,
                        onCheckedChange = null
                    )
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(
                            text = stringResource(R.string.home_allow_saved_contacts),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = stringResource(R.string.home_allow_saved_contacts_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!state.allowSavedContacts && !state.hasContactsPermission) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.home_saved_contacts_need_permission),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = onGrantContacts, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.home_grant_contacts))
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onManagePrefixes, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.home_manage_prefixes))
                }
            }
        )

        StatusCard(
            title = stringResource(R.string.home_blocked_calls),
            status = stringResource(R.string.home_blocked_records, state.blockedCallCount),
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            statusIsGood = true,
            action = {
                OutlinedButton(onClick = onViewHistory, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.home_view_history))
                }
            }
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatusCard(
    title: String,
    status: String,
    icon: @Composable () -> Unit,
    statusIsGood: Boolean,
    action: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                icon()
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodyLarge,
                color = if (statusIsGood) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            action()
        }
    }
}
