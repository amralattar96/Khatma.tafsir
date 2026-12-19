package com.omar.khatmatafsir

import com.omar.khatmatafsir.data.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class ScheduleTest {
    private val s = buildScheduleForYear(1448)

    @Test fun dayCountMatchesRealMonthLengths() {
        assertEquals(s.rajabDays + s.shabanDays, s.days.size)
        assertEquals(60, s.days.size) // 1448: Rajab 30 + Sha'ban 30
        assertEquals(LocalDate.of(2026, 12, 10), s.days.first().gregorian)
        assertEquals(LocalDate.of(2027, 2, 7), s.days.last().gregorian)
    }

    @Test fun pagesContiguousAndBalanced() {
        assertEquals(1, s.days.first().startPage)
        assertEquals(604, s.days.last().endPage)
        s.days.zipWithNext { a, b -> assertEquals(a.endPage + 1, b.startPage) }
        val counts = s.days.map { it.pageCount }.toSet()
        assertTrue(counts.all { it == 10 || it == 11 })
    }

    @Test fun juzLabels() {
        val d = s.days.first { 22 in it.startPage..it.endPage }
        assertTrue(d.juzFrom <= 2 && d.juzTo >= 2)
        s.days.filter { it.juzFrom != it.juzTo }.forEach { assertTrue(it.juzText().contains("–")) }
    }

    @Test fun nextYearAfterShaban() {
        assertEquals(1449, buildSchedule(LocalDate.of(2027, 2, 8)).hijriYear)
        assertEquals(1448, buildSchedule(LocalDate.of(2026, 12, 12)).hijriYear)
    }

    @Test fun works29DayMonths() {
        for (y in 1440..1460) {
            val sc = buildScheduleForYear(y)
            assertTrue(sc.days.size in 58..60)
            assertEquals(604, sc.days.last().endPage)
        }
    }

    @Test fun pageAyahBoundaries() {
        assertEquals(AyahRef(1, 1), firstAyahOfPage(1))
        assertEquals(AyahRef(1, 7), lastAyahOfPage(1))
        assertEquals(AyahRef(2, 1), firstAyahOfPage(2))
        assertEquals(AyahRef(2, 142), firstAyahOfPage(22)) // juz 2 starts at Al-Baqarah 142
        assertEquals(AyahRef(114, 6), lastAyahOfPage(604))
        assertEquals("البقرة", firstAyahOfPage(2).surahName)
        for (p in 1 until 604) {
            val end = lastAyahOfPage(p); val next = firstAyahOfPage(p + 1)
            assertTrue(next == AyahRef(end.surah, end.ayah + 1) || (next.surah == end.surah + 1 && next.ayah == 1))
        }
    }
}
