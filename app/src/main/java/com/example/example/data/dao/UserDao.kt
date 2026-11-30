package com.example.example.data.dao

import android.content.ContentValues
import com.example.example.data.COL_ID
import com.example.example.data.COL_USER_ACTIVE
import com.example.example.data.COL_USER_EMAIL
import com.example.example.data.COL_USER_FULL_NAME
import com.example.example.data.COL_USER_PASSWORD
import com.example.example.data.COL_USER_ROLE
import com.example.example.data.ROLE_WORKER
import com.example.example.data.TABLE_USERS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.model.SupportWorkerRecord
import com.example.example.ui.admin.AdminRole
import com.example.example.ui.admin.StaffUser
import com.example.example.ui.auth.LocalAuthUser

class UserDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun addUser(user: LocalAuthUser): Boolean {
        val values = ContentValues().apply {
            put(COL_USER_FULL_NAME, user.fullName.trim())
            put(COL_USER_EMAIL, user.email.trim().lowercase())
            put(COL_USER_PASSWORD, user.password)
            put(COL_USER_ROLE, user.role)
            put(COL_USER_ACTIVE, 1)
        }

        val result = writableDb.insert(TABLE_USERS, null, values)
        return result > 0
    }

    fun findUserByEmail(email: String): LocalAuthUser? {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COL_USER_EMAIL = ?",
            arrayOf(email.trim().lowercase())
        )

        cursor.use {
            if (!it.moveToFirst()) return null

            return LocalAuthUser(
                id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                fullName = it.getString(it.getColumnIndexOrThrow(COL_USER_FULL_NAME)),
                email = it.getString(it.getColumnIndexOrThrow(COL_USER_EMAIL)),
                password = it.getString(it.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                role = it.getString(it.getColumnIndexOrThrow(COL_USER_ROLE)),
                active = it.getInt(it.getColumnIndexOrThrow(COL_USER_ACTIVE)) == 1
            )
        }
    }

    fun getStaffUsers(): List<StaffUser> {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_USERS ORDER BY $COL_ID",
            null
        )
        val users = mutableListOf<StaffUser>()

        cursor.use {
            while (it.moveToNext()) {
                users.add(
                    StaffUser(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        fullName = it.getString(it.getColumnIndexOrThrow(COL_USER_FULL_NAME)),
                        email = it.getString(it.getColumnIndexOrThrow(COL_USER_EMAIL)),
                        password = it.getString(it.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                        role = AdminRole.fromDatabaseValue(
                            it.getString(it.getColumnIndexOrThrow(COL_USER_ROLE))
                        ),
                        active = it.getInt(it.getColumnIndexOrThrow(COL_USER_ACTIVE)) == 1
                    )
                )
            }
        }

        return users
    }

    fun insertStaffUser(user: StaffUser): Boolean {
        val values = ContentValues().apply {
            put(COL_USER_FULL_NAME, user.fullName.trim())
            put(COL_USER_EMAIL, user.email.trim().lowercase())
            put(COL_USER_PASSWORD, user.password)
            put(COL_USER_ROLE, user.role.databaseValue)
            put(COL_USER_ACTIVE, if (user.active) 1 else 0)
        }

        val result = writableDb.insert(TABLE_USERS, null, values)
        return result > 0
    }

    fun updateStaffUser(user: StaffUser): Boolean {
        val values = ContentValues().apply {
            put(COL_USER_FULL_NAME, user.fullName.trim())
            put(COL_USER_EMAIL, user.email.trim().lowercase())
            put(COL_USER_ROLE, user.role.databaseValue)
            put(COL_USER_ACTIVE, if (user.active) 1 else 0)

            if (user.password.isNotBlank()) {
                put(COL_USER_PASSWORD, user.password)
            }
        }

        val updatedRows = writableDb.update(
            TABLE_USERS,
            values,
            "$COL_ID = ?",
            arrayOf(user.id.toString())
        )
        return updatedRows > 0
    }

    fun setStaffUserActive(userId: Int, active: Boolean): Boolean {
        val values = ContentValues().apply {
            put(COL_USER_ACTIVE, if (active) 1 else 0)
        }

        val updatedRows = writableDb.update(
            TABLE_USERS,
            values,
            "$COL_ID = ?",
            arrayOf(userId.toString())
        )
        return updatedRows > 0
    }

    fun getSupportWorkers(): List<SupportWorkerRecord> {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COL_USER_ROLE IN (?, ?) AND $COL_USER_ACTIVE = 1",
            arrayOf(ROLE_WORKER, "Worker")
        )
        val workers = mutableListOf<SupportWorkerRecord>()

        cursor.use {
            while (it.moveToNext()) {
                workers.add(
                    SupportWorkerRecord(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COL_USER_FULL_NAME))
                    )
                )
            }
        }

        return workers
    }
}
