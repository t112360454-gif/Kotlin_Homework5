package com.example.lab11_kotlin_improved

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val items = arrayListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var dbrw: SQLiteDatabase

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

        // 取得資料庫實體
        dbrw = MyDBHelper(this).writableDatabase

        // ListView Adapter
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        listView.adapter = adapter

        setListener()

        // 一進來先顯示全部
        refreshList()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbrw.close()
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

            try {
                val values = ContentValues().apply {
                    put("book", book)
                    put("price", price)
                }

                val rowId = dbrw.insert("myTable", null, values)
                if (rowId == -1L) {
                    showToast("新增失敗：可能書名重複")
                } else {
                    showToast("新增：$book，價格：$price")
                    cleanEditText()
                    refreshList()
                }
            } catch (e: Exception) {
                showToast("新增失敗：${e.message}")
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

            try {
                val values = ContentValues().apply {
                    put("price", price)
                }

                val affected = dbrw.update(
                    "myTable",
                    values,
                    "book = ?",
                    arrayOf(book)
                )

                if (affected == 0) {
                    showToast("更新失敗：查無此書名")
                } else {
                    showToast("更新：$book，價格：$price")
                    cleanEditText()
                    refreshList()
                }
            } catch (e: Exception) {
                showToast("更新失敗：${e.message}")
            }
        }

        btnDelete.setOnClickListener {
            val book = edBook.text.toString().trim()

            if (book.isEmpty()) {
                showToast("書名請勿留空")
                return@setOnClickListener
            }

            try {
                val affected = dbrw.delete(
                    "myTable",
                    "book = ?",
                    arrayOf(book)
                )

                if (affected == 0) {
                    showToast("刪除失敗：查無此書名")
                } else {
                    showToast("刪除：$book")
                    cleanEditText()
                    refreshList()
                }
            } catch (e: Exception) {
                showToast("刪除失敗：${e.message}")
            }
        }

        btnQuery.setOnClickListener {
            val book = edBook.text.toString().trim()

            // 沒輸入 -> 查全部；有輸入 -> 查該書名
            refreshList(if (book.isEmpty()) null else book)
        }
    }

    /**
     * bookFilter = null：查全部
     * bookFilter != null：查指定書名
     */
    private fun refreshList(bookFilter: String? = null) {
        items.clear()

        val cursor = if (bookFilter == null) {
            dbrw.query(
                "myTable",
                arrayOf("book", "price"),
                null,
                null,
                null,
                null,
                "book ASC"
            )
        } else {
            dbrw.query(
                "myTable",
                arrayOf("book", "price"),
                "book = ?",
                arrayOf(bookFilter),
                null,
                null,
                "book ASC"
            )
        }

        cursor.use { c ->
            showToast("共有 ${c.count} 筆資料")
            while (c.moveToNext()) {
                val book = c.getString(c.getColumnIndexOrThrow("book"))
                val price = c.getInt(c.getColumnIndexOrThrow("price"))
                items.add("書名：$book    價格：$price")
            }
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
