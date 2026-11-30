package com.example.example.ui.reviewer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.example.data.dao.ReviewerDao
import com.example.example.data.model.ReviewerDashboardStats

enum class ReviewPriority(val display: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class ReviewStatus(val display: String) {
    AWAITING_REVIEW("Awaiting Review"),
    VERIFIED("Verified"),
    ESCALATED("Escalated")
}

private enum class EscalationReason(val display: String, val subtitle: String) {
    SAFEGUARDING_RISK("Safeguarding Risk", "Risk to safety or wellbeing"),
    UNRESOLVED_ISSUE("Unresolved Issue", "Issue not resolved satisfactorily"),
    FOLLOW_UP_REQUIRED("Follow Up Required", "Further action needed"),
    QUALITY_CONCERN("Quality Concern", "Quality of visit or process"),
    POLICY_BREACH("Policy Breach", "Breach of guidelines"),
    OTHER("Other", "Other reason")
}

data class ReviewRequest(
    val id: Int,
    val title: String,
    val residentName: String,
    val address: String,
    val workerName: String,
    val completedTime: String,
    val workerDuration: String,
    val workerNotes: String,
    val priority: ReviewPriority,
    val status: ReviewStatus
)

data class ReviewerHistoryItem(
    val id: Int,
    val title: String,
    val reviewerName: String,
    val date: String,
    val reason: String,
    val notes: String,
    val status: ReviewStatus
)

@Composable
fun ReviewerDashboardScreen(
    onReviewClick: (Int) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val reviewerDao = remember {
        ReviewerDao(WelfareDatabaseHelper(context))
    }
    val reviewRequests = remember {
        mutableStateListOf<ReviewRequest>()
    }
    var stats by remember {
        mutableStateOf(reviewerDao.getReviewerDashboardStats())
    }

    fun reloadRequests() {
        reviewRequests.clear()
        reviewRequests.addAll(reviewerDao.getReviewRequests())
        stats = reviewerDao.getReviewerDashboardStats()
    }

    if (reviewRequests.isEmpty()) {
        reloadRequests()
    }

    Scaffold(
        bottomBar = {
            ReviewerBottomNavBar(
                selected = "dashboard",
                onDashboardClick = { },
                onHistoryClick = onHistoryClick,
                onSettingsClick = onSettingsClick
            )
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
            ReviewerTopHeader(title = stringResource(R.string.safeguarding_reviewer))

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.completed_visits_review),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))

            SamplingPolicyCard(stats = stats)

            Spacer(modifier = Modifier.height(20.dp))

            ReviewerSummaryRow(stats = stats)

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.visits_awaiting_review),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            reviewRequests.forEach { request ->
                ReviewRequestCard(
                    request = request,
                    onClick = { onReviewClick(request.id) }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun ReviewerDecisionScreen(
    requestId: Int,
    reviewerId: Int,
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDecisionComplete: () -> Unit
) {
    val context = LocalContext.current
    val reviewerDao = remember {
        ReviewerDao(WelfareDatabaseHelper(context))
    }
    val request = remember(requestId) {
        reviewerDao.getReviewRequestById(requestId)
            ?: ReviewRequest(
                id = requestId,
                title = "Completed visit",
                residentName = "Resident",
                address = "Address not available",
                workerName = "Worker",
                completedTime = "Saved locally",
                workerDuration = "00:00:00",
                workerNotes = "No worker notes found.",
                priority = ReviewPriority.MEDIUM,
                status = ReviewStatus.AWAITING_REVIEW
            )
    }

    var isEscalating by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf(EscalationReason.SAFEGUARDING_RISK) }
    var notes by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(ReviewPriority.HIGH) }
    var error by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            ReviewerBottomNavBar(
                selected = "dashboard",
                onDashboardClick = onBackClick,
                onHistoryClick = onHistoryClick,
                onSettingsClick = onSettingsClick
            )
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
            ReviewerBackTopBar(
                title = stringResource(R.string.review_decision),
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            ResidentReviewInfoCard(request = request)

            Spacer(modifier = Modifier.height(18.dp))

            WorkerOutcomeNotesCard(notes = request.workerNotes)

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Decision",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DecisionOptionCard(
                    title = "Verify Visit",
                    subtitle = "Confirm visit is satisfactory",
                    selected = !isEscalating,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        isEscalating = false
                        error = ""
                    }
                )

                DecisionOptionCard(
                    title = "Escalate",
                    subtitle = "Raise concern or priority",
                    selected = isEscalating,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        isEscalating = true
                        error = ""
                    }
                )
            }

            if (isEscalating) {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Escalation Reason *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))

                EscalationReason.entries.forEach { reason ->
                    EscalationReasonRow(
                        reason = reason,
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Priority Override",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReviewPriority.entries.forEach { priority ->
                        FilterChip(
                            selected = selectedPriority == priority,
                            onClick = { selectedPriority = priority },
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

            OutlinedTextField(
                value = notes,
                onValueChange = {
                    if (it.length <= 500) notes = it
                },
                label = {
                    Text(if (isEscalating) "Reviewer notes" else "Optional notes")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                singleLine = false
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${notes.length}/500",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )

            if (error.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    error = if (isEscalating && selectedReason == EscalationReason.OTHER && notes.isBlank()) {
                        "Notes are required when reason is Other"
                    } else {
                        ""
                    }

                    if (error.isBlank()) {
                        val decision = if (isEscalating) "Escalated" else "Verified"
                        val decisionNotes = if (isEscalating) {
                            "${selectedReason.display}: $notes".trim()
                        } else {
                            notes.ifBlank { "Visit verified by reviewer" }
                        }
                        val saved = reviewerDao.saveReviewerDecision(
                            requestId = request.id,
                            reviewerId = reviewerId,
                            decision = decision,
                            notes = decisionNotes
                        )

                        if (saved) {
                            onDecisionComplete()
                        } else {
                            error = "Decision could not be saved"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isEscalating) {
                        "Escalate & Raise Priority"
                    } else {
                        "Verify Outcome"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun ReviewerHistoryScreen(
    onDashboardClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val reviewerDao = remember {
        ReviewerDao(WelfareDatabaseHelper(context))
    }
    var selectedTab by remember { mutableStateOf("Reviewer History") }
    val history = remember {
        mutableStateListOf<ReviewerHistoryItem>()
    }

    fun reloadHistory() {
        history.clear()
        history.addAll(reviewerDao.getReviewerHistory())
    }

    if (history.isEmpty()) {
        reloadHistory()
    }

    Scaffold(
        bottomBar = {
            ReviewerBottomNavBar(
                selected = "history",
                onDashboardClick = onDashboardClick,
                onHistoryClick = { },
                onSettingsClick = onSettingsClick
            )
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
            ReviewerBackTopBar(
                title = "Reviewer Notes History",
                onBackClick = onDashboardClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("Reviewer History", "Visit Timeline").forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = {
                            Text(
                                text = tab,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            history.forEach { item ->
                ReviewerHistoryCard(item = item)
                Spacer(modifier = Modifier.height(14.dp))
            }

            ContextCard()

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
private fun SamplingPolicyCard(
    stats: ReviewerDashboardStats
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
                    imageVector = Icons.Default.Info,
                    contentDescription = "Sampling policy",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(13.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Sampling Policy",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Reviewing 20% of completed visits",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Queue: ${stats.toReview} awaiting review",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(
                text = "Change",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ReviewerSummaryRow(
    stats: ReviewerDashboardStats
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ReviewerSummaryCard(stats.toReview.toString(), stringResource(R.string.to_review), Icons.AutoMirrored.Filled.List)
        ReviewerSummaryCard(stats.verified.toString(), stringResource(R.string.verified), Icons.Default.CheckCircle)
        ReviewerSummaryCard(stats.escalated.toString(), stringResource(R.string.escalated), Icons.Default.Warning)
    }
}

@Composable
private fun ReviewerSummaryCard(
    count: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier.width(120.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = count,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReviewRequestCard(
    request: ReviewRequest,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = request.residentName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = request.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "#${request.id}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewerChip(request.status.display)
                ReviewerChip(request.priority.display)
                ReviewerChip(request.completedTime)
            }
        }
    }
}

@Composable
private fun ResidentReviewInfoCard(
    request: ReviewRequest
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Resident",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(42.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(request.residentName, fontWeight = FontWeight.Bold)
                    Text(request.address, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewerChip("Completed ${request.completedTime}")
                ReviewerChip("Worker: ${request.workerName}")
                ReviewerChip("Priority: ${request.priority.display}")
                ReviewerChip("Duration: ${request.workerDuration}")
            }
        }
    }
}

@Composable
private fun WorkerOutcomeNotesCard(
    notes: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Worker Outcome Notes",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = notes,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun DecisionOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EscalationReasonRow(
    reason: EscalationReason,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(reason.display, fontWeight = FontWeight.Bold)
                Text(
                    reason.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReviewerHistoryCard(
    item: ReviewerHistoryItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row {
                Icon(
                    imageVector = if (item.status == ReviewStatus.VERIFIED) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.Warning
                    },
                    contentDescription = item.status.display,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold)
                    Text("By: ${item.reviewerName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Text(
                    text = item.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Reason: ${item.reason}", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(item.notes)
        }
    }
}

@Composable
private fun ContextCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(modifier = Modifier.padding(18.dp)) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Context",
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Use history to understand previous decisions and actions taken.",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun ReviewerChip(text: String) {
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
private fun ReviewerTopHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Menu, contentDescription = "Menu", modifier = Modifier.size(32.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ReviewerBackTopBar(title: String, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ReviewerBottomNavBar(
    selected: String,
    onDashboardClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = selected == "dashboard",
            onClick = onDashboardClick,
            icon = { Icon(Icons.Default.Home, contentDescription = "Review Queue") },
            label = { Text(stringResource(R.string.review_queue)) }
        )

        NavigationBarItem(
            selected = selected == "history",
            onClick = onHistoryClick,
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "History") },
            label = { Text(stringResource(R.string.history)) }
        )

        NavigationBarItem(
            selected = selected == "settings",
            onClick = onSettingsClick,
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text(stringResource(R.string.settings)) }
        )
    }
}

