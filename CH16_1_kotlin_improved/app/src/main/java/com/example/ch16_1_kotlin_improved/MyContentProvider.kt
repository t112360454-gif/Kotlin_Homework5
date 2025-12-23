package com.example.ch16_1_kotlin_improved

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri

class MyContentProvider : ContentProvider() {

    private lateinit var dbrw: SQLiteDatabase

    companion object {
        // ✅ 必須與 AndroidManifest.xml 的 android:authorities 完全一致
        private const val AUTHORITY = "com.example.ch16_kotlin"
        private val BASE_URI: Uri = Uri.parse("content://$AUTHORITY")
    }

    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        dbrw = MyDBHelper(ctx).writableDatabase
        return true
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val v = values ?: return null
        val rowId = dbrw.insert("myTable", null, v)
        if (rowId == -1L) return null
        // ✅ 標準寫法：content://authority/<id>
        return ContentUris.withAppendedId(BASE_URI, rowId)
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        val v = values ?: return 0
        val book = selection ?: return 0

        // ✅ 參數化，避免字串拼接
        return dbrw.update(
            "myTable",
            v,
            "book = ?",
            arrayOf(book)
        )
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        val book = selection ?: return 0

        return dbrw.delete(
            "myTable",
            "book = ?",
            arrayOf(book)
        )
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        // selection 若為 null/空字串 -> 全查；否則查指定書名
        return if (selection.isNullOrEmpty()) {
            dbrw.query("myTable", projection, null, null, null, null, sortOrder)
        } else {
            dbrw.query("myTable", projection, "book = ?", arrayOf(selection), null, null, sortOrder)
        }
    }

    override fun getType(uri: Uri): String? = null
}
