package com.zahran.mahasiswaprovider

import android.content.*
import android.database.Cursor
import android.net.Uri

class MahasiswaProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.mahasiswaprovider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/mahasiswa")

        private const val MAHASISWA = 1
        private const val MAHASISWA_ID = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "mahasiswa", MAHASISWA)
            addURI(AUTHORITY, "mahasiswa/#", MAHASISWA_ID)
        }
    }

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(): Boolean {
        dbHelper = DatabaseHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor
        when (uriMatcher.match(uri)) {
            MAHASISWA -> {
                cursor = db.query(DatabaseHelper.TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder)
            }
            MAHASISWA_ID -> {
                val id = uri.lastPathSegment
                cursor = db.query(
                    DatabaseHelper.TABLE_NAME,
                    projection,
                    "${DatabaseHelper.COLUMN_ID} = ?",
                    arrayOf(id),
                    null,
                    null,
                    sortOrder
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            MAHASISWA -> "vnd.android.cursor.dir/$AUTHORITY.mahasiswa"
            MAHASISWA_ID -> "vnd.android.cursor.item/$AUTHORITY.mahasiswa"
            else -> throw IllegalArgumentException("Unsupported URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val db = dbHelper.writableDatabase
        val id: Long
        when (uriMatcher.match(uri)) {
            MAHASISWA -> {
                id = db.insert(DatabaseHelper.TABLE_NAME, null, values)
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        if (id > 0) {
            val insertedUri = ContentUris.withAppendedId(CONTENT_URI, id)
            context?.contentResolver?.notifyChange(insertedUri, null)
            return insertedUri
        }
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = dbHelper.writableDatabase
        val count: Int
        when (uriMatcher.match(uri)) {
            MAHASISWA -> {
                count = db.delete(DatabaseHelper.TABLE_NAME, selection, selectionArgs)
            }
            MAHASISWA_ID -> {
                val id = uri.lastPathSegment
                count = db.delete(
                    DatabaseHelper.TABLE_NAME,
                    "${DatabaseHelper.COLUMN_ID} = ?",
                    arrayOf(id)
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        if (count > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return count
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = dbHelper.writableDatabase
        val count: Int
        when (uriMatcher.match(uri)) {
            MAHASISWA -> {
                count = db.update(DatabaseHelper.TABLE_NAME, values, selection, selectionArgs)
            }
            MAHASISWA_ID -> {
                val id = uri.lastPathSegment
                count = db.update(
                    DatabaseHelper.TABLE_NAME,
                    values,
                    "${DatabaseHelper.COLUMN_ID} = ?",
                    arrayOf(id)
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        if (count > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return count
    }
}
