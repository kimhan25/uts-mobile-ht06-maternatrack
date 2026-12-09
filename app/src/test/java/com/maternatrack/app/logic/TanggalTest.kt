package com.maternatrack.app.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

class TanggalTest {

    @Test
    fun rentangSatuBulan() {
        assertEquals("21 – 27 Okt 2026", formatRentang(LocalDate.parse("2026-10-21"), LocalDate.parse("2026-10-27")))
    }

    @Test
    fun rentangBedaBulan() {
        assertEquals("28 Sep – 4 Okt 2026", formatRentang(LocalDate.parse("2026-09-28"), LocalDate.parse("2026-10-04")))
    }

    @Test
    fun rentangBedaTahun() {
        assertEquals(
            "29 Des 2025 – 4 Jan 2026",
            formatRentang(LocalDate.parse("2025-12-29"), LocalDate.parse("2026-01-04"))
        )
    }

    @Test
    fun labelMingguMundur() {
        assertEquals("Minggu ini", labelMinggu(0))
        assertEquals("2 minggu lalu", labelMinggu(2))
    }

    @Test
    fun waktuSimpan() {
        val millis = LocalDateTime.parse("2026-10-27T07:05").toInstant(ZoneOffset.UTC).toEpochMilli()
        assertEquals("27 Okt 2026, 07.05", formatWaktuSimpan(millis, ZoneOffset.UTC))
    }

    @Test
    fun bulanPanjang() {
        assertEquals("Desember 2026", formatBulanPanjang(java.time.YearMonth.of(2026, 12)))
        assertEquals("Januari 2027", formatBulanPanjang(java.time.YearMonth.of(2027, 1)))
    }
}
