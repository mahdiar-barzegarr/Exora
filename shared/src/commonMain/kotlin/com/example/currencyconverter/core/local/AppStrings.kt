package com.example.currencyconverter.core.local

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

object AppLanguage {
    var isFa by mutableStateOf(false)
}

fun tr(en: String, fa: String) = if (AppLanguage.isFa) fa else en

@Composable
fun AppEnvironment(content: @Composable () -> Unit) {
    val direction = if (AppLanguage.isFa) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
}

object S {
    val appName get() = tr("Exora", "اکسورا")
    val lightTheme get() = tr("Light theme", "تم روشن")
    val darkTheme get() = tr("Dark theme", "تم تیره")
    val search get() = tr("Search", "جستجو")
    val closeSearch get() = tr("Close search", "بستن جستجو")
    val searchHint get() = tr("Search currency by name or code...", "جستجوی ارز با نام یا کد...")
    val clear get() = tr("Clear", "پاک کردن")
    val emptyRatesTitle get() = tr("No rates", "نرخی موجود نیست")
    val emptyRatesMessage get() = tr("Nothing to show yet", "هنوز چیزی برای نمایش نیست")
    val noResultsTitle get() = tr("No results", "نتیجه‌ای پیدا نشد")
    val noResultsMessage get() = tr("Try another name or code", "نام یا کد دیگری را امتحان کنید")
    val refreshFailed get() = tr("Couldn't refresh. Showing older rates.", "به‌روزرسانی انجام نشد. نرخ‌های قبلی نمایش داده می‌شوند.")
    val pinned get() = tr("Pinned", "پین‌شده‌ها")
    val holdToUnpin get() = tr("Hold to unpin", "برای حذف پین نگه دارید")
    val market get() = tr("Market", "بازار")
    val showMore get() = tr("Show more", "نمایش بیشتر")
    val showLess get() = tr("Show less", "نمایش کمتر")
    val back get() = tr("Back", "بازگشت")
    val pin get() = tr("Pin", "پین کردن")
    val unpin get() = tr("Unpin", "حذف پین")
    val currentPrice get() = tr("Current price", "قیمت فعلی")
    val noChart get() = tr("No chart available for this item", "نموداری برای این مورد موجود نیست")
    val lowest get() = tr("Lowest", "کمترین")
    val highest get() = tr("Highest", "بیشترین")
    val average get() = tr("Average", "میانگین")
    val difference get() = tr("Difference", "اختلاف")
    val chartDaily get() = tr("Chart shows daily averages", "نمودار میانگین روزانه را نشان می‌دهد")
    fun toman(value: String) = tr("$value Toman", "$value تومان")
    fun updated(time: String) = tr("Updated $time UTC", "به‌روزرسانی: $time UTC")
}