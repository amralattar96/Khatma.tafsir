package com.omar.khatmatafsir.data

import java.time.DayOfWeek
import java.time.LocalDate

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

fun Int.ar(): String = toString().map { c -> if (c in '0'..'9') ARABIC_DIGITS[c - '0'] else c }.joinToString("")

fun hijriMonthName(m: Int) = when (m) { RAJAB -> "رجب"; SHABAN -> "شعبان"; else -> "" }

fun weekdayAr(d: DayOfWeek) = when (d) {
    DayOfWeek.SATURDAY -> "السبت"
    DayOfWeek.SUNDAY -> "الأحد"
    DayOfWeek.MONDAY -> "الاثنين"
    DayOfWeek.TUESDAY -> "الثلاثاء"
    DayOfWeek.WEDNESDAY -> "الأربعاء"
    DayOfWeek.THURSDAY -> "الخميس"
    DayOfWeek.FRIDAY -> "الجمعة"
}

private val GREG_MONTHS = arrayOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر",
)

fun gregorianAr(d: LocalDate) = "${d.dayOfMonth.ar()} ${GREG_MONTHS[d.monthValue - 1]} ${d.year.ar()}"

fun DayPlan.wirdText() = "من صفحة ${startPage.ar()} إلى صفحة ${endPage.ar()}"

fun DayPlan.pageCountText() = "${pageCount.ar()} صفحة"

fun DayPlan.juzText() = if (juzFrom == juzTo) "الجزء ${juzFrom.ar()}" else "الجزء ${juzFrom.ar()} – ${juzTo.ar()}"

fun AyahRef.text() = "سورة $surahName آية ${ayah.ar()}"

fun DayPlan.startAyahText() = "البداية: ${firstAyahOfPage(startPage).text()}"

fun DayPlan.endAyahText() = "النهاية: ${lastAyahOfPage(endPage).text()}"
