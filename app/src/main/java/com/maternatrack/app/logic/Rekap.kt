package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KomponenGizi
import com.maternatrack.app.model.RingkasanHarian
import com.maternatrack.app.model.StatusHarian
import com.maternatrack.app.model.terpenuhi
import java.time.LocalDate
import kotlin.math.roundToInt

/** Komponen yang paling sering belum dicatat: belum ada di [jumlahHari] dari [dariHari] hari tercatat. */
data class KomponenTerlewat(val komponen: KomponenGizi, val jumlahHari: Int, val dariHari: Int)

/**
 * Satu baris grid rekap: apakah [komponen] tercatat pada tiap tanggal rekap.
 * Nilai null berarti tanggal itu belum punya catatan sama sekali.
 */
data class BarisKomponen(val komponen: KomponenGizi, val perHari: List<Boolean?>) {
    val jumlahTercatat: Int get() = perHari.count { it == true }
}

/**
 * Rekap 7 hari terakhir untuk Beranda.
 * - [jumlahCatatan]: banyaknya catatan makan di rentang ini.
 * - [komponenTercatat]: jumlah komponen terpenuhi, dijumlahkan dari setiap hari yang punya catatan.
 * - [komponenTarget]: jumlah komponen yang seharusnya, yaitu (5 atau 6) x jumlah hari tercatat.
 * - [persentase]: persentase checklist = komponenTercatat / komponenTarget.
 * - [perKomponen]: bahan grid komponen x tanggal.
 */
data class RekapCatatan(
    val tanggal: List<LocalDate>,
    val jumlahCatatan: Int,
    val jumlahHari: Int,
    val komponenTercatat: Int,
    val komponenTarget: Int,
    val persentase: Int,
    val hariLengkap: Int,
    val perKomponen: List<BarisKomponen>,
    val terlewat: KomponenTerlewat?
)

/** Rekap [panjang] hari yang berakhir di [akhir]; catatan di luar rentang diabaikan. */
fun rekapCatatan(
    catatan: List<CatatanMakan>,
    adaArahanSuplemen: Boolean,
    akhir: LocalDate,
    panjang: Long = PANJANG_MINGGU
): RekapCatatan {
    val awal = akhir.minusDays(panjang - 1)
    val dalamRentang = catatan.filter { it.tanggal in awal..akhir }
    val harian = ringkasHarian(dalamRentang, adaArahanSuplemen)
    val perTanggal = harian.associateBy { it.tanggal }
    val tanggal = (0 until panjang).map { awal.plusDays(it) }
    val tercatat = harian.sumOf { it.jumlahTerpenuhi }
    val target = harian.sumOf { it.jumlahKomponen }
    return RekapCatatan(
        tanggal = tanggal,
        jumlahCatatan = dalamRentang.size,
        jumlahHari = harian.size,
        komponenTercatat = tercatat,
        komponenTarget = target,
        persentase = if (target == 0) 0 else (tercatat * 100.0 / target).roundToInt(),
        hariLengkap = harian.count { it.status == StatusHarian.LENGKAP },
        perKomponen = KomponenGizi.aktif(adaArahanSuplemen).map { k ->
            BarisKomponen(k, tanggal.map { t -> perTanggal[t]?.terpenuhi(k) })
        },
        terlewat = komponenTerlewat(harian, adaArahanSuplemen)
    )
}

/**
 * Komponen yang paling banyak harinya belum terpenuhi. Jika jumlahnya sama, dipilih yang
 * lebih dulu di urutan [KomponenGizi]. Null jika belum ada catatan atau tidak ada yang terlewat.
 */
fun komponenTerlewat(harian: List<RingkasanHarian>, adaArahanSuplemen: Boolean): KomponenTerlewat? {
    if (harian.isEmpty()) return null
    val (komponen, jumlah) = KomponenGizi.aktif(adaArahanSuplemen)
        .map { k -> k to harian.count { !it.terpenuhi(k) } }
        .maxBy { it.second }
    return if (jumlah == 0) null else KomponenTerlewat(komponen, jumlah, harian.size)
}

/** Satu batang grafik mingguan; [persen] null berarti tanggal itu belum dicatat. */
data class HariMingguan(val tanggal: LocalDate, val persen: Int?)

/** Rekap 7 hari yang berakhir di [akhir] untuk layar Riwayat. */
data class RekapMingguan(
    val awal: LocalDate,
    val akhir: LocalDate,
    val hari: List<HariMingguan>,
    val rataRata: Int?,
    val hariTercatat: Int,
    val hariLengkap: Int,
    val pesan: String?
)

const val PANJANG_MINGGU = 7L

/** Tanggal terakhir dari minggu ke-[mundur] (0 = 7 hari terakhir sampai hari ini). */
fun akhirMinggu(hariIni: LocalDate, mundur: Int): LocalDate = hariIni.minusDays(PANJANG_MINGGU * mundur)

fun rekapMingguan(akhir: LocalDate, catatan: List<CatatanMakan>, adaArahanSuplemen: Boolean): RekapMingguan {
    val awal = akhir.minusDays(PANJANG_MINGGU - 1)
    val harian = ringkasHarian(catatan.filter { it.tanggal in awal..akhir }, adaArahanSuplemen)
    val perTanggal = harian.associateBy { it.tanggal }
    return RekapMingguan(
        awal = awal,
        akhir = akhir,
        hari = (0 until PANJANG_MINGGU).map { i ->
            val t = awal.plusDays(i)
            HariMingguan(t, perTanggal[t]?.persentase)
        },
        rataRata = if (harian.isEmpty()) null else harian.map { it.persentase }.average().roundToInt(),
        hariTercatat = harian.size,
        hariLengkap = harian.count { it.status == StatusHarian.LENGKAP },
        pesan = pesanMingguan(harian, adaArahanSuplemen)
    )
}

/** Satu kalimat penyemangat: komponen yang paling sering tercatat dan yang paling jarang. */
fun pesanMingguan(harian: List<RingkasanHarian>, adaArahanSuplemen: Boolean): String? {
    if (harian.isEmpty()) return null
    val hitung = KomponenGizi.aktif(adaArahanSuplemen).map { k -> k to harian.count { it.terpenuhi(k) } }
    val terbanyak = hitung.maxBy { it.second }
    val tersedikit = hitung.minBy { it.second }
    if (tersedikit.second == harian.size) {
        return "Semua kelompok tercatat di setiap hari yang dicatat. Pertahankan, Bunda!"
    }
    val depan = "${terbanyak.first.label} tercatat di ${terbanyak.second} dari ${harian.size} hari."
    // Suplemen tidak disarankan "ditambah"; cukup diingatkan sesuai arahan nakes
    val belakang = if (tersedikit.first == KomponenGizi.SUPLEMEN) {
        "Jangan lupa suplemen sesuai arahan nakes."
    } else {
        "${tersedikit.first.label} bisa ditambah lagi!"
    }
    return "$depan $belakang"
}

/** Filter status kelengkapan di layar Riwayat. */
enum class FilterStatus(val label: String) {
    SEMUA("Semua"),
    LENGKAP("Lengkap"),
    BELUM_LENGKAP("Belum lengkap");

    fun cocok(ringkasan: RingkasanHarian): Boolean = when (this) {
        SEMUA -> true
        LENGKAP -> ringkasan.status == StatusHarian.LENGKAP
        BELUM_LENGKAP -> ringkasan.status != StatusHarian.LENGKAP
    }
}
