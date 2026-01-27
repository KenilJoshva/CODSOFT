package com.codsoft.todolistapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ToDoList.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "tasks"


        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_DESC = "description"
        private const val COL_PRIORITY = "priority"
        private const val COL_DATE = "due_date"
        private const val COL_COMPLETED = "completed"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE $TABLE_NAME ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COL_TITLE TEXT,"
                + "$COL_DESC TEXT,"
                + "$COL_PRIORITY TEXT,"
                + "$COL_DATE TEXT,"
                + "$COL_COMPLETED INTEGER)")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }


    fun addTask(task: Task): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TITLE, task.title)
        values.put(COL_DESC, task.description)
        values.put(COL_PRIORITY, task.priority)
        values.put(COL_DATE, task.dueDate)
        values.put(COL_COMPLETED, if (task.isCompleted) 1 else 0)

        val success = db.insert(TABLE_NAME, null, values)
        db.close()
        return success
    }


    fun getAllTasks(): List<Task> {
        val taskList = ArrayList<Task>()
        val selectQuery = "SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val task = Task(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                    priority = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)),
                    dueDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLETED)) == 1
                )
                taskList.add(task)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return taskList
    }


    fun updateTask(task: Task): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TITLE, task.title)
        values.put(COL_DESC, task.description)
        values.put(COL_PRIORITY, task.priority)
        values.put(COL_DATE, task.dueDate)
        values.put(COL_COMPLETED, if (task.isCompleted) 1 else 0)

        return db.update(TABLE_NAME, values, "$COL_ID=?", arrayOf(task.id.toString()))
    }


    fun deleteTask(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID=?", arrayOf(id.toString()))
    }
}