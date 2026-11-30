package com.example.example.data.dao

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.example.data.COL_AUDIT_ACTION
import com.example.example.data.COL_AUDIT_ACTOR
import com.example.example.data.COL_DECISION_DECISION
import com.example.example.data.COL_DECISION_NOTES
import com.example.example.data.COL_DECISION_REQUEST_ID
import com.example.example.data.COL_DECISION_REVIEWED_AT_MILLIS
import com.example.example.data.COL_DECISION_REVIEWER_ID
import com.example.example.data.COL_ID
import com.example.example.data.COL_REQUEST_ADDRESS
import com.example.example.data.COL_REQUEST_PRIORITY
import com.example.example.data.COL_REQUEST_RESIDENT_NAME
import com.example.example.data.COL_REQUEST_STATUS
import com.example.example.data.COL_REQUEST_TITLE
import com.example.example.data.COL_USER_FULL_NAME
import com.example.example.data.COL_VISIT_DURATION_SECONDS
import com.example.example.data.COL_VISIT_NOTES
import com.example.example.data.COL_VISIT_REQUEST_ID
import com.example.example.data.COL_VISIT_STATUS
import com.example.example.data.COL_VISIT_WORKER_ID
import com.example.example.data.STATUS_ESCALATED
import com.example.example.data.STATUS_VERIFIED
import com.example.example.data.STATUS_VISIT_COMPLETED
import com.example.example.data.TABLE_AUDIT_LOGS
import com.example.example.data.TABLE_REQUESTS
import com.example.example.data.TABLE_REVIEWER_DECISIONS
import com.example.example.data.TABLE_USERS
import com.example.example.data.TABLE_VISIT_RECORDS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.model.ReviewerDashboardStats
import com.example.example.ui.reviewer.ReviewPriority
import com.example.example.ui.reviewer.ReviewRequest
import com.example.example.ui.reviewer.ReviewStatus
import com.example.example.ui.reviewer.ReviewerHistoryItem

class ReviewerDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun getReviewRequests(): List<ReviewRequest> {
        val cursor = readableDb.rawQuery(
            """
                SELECT v.*, r.$COL_REQUEST_TITLE, r.$COL_REQUEST_RESIDENT_NAME,
                    r.$COL_REQUEST_ADDRESS, r.$COL_REQUEST_PRIORITY, u.$COL_USER_FULL_NAME
                FROM $TABLE_VISIT_RECORDS v
                INNER JOIN $TABLE_REQUESTS r
                    ON v.$COL_VISIT_REQUEST_ID = r.$COL_ID
                LEFT JOIN $TABLE_USERS u
                    ON v.$COL_VISIT_WORKER_ID = u.$COL_ID
                WHERE v.$COL_VISIT_STATUS = ?
                    AND r.$COL_REQUEST_STATUS IN (?, ?)
                ORDER BY v.$COL_ID DESC
            """.trimIndent(),
            arrayOf("Completed", STATUS_VISIT_COMPLETED)
        )
        val requests = mutableListOf<ReviewRequest>()

        cursor.use {
            while (it.moveToNext()) {
                requests.add(it.toReviewRequest())
            }
        }

