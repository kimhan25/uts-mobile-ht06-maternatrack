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
        val b = susunRiwayat(harian, FilterStatus.SEMUA, urutan = Urutan.TERBARU)
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11)), b.map { it.bulan })
        assertEquals(listOf(des3, des1), b[0].hari.map { it.ringkasan.tanggal })
        assertEquals(3, b[0].jumlahCatatan)
    }

    @Test
    fun terlamaMembalikUrutanTanggalDanBulan() {
        val b = susunRiwayat(harian, FilterStatus.SEMUA, urutan = Urutan.TERLAMA)
        assertEquals(listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 12)), b.map { it.bulan })
        assertEquals(listOf(des1, des3), b[1].hari.map { it.ringkasan.tanggal })
        // Dalam satu hari tetap Sarapan lalu Siang
        assertEquals(listOf(WaktuMakan.SARAPAN, WaktuMakan.SIANG), b[1].hari[1].catatan.map { it.waktu })
    }

    @Test
    fun filterStatusDigabungDenganUrutan() {
        val b = susunRiwayat(harian, FilterStatus.LENGKAP, urutan = Urutan.TERLAMA)
        assertEquals(listOf(des1), b.flatMap { it.hari }.map { it.ringkasan.tanggal })
    }

    @Test
    fun ceritaHanyaBerisiCatatanBerceritaDariYangTerbaru() {
        val b = susunCerita(data, kataCari = "", urutan = Urutan.TERBARU)
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11)), b.map { it.bulan })
        assertEquals(listOf("Bubur ayam", "Sup ayam jagung"), b.flatMap { it.catatan }.map { it.cerita })
    }

    @Test
    fun pencarianCeritaTidakMembedakanHurufBesarDanMengabaikanSpasi() {
        val b = susunCerita(data, kataCari = "  SUP ", urutan = Urutan.TERBARU)
        assertEquals(listOf("Sup ayam jagung"), b.flatMap { it.catatan }.map { it.cerita })
        // Kata yang ada di dua cerita mengembalikan keduanya
        assertEquals(2, susunCerita(data, kataCari = "ayam", urutan = Urutan.TERBARU).sumOf { it.catatan.size })
        assertTrue(susunCerita(data, kataCari = "tempe", urutan = Urutan.TERBARU).isEmpty())
    }

    @Test
    fun ceritaTerlamaMembalikTanggalTetapiWaktuMakanTetapUrut() {
        val sehari = listOf(
            catat(des3, WaktuMakan.MALAM, cerita = "Malam"),
            catat(des3, WaktuMakan.SARAPAN, cerita = "Pagi"),
            catat(des1, WaktuMakan.SIANG, cerita = "Siang tanggal 1")
        )
        val terbaru = susunCerita(sehari, "", Urutan.TERBARU).flatMap { it.catatan }.map { it.cerita }
        val terlama = susunCerita(sehari, "", Urutan.TERLAMA).flatMap { it.catatan }.map { it.cerita }
        assertEquals(listOf("Pagi", "Malam", "Siang tanggal 1"), terbaru)
        assertEquals(listOf("Siang tanggal 1", "Pagi", "Malam"), terlama)
    }

    @Test
    fun tandaiKataMenandaiSemuaKemunculan() {
        val hasil = com.maternatrack.app.ui.components.tandaiKata("Tempe dan tempe", "tempe")
        assertEquals(listOf(0 to 5, 10 to 15), hasil.spanStyles.map { it.start to it.end })
        assertTrue(com.maternatrack.app.ui.components.tandaiKata("Tempe", " ").spanStyles.isEmpty())
    }
}
