package com.example.examapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
class UserDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "userDB"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "users"
        const val COLUMN_ID = "id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_ADMIN = "admin"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
        CREATE TABLE $TABLE_NAME (
            $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_USERNAME TEXT NOT NULL,
            $COLUMN_PASSWORD TEXT NOT NULL,
            $COLUMN_ADMIN INTEGER NOT NULL DEFAULT 0
        )
    """.trimIndent()
        db?.execSQL(createTable)
    }

    // Dropping existing table
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // Adding user
    fun insertUser(username: String, password: String, admin: Boolean): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_USERNAME, username)
        values.put(COLUMN_PASSWORD, password)
        values.put(COLUMN_ADMIN, if (admin) 1 else 0)
        return db.insert(TABLE_NAME, null, values)
    }

    // Checking if user is admin
    fun getUserRole(username: String, password: String): String? {
        val db = this.readableDatabase
        val query = "SELECT $COLUMN_ADMIN FROM $TABLE_NAME WHERE $COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?"
        val cursor = db.rawQuery(query, arrayOf(username, password))
        var role: String? = null
        if (cursor.moveToFirst()) {
            val isAdmin = cursor.getInt(0) == 1
            role = if (isAdmin) "Admin" else "Student"
        }
        cursor.close()
        return role
    }
}



