# WiFi Audit

تطبيق أندرويد صغير يولّد قائمة مرشّحي مفاتيح Wi-Fi اعتماداً على SSID و BSSID فقط، دون اتصال بأي خادم.

## البنية

- `data/KeyCandidate.kt` — نموذج العنصر (قيمة، مصدر، درجة ثقة).
- `data/KeyRepository.kt` — محرّك التوليد: قيم افتراضية، بادئات مزوّدين، مشتقات SSID، ذيل BSSID، سنوات.
- `ui/MainActivity.kt` — إدخال SSID/BSSID مع تعبئة تلقائية من الشبكة الحالية.
- `ui/KeyAdapter.kt` — عرض النتائج مع نسخ بلمسة واحدة.

## البناء

يلزم JDK 17 و Android SDK 34.

