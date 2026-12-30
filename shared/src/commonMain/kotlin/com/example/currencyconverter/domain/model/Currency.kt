package com.example.currencyconverter.domain.model

enum class Currency(
    val id: String,
    val label: String,
    val displayName: String,
    val isPopular: Boolean = false,
    val hasHistory: Boolean = true
) {
    USD("usd", "USD", "US Dollar", true),
    USDT("usdt", "USDT", "Tether", true),
    EUR("eur", "EUR", "Euro", true),
    GBP("gbp", "GBP", "British Pound", true),
    AED("aed", "AED", "UAE Dirham", true),
    TRY("try", "TRY", "Turkish Lira", true),
    IQD("iqd", "IQD", "Iraqi Dinar", true),

    GOLD_18K("gold-18k", "18K", "18K Gold (gram)", true),
    GOLD_24K("gold-24k", "24K", "24K Gold (gram)", true),
    GOLD_MESGHAL("gold-mesghal", "MESGHAL", "Gold Mesghal", true),

    COIN_EMAMI("coin-emami", "EMAMI", "Emami Coin", true),
    COIN_BAHAR("coin-bahar-azadi", "BAHAR", "Bahar Azadi Coin", true),
    COIN_HALF("coin-half", "HALF", "Half Coin", true),
    COIN_QUARTER("coin-quarter", "QUARTER", "Quarter Coin", true),
    COIN_GRAM("coin-gram", "GRAM", "Gram Coin", true),

    SILVER("silver-999", "SILVER", "Silver 999 (gram)", true, hasHistory = false),

    // با Show More دیده می‌شوند
    CAD("cad", "CAD", "Canadian Dollar"),
    AUD("aud", "AUD", "Australian Dollar"),
    CHF("chf", "CHF", "Swiss Franc"),
    CNY("cny", "CNY", "Chinese Yuan"),
    JPY("jpy", "JPY", "Japanese Yen"),
    SEK("sek", "SEK", "Swedish Krona"),
    NOK("nok", "NOK", "Norwegian Krone"),
    DKK("dkk", "DKK", "Danish Krone"),
    KWD("kwd", "KWD", "Kuwaiti Dinar"),
    SAR("sar", "SAR", "Saudi Riyal"),
    QAR("qar", "QAR", "Qatari Riyal"),
    OMR("omr", "OMR", "Omani Rial"),
    RUB("rub", "RUB", "Russian Rouble"),
    AFN("afn", "AFN", "Afghan Afghani"),
    AMD("amd", "AMD", "Armenian Dram"),
    AZN("azn", "AZN", "Azerbaijani Manat"),
    GEL("gel", "GEL", "Georgian Lari");

    companion object {
        fun fromId(value: String): Currency? = entries.firstOrNull {
            it.id.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
        }
    }
}