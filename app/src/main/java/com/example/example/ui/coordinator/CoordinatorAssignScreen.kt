package com.example.example.ui.coordinator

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.RequestDao
import com.example.example.data.dao.UserDao
import com.example.example.data.model.SupportWorkerRecord

private enum class AssignmentPriority(val display: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

private enum class DeadlineTemplate(
    val display: String,
    val hours: Int
) {
    ROUTINE("Routine - 48h", 48),
    MISSED_CONTACT("Missed contact - 24h", 24),
    URGENT("Urgent - 6h", 6),
    HIGH_RISK("High risk - 2h", 2)
}

@Composable
fun CoordinatorAssignScreen(
    requestIds: List<Int>,
    coordinatorId: Int,
    onBackClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onResidentsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onConfirmAssignment: () -> Unit
) {
    val context = LocalContext.current
    val databaseHelper = remember {
        WelfareDatabaseHelper(context)
    }
    val userDao = remember {
        UserDao(databaseHelper)
    }
    val requestDao = remember {
        RequestDao(databaseHelper)
    }
    val workers = remember {
        userDao.getSupportWorkers()
    }

    var selectedWorker by remember { mutableStateOf<SupportWorkerRecord?>(workers.firstOrNull()) }
    var selectedPriority by remember { mutableStateOf(AssignmentPriority.MEDIUM) }
    var selectedDeadline by remember { mutableStateOf(DeadlineTemplate.MISSED_CONTACT) }
    var errorMessage by remember { mutableStateOf("") }

    val checklistItems = listOf(
        "Contact resident",
        "Confirm address",
        "Review request notes",
        "Update request status"
    )

    val checkedItems = remember {
        mutableStateListOf<String>()
    }

    Scaffold(
        bottomBar = {
            CoordinatorAssignBottomNavBar(
                onDashboardClick = onDashboardClick,
                onResidentsClick = onResidentsClick,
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
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            CoordinatorAssignTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Bulk Assignment",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Assign selected requests to a support worker with shared priority, deadline and checklist.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            SelectedRequestsCard(
                requestIds = requestIds
            )

            Spacer(modifier = Modifier.height(18.dp))

            AssignmentSectionCard(
                title = "Select Support Worker"
            ) {
                workers.forEach { worker ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedWorker?.id == worker.id,
                            onClick = {
                                selectedWorker = worker
                            }
                        )

                        Spacer(modifier = Modifier.size(8.dp))

                        Text(
                            text = worker.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AssignmentSectionCard(
                title = "Priority"
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AssignmentPriority.entries.forEach { priority ->
                        FilterChip(
                            selected = selectedPriority == priority,
                            onClick = {
                                selectedPriority = priority
                            },
                            label = {
                                Text(
                                    text = priority.display,
                                    fontWeight = if (selectedPriority == priority) {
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

            Spacer(modifier = Modifier.height(18.dp))

            AssignmentSectionCard(
                title = "Deadline Template"
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeadlineTemplate.entries.forEach { deadline ->
                        FilterChip(
                            selected = selectedDeadline == deadline,
                            onClick = {
                                selectedDeadline = deadline
                            },
                            label = {
                                Text(
                                    text = deadline.display,
                                    fontWeight = if (selectedDeadline == deadline) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Deadline: ${selectedDeadline.hours} hours from now",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            AssignmentSectionCard(
                title = "Assignment Checklist"
            ) {
                checklistItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item in checkedItems,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    checkedItems.add(item)
                                } else {
                                    checkedItems.remove(item)
                                }
                            }
                        )

                        Spacer(modifier = Modifier.size(8.dp))

                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (errorMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    errorMessage = when {
                        requestIds.isEmpty() -> "No requests selected"
                        selectedWorker == null -> "Select a support worker"
                        checkedItems.isEmpty() -> "Select at least one checklist item"
                        else -> ""
                    }

                    if (errorMessage.isBlank()) {
                        val saved = requestDao.assignRequestsToWorker(
                            requestIds = requestIds,
                            workerId = selectedWorker?.id ?: 0,
                            coordinatorId = coordinatorId,
                            priority = selectedPriority.display,
                            deadline = selectedDeadline.display
                        )

                        if (saved) {
                            onConfirmAssignment()
                        } else {
                            errorMessage = "Assignment could not be saved"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Confirm"
                )

                Spacer(modifier = Modifier.size(8.dp))

                Text(
                    text = "Confirm Assignment",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(70.dp))
        }
    }
}

@Composable
private fun CoordinatorAssignTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.size(8.dp))

        Text(
            text = "Assign Requests",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun SelectedRequestsCard(
    requestIds: List<Int>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(54.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBox,
                    contentDescription = "Selected requests",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(13.dp)
                )
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column {
                Text(
                    text = "${requestIds.size} request(s) selected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (requestIds.isEmpty()) {
                        "No request selected"
                    } else {
                        requestIds.joinToString(prefix = "#", separator = ", #")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun AssignmentSectionCard(
    title: String,
    content: @Composable () -> Unit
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            content()
        }
    }
}

@Composable
private fun CoordinatorAssignBottomNavBar(
    onDashboardClick: () -> Unit,
    onResidentsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = false,
            onClick = onDashboardClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Dashboard"
                )
            },
            label = { Text("Dashboard") }
        )

        NavigationBarItem(
            selected = false,
            onClick = onResidentsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Residents"
                )
            },
            label = { Text("Residents") }
        )

        NavigationBarItem(
            selected = false,
            onClick = onSettingsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            },
            label = { Text("Settings") }
        )
    }
}
