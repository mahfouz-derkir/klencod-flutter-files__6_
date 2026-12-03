package com.rsvx7.wifiaudit.data

import kotlin.math.max
import kotlin.math.min

/**
 * يولّد مرشّحي مفاتيح انطلاقاً من SSID و BSSID فقط، دون أي اتصال بالشبكة.
 * كل قاعدة تحمل وزن أساس تُعدَّل حسب درجة تطابقها مع بصمة الشبكة.
 */
object KeyRepository {

    private data class Rule(val template: (String, String) -> String, val label: String, val base: Int)

    private val vendors = mapOf(
        "tp-link" to listOf("TP-Link", "TPLink", "tplink"),
        "tplink" to listOf("TP-Link", "TPLink", "tplink"),
        "zte" to listOf("ZTE", "zte"),
        "huawei" to listOf("Huawei", "HUAWEI", "huawei"),
        "dlink" to listOf("D-Link", "dlink", "DLINK"),
        "d-link" to listOf("D-Link", "dlink"),
        "orange" to listOf("Orange", "orange"),
        "vodafone" to listOf("Vodafone", "vodafone"),
        "ooredoo" to listOf("Ooredoo", "ooredoo"),
        "tunisie" to listOf("Tunisie", "tunisie"),
        "netgear" to listOf("NETGEAR", "netgear"),
        "asus" to listOf("ASUS", "asus"),
        "linksys" to listOf("Linksys", "linksys"),
        "xiaomi" to listOf("Xiaomi", "xiaomi", "Mi"),
        "mikrotik" to listOf("MikroTik", "mikrotik"),
        "ubiquiti" to listOf("Ubiquiti", "ubiquiti", "UniFi")
    )

    private val defaults = listOf(
        "admin" to 78, "password" to 74, "12345678" to 72, "1234567890" to 66,
        "00000000" to 62, "88888888" to 60, "adminadmin" to 64, "root" to 58,
        "default" to 56, "guest" to 50, "wifi" to 54, "internet" to 48
    )

    private val suffixes = listOf("", "1", "12", "123", "1234", "2024", "2025", "2026", "@123", "!")

    fun generate(ssid: String, bssid: String): List<KeyCandidate> {
        val cleanSsid = ssid.trim()
        val ssidLower = cleanSsid.lowercase()
        val ssidCompact = cleanSsid.filter { !it.isWhitespace() }
        val bssidTail = bssid.filter { it.isLetterOrDigit() }.takeLast(6).uppercase()

        val out = LinkedHashMap<String, KeyCandidate>()

        fun add(value: String, label: String, score: Int) {
            val v = value.trim()
            if (v.length < 4 || v.length > 63) return
            val existing = out[v]
            if (existing == null || existing.score < score) {
                out[v] = KeyCandidate(v, label, score.coerceIn(1, 99))
            }
        }

        // 1) قيم افتراضية عامة، تُرفع عند تطابق مزوّد معروف
        val vendorHit = vendors.entries.firstOrNull { (key, _) -> ssidLower.contains(key) }
        val vendorBoost = if (vendorHit != null) 14 else 0

        defaults.forEach { (value, score) ->
            add(value, "افتراضي شائع", score + vendorBoost)
        }

        // 2) مشتقات اسم الشبكة نفسها
        if (cleanSsid.isNotEmpty()) {
            add(cleanSsid, "SSID كما هو", 70)
            add(ssidCompact, "SSID بلا مسافات", 66)
            add(ssidCompact.lowercase(), "SSID بأحرف صغيرة", 60)
            suffixes.forEachIndexed { index, suffix ->
                add(ssidCompact + suffix, "SSID + لاحقة", max(40, 64 - index * 3))
            }
        }

        // 3) بادئات المزوّد إن تطابق
        if (vendorHit != null) {
            vendorHit.value.forEach { prefix ->
                add(prefix, "بادئة المزوّد", 68)
                suffixes.forEachIndexed { index, suffix ->
                    add(prefix + suffix, "بادئة المزوّد + لاحقة", max(36, 58 - index * 3))
                }
            }
        }

        // 4) بصمة العتاد: ذيل BSSID ونمطه
        if (bssidTail.length >= 4) {
            add(bssidTail, "ذيل BSSID", 52)
            add(bssidTail.lowercase(), "ذيل BSSID صغير", 48)
            add(bssidTail.takeLast(4), "آخر 4 من BSSID", 44)
        }

        // 5) سنوات مجاورة للتاريخ الحالي
        for (year in 2020..2026) {
            add("$year", "سنة", 40)
            add("$ssidCompact$year", "SSID + سنة", 46)
        }

        return out.values
            .sortedWith(compareByDescending<KeyCandidate> { it.score }.thenBy { it.value })
            .take(60)
    }

    fun confidenceLabel(score: Int): String = when {
        score >= 80 -> "مرتفعة"
        score >= 60 -> "متوسطة"
        score >= 40 -> "منخفضة"
        else -> "ضعيفة"
    }

    fun normalizeScore(raw: Int): Int = min(99, max(1, raw))
}
