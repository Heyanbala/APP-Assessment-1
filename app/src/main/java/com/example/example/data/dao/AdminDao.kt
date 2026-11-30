package com.example.example.data.dao

import com.example.example.data.COL_CATEGORY_ACTIVE
import com.example.example.data.COL_ID
import com.example.example.data.COL_REQUEST_ADDRESS
import com.example.example.data.COL_REQUEST_CATEGORY
import com.example.example.data.COL_REQUEST_RESIDENT_NAME
import com.example.example.data.COL_REQUEST_STATUS
import com.example.example.data.COL_USER_ACTIVE
import com.example.example.data.COL_USER_EMAIL
import com.example.example.data.COL_USER_FULL_NAME
import com.example.example.data.COL_USER_ROLE
import com.example.example.data.ROLE_CARER
import com.example.example.data.ROLE_RESIDENT
import com.example.example.data.STATUS_DRAFT
import com.example.example.data.STATUS_ESCALATED
import com.example.example.data.STATUS_VERIFIED
import com.example.example.data.TABLE_CATEGORIES
import com.example.example.data.TABLE_REQUESTS
import com.example.example.data.TABLE_USERS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.model.AdminDashboardStats
import com.example.example.data.model.CategoryRequestCount
import com.example.example.ui.coordinator.CoordinatorResident

class AdminDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase

    fun getAdminDashboardStats(): AdminDashboardStats {
        return AdminDashboardStats(
            averageResponse = "Local",
            escalations = countRows(
                TABLE_REQUESTS,
                "$COL_REQUEST_STATUS = ?",
                arrayOf(STATUS_ESCALATED)
            ),
            completedRequests = countRows(
                TABLE_REQUESTS,
                "$COL_REQUEST_STATUS = ?",
                arrayOf(STATUS_VERIFIED)
            ),
            totalRequests = countRows(
                TABLE_REQUESTS,
                "$COL_REQUEST_STATUS != ?",
                arrayOf(STATUS_DRAFT)
            ),
            activeUsers = countRows(
                TABLE_USERS,
                "$COL_USER_ACTIVE = ?",
                arrayOf("1")
            ),
            activeCategories = countRows(
                TABLE_CATEGORIES,
                "$COL_CATEGORY_ACTIVE = ?",
                arrayOf("1")
            ),
            requestsByCategory = getRequestsByCategory()
        )
    }

    fun getCoordinatorResidents(): List<CoordinatorResident> {
        val cursor = readableDb.rawQuery(
            """
                SELECT u.*,
                    SUM(CASE WHEN r.$COL_REQUEST_STATUS NOT IN ('$STATUS_VERIFIED', '$STATUS_ESCALATED') THEN 1 ELSE 0 END) AS open_count,
                    SUM(CASE WHEN r.$COL_REQUEST_STATUS IN ('$STATUS_VERIFIED', '$STATUS_ESCALATED') THEN 1 ELSE 0 END) AS completed_count,
                    MAX(r.$COL_REQUEST_ADDRESS) AS latest_address
                FROM $TABLE_USERS u
                LEFT JOIN $TABLE_REQUESTS r
                    ON r.$COL_REQUEST_RESIDENT_NAME = u.$COL_USER_FULL_NAME
                WHERE u.$COL_USER_ROLE IN ('Resident', 'Carer', '$ROLE_RESIDENT', '$ROLE_CARER')
                GROUP BY u.$COL_ID
                ORDER BY u.$COL_USER_FULL_NAME
            """.trimIndent(),
            null
        )
        val residents = mutableListOf<CoordinatorResident>()

        cursor.use {
            while (it.moveToNext()) {
                residents.add(
                    CoordinatorResident(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        fullName = it.getString(it.getColumnIndexOrThrow(COL_USER_FULL_NAME)),
                        email = it.getString(it.getColumnIndexOrThrow(COL_USER_EMAIL)),
                        role = it.getString(it.getColumnIndexOrThrow(COL_USER_ROLE)),
                        address = it.getString(it.getColumnIndexOrThrow("latest_address"))
                            ?: "Address not available",
                        openRequests = it.getInt(it.getColumnIndexOrThrow("open_count")),
                        completedRequests = it.getInt(it.getColumnIndexOrThrow("completed_count"))
                    )
                )
            }
        }

        return residents
    }

    private fun getRequestsByCategory(): List<CategoryRequestCount> {
        val cursor = readableDb.rawQuery(
            """
                SELECT $COL_REQUEST_CATEGORY, COUNT(*) AS total
                FROM $TABLE_REQUESTS
                WHERE $COL_REQUEST_STATUS != ?
                GROUP BY $COL_REQUEST_CATEGORY
                ORDER BY total DESC
            """.trimIndent(),
            arrayOf(STATUS_DRAFT)
        )
        val counts = mutableListOf<CategoryRequestCount>()

        cursor.use {
            while (it.moveToNext()) {
                counts.add(
                    CategoryRequestCount(
                        category = it.getString(it.getColumnIndexOrThrow(COL_REQUEST_CATEGORY)),
                        count = it.getInt(it.getColumnIndexOrThrow("total"))
                    )
                )
            }
        }

        return counts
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
}
