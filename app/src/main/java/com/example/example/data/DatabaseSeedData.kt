package com.example.example.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DatabaseSeedData {
    fun seedDefaultData(db: SQLiteDatabase) {
        seedUser(db, "Admin User", "admin@mail.com", "password123", ROLE_ADMIN)
        seedUser(db, "Coordinator User", "coordinator@mail.com", "password123", ROLE_COORDINATOR)
        seedUser(db, "Reviewer User", "reviewer@mail.com", "password123", ROLE_REVIEWER)
        seedUser(db, "Daniel Green", "daniel.green@mail.com", "password123", ROLE_WORKER)
        seedUser(db, "Priya Patel", "priya.patel@mail.com", "password123", ROLE_WORKER)
        seedUser(db, "Thomas Evans", "thomas.evans@mail.com", "password123", ROLE_WORKER)
        seedUser(db, "Sarah Johnson", "sarah.johnson@mail.com", "password123", ROLE_RESIDENT)
        seedUser(db, "Michael Brown", "michael.brown@mail.com", "password123", ROLE_RESIDENT)
        seedUser(db, "James Wilson", "james.wilson@mail.com", "password123", ROLE_RESIDENT)
        seedUser(db, "Emily Carter", "emily.carter@mail.com", "password123", ROLE_CARER)
        seedUser(db, "Ahmed Khan", "ahmed.khan@mail.com", "password123", ROLE_CARER)

        seedCategory(db, "Routine Check", "Routine welfare checks and follow up", 48, "Low")
        seedCategory(db, "Missed Contact", "Missed contact or no response from resident", 24, "High")
        seedCategory(db, "Wellbeing Concern", "Welfare concerns needing coordinator review", 12, "Medium")

        seedRequest(db, "Draft routine check", "Sarah started a routine check request but has not submitted it.", "12 Green Street, Manchester, M1 2AB", 7, "Sarah Johnson", "Routine Check", STATUS_DRAFT, "Low")
        seedRequest(db, "Missed morning call", "Sarah did not answer the scheduled morning welfare call.", "12 Green Street, Manchester, M1 2AB", 7, "Sarah Johnson", "Missed Contact", STATUS_SUBMITTED, "High")
        seedRequest(db, "Wellbeing check request", "Michael reported feeling low and requested support.", "45 King Road, Manchester, M2 4CD", 8, "Michael Brown", "Wellbeing Concern", STATUS_SUBMITTED, "Medium")
        seedRequest(db, "Coordinator reviewing carer concern", "Emily reported a concern now being reviewed by the coordinator.", "9 Oak Avenue, Manchester, M4 7GH", 10, "Emily Carter", "Wellbeing Concern", STATUS_UNDER_REVIEW, "Medium")
        seedRequest(db, "Daniel upcoming routine check", "Routine visit assigned to Daniel.", "78 Park Lane, Manchester, M3 6EF", 9, "James Wilson", "Routine Check", STATUS_ASSIGNED, "Low")
        seedRequest(db, "Daniel visit in progress", "Daniel has started a missed-contact visit.", "12 Green Street, Manchester, M1 2AB", 7, "Sarah Johnson", "Missed Contact", STATUS_IN_PROGRESS, "High")
        seedRequest(db, "Daniel completed wellbeing visit", "Daniel completed a wellbeing visit awaiting reviewer decision.", "31 River Road, Manchester, M5 8JK", 11, "Ahmed Khan", "Wellbeing Concern", STATUS_VISIT_COMPLETED, "Medium")
        seedRequest(db, "Daniel verified routine check", "Reviewer verified Daniel's routine check.", "45 King Road, Manchester, M2 4CD", 8, "Michael Brown", "Routine Check", STATUS_VERIFIED, "Low")
        seedRequest(db, "Priya upcoming missed contact", "Priya is assigned a missed-contact visit.", "9 Oak Avenue, Manchester, M4 7GH", 10, "Emily Carter", "Missed Contact", STATUS_ASSIGNED, "High")
        seedRequest(db, "Priya upcoming routine check", "Priya is assigned a routine welfare check.", "31 River Road, Manchester, M5 8JK", 11, "Ahmed Khan", "Routine Check", STATUS_ASSIGNED, "Low")
        seedRequest(db, "Priya escalated wellbeing visit", "Reviewer escalated Priya's completed wellbeing visit.", "78 Park Lane, Manchester, M3 6EF", 9, "James Wilson", "Wellbeing Concern", STATUS_ESCALATED, "High")
        seedRequest(db, "Thomas completed missed-contact visit", "Thomas completed a visit awaiting reviewer decision.", "12 Green Street, Manchester, M1 2AB", 7, "Sarah Johnson", "Missed Contact", STATUS_VISIT_COMPLETED, "High")
        seedRequest(db, "Thomas verified wellbeing visit", "Reviewer verified Thomas's wellbeing visit.", "31 River Road, Manchester, M5 8JK", 11, "Ahmed Khan", "Wellbeing Concern", STATUS_VERIFIED, "Medium")

        seedAssignment(db, 5, 4, 2, "Low", "Routine - 48h")
        seedAssignment(db, 6, 4, 2, "High", "Missed contact - 24h")
        seedAssignment(db, 7, 4, 2, "Medium", "Urgent - 6h")
        seedAssignment(db, 8, 4, 2, "Low", "Routine - 48h")
        seedAssignment(db, 9, 5, 2, "High", "Missed contact - 24h")
        seedAssignment(db, 10, 5, 2, "Low", "Routine - 48h")
        seedAssignment(db, 11, 5, 2, "High", "Urgent - 6h")
        seedAssignment(db, 12, 6, 2, "High", "Missed contact - 24h")
        seedAssignment(db, 13, 6, 2, "Medium", "Urgent - 6h")

        seedVisitRecord(db, 4, 7, "Completed", 3600, "Daniel completed wellbeing visit.")
        seedVisitRecord(db, 4, 8, "Completed", 1800, "Daniel completed routine check.")
        seedVisitRecord(db, 5, 11, "Completed", 2700, "Priya completed escalated visit.")
        seedVisitRecord(db, 6, 12, "Completed", 2100, "Thomas completed missed-contact visit.")
        seedVisitRecord(db, 6, 13, "Completed", 3300, "Thomas completed wellbeing visit.")

        seedReviewerDecision(db, 8, 3, "Verified", "Routine check verified by reviewer.")
        seedReviewerDecision(db, 11, 3, "Escalated", "Safeguarding Risk: follow-up required.")
        seedReviewerDecision(db, 13, 3, "Verified", "Wellbeing visit verified by reviewer.")

        seedAuditLog(db, "Sarah Johnson", "Created draft request #1")
        seedAuditLog(db, "Sarah Johnson", "Submitted request #2")
        seedAuditLog(db, "Michael Brown", "Submitted request #3")
        seedAuditLog(db, "Coordinator", "Reviewed request #4")
        seedAuditLog(db, "Coordinator", "Assigned request #5 to worker #4")
        seedAuditLog(db, "Worker", "Started visit timer for request #6")
        seedAuditLog(db, "Worker", "Completed visit for request #7")
        seedAuditLog(db, "Reviewer", "Verified request #8")
        seedAuditLog(db, "Coordinator", "Assigned request #9 to worker #5")
        seedAuditLog(db, "Coordinator", "Assigned request #10 to worker #5")
        seedAuditLog(db, "Reviewer", "Escalated request #11")
        seedAuditLog(db, "Worker", "Completed visit for request #12")
        seedAuditLog(db, "Reviewer", "Verified request #13")
        seedSession(db, 0, "", "", "", false)
    }

    private fun seedUser(db: SQLiteDatabase, fullName: String, email: String, password: String, role: String) {
        val values = ContentValues().apply {
            put(COL_USER_FULL_NAME, fullName)
            put(COL_USER_EMAIL, email)
            put(COL_USER_PASSWORD, password)
            put(COL_USER_ROLE, role)
            put(COL_USER_ACTIVE, 1)
        }
        db.insert(TABLE_USERS, null, values)
    }

    private fun seedCategory(db: SQLiteDatabase, name: String, description: String, deadlineHours: Int, priority: String) {
        val values = ContentValues().apply {
            put(COL_CATEGORY_NAME, name)
            put(COL_CATEGORY_DESCRIPTION, description)
            put(COL_CATEGORY_DEADLINE_HOURS, deadlineHours)
            put(COL_CATEGORY_PRIORITY, priority)
            put(COL_CATEGORY_ACTIVE, 1)
        }
        db.insert(TABLE_CATEGORIES, null, values)
    }

    private fun seedRequest(db: SQLiteDatabase, title: String, description: String, address: String, requesterUserId: Int, residentName: String, category: String, status: String, priority: String) {
        val values = ContentValues().apply {
            put(COL_REQUEST_TITLE, title)
            put(COL_REQUEST_REQUESTER_USER_ID, requesterUserId)
            put(COL_REQUEST_DESCRIPTION, description)
            put(COL_REQUEST_ADDRESS, address)
            put(COL_REQUEST_RESIDENT_NAME, residentName)
            put(COL_REQUEST_CATEGORY, category)
            put(COL_REQUEST_CONTACT, "Phone")
            put(COL_REQUEST_NOTES, "")
            put(COL_REQUEST_STATUS, status)
            put(COL_REQUEST_PRIORITY, priority)
            put(COL_REQUEST_SUBMITTED_DATE, todayText())
            put(COL_REQUEST_TIMER_ACCUMULATED_SECONDS, 0)
            put(COL_REQUEST_TIMER_RUNNING, 0)
        }
        db.insert(TABLE_REQUESTS, null, values)
    }

    private fun todayText(): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.UK).format(Date())
    }

    private fun seedAssignment(db: SQLiteDatabase, requestId: Int, workerId: Int, coordinatorId: Int, priority: String, deadline: String) {
        val values = ContentValues().apply {
            put(COL_ASSIGNMENT_REQUEST_ID, requestId)
            put(COL_ASSIGNMENT_WORKER_ID, workerId)
            put(COL_ASSIGNMENT_COORDINATOR_ID, coordinatorId)
            put(COL_ASSIGNMENT_PRIORITY, priority)
            put(COL_ASSIGNMENT_DEADLINE, deadline)
        }
        db.insert(TABLE_ASSIGNMENTS, null, values)
    }

    private fun seedVisitRecord(db: SQLiteDatabase, workerId: Int, requestId: Int, status: String, durationSeconds: Int, notes: String) {
        val values = ContentValues().apply {
            put(COL_VISIT_WORKER_ID, workerId)
            put(COL_VISIT_REQUEST_ID, requestId)
            put(COL_VISIT_STATUS, status)
            put(COL_VISIT_DURATION_SECONDS, durationSeconds)
            put(COL_VISIT_NOTES, notes)
            put(COL_VISIT_COMPLETED_AT_MILLIS, System.currentTimeMillis())
        }
        db.insert(TABLE_VISIT_RECORDS, null, values)
    }

    private fun seedAuditLog(db: SQLiteDatabase, actor: String, action: String) {
        insertAuditLog(db, actor, action)
    }

    private fun insertAuditLog(db: SQLiteDatabase, actor: String, action: String) {
        val values = ContentValues().apply {
            put(COL_AUDIT_ACTOR, actor)
            put(COL_AUDIT_ACTION, action)
        }
        db.insert(TABLE_AUDIT_LOGS, null, values)
    }

    private fun seedReviewerDecision(db: SQLiteDatabase, requestId: Int, reviewerId: Int, decision: String, notes: String) {
        val values = ContentValues().apply {
            put(COL_DECISION_REQUEST_ID, requestId)
            put(COL_DECISION_REVIEWER_ID, reviewerId)
            put(COL_DECISION_DECISION, decision)
            put(COL_DECISION_NOTES, notes)
            put(COL_DECISION_REVIEWED_AT_MILLIS, System.currentTimeMillis())
        }
        db.insert(TABLE_REVIEWER_DECISIONS, null, values)
    }

    private fun seedSession(db: SQLiteDatabase, userId: Int, fullName: String, email: String, role: String, isLoggedIn: Boolean) {
        val values = ContentValues().apply {
            put(COL_SESSION_USER_ID, userId)
            put(COL_SESSION_FULL_NAME, fullName)
            put(COL_SESSION_EMAIL, email)
            put(COL_SESSION_ROLE, role)
            put(COL_SESSION_IS_LOGGED_IN, if (isLoggedIn) 1 else 0)
        }
        db.insert(TABLE_SESSIONS, null, values)
    }
}
