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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.example.R
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.RequestDao
import com.example.example.data.model.WelfareRequestRecord

enum class CoordinatorRequestStatus(val display: String) {
    ALL("All"),
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Visit Completed"),
    VERIFIED("Verified"),
    ESCALATED("Escalated"),
    OVERDUE("Overdue");

    companion object {
        fun fromDatabaseValue(value: String): CoordinatorRequestStatus {
            return when (value.lowercase()) {
                "submitted" -> SUBMITTED
                "under_review", "under review" -> UNDER_REVIEW
                "assigned" -> ASSIGNED
                "in_progress", "in-progress", "in progress" -> IN_PROGRESS
                "visit_completed", "completed", "visit completed" -> COMPLETED
                "verified" -> VERIFIED
                "escalated" -> ESCALATED
                "overdue" -> OVERDUE
                else -> SUBMITTED
            }
        }
    }
}

private enum class CoordinatorPriority(val display: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

private data class CoordinatorRequestPreview(
    val id: Int,
    val title: String,
    val residentName: String,
    val category: String,
    val status: CoordinatorRequestStatus,
    val priority: CoordinatorPriority,
    val deadline: String
)

@Composable
fun CoordinatorHomeScreen(
    onResidentsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAssignClick: (List<Int>) -> Unit
) {
    val context = LocalContext.current
    val requestDao = remember {
        RequestDao(WelfareDatabaseHelper(context))
    }
    var selectedStatus by remember { mutableStateOf(CoordinatorRequestStatus.ALL) }
    var selectedRequestIds by remember { mutableStateOf(setOf<Int>()) }

    val requests = remember {
        mutableStateListOf<CoordinatorRequestPreview>()
    }

    fun reloadRequests() {
        requests.clear()
        requests.addAll(requestDao.getCoordinatorRequests().map { it.toCoordinatorRequestPreview() })
    }

    if (requests.isEmpty()) {
        reloadRequests()
    }

    val filteredRequests = if (selectedStatus == CoordinatorRequestStatus.ALL) {
        requests
    } else {
        requests.filter { it.status == selectedStatus }
    }

    Scaffold(
        bottomBar = {
            Column {
                if (selectedRequestIds.isNotEmpty()) {
                    CoordinatorSelectionBar(
                        selectedCount = selectedRequestIds.size,
                        onClearClick = {
                            selectedRequestIds = emptySet()
                        },
                        onAssignClick = {
                            onAssignClick(selectedRequestIds.toList())
                        }
                    )
                }

                CoordinatorBottomNavBar(
                    onDashboardClick = { },
                    onResidentsClick = onResidentsClick,
                    onSettingsClick = onSettingsClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            CoordinatorTopHeader()

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.request_dashboard),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.coordinator_dashboard_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))

            CoordinatorSummaryRow(requests = requests)

            Spacer(modifier = Modifier.height(24.dp))

            CoordinatorStatusFilterRow(
                selectedStatus = selectedStatus,
                onStatusSelected = {
                    selectedStatus = it
                    selectedRequestIds = emptySet()
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.all_requests),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            filteredRequests.forEach { request ->
                CoordinatorRequestCard(
                    request = request,
                    selected = request.id in selectedRequestIds,
                    onCheckedChange = {
                        selectedRequestIds = if (request.id in selectedRequestIds) {
                            selectedRequestIds - request.id
                        } else {
                            selectedRequestIds + request.id
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
private fun CoordinatorTopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Menu",
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(32.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = stringResource(R.string.care_coordinator),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun CoordinatorSummaryRow(
    requests: List<CoordinatorRequestPreview>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoordinatorSummaryCard(
            title = stringResource(R.string.submitted),
            count = requests.count { it.status == CoordinatorRequestStatus.SUBMITTED }.toString(),
            iconType = "new"
        )

        CoordinatorSummaryCard(
            title = stringResource(R.string.assigned),
            count = requests.count { it.status == CoordinatorRequestStatus.ASSIGNED }.toString(),
            iconType = "progress"
        )

        CoordinatorSummaryCard(
            title = stringResource(R.string.in_progress),
            count = requests.count { it.status == CoordinatorRequestStatus.IN_PROGRESS }.toString(),
            iconType = "progress"
        )

        CoordinatorSummaryCard(
            title = stringResource(R.string.visit_completed),
            count = requests.count { it.status == CoordinatorRequestStatus.COMPLETED }.toString(),
            iconType = "completed"
        )

        CoordinatorSummaryCard(
            title = stringResource(R.string.overdue),
            count = requests.count { it.status == CoordinatorRequestStatus.OVERDUE }.toString(),
            iconType = "overdue"
        )
    }
}

private fun WelfareRequestRecord.toCoordinatorRequestPreview(): CoordinatorRequestPreview {
    return CoordinatorRequestPreview(
        id = id,
        title = title,
        residentName = residentName,
        category = category,
        status = CoordinatorRequestStatus.fromDatabaseValue(status),
        priority = when (priority.lowercase()) {
            "high" -> CoordinatorPriority.HIGH
            "low" -> CoordinatorPriority.LOW
            else -> CoordinatorPriority.MEDIUM
        },
        deadline = when (status.lowercase()) {
            "completed", "visit completed" -> assignmentState.ifBlank { "Visit completed" }
            "visit_completed" -> assignmentState.ifBlank { "Visit completed" }
            "verified" -> assignmentState.ifBlank { "Verified" }
            "escalated" -> assignmentState.ifBlank { "Escalated" }
            "assigned" -> assignmentState.ifBlank { "Assigned" }
            else -> "Pending assignment"
        }
    )
}

@Composable
private fun CoordinatorSummaryCard(
    title: String,
    count: String,
    iconType: String
) {
    Card(
        modifier = Modifier.width(130.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = when (iconType) {
                        "completed" -> Icons.Default.CheckCircle
                        "overdue" -> Icons.Default.Warning
                        else -> Icons.Default.Info
                    },
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = count,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CoordinatorStatusFilterRow(
    selectedStatus: CoordinatorRequestStatus,
    onStatusSelected: (CoordinatorRequestStatus) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CoordinatorRequestStatus.entries.forEach { status ->
            FilterChip(
                selected = selectedStatus == status,
                onClick = {
                    onStatusSelected(status)
                },
                label = {
                    Text(
                        text = status.display,
                        fontWeight = if (selectedStatus == status) {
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
private fun CoordinatorRequestCard(
    request: CoordinatorRequestPreview,
    selected: Boolean,
    onCheckedChange: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = {
                    onCheckedChange()
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = request.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "#${request.id}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = request.category,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Resident: ${request.residentName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoordinatorChip(text = request.status.display)
                    CoordinatorChip(text = request.priority.display)
                    CoordinatorChip(text = request.deadline)
                }
            }
        }
    }
}

@Composable
private fun CoordinatorChip(
    text: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun CoordinatorSelectionBar(
    selectedCount: Int,
    onClearClick: () -> Unit,
    onAssignClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.selected_count, selectedCount),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            OutlinedButton(
                onClick = onClearClick,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.clear))
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onAssignClick,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.assign),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CoordinatorBottomNavBar(
    onDashboardClick: () -> Unit,
    onResidentsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = true,
            onClick = onDashboardClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Dashboard"
                )
            },
            label = { Text(stringResource(R.string.dashboard)) }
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
            label = { Text(stringResource(R.string.residents)) }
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
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}
