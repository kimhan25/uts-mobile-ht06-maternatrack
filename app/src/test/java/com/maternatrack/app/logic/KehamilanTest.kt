package com.maternatrack.app.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class KehamilanTest {

    private val hariIni = LocalDate.parse("2026-12-03")

    @Test
    fun usiaDihitungMundurDariHpl() {
        // HPL 112 hari lagi: sudah berjalan 168 hari = 24 minggu 0 hari
        val u = usiaKehamilan(hariIni.plusDays(112), hariIni)
        assertEquals(UsiaKehamilan(24, 0, 2), u)
        assertEquals("Minggu ke-24, trimester 2", labelUsia(u!!))
        assertEquals(0.6f, u.kemajuan, 0.001f)
    }

    @Test
    fun batasTrimester() {
        assertEquals(1, usiaKehamilan(hariIni.plusDays(HARI_KEHAMILAN - 13 * 7 - 6), hariIni)?.trimester)
        assertEquals(2, usiaKehamilan(hariIni.plusDays(HARI_KEHAMILAN - 14 * 7), hariIni)?.trimester)
        assertEquals(2, usiaKehamilan(hariIni.plusDays(HARI_KEHAMILAN - 27 * 7 - 6), hariIni)?.trimester)
        assertEquals(3, usiaKehamilan(hariIni.plusDays(HARI_KEHAMILAN - 28 * 7), hariIni)?.trimester)
    }

    @Test
    fun hplTidakWajarDiabaikan() {
        assertNull(usiaKehamilan(hariIni.minusDays(1), hariIni))
        assertNull(usiaKehamilan(hariIni.plusDays(HARI_KEHAMILAN + 1), hariIni))
        assertEquals(UsiaKehamilan(40, 0, 3), usiaKehamilan(hariIni, hariIni))
    }

    @Test
    fun sisaHariMenujuHplUntukSapaanBeranda() {
        val u = usiaKehamilan(hariIni.plusDays(134), hariIni)!!
        assertEquals(134, u.sisaHari)
        assertEquals("134 hari menuju HPL", labelSisaHpl(u))
        assertEquals("Hari ini HPL Bunda", labelSisaHpl(usiaKehamilan(hariIni, hariIni)!!))
    }
}
