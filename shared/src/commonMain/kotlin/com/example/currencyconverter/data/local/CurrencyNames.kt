package com.example.currencyconverter.data.local

import com.example.currencyconverter.core.local.tr
import com.example.currencyconverter.domain.model.Currency

private class Name(
    val en: String,
    val fa: String,
    val unitEn: String? = null,
    val unitFa: String? = null
)

private val names = mapOf(
    "irr" to Name("Toman", "تومان"),
    "usd" to Name("US Dollar", "دلار آمریکا"),
    "usdt" to Name("Tether", "تتر"),
    "eur" to Name("Euro", "یورو"),
    "gbp" to Name("British Pound", "پوند انگلیس"),
    "aed" to Name("UAE Dirham", "درهم امارات"),
    "try" to Name("Turkish Lira", "لیر ترکیه"),
    "iqd" to Name("Iraqi Dinar", "دینار عراق"),
    "cad" to Name("Canadian Dollar", "دلار کانادا"),
    "aud" to Name("Australian Dollar", "دلار استرالیا"),
    "chf" to Name("Swiss Franc", "فرانک سوئیس"),
    "jpy" to Name("Japanese Yen", "ین ژاپن"),
    "cny" to Name("Chinese Yuan", "یوان چین"),
    "sar" to Name("Saudi Riyal", "ریال عربستان"),
    "qar" to Name("Qatari Riyal", "ریال قطر"),
    "kwd" to Name("Kuwaiti Dinar", "دینار کویت"),
    "omr" to Name("Omani Rial", "ریال عمان"),
    "bhd" to Name("Bahraini Dinar", "دینار بحرین"),
    "afn" to Name("Afghan Afghani", "افغانی افغانستان"),
    "rub" to Name("Russian Ruble", "روبل روسیه"),
    "inr" to Name("Indian Rupee", "روپیه هند"),
    "pkr" to Name("Pakistani Rupee", "روپیه پاکستان"),
    "sek" to Name("Swedish Krona", "کرون سوئد"),
    "nok" to Name("Norwegian Krone", "کرون نروژ"),
    "dkk" to Name("Danish Krone", "کرون دانمارک"),
    "nzd" to Name("New Zealand Dollar", "دلار نیوزیلند"),
    "sgd" to Name("Singapore Dollar", "دلار سنگاپور"),
    "hkd" to Name("Hong Kong Dollar", "دلار هنگ‌کنگ"),
    "myr" to Name("Malaysian Ringgit", "رینگیت مالزی"),
    "thb" to Name("Thai Baht", "بات تایلند"),
    "krw" to Name("South Korean Won", "وون کره جنوبی"),
    "azn" to Name("Azerbaijani Manat", "منات آذربایجان"),
    "amd" to Name("Armenian Dram", "درام ارمنستان"),
    "gel" to Name("Georgian Lari", "لاری گرجستان"),
    "syp" to Name("Syrian Pound", "لیر سوریه"),
    "btc" to Name("Bitcoin", "بیت‌کوین"),
    "eth" to Name("Ethereum", "اتریوم"),
    "gold-18k" to Name("18K Gold", "طلای ۱۸ عیار", "Price per gram", "قیمت هر گرم"),
    "gold-24k" to Name("24K Gold (pure)", "طلای ۲۴ عیار (خالص)", "Price per gram", "قیمت هر گرم"),
    "gold-mesghal" to Name("Gold Mithqal", "مثقال طلا", "Price per mithqal", "قیمت هر مثقال"),
    "coin-emami" to Name("Emami Gold Coin", "سکه امامی", "One full coin", "یک سکه تمام"),
    "coin-bahar-azadi" to Name("Bahar Azadi Coin", "سکه بهار آزادی", "One full coin", "یک سکه تمام"),
    "coin-half" to Name("Half Gold Coin", "نیم سکه", "One coin", "یک عدد"),
    "coin-quarter" to Name("Quarter Gold Coin", "ربع سکه", "One coin", "یک عدد"),
    "coin-gram" to Name("Gram Gold Coin", "سکه گرمی", "One coin", "یک عدد"),
    "xau" to Name("Global Gold", "طلای جهانی", "Price per troy ounce", "قیمت هر انس"),
    "xag" to Name("Global Silver", "نقره جهانی", "Price per troy ounce", "قیمت هر انس"),
    "silver-999" to Name("999 Silver", "نقره ۹۹۹", "Price per gram", "قیمت هر گرم"),
    "usd-bank-cash" to Name("Cash at bank exchange houses", "اسکناس در صرافی بانک‌ها"),
    "usd-exchange-centre" to Name("Exchange-centre transfer", "حوالهٔ مرکز مبادله"),
    "lbp" to Name("Lebanese pound", "پوند لبنان"),
    "idr" to Name("Indonesian rupiah", "روپیه اندونزی"),
    "kgs" to Name("Kyrgyz som", "سوم قرقیزستان"),
    "uzs" to Name("Uzbek som", "سوم ازبکستان"),
    "tjs" to Name("Tajik somoni", "سومونی تاجیکستان"),
    "tmt" to Name("Turkmen manat", "منات ترکمنستان"),
    "kzt" to Name("Kazakh tenge", "تنگه قزاقستان"),
    "brl" to Name("Brazilian real", "رئال برزیل"),
    "mxn" to Name("Mexican peso", "پزو مکزیک"),
    "zar" to Name("South African rand", "راند آفریقای جنوبی"),
    "uah" to Name("Ukrainian hryvnia", "گریونا اوکراین"),
    "xpt" to Name("Platinum, troy ounce", "انس پلاتین"),
    "xpd" to Name("Palladium, troy ounce", "انس پالادیوم"),
    "natural-gas" to Name("Natural gas, MMBtu", "گاز طبیعی"),
    "brent" to Name("Brent crude, barrel", "نفت برنت"),
    "brent-spot" to Name("Brent crude, physical (spot), barrel", "نفت برنت فیزیکی"),
    "opec-basket" to Name("OPEC basket, barrel", "سبد نفتی اوپک"),
    "wti" to Name("WTI crude, barrel", "نفت وست تگزاس"),
    "wti-spot" to Name("WTI crude, physical (spot), barrel", "نفت وست تگزاس فیزیکی"),
    "sol" to Name("Solana", "سولانا"),
    "xrp" to Name("XRP", "ریپل"),
    "dot" to Name("Polkadot", "پولکادات"),
    "paxg" to Name("PAX Gold", "پکس گلد"),
    "bnb" to Name("BNB", "BNB"),
    "doge" to Name("DOGE", "DOGE"),
    "ltc" to Name("LTC", "LTC"),
    "trx" to Name("TRX", "TRX"),
    "ada" to Name("ADA", "ADA"),
    "ton" to Name("TON", "TON"),
    "bch" to Name("BCH", "BCH"),
)

private val Currency.entry get() = names[id.toString().lowercase().replace('_', '-')]

/** Full, readable name. */
val Currency.title: String
    get() = entry?.let { tr(it.en, it.fa) } ?: displayName

/** Second line: the unit for gold and coins, otherwise the code. */
val Currency.subtitle: String
    get() = entry?.let { e -> e.unitEn?.let { tr(it, e.unitFa!!) } } ?: label

fun Currency.matches(query: String): Boolean {
    val e = entry
    return listOfNotNull(label, name, displayName, e?.en, e?.fa)
        .any { it.contains(query.trim(), ignoreCase = true) }
}