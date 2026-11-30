package com.example.example.data.dao

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.example.data.COL_AUDIT_ACTION
import com.example.example.data.COL_AUDIT_ACTOR
import com.example.example.data.COL_ID
import com.example.example.data.COL_REQUEST_ADDRESS
import com.example.example.data.COL_REQUEST_PRIORITY
import com.example.example.data.COL_REQUEST_RESIDENT_NAME
import com.example.example.data.COL_REQUEST_STATUS
import com.example.example.data.COL_REQUEST_SUBMITTED_DATE
import com.example.example.data.COL_REQUEST_TIMER_ACCUMULATED_SECONDS
import com.example.example.data.COL_REQUEST_TIMER_RUNNING
import com.example.example.data.COL_REQUEST_TIMER_STARTED_AT
import com.example.example.data.COL_REQUEST_TITLE
import com.example.example.data.COL_REQUEST_VISIT_COMPLETED_AT_MILLIS
import com.example.example.data.COL_ASSIGNMENT_REQUEST_ID
import com.example.example.data.COL_ASSIGNMENT_WORKER_ID
import com.example.example.data.COL_VISIT_COMPLETED_AT_MILLIS
import com.example.example.data.COL_VISIT_DURATION_SECONDS
import com.example.example.data.COL_VISIT_NOTES
import com.example.example.data.COL_VISIT_REQUEST_ID
import com.example.example.data.COL_VISIT_STATUS
import com.example.example.data.COL_VISIT_WORKER_ID
import com.example.example.data.STATUS_ASSIGNED
import com.example.example.data.STATUS_ESCALATED
import com.example.example.data.STATUS_IN_PROGRESS
import com.example.example.data.STATUS_VERIFIED
import com.example.example.data.STATUS_VISIT_COMPLETED
import com.example.example.data.TABLE_ASSIGNMENTS
import com.example.example.data.TABLE_AUDIT_LOGS
import com.example.example.data.TABLE_REQUESTS
import com.example.example.data.TABLE_VISIT_RECORDS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.model.WorkerDashboardStats
import com.example.example.data.model.WorkerTimerState
import com.example.example.ui.worker.WorkerPriority
import com.example.example.ui.worker.WorkerVisit
import com.example.example.ui.worker.WorkerVisitHistory
import com.example.example.ui.worker.WorkerVisitStatus

class WorkerDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun getWorkerVisits(workerId: Int): List<WorkerVisit> {
        val cursor = readableDb.rawQuery(
            """
                SELECT r.*
                FROM $TABLE_REQUESTS r
                INNER JOIN $TABLE_ASSIGNMENTS a
                    ON r.$COL_ID = a.$COL_ASSIGNMENT_REQUEST_ID
                WHERE a.$COL_ASSIGNMENT_WORKER_ID = ?
                    AND r.$COL_REQUEST_STATUS IN (?, ?)
                ORDER BY r.$COL_ID DESC
            """.trimIndent(),
            arrayOf(workerId.toString(), STATUS_ASSIGNED, STATUS_IN_PROGRESS)
        )
        val visits = mutableListOf<WorkerVisit>()

        cursor.use {
            while (it.moveToNext()) {
                visits.add(it.toWorkerVisit())
            }
        }

