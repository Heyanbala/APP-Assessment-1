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
fun WorkerCompleteVisitScreen(
    visitId: Int,
    workerId: Int,
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCompleteClick: () -> Unit
) {
    val context = LocalContext.current
    val workerDao = remember {
        WorkerDao(WelfareDatabaseHelper(context))
    }
    val visit = remember(visitId) {
        workerDao.getWorkerVisitByRequestId(visitId)
            ?: WorkerVisit(
                id = visitId,
                title = "Assigned visit",
                residentName = "Resident",
                address = "Address not available",
                time = "Today",
                status = WorkerVisitStatus.NEW,
                priority = WorkerPriority.MEDIUM,
                deadline = "Assigned"
            )
    }

    val initialTimerState = remember(visitId) {
        workerDao.getWorkerTimerState(visitId)
    }
    var timerRunning by remember { mutableStateOf(initialTimerState.running) }
    var timerStarted by remember {
        mutableStateOf(initialTimerState.running || initialTimerState.accumulatedSeconds > 0)
    }
    var elapsedSeconds by remember {
        mutableLongStateOf(initialTimerState.elapsedSeconds())
    }

    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(1000)
            elapsedSeconds = workerDao.getWorkerTimerState(visit.id).elapsedSeconds()
        }
    }

    Scaffold(
        bottomBar = {
            WorkerBottomNavBar(
                selected = "visits",
                onVisitsClick = onBackClick,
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
            WorkerBackTopBar(
                title = stringResource(R.string.visit_in_progress),
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            VisitDetailCard(
                visit = visit,
                onHistoryClick = onHistoryClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            TimerCard(
                elapsedSeconds = elapsedSeconds,
                timerRunning = timerRunning,
                timerStarted = timerStarted,
                onStartClick = {
                    workerDao.startWorkerVisit(visit.id)
                    timerStarted = true
                    timerRunning = true
                    elapsedSeconds = workerDao.getWorkerTimerState(visit.id).elapsedSeconds()
                },
                onPauseResumeClick = {
                    if (timerRunning) {
                        workerDao.pauseWorkerVisitTimer(visit.id)
                        timerRunning = false
                        elapsedSeconds = workerDao.getWorkerTimerState(visit.id).elapsedSeconds()
                    } else {
                        workerDao.startWorkerVisit(visit.id)
                        timerStarted = true
                        timerRunning = true
                        elapsedSeconds = workerDao.getWorkerTimerState(visit.id).elapsedSeconds()
                    }
                },
                onStopClick = {
                    workerDao.pauseWorkerVisitTimer(visit.id)
                    timerRunning = false
                    timerStarted = true
                    elapsedSeconds = workerDao.getWorkerTimerState(visit.id).elapsedSeconds()
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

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
                        text = stringResource(R.string.outcome_notes_required),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.notes_required_to_complete),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = {
                            if (it.length <= 1000) notes = it
                        },
                        label = { Text(stringResource(R.string.enter_outcome_notes)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp),
                        singleLine = false
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${notes.length}/1000",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            NoteRequiredCard()

            if (error.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    error = when {
                        elapsedSeconds == 0L -> "Start the visit timer first"
                        notes.isBlank() -> "Outcome notes are required"
                        else -> ""
                    }

                    if (error.isBlank()) {
                        if (timerRunning) {
                            workerDao.pauseWorkerVisitTimer(visit.id)
                        }
                        timerRunning = false
                        elapsedSeconds = workerDao.getWorkerTimerState(visit.id).elapsedSeconds()
                        val saved = workerDao.completeWorkerVisit(
                            requestId = visit.id,
                            workerId = workerId,
                            durationSeconds = elapsedSeconds,
                            notes = notes
                        )

                        if (saved) {
                            onCompleteClick()
                        } else {
                            error = "Visit could not be saved"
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
                    contentDescription = "Complete visit"
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.complete_visit),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}


