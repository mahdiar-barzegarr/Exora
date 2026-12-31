package com.example.currencyconverter.domain.model

enum class Currency(
    val id: String,
    val label: String,
    val displayName: String,
    val symbol: String,
    val main: Boolean = false
) {
    USD("usd", "USD", "US Dollar", "$", true),
    USDT("usdt", "USDT", "Tether", "₮", true),
    EUR("eur", "EUR", "Euro", "€", true),
    GBP("gbp", "GBP", "British Pound", "£", true),
    AED("aed", "AED", "UAE Dirham", "د.إ", true),
    TRY("try", "TRY", "Turkish Lira", "₺", true),
    IQD("iqd", "IQD", "Iraqi Dinar", "ع.د", true),

    GOLD_18K("gold-18k", "18K Gold", "1 gram", "Au", true),
    GOLD_24K("gold-24k", "24K Gold", "1 gram", "Au", true),
    GOLD_MESGHAL("gold-mesghal", "Mesghal", "Melted gold", "Au", true),

    COIN_EMAMI("coin-emami", "Emami", "Gold coin", "◉", true),
    COIN_BAHAR("coin-bahar-azadi", "Bahar Azadi", "Gold coin", "◉", true),
    COIN_HALF("coin-half", "Half Coin", "Gold coin", "½", true),
    COIN_QUARTER("coin-quarter", "Quarter Coin", "Gold coin", "¼", true),
    COIN_GRAM("coin-gram", "Gram Coin", "Gold coin", "1g", true),

    SILVER("silver-999", "Silver 999", "1 gram", "Ag", true),

    CAD("cad", "CAD", "Canadian Dollar", "C$"),
    AUD("aud", "AUD", "Australian Dollar", "A$"),
    CHF("chf", "CHF", "Swiss Franc", "Fr"),
    JPY("jpy", "JPY", "Japanese Yen", "¥"),
    CNY("cny", "CNY", "Chinese Yuan", "¥"),
    SEK("sek", "SEK", "Swedish Krona", "kr"),
    NOK("nok", "NOK", "Norwegian Krone", "kr"),
    DKK("dkk", "DKK", "Danish Krone", "kr"),
    RUB("rub", "RUB", "Russian Rouble", "₽"),
    INR("inr", "INR", "Indian Rupee", "₹"),
    SAR("sar", "SAR", "Saudi Riyal", "﷼"),
    QAR("qar", "QAR", "Qatari Riyal", "﷼"),
    KWD("kwd", "KWD", "Kuwaiti Dinar", "د.ك"),
    OMR("omr", "OMR", "Omani Rial", "﷼"),
    AFN("afn", "AFN", "Afghan Afghani", "؋"),
    AZN("azn", "AZN", "Azerbaijani Manat", "₼"),
    AMD("amd", "AMD", "Armenian Dram", "֏"),
    GEL("gel", "GEL", "Georgian Lari", "₾"),
    MYR("myr", "MYR", "Malaysian Ringgit", "RM"),
    THB("thb", "THB", "Thai Baht", "฿"),

    IRR("irr", "IRR", "Iranian Rial", "﷼")
}