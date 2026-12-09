package com.maternatrack.app.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.FilterStatus
import com.maternatrack.app.logic.PANJANG_MINGGU
import com.maternatrack.app.logic.RekapMingguan
import com.maternatrack.app.logic.akhirMinggu
import com.maternatrack.app.logic.rekapMingguan
import com.maternatrack.app.logic.ringkasHarian
import com.maternatrack.app.model.RingkasanHarian
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/** Kelompok kartu hari dalam satu bulan; judul bulannya menempel di atas saat digulir. */
data class BulanRiwayat(val bulan: YearMonth, val hari: List<RingkasanHarian>) {
    val jumlahCatatan: Int get() = hari.sumOf { it.catatan.size }
}

data class RiwayatState(
    val hariIni: LocalDate,
    val mundur: Int,
    val rekap: RekapMingguan,
    val filter: FilterStatus,
    val tanggalDipilih: LocalDate?,
    /** Kartu hari yang lolos filter tanggal dan status, dikelompokkan per bulan (terbaru dulu). */
    val bulan: List<BulanRiwayat>,
    /** Jumlah hari bercatatan sebelum filter status (untuk membedakan pesan kosong). */
    val hariSebelumFilterStatus: Int,
    val bisaMaju: Boolean,
    val bisaMundur: Boolean,
    /** Tanggal catatan paling awal; batas bawah kalender. Null jika database kosong. */
    val tanggalPertama: LocalDate?,
    /** Persentase kelengkapan setiap tanggal yang punya catatan, untuk titik di kalender. */
    val persenPerTanggal: Map<LocalDate, Int>
) {
    val databaseKosong: Boolean get() = tanggalPertama == null
    val jumlahCatatan: Int get() = bulan.sumOf { it.jumlahCatatan }
}

/**
 * Riwayat menampilkan seluruh catatan sekaligus, dari yang terbaru. Grafik di atas merangkum
 * satu minggu dan bisa digeser per minggu. Filter tanggal (batang grafik atau kalender)
 * diterapkan di database lewat query BETWEEN; filter status kelengkapan diterapkan pada
 * ringkasan harian karena status baru diketahui setelah semua waktu makan dalam sehari digabung.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RiwayatViewModel(
    catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    private val mundur = MutableStateFlow(0)
    private val tanggalDipilih = MutableStateFlow<LocalDate?>(null)
    private val filter = MutableStateFlow(FilterStatus.SEMUA)

    private val catatanMinggu = mundur.flatMapLatest { m ->
        val akhir = akhirMinggu(LocalDate.now(), m)
        catatanRepository.catatanDalamRentang(akhir.minusDays(PANJANG_MINGGU - 1), akhir)
    }

    // Tanpa tanggal dipilih: semua catatan; dengan tanggal: query BETWEEN satu hari
    private val catatanDaftar = tanggalDipilih.flatMapLatest { t ->
        if (t == null) catatanRepository.semuaCatatan else catatanRepository.catatanDalamRentang(t, t)
    }

    val state: StateFlow<RiwayatState?> = combine(
        combine(catatanMinggu, catatanDaftar, catatanRepository.semuaCatatan, ::Triple),
        combine(mundur, tanggalDipilih, ::Pair),
        filter,
        pengaturanRepository.adaArahanSuplemen,
        catatanRepository.tanggalPertama
    ) { (minggu, daftar, semua), (m, dipilih), f, ada, pertama ->
        val hariIni = LocalDate.now()
        val rekap = rekapMingguan(akhirMinggu(hariIni, m), minggu, ada)
        val harian = ringkasHarian(daftar, ada)
        val lolos = harian.filter { f.cocok(it) }
        RiwayatState(
            hariIni = hariIni,
            mundur = m,
            rekap = rekap,
            filter = f,
            tanggalDipilih = dipilih,
            bulan = lolos
                .groupBy { YearMonth.from(it.tanggal) }
                .map { (bulan, hari) -> BulanRiwayat(bulan, hari) },
            hariSebelumFilterStatus = harian.size,
            bisaMaju = m > 0,
            bisaMundur = pertama != null && pertama < rekap.awal,
            tanggalPertama = pertama,
            persenPerTanggal = ringkasHarian(semua, ada).associate { it.tanggal to it.persentase }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun mingguSebelumnya() {
        mundur.value += 1
    }

    fun mingguBerikutnya() {
        if (mundur.value > 0) mundur.value -= 1
    }

    /** Mengetuk batang yang sama dua kali kembali menampilkan semua tanggal. */
    fun pilihTanggal(tanggal: LocalDate) {
        tanggalDipilih.value = if (tanggalDipilih.value == tanggal) null else tanggal
    }

    /** Dari kalender: grafik pindah ke minggu yang memuat [tanggal], daftar hanya tanggal itu. */
    fun lompatKeTanggal(tanggal: LocalDate) {
        val selisih = ChronoUnit.DAYS.between(tanggal, LocalDate.now()).coerceAtLeast(0)
        mundur.value = (selisih / PANJANG_MINGGU).toInt()
        tanggalDipilih.value = tanggal
    }

    fun hapusPilihanTanggal() {
        tanggalDipilih.value = null
    }

    fun pilihFilter(baru: FilterStatus) {
        filter.value = baru
    }
}
