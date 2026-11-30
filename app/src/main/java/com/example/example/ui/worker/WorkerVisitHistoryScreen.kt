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
@Composable
fun WorkerVisitHistoryScreen(
    workerId: Int,
    onVisitsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val workerDao = remember {
        WorkerDao(WelfareDatabaseHelper(context))
    }
    var selectedFilter by remember { mutableStateOf("All") }

    val history = remember {
        mutableStateListOf<WorkerVisitHistory>()
    }

    fun reloadHistory() {
        history.clear()
        history.addAll(workerDao.getWorkerVisitHistory(workerId))
    }

    if (history.isEmpty()) {
        reloadHistory()
    }

    val filteredHistory = when (selectedFilter) {
        "Completed" -> history.filter { it.status == WorkerVisitStatus.COMPLETED }
        "In Progress" -> history.filter { it.status == WorkerVisitStatus.IN_PROGRESS }
        else -> history
    }

    Scaffold(
        bottomBar = {
            WorkerBottomNavBar(
                selected = "history",
                onVisitsClick = onVisitsClick,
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
            WorkerBackTopBar(
                title = stringResource(R.string.visit_history),
                onBackClick = onVisitsClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Previous visits for the same resident",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("All", "Completed", "In Progress").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                fontWeight = if (selectedFilter == filter) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            filteredHistory.forEach { item ->
                WorkerHistoryCard(item = item)
                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}


