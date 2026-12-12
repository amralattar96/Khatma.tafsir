package com.omar.khatmatafsir.data

import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

const val TOTAL_PAGES = 604
const val RAJAB = 7
const val SHABAN = 8

/** First Madinah-Mushaf page of each juz (index 0 = juz 1). */
val JUZ_START_PAGES = intArrayOf(
    1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
    201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
    402, 422, 442, 462, 482, 502, 522, 542, 562, 582,
)

data class DayPlan(
    val index: Int,
    val hijri: HijrahDate,
    val gregorian: LocalDate,
    val hijriMonth: Int,
    val hijriDay: Int,
    val hijriYear: Int,
    val startPage: Int,
    val endPage: Int,
    val juzFrom: Int,
    val juzTo: Int,
) {
    val pageCount get() = endPage - startPage + 1
    /** Stable storage key, e.g. "1448-07-03". */
    val key get() = "%04d-%02d-%02d".format(hijriYear, hijriMonth, hijriDay)
}

data class Schedule(val hijriYear: Int, val rajabDays: Int, val shabanDays: Int, val days: List<DayPlan>)

fun juzOfPage(page: Int): Int {
    var juz = 1
    for (i in JUZ_START_PAGES.indices) if (page >= JUZ_START_PAGES[i]) juz = i + 1
    return juz
}

/** Rajab + Sha'ban of the current Hijri year, or of next year if this year's period is over. */
fun buildSchedule(today: LocalDate = LocalDate.now()): Schedule {
    val chrono = HijrahChronology.INSTANCE
    var year = HijrahDate.from(today).get(ChronoField.YEAR)
    val lastOfShaban = { y: Int ->
        val s = chrono.date(y, SHABAN, 1)
        LocalDate.from(s.plus((s.lengthOfMonth() - 1).toLong(), ChronoUnit.DAYS))
    }
    if (today.isAfter(lastOfShaban(year))) year += 1
    return buildScheduleForYear(year)
}

fun buildScheduleForYear(year: Int): Schedule {
    val chrono = HijrahChronology.INSTANCE
    val rajab1 = chrono.date(year, RAJAB, 1)
    val rajabLen = rajab1.lengthOfMonth()
    val shabanLen = chrono.date(year, SHABAN, 1).lengthOfMonth()
    val n = rajabLen + shabanLen
    val days = (0 until n).map { i ->
        val h = rajab1.plus(i.toLong(), ChronoUnit.DAYS)
        val start = (i * TOTAL_PAGES) / n + 1
        val end = ((i + 1) * TOTAL_PAGES) / n
        DayPlan(
            index = i,
            hijri = h,
            gregorian = LocalDate.from(h),
            hijriMonth = h.get(ChronoField.MONTH_OF_YEAR),
            hijriDay = h.get(ChronoField.DAY_OF_MONTH),
            hijriYear = h.get(ChronoField.YEAR),
            startPage = start,
            endPage = end,
            juzFrom = juzOfPage(start),
            juzTo = juzOfPage(end),
        )
    }
    return Schedule(year, rajabLen, shabanLen, days)
}
