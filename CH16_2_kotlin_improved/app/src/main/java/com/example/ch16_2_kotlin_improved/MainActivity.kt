package com.example.ch16_2_kotlin_improved


import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val items = arrayListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    // ✅ 這裡要跟「主系統 MyContentProvider 的 authorities」一致
    private val uri: Uri = Uri.parse("content://com.example.ch16_kotlin")

    private lateinit var edBook: EditText
    private lateinit var edPrice: EditText
    private lateinit var listView: ListView
    private lateinit var btnInsert: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnQuery: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        listView.adapter = adapter

        setListener()

        // 一進來先顯示全部（可保留/可刪）
        refreshList()
    }

    private fun bindViews() {
        edBook = findViewById(R.id.edBook)
        edPrice = findViewById(R.id.edPrice)
        listView = findViewById(R.id.listView)
        btnInsert = findViewById(R.id.btnInsert)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
        btnQuery = findViewById(R.id.btnQuery)
    }

    private fun setListener() {

        btnInsert.setOnClickListener {
            val book = edBook.text.toString().trim()
            val priceStr = edPrice.text.toString().trim()

            if (book.isEmpty() || priceStr.isEmpty()) {
                showToast("欄位請勿留空")
                return@setOnClickListener
            }

            val price = priceStr.toIntOrNull()
            if (price == null) {
                showToast("價格請輸入數字")
                return@setOnClickListener
            }

            val values = ContentValues().apply {
                put("book", book)
                put("price", price)
            }

            val contentUri = contentResolver.insert(uri, values)
            if (contentUri != null) {
                showToast("新增：$book，價格：$price")
                cleanEditText()
                refreshList()
            } else {
                showToast("新增失敗")
            }
        }

        btnUpdate.setOnClickListener {
            val book = edBook.text.toString().trim()
            val priceStr = edPrice.text.toString().trim()

            if (book.isEmpty() || priceStr.isEmpty()) {
                showToast("欄位請勿留空")
                return@setOnClickListener
            }

            val price = priceStr.toIntOrNull()
            if (price == null) {
                showToast("價格請輸入數字")
                return@setOnClickListener
            }

            val values = ContentValues().apply {
                put("price", price)
            }

            // ---------------------------------------------------------
            // ✅ 方案A：相容你原本 Provider（selection 直接塞書名）
            // ---------------------------------------------------------
            val count = contentResolver.update(uri, values, book, null)

            // ---------------------------------------------------------
            // ✅ 方案B：標準寫法（selection + selectionArgs）
            // ⚠️ 只有當你的 Provider 端 update() 有使用 selectionArgs 才能用
            // val count = contentResolver.update(uri, values, "book = ?", arrayOf(book))
            // ---------------------------------------------------------

            if (count > 0) {
                showToast("更新：$book，價格：$price")
                cleanEditText()
                refreshList()
            } else {
                showToast("更新失敗")
            }
        }

        btnDelete.setOnClickListener {
            val book = edBook.text.toString().trim()

            if (book.isEmpty()) {
                showToast("書名請勿留空")
                return@setOnClickListener
            }

            // 方案A：相容你原本 Provider（selection 直接塞書名）
            val count = contentResolver.delete(uri, book, null)

            // 方案B：標準寫法（需 Provider 支援 selectionArgs）
            // val count = contentResolver.delete(uri, "book = ?", arrayOf(book))

            if (count > 0) {
                showToast("刪除：$book")
                cleanEditText()
                refreshList()
            } else {
                showToast("刪除失敗")
            }
        }

        btnQuery.setOnClickListener {
            val book = edBook.text.toString().trim()
            refreshList(book.ifEmpty { null })
        }
    }

    /**
     * bookFilter = null：查全部
     * bookFilter != null：查指定書名
     */
    private fun refreshList(bookFilter: String? = null) {
        items.clear()

        // 方案A：相容你原本 Provider（selection 直接塞書名）
        val c = contentResolver.query(uri, null, bookFilter, null, null)

        // 方案B：標準寫法（需 Provider 支援 selectionArgs；query 也要跟著改）
        // val c = if (bookFilter == null)
        //     contentResolver.query(uri, null, null, null, null)
        // else
        //     contentResolver.query(uri, null, "book = ?", arrayOf(bookFilter), null)

        c?.use { cursor ->
            showToast("共有 ${cursor.count} 筆資料")
            while (cursor.moveToNext()) {
                val book = cursor.getString(0)
                val price = cursor.getInt(1)
                items.add("書名：$book    價格：$price")
            }
        } ?: run {
            showToast("查詢失敗：Cursor 為 null")
        }

        adapter.notifyDataSetChanged()
    }

    private fun showToast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    private fun cleanEditText() {
        edBook.setText("")
        edPrice.setText("")
    }
}
