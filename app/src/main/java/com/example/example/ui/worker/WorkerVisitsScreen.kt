package com.example.example.ui.worker

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.example.data.dao.WorkerDao
import kotlinx.coroutines.delay

enum class WorkerVisitStatus(val display: String) {
    NEW("New"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    OVERDUE("Overdue")
}

enum class WorkerPriority(val display: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

data class WorkerVisit(
    val id: Int,
    val title: String,
    val residentName: String,
    val address: String,
    val time: String,
    val status: WorkerVisitStatus,
    val priority: WorkerPriority,
    val deadline: String
)

data class WorkerVisitHistory(
    val id: Int,
    val title: String,
    val residentName: String,
    val date: String,
    val duration: String,
    val notes: String,
    val status: WorkerVisitStatus
)

fun Long.toVisitTime(): String {
    val hours = this / 3600
    val minutes = (this % 3600) / 60
    val seconds = this % 60

    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

@Composable
fun WorkerVisitsScreen(
    workerId: Int,
    onVisitClick: (Int) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val workerDao = remember {
        WorkerDao(WelfareDatabaseHelper(context))
    }
    val visits = remember {
        mutableStateListOf<WorkerVisit>()
    }
    var stats by remember {
        mutableStateOf(workerDao.getWorkerDashboardStats(workerId))
    }

    fun reloadVisits() {
        visits.clear()
        visits.addAll(workerDao.getWorkerVisits(workerId))
        stats = workerDao.getWorkerDashboardStats(workerId)
    }

    if (visits.isEmpty()) {
        reloadVisits()
    }

    Scaffold(
        bottomBar = {
            WorkerBottomNavBar(
                selected = "visits",
                onVisitsClick = { },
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
            WorkerTopHeader(title = stringResource(R.string.my_visits))

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.assigned_visits_tasks),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            WorkerSummaryRow(stats = stats)

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.today_visits),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (visits.isEmpty()) {
                WorkerEmptyVisitsCard()
            } else {
                visits.forEach { visit ->
                    WorkerVisitCard(
                        visit = visit,
                        onClick = { onVisitClick(visit.id) }
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            WorkerTipCard()

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}