        return requests
    }

    fun getReviewRequestById(requestId: Int): ReviewRequest? {
        val cursor = readableDb.rawQuery(
            """
                SELECT v.*, r.$COL_REQUEST_TITLE, r.$COL_REQUEST_RESIDENT_NAME,
                    r.$COL_REQUEST_ADDRESS, r.$COL_REQUEST_PRIORITY, u.$COL_USER_FULL_NAME
                FROM $TABLE_VISIT_RECORDS v
                INNER JOIN $TABLE_REQUESTS r
                    ON v.$COL_VISIT_REQUEST_ID = r.$COL_ID
                LEFT JOIN $TABLE_USERS u
                    ON v.$COL_VISIT_WORKER_ID = u.$COL_ID
                WHERE v.$COL_VISIT_REQUEST_ID = ?
                ORDER BY v.$COL_ID DESC
                LIMIT 1
            """.trimIndent(),
            arrayOf(requestId.toString())
        )

        cursor.use {
            if (!it.moveToFirst()) return null
            return it.toReviewRequest()
        }
    }

    fun saveReviewerDecision(
        requestId: Int,
        reviewerId: Int = 4,
        decision: String,
        notes: String
    ): Boolean {
        val db = writableDb

        db.beginTransaction()
        return try {
            val decisionValues = ContentValues().apply {
                put(COL_DECISION_REQUEST_ID, requestId)
                put(COL_DECISION_REVIEWER_ID, reviewerId)
                put(COL_DECISION_DECISION, decision)
                put(COL_DECISION_NOTES, notes.trim())
                put(COL_DECISION_REVIEWED_AT_MILLIS, System.currentTimeMillis())
            }
            db.insert(TABLE_REVIEWER_DECISIONS, null, decisionValues)

            val requestValues = ContentValues().apply {
                put(
                    COL_REQUEST_STATUS,
                    if (decision.equals("Verified", ignoreCase = true)) {
                        STATUS_VERIFIED
                    } else {
                        STATUS_ESCALATED
                    }
                )
            }
            db.update(
                TABLE_REQUESTS,
                requestValues,
                "$COL_ID = ?",
                arrayOf(requestId.toString())
            )

            insertAuditLog(
                db = db,
                actor = "Reviewer",
                action = "$decision request #$requestId"
            )

            db.setTransactionSuccessful()
            true
        } finally {
            db.endTransaction()
        }
    }

    fun getReviewerHistory(): List<ReviewerHistoryItem> {
        val cursor = readableDb.rawQuery(
            """
                SELECT d.*, r.$COL_REQUEST_TITLE, u.$COL_USER_FULL_NAME
                FROM $TABLE_REVIEWER_DECISIONS d
                LEFT JOIN $TABLE_REQUESTS r
                    ON d.$COL_DECISION_REQUEST_ID = r.$COL_ID
                LEFT JOIN $TABLE_USERS u
                    ON d.$COL_DECISION_REVIEWER_ID = u.$COL_ID
                ORDER BY d.$COL_ID DESC
            """.trimIndent(),
            null
        )
        val history = mutableListOf<ReviewerHistoryItem>()

        cursor.use {
            while (it.moveToNext()) {
                val decision = it.getString(it.getColumnIndexOrThrow(COL_DECISION_DECISION))
                history.add(
                    ReviewerHistoryItem(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        title = it.getString(it.getColumnIndexOrThrow(COL_REQUEST_TITLE))
                            ?: "Reviewed request",
                        reviewerName = it.getString(it.getColumnIndexOrThrow(COL_USER_FULL_NAME))
                            ?: "Reviewer",
                        date = "Saved locally",
                        reason = decision,
                        notes = it.getString(it.getColumnIndexOrThrow(COL_DECISION_NOTES)),
                        status = if (decision == "Verified") {
                            ReviewStatus.VERIFIED
                        } else {
                            ReviewStatus.ESCALATED
                        }
                    )
                )
            }
        }

        return history
    }

    fun getReviewerDashboardStats(): ReviewerDashboardStats {
        return ReviewerDashboardStats(
            toReview = countRows(
                TABLE_REQUESTS,
                "$COL_REQUEST_STATUS = ?",
                arrayOf(STATUS_VISIT_COMPLETED)
            ),
            verified = countRows(
                TABLE_REQUESTS,
                "$COL_REQUEST_STATUS = ?",
                arrayOf(STATUS_VERIFIED)
            ),
            escalated = countRows(
                TABLE_REQUESTS,
                "$COL_REQUEST_STATUS = ?",
                arrayOf(STATUS_ESCALATED)
            )
        )
    }

    private fun countRows(
        table: String,
        whereClause: String? = null,
        whereArgs: Array<String>? = null
    ): Int {
        val query = if (whereClause == null) {
            "SELECT COUNT(*) AS total FROM $table"
        } else {
            "SELECT COUNT(*) AS total FROM $table WHERE $whereClause"
        }
        val cursor = readableDb.rawQuery(query, whereArgs)

        cursor.use {
            if (!it.moveToFirst()) return 0
            return it.getInt(it.getColumnIndexOrThrow("total"))
        }
    }

    private fun Cursor.toReviewRequest(): ReviewRequest {
        return ReviewRequest(
            id = getInt(getColumnIndexOrThrow(COL_VISIT_REQUEST_ID)),
            title = getString(getColumnIndexOrThrow(COL_REQUEST_TITLE)),
            residentName = getString(getColumnIndexOrThrow(COL_REQUEST_RESIDENT_NAME)),
            address = getString(getColumnIndexOrThrow(COL_REQUEST_ADDRESS)),
            workerName = getString(getColumnIndexOrThrow(COL_USER_FULL_NAME)) ?: "Worker",
            completedTime = "Saved locally",
            workerDuration = getLong(getColumnIndexOrThrow(COL_VISIT_DURATION_SECONDS))
                .toWorkerDuration(),
            workerNotes = getString(getColumnIndexOrThrow(COL_VISIT_NOTES)),
            priority = when (getString(getColumnIndexOrThrow(COL_REQUEST_PRIORITY)).lowercase()) {
                "high" -> ReviewPriority.HIGH
                "low" -> ReviewPriority.LOW
                else -> ReviewPriority.MEDIUM
            },
            status = ReviewStatus.AWAITING_REVIEW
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
