package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.RingkasanHarian
import java.time.YearMonth

/** Urutan daftar Riwayat. */
enum class Urutan(val label: String) {
    TERBARU("Terbaru"),
    TERLAMA("Terlama")
}

/** Dua cara melihat catatan di Riwayat: kartu per hari, atau jurnal semua cerita Bunda. */
enum class ModeRiwayat(val label: String) {
    HARI("Per hari"),
    CERITA("Cerita")
}

/** Satu kartu hari di Riwayat, dengan semua catatan hari itu. */
data class HariRiwayat(val ringkasan: RingkasanHarian) {
    val catatan: List<CatatanMakan> get() = ringkasan.catatan
}

/** Kelompok kartu hari dalam satu bulan. */
data class BulanRiwayat(val bulan: YearMonth, val hari: List<HariRiwayat>) {
    val jumlahCatatan: Int get() = hari.sumOf { it.catatan.size }
}

/** Cerita dalam satu bulan, satu kartu per catatan yang berisi cerita. */
data class BulanCerita(val bulan: YearMonth, val catatan: List<CatatanMakan>)

/**
 * Menyusun mode Per hari dari ringkasan harian:
 * 1. filter status kelengkapan per hari,
 * 2. urutkan tanggal sesuai [urutan] (dalam satu hari tetap Sarapan, Siang, Malam, Camilan),
 * 3. kelompokkan per bulan.
 */
fun susunRiwayat(
    harian: List<RingkasanHarian>,
    filter: FilterStatus,
    urutan: Urutan
): List<BulanRiwayat> {
    val hari = harian
        .filter { filter.cocok(it) }
        .map { HariRiwayat(it) }
        .let { daftar ->
            when (urutan) {
                Urutan.TERBARU -> daftar.sortedByDescending { it.ringkasan.tanggal }
                Urutan.TERLAMA -> daftar.sortedBy { it.ringkasan.tanggal }
            }
        }
    // groupBy menjaga urutan kemunculan, jadi urutan bulan mengikuti urutan tanggal
    return hari
        .groupBy { YearMonth.from(it.ringkasan.tanggal) }
        .map { (bulan, isi) -> BulanRiwayat(bulan, isi) }
}

/**
 * Menyusun mode Cerita: hanya catatan yang punya cerita, disaring oleh [kataCari]
 * (tanpa membedakan huruf besar-kecil, spasi di tepi diabaikan), diurutkan sesuai [urutan]
 * lalu dikelompokkan per bulan. Dalam satu hari tetap Sarapan, Siang, Malam, Camilan.
 */
fun susunCerita(catatan: List<CatatanMakan>, kataCari: String, urutan: Urutan): List<BulanCerita> {
    val kata = kataCari.trim()
    val perTanggal = compareBy<CatatanMakan> { it.tanggal }
    val urut = when (urutan) {
        Urutan.TERBARU -> perTanggal.reversed()
        Urutan.TERLAMA -> perTanggal
    }.thenBy { it.waktu.ordinal }
    return catatan
        .filter { it.cerita.isNotBlank() && (kata.isEmpty() || it.cerita.contains(kata, ignoreCase = true)) }
        .sortedWith(urut)
        .groupBy { YearMonth.from(it.tanggal) }
        .map { (bulan, isi) -> BulanCerita(bulan, isi) }
}
