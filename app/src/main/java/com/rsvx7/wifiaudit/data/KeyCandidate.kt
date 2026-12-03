package com.rsvx7.wifiaudit.data

/**
 * مرشّح مفتاح واحد مع مصدره ودرجة ثقته (0..100).
 * value لا يُسجَّل في اللوج ولا يُرسل لأي خادم.
 */
data class KeyCandidate(
    val value: String,
    val sourceLabel: String,
    val score: Int
) {
    init {
        require(value.isNotBlank()) { "value must not be blank" }
    }
}
