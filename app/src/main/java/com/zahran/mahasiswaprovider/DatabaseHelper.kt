package com.zahran.mahasiswaprovider

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "mahasiswa.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "mahasiswa"
        const val COLUMN_ID = "_id"
        const val COLUMN_NAMA = "nama"
        const val COLUMN_NIM = "nim"
        const val COLUMN_PRODI = "prodi"
        const val COLUMN_SEMESTER = "semester"
        const val COLUMN_IPK = "ipk"

        private const val TABLE_CREATE = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAMA + " TEXT NOT NULL, " +
                COLUMN_NIM + " TEXT NOT NULL, " +
                COLUMN_PRODI + " TEXT NOT NULL, " +
                COLUMN_SEMESTER + " INTEGER NOT NULL, " +
                COLUMN_IPK + " REAL NOT NULL);"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(TABLE_CREATE)
        // Insert dummy data
        insertDummyData(db)
    }

    private fun insertDummyData(db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put(COLUMN_NAMA, "Ahmad Naupal Zahran")
            put(COLUMN_NIM, "12345678")
            put(COLUMN_PRODI, "Teknik Informatika")
            put(COLUMN_SEMESTER, 5)
            put(COLUMN_IPK, 3.75)
        }
        db.insert(TABLE_NAME, null, values)

        val values2 = ContentValues().apply {
            put(COLUMN_NAMA, "Azzahra Nailand Nadhra")
            put(COLUMN_NIM, "87654321")
            put(COLUMN_PRODI, "Sistem Informasi")
            put(COLUMN_SEMESTER, 3)
            put(COLUMN_IPK, 3.85)
        }
        db.insert(TABLE_NAME, null, values2)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}
