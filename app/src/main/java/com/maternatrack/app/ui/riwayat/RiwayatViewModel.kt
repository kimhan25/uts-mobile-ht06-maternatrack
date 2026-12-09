package com.maternatrack.app.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.BulanRiwayat
import com.maternatrack.app.logic.FilterStatus
import com.maternatrack.app.logic.PANJANG_MINGGU
import com.maternatrack.app.logic.RekapMingguan
import com.maternatrack.app.logic.Urutan
import com.maternatrack.app.logic.akhirMinggu
import com.maternatrack.app.logic.rekapMingguan
import com.maternatrack.app.logic.ringkasHarian
import com.maternatrack.app.logic.susunRiwayat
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

/** Pilihan tampilan daftar yang diatur pengguna. */
data class PilihanRiwayat(
    val filter: FilterStatus = FilterStatus.SEMUA,
    val hanyaBercerita: Boolean = false,
    val urutan: Urutan = Urutan.TERBARU,
    /** Bulan yang dibuka; null = bawaan (hanya bulan pertama di daftar). */
    val bulanTerbuka: Set<YearMonth>? = null
)

data class RiwayatState(
    val hariIni: LocalDate,
    val mundur: Int,
    val rekap: RekapMingguan,
    val pilihan: PilihanRiwayat,
    val tanggalDipilih: LocalDate?,
    /** Kartu hari yang lolos filter, dikelompokkan per bulan sesuai urutan. */
    val bulan: List<BulanRiwayat>,
    /** Bulan yang isinya ditampilkan; bulan lain hanya judulnya. */
    val bulanTerbuka: Set<YearMonth>,
    /** Jumlah hari bercatatan sebelum filter status dan cerita (untuk membedakan pesan kosong). */
    val hariSebelumFilter: Int,
    val bisaMaju: Boolean,
    val bisaMundur: Boolean,
    /** Tanggal catatan paling awal; batas bawah kalender. Null jika database kosong. */
    val tanggalPertama: LocalDate?,
    /** Persentase kelengkapan setiap tanggal yang punya catatan, untuk titik di kalender. */
    val persenPerTanggal: Map<LocalDate, Int>
) {
    val databaseKosong: Boolean get() = tanggalPertama == null
}

/**
 * Riwayat menampilkan seluruh catatan, dikelompokkan per bulan yang bisa dibuka-tutup.
 * Grafik di atas merangkum satu minggu dan bisa digeser per minggu. Filter tanggal (batang
 * grafik atau kalender) diterapkan di database lewat query BETWEEN; filter status, filter cerita,
 * dan urutan diterapkan pada ringkasan harian oleh [susunRiwayat].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RiwayatViewModel(
    catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    private val mundur = MutableStateFlow(0)
    private val tanggalDipilih = MutableStateFlow<LocalDate?>(null)
    private val pilihan = MutableStateFlow(PilihanRiwayat())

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
        pilihan,
        pengaturanRepository.adaArahanSuplemen,
        catatanRepository.tanggalPertama
    ) { (minggu, daftar, semua), (m, dipilih), p, ada, pertama ->
        val hariIni = LocalDate.now()
        val rekap = rekapMingguan(akhirMinggu(hariIni, m), minggu, ada)
        val harian = ringkasHarian(daftar, ada)
        val bulan = susunRiwayat(harian, p.filter, p.hanyaBercerita, p.urutan)
        // Daftar yang sudah disaring biasanya pendek, jadi semua bulannya langsung dibuka
        val tersaring = dipilih != null || p.hanyaBercerita || p.filter != FilterStatus.SEMUA
        RiwayatState(
            hariIni = hariIni,
            mundur = m,
            rekap = rekap,
            pilihan = p,
            tanggalDipilih = dipilih,
            bulan = bulan,
            bulanTerbuka = p.bulanTerbuka
                ?: if (tersaring) bulan.map { it.bulan }.toSet() else setOfNotNull(bulan.firstOrNull()?.bulan),
            hariSebelumFilter = harian.size,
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
        pilihan.value = pilihan.value.copy(bulanTerbuka = null)
    }

    /** Dari kalender: grafik pindah ke minggu yang memuat [tanggal], daftar hanya tanggal itu. */
    fun lompatKeTanggal(tanggal: LocalDate) {
        val selisih = ChronoUnit.DAYS.between(tanggal, LocalDate.now()).coerceAtLeast(0)
        mundur.value = (selisih / PANJANG_MINGGU).toInt()
        tanggalDipilih.value = tanggal
        pilihan.value = pilihan.value.copy(bulanTerbuka = null)
    }

    fun hapusPilihanTanggal() {
        tanggalDipilih.value = null
        pilihan.value = pilihan.value.copy(bulanTerbuka = null)
    }

    fun pilihFilter(baru: FilterStatus) {
        pilihan.value = pilihan.value.copy(filter = baru, bulanTerbuka = null)
    }

    fun ubahHanyaBercerita() {
        pilihan.value = pilihan.value.copy(hanyaBercerita = !pilihan.value.hanyaBercerita, bulanTerbuka = null)
    }

    fun ubahUrutan() {
        val baru = if (pilihan.value.urutan == Urutan.TERBARU) Urutan.TERLAMA else Urutan.TERBARU
        pilihan.value = pilihan.value.copy(urutan = baru, bulanTerbuka = null)
    }

    /** Membuka atau menutup isi satu bulan; [terbukaSekarang] = kumpulan bulan yang sedang terbuka. */
    fun bukaTutupBulan(bulan: YearMonth, terbukaSekarang: Set<YearMonth>) {
        val baru = if (bulan in terbukaSekarang) terbukaSekarang - bulan else terbukaSekarang + bulan
        pilihan.value = pilihan.value.copy(bulanTerbuka = baru)
    }
}
