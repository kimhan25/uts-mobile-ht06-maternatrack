package com.maternatrack.app.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class KenalanTest {

    private val hariIni = LocalDate.parse("2026-12-10")

    @Test
    fun namaPanggilanDariKataPertamaAkunGoogle() {
        assertEquals("Siti", namaPanggilanDari("Siti Aminah"))
        assertEquals("Siti", namaPanggilanDari("  Siti   Aminah "))
        // Dipotong sesuai batas 12 huruf agar sapaan Beranda tetap satu baris
        assertEquals("Kusumawardha", namaPanggilanDari("Kusumawardhani Putri"))
        assertEquals("", namaPanggilanDari(null))
        assertEquals("", namaPanggilanDari("   "))
    }

    @Test
    fun hplDihitungDariUsiaMinggu() {
        // 24 minggu = 168 hari berjalan, sisa 112 hari menuju HPL
        val hpl = hplDariMinggu(24, hariIni)
        assertEquals(hariIni.plusDays(112), hpl)
        // Kebalikan dari usiaKehamilan: HPL itu kembali menjadi tepat 24 minggu 0 hari
        assertEquals(UsiaKehamilan(24, 0, 2), usiaKehamilan(hpl, hariIni))
    }

    @Test
    fun usiaMingguDibatasiSatuSampaiEmpatPuluh() {
        assertEquals(hplDariMinggu(1, hariIni), hplDariMinggu(0, hariIni))
        assertEquals(hariIni, hplDariMinggu(40, hariIni))
        assertEquals(hariIni, hplDariMinggu(45, hariIni))
    }
}
