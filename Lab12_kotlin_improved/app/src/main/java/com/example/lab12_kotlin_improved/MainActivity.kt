package com.example.lab12_kotlin_improved

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import okhttp3.*
import java.io.IOException
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var btnQuery: Button

    // 共用 OkHttpClient / Gson：不要每次請求都 new（效能/資源更好）
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }
    private val gson: Gson by lazy { Gson() }

    private val url = "https://api.italkutalk.com/api/air"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnQuery = findViewById(R.id.btnQuery)

        btnQuery.setOnClickListener {
            setLoading(true)
            setRequest()
        }
    }

    private fun setLoading(isLoading: Boolean) {
        btnQuery.isEnabled = !isLoading
    }

    private fun setRequest() {
        val req = Request.Builder()
            .url(url)
            .get()
            .build()

        client.newCall(req).enqueue(object : Callback {

            override fun onResponse(call: Call, response: Response) {
                // use {}：確保 response/body 被關閉，避免資源 leak
                response.use { res ->
                    if (!res.isSuccessful) {
                        showErrorOnUi("查詢失敗：HTTP ${res.code}")
                        return
                    }

                    val json = res.body?.string()
                    if (json.isNullOrBlank()) {
                        showErrorOnUi("查詢失敗：回傳資料為空")
                        return
                    }

                    val myObject = try {
                        gson.fromJson(json, MyObject::class.java)
                    } catch (e: Exception) {
                        showErrorOnUi("解析失敗：${e.message}")
                        return
                    }

                    showDialog(myObject)
                }
            }

            override fun onFailure(call: Call, e: IOException) {
                showErrorOnUi("查詢失敗：${e.message}")
            }
        })
    }

    private fun showErrorOnUi(msg: String) {
        runOnUiThread {
            setLoading(false)
            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDialog(myObject: MyObject) {
        val records = myObject.result?.records.orEmpty()

        // 若 records 為空，顯示友善訊息
        val items = if (records.isEmpty()) {
            arrayOf("查無資料")
        } else {
            records.map { data ->
                "地區：${data.SiteName}，狀態：${data.Status}"
            }.toTypedArray()
        }

        runOnUiThread {
            setLoading(false)
            AlertDialog.Builder(this@MainActivity)
                .setTitle("臺北市空氣品質")
                .setItems(items, null)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
