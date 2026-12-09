package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.RingkasanHarian
import java.time.YearMonth

/** Urutan daftar Riwayat. */
enum class Urutan(val label: String) {
    TERBARU("Terbaru"),
    TERLAMA("Terlama")
}

/**
 * Satu kartu hari di Riwayat. [ringkasan] selalu dihitung dari semua catatan hari itu,
 * sedangkan [tampil] adalah catatan yang ditampilkan (bisa lebih sedikit saat filter
 * "Ada cerita" aktif), sehingga persentase hari tidak ikut berubah karena filter.
 */
data class HariRiwayat(val ringkasan: RingkasanHarian, val tampil: List<CatatanMakan>)

/** Kelompok kartu hari dalam satu bulan. */
data class BulanRiwayat(val bulan: YearMonth, val hari: List<HariRiwayat>) {
    val jumlahCatatan: Int get() = hari.sumOf { it.tampil.size }
}

/**
 * Menyusun daftar Riwayat dari ringkasan harian:
 * 1. filter status kelengkapan per hari,
 * 2. bila [hanyaBercerita], hanya catatan yang punya cerita (hari tanpa cerita dihilangkan),
 * 3. urutkan tanggal sesuai [urutan] (dalam satu hari tetap Sarapan, Siang, Malam, Camilan),
 * 4. kelompokkan per bulan.
 */
fun susunRiwayat(
    harian: List<RingkasanHarian>,
    filter: FilterStatus,
    hanyaBercerita: Boolean,
    urutan: Urutan
): List<BulanRiwayat> {
    val hari = harian
        .filter { filter.cocok(it) }
        .map { r -> HariRiwayat(r, if (hanyaBercerita) r.catatan.filter { it.cerita.isNotBlank() } else r.catatan) }
        .filter { it.tampil.isNotEmpty() }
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
