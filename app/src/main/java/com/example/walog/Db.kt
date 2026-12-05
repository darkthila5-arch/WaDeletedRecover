package com.example.walog

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Msg(
    val id: Long,
    val sender: String,
    val text: String,
    val time: Long,
    val deleted: Boolean
)

class Db(ctx: Context) : SQLiteOpenHelper(ctx.applicationContext, "msgs.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE msgs(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sender TEXT NOT NULL," +
                "text TEXT NOT NULL," +
                "time INTEGER NOT NULL," +
                "deleted INTEGER NOT NULL DEFAULT 0)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    companion object {
        @Volatile
        private var inst: Db? = null

        /** One shared instance, so we never leak a new DB connection per notification. */
        fun get(ctx: Context): Db =
            inst ?: synchronized(this) {
                inst ?: Db(ctx.applicationContext).also { inst = it }
            }
    }

    @Synchronized
    fun insert(sender: String, text: String, time: Long) {
        val d = writableDatabase
        // Same sender + same text within 10s = WhatsApp re-posting the notification
        d.rawQuery(
            "SELECT 1 FROM msgs WHERE sender=? AND text=? AND time>? LIMIT 1",
            arrayOf(sender, text, (time - 10_000).toString())
        ).use { if (it.moveToFirst()) return }

        val cv = ContentValues().apply {
            put("sender", sender)
            put("text", text)
            put("time", time)
            put("deleted", 0)
        }
        d.insert("msgs", null, cv)
    }

    /** Marks the most recent not-yet-deleted message from this sender as deleted. */
    @Synchronized
    fun markLastDeleted(sender: String) {
        writableDatabase.execSQL(
            "UPDATE msgs SET deleted=1 WHERE id=(" +
                "SELECT id FROM msgs WHERE sender=? AND deleted=0 ORDER BY time DESC LIMIT 1)",
            arrayOf(sender)
        )
    }

    @Synchronized
    fun list(onlyDeleted: Boolean): List<Msg> {
        val out = ArrayList<Msg>()
        val where = if (onlyDeleted) "WHERE deleted=1" else ""
        readableDatabase.rawQuery(
            "SELECT id,sender,text,time,deleted FROM msgs $where ORDER BY time DESC LIMIT 1000",
            null
        ).use { c ->
            while (c.moveToNext()) {
                out.add(Msg(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3), c.getInt(4) == 1))
            }
        }
        return out
    }

    @Synchronized
    fun clear() {
        writableDatabase.execSQL("DELETE FROM msgs")
    }
}