        return visits
    }

    fun getWorkerDashboardStats(workerId: Int): WorkerDashboardStats {
        return WorkerDashboardStats(
            upcoming = countWorkerRequests(
                workerId = workerId,
                statuses = arrayOf(STATUS_ASSIGNED)
            ),
            inProgress = countWorkerRequests(
                workerId = workerId,
                statuses = arrayOf(STATUS_IN_PROGRESS)
            ),
            completed = countWorkerRequests(
                workerId = workerId,
                statuses = arrayOf(STATUS_VISIT_COMPLETED, STATUS_VERIFIED, STATUS_ESCALATED)
            ),
            overdue = countWorkerRequests(
                workerId = workerId,
                statuses = arrayOf("Overdue")
            )
        )
    }

    fun getWorkerVisitByRequestId(requestId: Int): WorkerVisit? {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_REQUESTS WHERE $COL_ID = ?",
            arrayOf(requestId.toString())
        )

        cursor.use {
            if (!it.moveToFirst()) return null
            return it.toWorkerVisit()
        }
    }

    fun getWorkerTimerState(requestId: Int): WorkerTimerState {
        val cursor = readableDb.rawQuery(
            """
                SELECT $COL_REQUEST_TIMER_ACCUMULATED_SECONDS,
                    $COL_REQUEST_TIMER_STARTED_AT,
                    $COL_REQUEST_TIMER_RUNNING
                FROM $TABLE_REQUESTS
                WHERE $COL_ID = ?
            """.trimIndent(),
            arrayOf(requestId.toString())
        )

        cursor.use {
            if (!it.moveToFirst()) {
                return WorkerTimerState(
                    accumulatedSeconds = 0,
                    startedAtMillis = null,
                    running = false
                )
            }

            val startedAtIndex = it.getColumnIndexOrThrow(COL_REQUEST_TIMER_STARTED_AT)
            return WorkerTimerState(
                accumulatedSeconds = it.getLong(
                    it.getColumnIndexOrThrow(COL_REQUEST_TIMER_ACCUMULATED_SECONDS)
                ),
                startedAtMillis = if (it.isNull(startedAtIndex)) {
                    null
                } else {
                    it.getLong(startedAtIndex)
                },
                running = it.getInt(it.getColumnIndexOrThrow(COL_REQUEST_TIMER_RUNNING)) == 1
            )
        }
    }

    fun startWorkerVisit(requestId: Int): Boolean {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put(COL_REQUEST_STATUS, STATUS_IN_PROGRESS)
            put(COL_REQUEST_TIMER_STARTED_AT, now)
            put(COL_REQUEST_TIMER_RUNNING, 1)
        }

        val updatedRows = writableDb.update(
            TABLE_REQUESTS,
            values,
            "$COL_ID = ?",
            arrayOf(requestId.toString())
        )

        if (updatedRows > 0) {
            insertAuditLog(
                db = writableDb,
                actor = "Worker",
                action = "Started visit timer for request #$requestId"
            )
        }

        return updatedRows > 0
    }

    fun pauseWorkerVisitTimer(requestId: Int): Boolean {
        val state = getWorkerTimerState(requestId)
        val elapsedSeconds = state.elapsedSeconds()

        val values = ContentValues().apply {
            put(COL_REQUEST_TIMER_ACCUMULATED_SECONDS, elapsedSeconds)
            putNull(COL_REQUEST_TIMER_STARTED_AT)
            put(COL_REQUEST_TIMER_RUNNING, 0)
        }

        val updatedRows = writableDb.update(
            TABLE_REQUESTS,
            values,
            "$COL_ID = ?",
            arrayOf(requestId.toString())
        )

        if (updatedRows > 0) {
            insertAuditLog(
                db = writableDb,
                actor = "Worker",
                action = "Stopped visit timer for request #$requestId"
            )
        }

        return updatedRows > 0
    }

    fun completeWorkerVisit(
        requestId: Int,
        workerId: Int,
        durationSeconds: Long,
        notes: String
    ): Boolean {
        val db = writableDb

        db.beginTransaction()
        return try {
            val finalDuration = getWorkerTimerState(requestId).elapsedSeconds()
                .coerceAtLeast(durationSeconds)

            val visitValues = ContentValues().apply {
                put(COL_VISIT_WORKER_ID, workerId)
                put(COL_VISIT_REQUEST_ID, requestId)
                put(COL_VISIT_STATUS, "Completed")
                put(COL_VISIT_DURATION_SECONDS, finalDuration)
                put(COL_VISIT_NOTES, notes.trim())
                put(COL_VISIT_COMPLETED_AT_MILLIS, System.currentTimeMillis())
            }
            db.insert(TABLE_VISIT_RECORDS, null, visitValues)

            val requestValues = ContentValues().apply {
                put(COL_REQUEST_STATUS, STATUS_VISIT_COMPLETED)
                put(COL_REQUEST_TIMER_ACCUMULATED_SECONDS, finalDuration)
                putNull(COL_REQUEST_TIMER_STARTED_AT)
                put(COL_REQUEST_TIMER_RUNNING, 0)
                put(COL_REQUEST_VISIT_COMPLETED_AT_MILLIS, System.currentTimeMillis())
            }
            db.update(
                TABLE_REQUESTS,
                requestValues,
                "$COL_ID = ?",
                arrayOf(requestId.toString())
            )

            insertAuditLog(
                db = db,
                actor = "Worker",
                action = "Completed visit for request #$requestId"
            )

            db.setTransactionSuccessful()
            true
        } finally {
            db.endTransaction()
        }
    }

    fun getWorkerVisitHistory(workerId: Int): List<WorkerVisitHistory> {
        val cursor = readableDb.rawQuery(
            """
                SELECT v.*, r.$COL_REQUEST_TITLE, r.$COL_REQUEST_RESIDENT_NAME
                FROM $TABLE_VISIT_RECORDS v
                INNER JOIN $TABLE_REQUESTS r
                    ON v.$COL_VISIT_REQUEST_ID = r.$COL_ID
                WHERE v.$COL_VISIT_WORKER_ID = ?
                ORDER BY v.$COL_ID DESC
            """.trimIndent(),
            arrayOf(workerId.toString())
        )
        val history = mutableListOf<WorkerVisitHistory>()

        cursor.use {
            while (it.moveToNext()) {
                history.add(
                    WorkerVisitHistory(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        title = it.getString(it.getColumnIndexOrThrow(COL_REQUEST_TITLE)),
                        residentName = it.getString(
                            it.getColumnIndexOrThrow(COL_REQUEST_RESIDENT_NAME)
                        ),
                        date = "Saved locally",
                        duration = it.getLong(
                            it.getColumnIndexOrThrow(COL_VISIT_DURATION_SECONDS)
                        ).toWorkerDuration(),
                        notes = it.getString(it.getColumnIndexOrThrow(COL_VISIT_NOTES)),
                        status = WorkerVisitStatus.COMPLETED
                    )
                )
            }
        }

        return history
    }

    private fun countWorkerRequests(workerId: Int, statuses: Array<String>): Int {
        val placeholders = statuses.joinToString(",") { "?" }
        val cursor = readableDb.rawQuery(
            """
                SELECT COUNT(*) AS total
                FROM $TABLE_REQUESTS r
                INNER JOIN $TABLE_ASSIGNMENTS a
                    ON r.$COL_ID = a.$COL_ASSIGNMENT_REQUEST_ID
                WHERE a.$COL_ASSIGNMENT_WORKER_ID = ?
                    AND r.$COL_REQUEST_STATUS IN ($placeholders)
            """.trimIndent(),
            arrayOf(workerId.toString(), *statuses)
        )

        cursor.use {
            if (!it.moveToFirst()) return 0
            return it.getInt(it.getColumnIndexOrThrow("total"))
        }
    }

    private fun Cursor.toWorkerVisit(): WorkerVisit {
        return WorkerVisit(
            id = getInt(getColumnIndexOrThrow(COL_ID)),
            title = getString(getColumnIndexOrThrow(COL_REQUEST_TITLE)),
            residentName = getString(getColumnIndexOrThrow(COL_REQUEST_RESIDENT_NAME)),
            address = getString(getColumnIndexOrThrow(COL_REQUEST_ADDRESS)),
            time = getString(getColumnIndexOrThrow(COL_REQUEST_SUBMITTED_DATE)),
            status = when (getString(getColumnIndexOrThrow(COL_REQUEST_STATUS)).lowercase()) {
                STATUS_IN_PROGRESS.lowercase(), "in progress", "in-progress" ->
                    WorkerVisitStatus.IN_PROGRESS
                STATUS_VISIT_COMPLETED.lowercase(),
                STATUS_VERIFIED.lowercase(),
                STATUS_ESCALATED.lowercase(),
                "completed",
                "visit completed" -> WorkerVisitStatus.COMPLETED
                "overdue" -> WorkerVisitStatus.OVERDUE
                else -> WorkerVisitStatus.NEW
            },
            priority = when (getString(getColumnIndexOrThrow(COL_REQUEST_PRIORITY)).lowercase()) {
                "high" -> WorkerPriority.HIGH
                "low" -> WorkerPriority.LOW
                else -> WorkerPriority.MEDIUM
            },
            deadline = "Assigned"
        )
    }

    private fun Long.toWorkerDuration(): String {
        val hours = this / 3600
        val minutes = (this % 3600) / 60
        val seconds = this % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }

    private fun insertAuditLog(db: SQLiteDatabase, actor: String, action: String) {
        val values = ContentValues().apply {
            put(COL_AUDIT_ACTOR, actor)
            put(COL_AUDIT_ACTION, action)
        }
        db.insert(TABLE_AUDIT_LOGS, null, values)
    }
}
