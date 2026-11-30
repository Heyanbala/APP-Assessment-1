package com.example.example.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.example.data.COL_ASSIGNMENT_COORDINATOR_ID
import com.example.example.data.COL_ASSIGNMENT_DEADLINE
import com.example.example.data.COL_ASSIGNMENT_PRIORITY
import com.example.example.data.COL_ASSIGNMENT_REQUEST_ID
import com.example.example.data.COL_ASSIGNMENT_WORKER_ID
import com.example.example.data.COL_AUDIT_ACTION
import com.example.example.data.COL_AUDIT_ACTOR
import com.example.example.data.COL_ID
import com.example.example.data.COL_REQUEST_ADDRESS
import com.example.example.data.COL_REQUEST_CATEGORY
import com.example.example.data.COL_REQUEST_CONTACT
import com.example.example.data.COL_REQUEST_DESCRIPTION
import com.example.example.data.COL_REQUEST_NOTES
import com.example.example.data.COL_REQUEST_PRIORITY
import com.example.example.data.COL_REQUEST_REQUESTER_USER_ID
import com.example.example.data.COL_REQUEST_RESIDENT_NAME
import com.example.example.data.COL_REQUEST_STATUS
import com.example.example.data.COL_REQUEST_SUBMITTED_DATE
import com.example.example.data.COL_REQUEST_TIMER_ACCUMULATED_SECONDS
import com.example.example.data.COL_REQUEST_TIMER_RUNNING
import com.example.example.data.COL_REQUEST_TITLE
import com.example.example.data.COL_USER_FULL_NAME
import com.example.example.data.STATUS_ASSIGNED
import com.example.example.data.STATUS_DRAFT
import com.example.example.data.STATUS_ESCALATED
import com.example.example.data.STATUS_IN_PROGRESS
import com.example.example.data.STATUS_SUBMITTED
import com.example.example.data.STATUS_UNDER_REVIEW
import com.example.example.data.STATUS_VERIFIED
import com.example.example.data.STATUS_VISIT_COMPLETED
import com.example.example.data.TABLE_ASSIGNMENTS
import com.example.example.data.TABLE_AUDIT_LOGS
import com.example.example.data.TABLE_REQUESTS
import com.example.example.data.TABLE_USERS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.model.WelfareRequestRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RequestDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun insertWelfareRequest(request: WelfareRequestRecord): Boolean {
        val values = ContentValues().apply {
            put(COL_REQUEST_TITLE, request.title.trim())
            put(COL_REQUEST_REQUESTER_USER_ID, request.requesterUserId)
            put(COL_REQUEST_DESCRIPTION, request.description.trim())
            put(COL_REQUEST_ADDRESS, request.address.trim())
            put(COL_REQUEST_CATEGORY, request.category)
            put(COL_REQUEST_CONTACT, request.preferredContact)
            put(COL_REQUEST_NOTES, request.notes.trim())
            put(COL_REQUEST_RESIDENT_NAME, request.residentName)
            put(COL_REQUEST_STATUS, normalizeRequestStatus(request.status))
            put(COL_REQUEST_PRIORITY, request.priority)
            put(COL_REQUEST_SUBMITTED_DATE, request.submittedDate.ifBlank { todayText() })
            put(COL_REQUEST_TIMER_ACCUMULATED_SECONDS, 0)
            put(COL_REQUEST_TIMER_RUNNING, 0)
        }

        val result = writableDb.insert(TABLE_REQUESTS, null, values)
        return result > 0
    }

    fun getWelfareRequests(): List<WelfareRequestRecord> {
        val cursor = readableDb.rawQuery(
            """
                SELECT r.*, u.$COL_USER_FULL_NAME AS assigned_worker
                FROM $TABLE_REQUESTS r
                LEFT JOIN $TABLE_ASSIGNMENTS a
                    ON r.$COL_ID = a.$COL_ASSIGNMENT_REQUEST_ID
                LEFT JOIN $TABLE_USERS u
                    ON a.$COL_ASSIGNMENT_WORKER_ID = u.$COL_ID
                GROUP BY r.$COL_ID
                ORDER BY r.$COL_ID DESC
            """.trimIndent(),
            null
        )
        val requests = mutableListOf<WelfareRequestRecord>()

        cursor.use {
            while (it.moveToNext()) {
                requests.add(it.toWelfareRequestRecord())
            }
        }

        return requests
    }

    fun getCoordinatorRequests(): List<WelfareRequestRecord> {
        val cursor = readableDb.rawQuery(
            """
                SELECT r.*, u.$COL_USER_FULL_NAME AS assigned_worker
                FROM $TABLE_REQUESTS r
                LEFT JOIN $TABLE_ASSIGNMENTS a
                    ON r.$COL_ID = a.$COL_ASSIGNMENT_REQUEST_ID
                LEFT JOIN $TABLE_USERS u
                    ON a.$COL_ASSIGNMENT_WORKER_ID = u.$COL_ID
                WHERE r.$COL_REQUEST_STATUS != ?
                GROUP BY r.$COL_ID
                ORDER BY r.$COL_ID DESC
            """.trimIndent(),
            arrayOf(STATUS_DRAFT)
        )
        val requests = mutableListOf<WelfareRequestRecord>()

        cursor.use {
            while (it.moveToNext()) {
                requests.add(it.toWelfareRequestRecord())
            }
        }

        return requests
    }

    fun getWelfareRequestsForUser(userId: Int): List<WelfareRequestRecord> {
        val cursor = readableDb.rawQuery(
            """
                SELECT r.*, u.$COL_USER_FULL_NAME AS assigned_worker
                FROM $TABLE_REQUESTS r
                LEFT JOIN $TABLE_ASSIGNMENTS a
                    ON r.$COL_ID = a.$COL_ASSIGNMENT_REQUEST_ID
                LEFT JOIN $TABLE_USERS u
                    ON a.$COL_ASSIGNMENT_WORKER_ID = u.$COL_ID
                WHERE r.$COL_REQUEST_REQUESTER_USER_ID = ?
                GROUP BY r.$COL_ID
                ORDER BY r.$COL_ID DESC
            """.trimIndent(),
            arrayOf(userId.toString())
        )
        val requests = mutableListOf<WelfareRequestRecord>()

        cursor.use {
            while (it.moveToNext()) {
                requests.add(it.toWelfareRequestRecord())
            }
        }

        return requests
    }

    fun assignRequestsToWorker(
        requestIds: List<Int>,
        workerId: Int,
        coordinatorId: Int,
        priority: String,
        deadline: String
    ): Boolean {
        val db = writableDb

        db.beginTransaction()
        return try {
            requestIds.forEach { requestId ->
                val assignmentValues = ContentValues().apply {
                    put(COL_ASSIGNMENT_REQUEST_ID, requestId)
                    put(COL_ASSIGNMENT_WORKER_ID, workerId)
                    put(COL_ASSIGNMENT_COORDINATOR_ID, coordinatorId)
                    put(COL_ASSIGNMENT_PRIORITY, priority)
                    put(COL_ASSIGNMENT_DEADLINE, deadline)
                }
                db.insert(TABLE_ASSIGNMENTS, null, assignmentValues)

                val requestValues = ContentValues().apply {
                    put(COL_REQUEST_STATUS, STATUS_ASSIGNED)
                    put(COL_REQUEST_PRIORITY, priority)
                }
                db.update(
                    TABLE_REQUESTS,
                    requestValues,
                    "$COL_ID = ?",
                    arrayOf(requestId.toString())
                )

                insertAuditLog(
                    db = db,
                    actor = "Coordinator",
                    action = "Assigned request #$requestId to worker #$workerId"
                )
            }

            db.setTransactionSuccessful()
            true
        } finally {
            db.endTransaction()
        }
    }

    private fun normalizeRequestStatus(status: String): String {
        return when (status.trim().lowercase().replace("-", "_").replace(" ", "_")) {
            "draft" -> STATUS_DRAFT
            "submitted", "new" -> STATUS_SUBMITTED
            "under_review" -> STATUS_UNDER_REVIEW
            "assigned" -> STATUS_ASSIGNED
            "in_progress" -> STATUS_IN_PROGRESS
            "visit_completed", "completed" -> STATUS_VISIT_COMPLETED
            "verified", "closed" -> STATUS_VERIFIED
            "escalated" -> STATUS_ESCALATED
            else -> status
        }
    }

    private fun android.database.Cursor.toWelfareRequestRecord(): WelfareRequestRecord {
        return WelfareRequestRecord(
            id = getInt(getColumnIndexOrThrow(COL_ID)),
            requesterUserId = getInt(getColumnIndexOrThrow(COL_REQUEST_REQUESTER_USER_ID)),
            title = getString(getColumnIndexOrThrow(COL_REQUEST_TITLE)),
            description = getString(getColumnIndexOrThrow(COL_REQUEST_DESCRIPTION)),
            address = getString(getColumnIndexOrThrow(COL_REQUEST_ADDRESS)),
            category = getString(getColumnIndexOrThrow(COL_REQUEST_CATEGORY)),
            preferredContact = getString(getColumnIndexOrThrow(COL_REQUEST_CONTACT)),
            notes = getString(getColumnIndexOrThrow(COL_REQUEST_NOTES)),
            residentName = getString(getColumnIndexOrThrow(COL_REQUEST_RESIDENT_NAME)),
            status = getString(getColumnIndexOrThrow(COL_REQUEST_STATUS)),
            priority = getString(getColumnIndexOrThrow(COL_REQUEST_PRIORITY)),
            submittedDate = getString(getColumnIndexOrThrow(COL_REQUEST_SUBMITTED_DATE)),
            assignmentState = assignmentStateText()
        )
    }

    private fun android.database.Cursor.assignmentStateText(): String {
        val workerName = getString(getColumnIndexOrThrow("assigned_worker"))
        val status = getString(getColumnIndexOrThrow(COL_REQUEST_STATUS))

        return when {
            workerName.isNullOrBlank() -> "Pending assignment"
            status.equals(STATUS_VISIT_COMPLETED, ignoreCase = true) ||
                status.equals(STATUS_VERIFIED, ignoreCase = true) ||
                status.equals(STATUS_ESCALATED, ignoreCase = true) ||
                status.equals("Completed", ignoreCase = true) -> "Visit completed by $workerName"
            else -> "Assigned to $workerName"
        }
    }

    private fun todayText(): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.UK).format(Date())
    }

    private fun insertAuditLog(db: SQLiteDatabase, actor: String, action: String) {
        val values = ContentValues().apply {
            put(COL_AUDIT_ACTOR, actor)
            put(COL_AUDIT_ACTION, action)
        }
        db.insert(TABLE_AUDIT_LOGS, null, values)
    }
}
