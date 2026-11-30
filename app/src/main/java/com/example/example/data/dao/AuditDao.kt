package com.example.example.data.dao

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.example.data.COL_AUDIT_ACTION
import com.example.example.data.COL_AUDIT_ACTOR
import com.example.example.data.COL_ID
import com.example.example.data.TABLE_AUDIT_LOGS
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.ui.admin.AuditAction
import com.example.example.ui.admin.AuditItem

class AuditDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun getAuditItems(): List<AuditItem> {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_AUDIT_LOGS ORDER BY $COL_ID DESC",
            null
        )
        val items = mutableListOf<AuditItem>()

        cursor.use {
            while (it.moveToNext()) {
                val description = it.getString(it.getColumnIndexOrThrow(COL_AUDIT_ACTION))
                items.add(
                    AuditItem(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        user = it.getString(it.getColumnIndexOrThrow(COL_AUDIT_ACTOR)),
                        action = AuditAction.fromText(description),
                        requestId = extractRequestId(description),
                        description = description,
                        date = "Saved locally"
                    )
                )
            }
        }

        return items
    }

    fun exportAuditCsv(context: Context): String {
        val items = getAuditItems()
        val file = java.io.File(context.filesDir, "audit_export.csv")

        file.writeText(
            buildString {
                appendLine("id,user,action,request_id,description,date")
                items.forEach { item ->
                    appendLine(
                        listOf(
                            item.id.toString(),
                            item.user,
                            item.action.display,
                            item.requestId,
                            item.description,
                            item.date
                        ).joinToString(",") { value -> "\"${value.replace("\"", "\"\"")}\"" }
                    )
                }
            }
        )

        insertAuditLog(
            db = writableDb,
            actor = "Admin",
            action = "Exported audit log CSV"
        )

        return file.absolutePath
    }

    private fun insertAuditLog(db: SQLiteDatabase, actor: String, action: String) {
        val values = ContentValues().apply {
            put(COL_AUDIT_ACTOR, actor)
            put(COL_AUDIT_ACTION, action)
        }
        db.insert(TABLE_AUDIT_LOGS, null, values)
    }

    private fun extractRequestId(description: String): String {
        val match = Regex("#\\d+").find(description)
        return match?.value ?: "-"
    }
}
