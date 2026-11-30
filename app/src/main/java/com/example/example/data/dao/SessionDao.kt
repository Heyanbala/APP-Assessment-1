package com.example.example.data.dao

import android.content.ContentValues
import com.example.example.data.COL_SESSION_EMAIL
import com.example.example.data.COL_SESSION_FULL_NAME
import com.example.example.data.COL_SESSION_IS_LOGGED_IN
import com.example.example.data.COL_SESSION_ROLE
import com.example.example.data.COL_SESSION_USER_ID
import com.example.example.data.TABLE_SESSIONS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.ui.auth.LocalAuthSession
import com.example.example.ui.auth.LocalAuthUser

class SessionDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun saveSession(user: LocalAuthUser) {
        val db = writableDb
        db.delete(TABLE_SESSIONS, null, null)

        val values = ContentValues().apply {
            put(COL_SESSION_USER_ID, user.id)
            put(COL_SESSION_FULL_NAME, user.fullName)
            put(COL_SESSION_EMAIL, user.email)
            put(COL_SESSION_ROLE, user.role)
            put(COL_SESSION_IS_LOGGED_IN, 1)
        }
        db.insert(TABLE_SESSIONS, null, values)
    }

    fun getSavedSession(): LocalAuthSession? {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_SESSIONS WHERE $COL_SESSION_IS_LOGGED_IN = 1 LIMIT 1",
            null
        )

        cursor.use {
            if (!it.moveToFirst()) return null

            return LocalAuthSession(
                userId = it.getInt(it.getColumnIndexOrThrow(COL_SESSION_USER_ID)),
                fullName = it.getString(it.getColumnIndexOrThrow(COL_SESSION_FULL_NAME)),
                email = it.getString(it.getColumnIndexOrThrow(COL_SESSION_EMAIL)),
                role = it.getString(it.getColumnIndexOrThrow(COL_SESSION_ROLE))
            )
        }
    }

    fun clearSession() {
        writableDb.delete(TABLE_SESSIONS, null, null)
    }
}
