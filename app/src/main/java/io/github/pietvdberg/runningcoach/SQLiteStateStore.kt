package io.github.pietvdberg.runningcoach

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Commits each complete workflow revision in one local database transaction. */
class SQLiteStateStore(context: Context, name: String? = "coach.db") :
    SQLiteOpenHelper(context.applicationContext, name, null, 1), StateStore {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE snapshot (id INTEGER PRIMARY KEY CHECK(id = 1), payload TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        error("No database migration exists from $oldVersion to $newVersion")
    }

    override fun read(): String? = readableDatabase.rawQuery(
        "SELECT payload FROM snapshot WHERE id = 1", null
    ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }

    override fun write(value: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val row = ContentValues().apply { put("id", 1); put("payload", value) }
            check(db.insertWithOnConflict("snapshot", null, row, SQLiteDatabase.CONFLICT_REPLACE) != -1L)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
