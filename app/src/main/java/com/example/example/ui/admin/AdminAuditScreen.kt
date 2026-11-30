package com.example.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.example.R
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.AuditDao

enum class AuditAction(val display: String) {
    ALL("All"),
    CREATED("Created"),
    UPDATED("Updated"),
    ASSIGNED("Assigned"),
    COMPLETED("Completed"),
    REVIEWED("Reviewed"),
    EXPORTED("Exported");

    companion object {
        fun fromText(text: String): AuditAction {
            return when {
                text.contains("assigned", ignoreCase = true) -> ASSIGNED
                text.contains("completed", ignoreCase = true) -> COMPLETED
                text.contains("verified", ignoreCase = true) ||
                    text.contains("escalated", ignoreCase = true) -> REVIEWED
                text.contains("export", ignoreCase = true) -> EXPORTED
                text.contains("started", ignoreCase = true) ||
                    text.contains("updated", ignoreCase = true) -> UPDATED
                else -> CREATED
            }
        }
    }
}

data class AuditItem(
    val id: Int,
    val user: String,
    val action: AuditAction,
    val requestId: String,
    val description: String,
    val date: String
)

@Composable
fun AdminAuditScreen(
    onBackClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onUsersClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val auditDao = remember {
        AuditDao(WelfareDatabaseHelper(context))
    }
    var selectedAction by remember { mutableStateOf(AuditAction.ALL) }
    var exportMessage by remember { mutableStateOf("") }

    val auditItems = remember {
        mutableStateListOf<AuditItem>()
    }

    fun reloadAuditItems() {
        auditItems.clear()
        auditItems.addAll(auditDao.getAuditItems())
    }

    if (auditItems.isEmpty()) {
        reloadAuditItems()
    }

    val filteredItems = if (selectedAction == AuditAction.ALL) {
        auditItems
    } else {
        auditItems.filter { it.action == selectedAction }
    }

    Scaffold(
        bottomBar = {
            AdminAuditBottomNavBar(
                onDashboardClick = onDashboardClick,
                onUsersClick = onUsersClick,
                onCategoriesClick = onCategoriesClick,
                onAnalyticsClick = onAnalyticsClick,
                onSettingsClick = onSettingsClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            TextButton(
                onClick = onBackClick
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(stringResource(R.string.back))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.audit_review),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.audit_review_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val path = auditDao.exportAuditCsv(context)
                    reloadAuditItems()
                    exportMessage = context.getString(R.string.audit_csv_saved, path)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.export_csv)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.export_csv),
                    fontWeight = FontWeight.Bold
                )
            }

            if (exportMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = exportMessage,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = stringResource(R.string.filter_by_action),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            AuditFilterRow(
                selectedAction = selectedAction,
                onActionSelected = {
                    selectedAction = it
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = stringResource(R.string.audit_logs_count, filteredItems.size),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            filteredItems.forEach { item ->
                AuditLogCard(item = item)
                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun AuditFilterRow(
    selectedAction: AuditAction,
    onActionSelected: (AuditAction) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AuditAction.entries.forEach { action ->
            FilterChip(
                selected = selectedAction == action,
                onClick = {
                    onActionSelected(action)
                },
                label = {
                    Text(
                        text = action.display,
                        fontWeight = if (selectedAction == action) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun AuditLogCard(
    item: AuditItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.List,
                        contentDescription = stringResource(R.string.audit),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(13.dp)
                    )
                }

                Spacer(modifier = Modifier.size(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${item.requestId} - ${item.action.display}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = item.user,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                AuditActionBadge(action = item.action)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AuditActionBadge(
    action: AuditAction
) {
    val badgeColor = when (action) {
        AuditAction.ALL -> MaterialTheme.colorScheme.surfaceVariant
        AuditAction.CREATED -> MaterialTheme.colorScheme.primaryContainer
        AuditAction.UPDATED -> MaterialTheme.colorScheme.secondaryContainer
        AuditAction.ASSIGNED -> MaterialTheme.colorScheme.tertiaryContainer
        AuditAction.COMPLETED -> MaterialTheme.colorScheme.primaryContainer
        AuditAction.REVIEWED -> MaterialTheme.colorScheme.tertiaryContainer
        AuditAction.EXPORTED -> MaterialTheme.colorScheme.secondaryContainer
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = badgeColor
    ) {
        Text(
            text = action.display.uppercase(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun AdminAuditBottomNavBar(
    onDashboardClick: () -> Unit,
    onUsersClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = false,
            onClick = onDashboardClick,
            icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.dashboard)) },
            label = { Text(stringResource(R.string.dashboard)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onUsersClick,
            icon = { Icon(Icons.Default.Person, contentDescription = stringResource(R.string.users)) },
            label = { Text(stringResource(R.string.users)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onCategoriesClick,
            icon = { Icon(Icons.Default.Build, contentDescription = stringResource(R.string.categories)) },
            label = { Text(stringResource(R.string.categories)) }
        )

        NavigationBarItem(
            selected = true,
            onClick = onAnalyticsClick,
            icon = { Icon(Icons.Default.Info, contentDescription = stringResource(R.string.audit)) },
            label = { Text(stringResource(R.string.audit)) }
        )

        NavigationBarItem(
            selected = false,
            onClick = onSettingsClick,
            icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings)) },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}
