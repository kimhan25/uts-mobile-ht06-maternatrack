package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.model.KelompokMakanan.BUAH
import com.maternatrack.app.model.KelompokMakanan.HEWANI
import com.maternatrack.app.model.KelompokMakanan.NABATI
import com.maternatrack.app.model.KelompokMakanan.POKOK
import com.maternatrack.app.model.KelompokMakanan.SAYUR
import com.maternatrack.app.model.KomponenGizi
import com.maternatrack.app.model.StatusHarian
import com.maternatrack.app.model.WaktuMakan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class RekapTest {

    private val hariIni = LocalDate.parse("2026-10-27")

    private fun catat(
        mundur: Long,
        waktu: WaktuMakan,
        vararg kelompok: KelompokMakanan,
        suplemen: Boolean = false
    ) = CatatanMakan(0, hariIni.minusDays(mundur), waktu, kelompok.associateWith { 1 }, suplemen, "")

    private val lengkap = listOf(
        catat(0, WaktuMakan.SARAPAN, POKOK, HEWANI, BUAH, suplemen = true),
        catat(0, WaktuMakan.SIANG, NABATI, SAYUR)
    )

    @Test
    fun rekapDatabaseKosong() {
        val r = rekapCatatan(emptyList(), adaArahanSuplemen = true, akhir = hariIni)
        assertEquals(0, r.jumlahCatatan)
        assertEquals(0, r.komponenTarget)
        assertEquals(0, r.persentase)
        assertNull(r.terlewat)
    }

    @Test
    fun rekapMenjumlahkanKomponenPerHari() {
        // Hari ini lengkap 6/6, kemarin hanya pokok 1/6
        val catatan = lengkap + catat(1, WaktuMakan.SARAPAN, POKOK)
        val r = rekapCatatan(catatan, adaArahanSuplemen = true, akhir = hariIni)
        assertEquals(3, r.jumlahCatatan)
        assertEquals(2, r.jumlahHari)
        assertEquals(7, r.komponenTercatat)
        assertEquals(12, r.komponenTarget)
        assertEquals(58, r.persentase)
        assertEquals(1, r.hariLengkap)
    }

    @Test
    fun rekapHanyaTujuhHariTerakhirDanMembentukGrid() {
        // Catatan 7 hari lalu sudah di luar rentang (rentang = hari ini dan 6 hari sebelumnya)
        val catatan = lengkap + catat(2, WaktuMakan.SIANG, POKOK, SAYUR) + catat(7, WaktuMakan.SIANG, BUAH)
        val r = rekapCatatan(catatan, adaArahanSuplemen = true, akhir = hariIni)
        assertEquals(3, r.jumlahCatatan)
        assertEquals(hariIni.minusDays(6), r.tanggal.first())
        assertEquals(hariIni, r.tanggal.last())
        val sayur = r.perKomponen.first { it.komponen == KomponenGizi.SAYUR }
        // Indeks 4 = 2 hari lalu, indeks 6 = hari ini, hari tanpa catatan bernilai null
        assertEquals(listOf(null, null, null, null, true, null, true), sayur.perHari)
        val buah = r.perKomponen.first { it.komponen == KomponenGizi.BUAH }
        assertEquals(false, buah.perHari[4])
        assertEquals(1, buah.jumlahTercatat)
    }

    @Test
    fun gridTanpaSuplemenJikaTanpaArahan() {
        val r = rekapCatatan(lengkap, adaArahanSuplemen = false, akhir = hariIni)
        assertEquals(5, r.perKomponen.size)
        assertTrue(r.perKomponen.none { it.komponen == KomponenGizi.SUPLEMEN })
    }

    @Test
    fun tanpaArahanSuplemenTargetLimaPerHari() {
        val r = rekapCatatan(listOf(catat(0, WaktuMakan.SARAPAN, POKOK, SAYUR)), adaArahanSuplemen = false, akhir = hariIni)
        assertEquals(5, r.komponenTarget)
        assertEquals(40, r.persentase)
    }

    @Test
    fun komponenPalingSeringTerlewat() {
        // Buah tidak pernah ada di 3 hari; komponen lain sempat tercatat
        val catatan = listOf(
            catat(0, WaktuMakan.SARAPAN, POKOK, HEWANI, NABATI, SAYUR, suplemen = true),
            catat(1, WaktuMakan.SARAPAN, POKOK, SAYUR),
            catat(2, WaktuMakan.SARAPAN, HEWANI)
        )
        val t = rekapCatatan(catatan, adaArahanSuplemen = true, akhir = hariIni).terlewat
        assertEquals(KomponenGizi.BUAH, t?.komponen)
        assertEquals(3, t?.jumlahHari)
        assertEquals(3, t?.dariHari)
    }

    @Test
    fun semuaLengkapTidakAdaYangTerlewat() {
        assertNull(rekapCatatan(lengkap, adaArahanSuplemen = true, akhir = hariIni).terlewat)
    }

    @Test
    fun suplemenTidakDihitungJikaTanpaArahan() {
        val catatan = listOf(catat(0, WaktuMakan.SARAPAN, POKOK, HEWANI, NABATI, SAYUR, BUAH))
        assertNull(rekapCatatan(catatan, adaArahanSuplemen = false, akhir = hariIni).terlewat)
        assertEquals(KomponenGizi.SUPLEMEN, rekapCatatan(catatan, adaArahanSuplemen = true, akhir = hariIni).terlewat?.komponen)
    }

    @Test
    fun rekapMingguanTujuhHari() {
        val catatan = lengkap + catat(2, WaktuMakan.MALAM, POKOK, SAYUR, NABATI) + catat(9, WaktuMakan.SIANG, POKOK)
        val m = rekapMingguan(hariIni, catatan, adaArahanSuplemen = true)
        assertEquals(hariIni.minusDays(6), m.awal)
        assertEquals(7, m.hari.size)
        assertEquals(100, m.hari.last().persen)
        assertEquals(50, m.hari[4].persen)
        assertNull(m.hari.first().persen)
        // Catatan 9 hari lalu berada di luar minggu ini
        assertEquals(2, m.hariTercatat)
        assertEquals(1, m.hariLengkap)
        assertEquals(75, m.rataRata)
    }

    @Test
    fun pesanMingguanMenyebutTerbanyakDanTersedikit() {
        val catatan = listOf(
            catat(0, WaktuMakan.SARAPAN, POKOK, SAYUR, BUAH, HEWANI, NABATI, suplemen = true),
            catat(1, WaktuMakan.SARAPAN, POKOK, SAYUR, HEWANI, NABATI, suplemen = true)
        )
        val pesan = rekapMingguan(hariIni, catatan, adaArahanSuplemen = true).pesan
        assertEquals("Makanan pokok tercatat 2 hari minggu ini. Buah bisa ditambah lagi!", pesan)
    }

    @Test
    fun pesanSuplemenTidakMenyuruhMenambah() {
        val catatan = listOf(catat(0, WaktuMakan.SARAPAN, POKOK, SAYUR, BUAH, HEWANI, NABATI))
        val pesan = rekapMingguan(hariIni, catatan, adaArahanSuplemen = true).pesan
        assertTrue(pesan!!.endsWith("Jangan lupa suplemen sesuai arahan nakes."))
    }

    @Test
    fun mingguKosongTanpaPesan() {
        val m = rekapMingguan(hariIni, emptyList(), adaArahanSuplemen = true)
        assertNull(m.pesan)
        assertNull(m.rataRata)
        assertEquals(0, m.hariTercatat)
    }

    @Test
    fun akhirMingguMundur() {
        assertEquals(hariIni, akhirMinggu(hariIni, 0))
        assertEquals(hariIni.minusDays(14), akhirMinggu(hariIni, 2))
    }

    @Test
    fun filterStatusKelengkapan() {
        val harian = ringkasHarian(lengkap + catat(1, WaktuMakan.SARAPAN, POKOK), adaArahanSuplemen = true)
        assertEquals(2, harian.filter { FilterStatus.SEMUA.cocok(it) }.size)
        assertEquals(listOf(hariIni), harian.filter { FilterStatus.LENGKAP.cocok(it) }.map { it.tanggal })
        assertEquals(listOf(hariIni.minusDays(1)), harian.filter { FilterStatus.BELUM_LENGKAP.cocok(it) }.map { it.tanggal })
    }

    @Test
    fun dataSimulasiTigaBulanDanLolosValidasi() {
        val data = dataSimulasi(hariIni, zona = ZoneOffset.UTC)
        assertTrue(data.size > 200)
        assertEquals(hariIni.minusDays(HARI_SIMULASI - 1L), data.minOf { it.tanggal })
        assertTrue(data.all { it.tanggal <= hariIni })
        // Setiap baris lolos aturan yang sama dengan input pengguna (termasuk tidak ada waktu makan ganda)
        for (c in data) {
            val lainnya = data.filter { it !== c }
            val hasil = validasiCatatan(c.keFormInput(), lainnya, hariIni, tanggalAsli = c.tanggal)
            assertTrue("$c", hasil.valid)
            assertTrue(c.cerita.length <= CERITA_MAKS)
        }
    }

    @Test
    fun dataSimulasiBeragamDanTetap() {
        val data = dataSimulasi(hariIni, zona = ZoneOffset.UTC)
        val harian = ringkasHarian(data, adaArahanSuplemen = true)
        val lengkap = harian.count { it.status == StatusHarian.LENGKAP }
        // Ada hari lengkap dan ada yang belum, serta beberapa hari tidak dicatat sama sekali
        assertTrue(lengkap in 1 until harian.size)
        assertTrue(harian.size < HARI_SIMULASI)
        // Hari ini baru berisi sarapan
        assertEquals(listOf(WaktuMakan.SARAPAN), data.filter { it.tanggal == hariIni }.map { it.waktu })
        // Benih tetap: dua kali dibuat hasilnya sama persis
        assertEquals(data, dataSimulasi(hariIni, zona = ZoneOffset.UTC))
    }
}
