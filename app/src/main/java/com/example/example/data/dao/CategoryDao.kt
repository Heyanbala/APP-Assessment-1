package com.example.example.data.dao

import android.content.ContentValues
import com.example.example.data.COL_CATEGORY_ACTIVE
import com.example.example.data.COL_CATEGORY_DEADLINE_HOURS
import com.example.example.data.COL_CATEGORY_DESCRIPTION
import com.example.example.data.COL_CATEGORY_NAME
import com.example.example.data.COL_CATEGORY_PRIORITY
import com.example.example.data.COL_ID
import com.example.example.data.TABLE_CATEGORIES
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.ui.admin.AdminPriority
import com.example.example.ui.admin.ConcernCategory

class CategoryDao(private val dbHelper: WelfareDatabaseHelper) {
    private val readableDb get() = dbHelper.readableDatabase
    private val writableDb get() = dbHelper.writableDatabase

    fun getConcernCategories(): List<ConcernCategory> {
        val cursor = readableDb.rawQuery(
            "SELECT * FROM $TABLE_CATEGORIES ORDER BY $COL_ID",
            null
        )
        val categories = mutableListOf<ConcernCategory>()

        cursor.use {
            while (it.moveToNext()) {
                categories.add(
                    ConcernCategory(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY_NAME)),
                        defaultDeadlineHours = it.getInt(
                            it.getColumnIndexOrThrow(COL_CATEGORY_DEADLINE_HOURS)
                        ),
                        defaultPriority = AdminPriority.fromDatabaseValue(
                            it.getString(it.getColumnIndexOrThrow(COL_CATEGORY_PRIORITY))
                        ),
                        active = it.getInt(it.getColumnIndexOrThrow(COL_CATEGORY_ACTIVE)) == 1
                    )
                )
            }
        }

        return categories
    }

    fun insertConcernCategory(category: ConcernCategory): Boolean {
        val values = ContentValues().apply {
            put(COL_CATEGORY_NAME, category.name.trim())
            put(COL_CATEGORY_DESCRIPTION, category.name.trim())
            put(COL_CATEGORY_DEADLINE_HOURS, category.defaultDeadlineHours)
            put(COL_CATEGORY_PRIORITY, category.defaultPriority.display)
            put(COL_CATEGORY_ACTIVE, if (category.active) 1 else 0)
        }

        val result = writableDb.insert(TABLE_CATEGORIES, null, values)
        return result > 0
    }

    fun updateConcernCategory(category: ConcernCategory): Boolean {
        val values = ContentValues().apply {
            put(COL_CATEGORY_NAME, category.name.trim())
            put(COL_CATEGORY_DESCRIPTION, category.name.trim())
            put(COL_CATEGORY_DEADLINE_HOURS, category.defaultDeadlineHours)
            put(COL_CATEGORY_PRIORITY, category.defaultPriority.display)
            put(COL_CATEGORY_ACTIVE, if (category.active) 1 else 0)
        }

        val updatedRows = writableDb.update(
            TABLE_CATEGORIES,
            values,
            "$COL_ID = ?",
            arrayOf(category.id.toString())
        )
        return updatedRows > 0
    }

    fun setConcernCategoryActive(categoryId: Int, active: Boolean): Boolean {
        val values = ContentValues().apply {
            put(COL_CATEGORY_ACTIVE, if (active) 1 else 0)
        }

        val updatedRows = writableDb.update(
            TABLE_CATEGORIES,
            values,
            "$COL_ID = ?",
            arrayOf(categoryId.toString())
        )
        return updatedRows > 0
    }
}
