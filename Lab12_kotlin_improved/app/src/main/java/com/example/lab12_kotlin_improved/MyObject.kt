package com.example.lab12_kotlin_improved

data class MyObject(
    val result: Result?
) {
    data class Result(
        val records: List<Record>?
    ) {
        data class Record(
            val SiteName: String?,
            val Status: String?
        ) {
            // 讓顯示時不會出現 null
            val safeSiteName: String get() = SiteName ?: "未知"
            val safeStatus: String get() = Status ?: "未知"
        }
    }
}
