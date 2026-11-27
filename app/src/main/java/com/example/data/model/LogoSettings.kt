package com.example.data.model

enum class LogoStyle(val arabicTitle: String, val arabicSubtitle: String) {
    LUXURY_GOLD("الختم الذهبي", "لمعان ذهبي فاخر على خلفية شفافة"),
    PURE_IVORY("الأبيض الكلاسيكي", "شعار ناصع وبسيط يناسب الخلفيات الداكنة"),
    ROYAL_BADGE("الشارة الملكية", "إطار زجاجي داكن بحواف ذهبية")
}

enum class LogoCorner(val arabicLabel: String) {
    TOP_RIGHT("أعلى اليمين"),
    TOP_LEFT("أعلى اليسار"),
    BOTTOM_RIGHT("أسفل اليمين"),
    BOTTOM_LEFT("أسفل اليسار")
}

data class LogoSettings(
    val autoMergeOnDownload: Boolean = true,
    val style: LogoStyle = LogoStyle.LUXURY_GOLD,
    val corner: LogoCorner = LogoCorner.TOP_RIGHT,
    val opacity: Float = 0.90f,
    val scale: Float = 0.24f,
    val showTagline: Boolean = true
)
