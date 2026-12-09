package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan.BUAH
import com.maternatrack.app.model.KelompokMakanan.HEWANI
import com.maternatrack.app.model.KelompokMakanan.NABATI
import com.maternatrack.app.model.KelompokMakanan.POKOK
import com.maternatrack.app.model.KelompokMakanan.SAYUR
import com.maternatrack.app.model.WaktuMakan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SusunRiwayatTest {

    private val des3 = LocalDate.parse("2026-12-03")
    private val des1 = LocalDate.parse("2026-12-01")
    private val nov29 = LocalDate.parse("2026-11-29")

    private var id = 0L
    private fun catat(t: LocalDate, w: WaktuMakan, cerita: String = "", lengkap: Boolean = false) = CatatanMakan(
        ++id, t, w,
        if (lengkap) mapOf(POKOK to 1, HEWANI to 1, NABATI to 1, SAYUR to 1, BUAH to 1) else mapOf(POKOK to 1),
        minumSuplemen = lengkap, cerita = cerita
    )

    private val data = listOf(
        catat(des3, WaktuMakan.SARAPAN, cerita = "Bubur ayam"),
        catat(des3, WaktuMakan.SIANG),
        catat(des1, WaktuMakan.MALAM, lengkap = true),
        catat(nov29, WaktuMakan.SIANG, cerita = "Sup ayam jagung")
    )
    private val harian = ringkasHarian(data, adaArahanSuplemen = true)

    @Test
    fun terbaruMengelompokkanPerBulanDariYangTerbaru() {
        val b = susunRiwayat(harian, FilterStatus.SEMUA, hanyaBercerita = false, urutan = Urutan.TERBARU)
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11)), b.map { it.bulan })
        assertEquals(listOf(des3, des1), b[0].hari.map { it.ringkasan.tanggal })
        assertEquals(3, b[0].jumlahCatatan)
    }

    @Test
    fun terlamaMembalikUrutanTanggalDanBulan() {
        val b = susunRiwayat(harian, FilterStatus.SEMUA, hanyaBercerita = false, urutan = Urutan.TERLAMA)
        assertEquals(listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 12)), b.map { it.bulan })
        assertEquals(listOf(des1, des3), b[1].hari.map { it.ringkasan.tanggal })
        // Dalam satu hari tetap Sarapan lalu Siang
        assertEquals(listOf(WaktuMakan.SARAPAN, WaktuMakan.SIANG), b[1].hari[1].tampil.map { it.waktu })
    }

    @Test
    fun adaCeritaHanyaMenampilkanCatatanBercerita() {
        val b = susunRiwayat(harian, FilterStatus.SEMUA, hanyaBercerita = true, urutan = Urutan.TERBARU)
        val semua = b.flatMap { it.hari }.flatMap { it.tampil }
        assertEquals(listOf("Bubur ayam", "Sup ayam jagung"), semua.map { it.cerita })
        // Hari 1 Des tanpa cerita hilang, tetapi persentase 3 Des tetap dihitung dari semua catatan
        assertTrue(b.flatMap { it.hari }.none { it.ringkasan.tanggal == des1 })
        assertEquals(2, b[0].hari[0].ringkasan.catatan.size)
    }

    @Test
    fun filterStatusDigabungDenganUrutan() {
        val b = susunRiwayat(harian, FilterStatus.LENGKAP, hanyaBercerita = false, urutan = Urutan.TERLAMA)
        assertEquals(listOf(des1), b.flatMap { it.hari }.map { it.ringkasan.tanggal })
    }
}
