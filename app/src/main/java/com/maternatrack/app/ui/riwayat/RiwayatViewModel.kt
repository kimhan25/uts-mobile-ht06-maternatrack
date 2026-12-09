package com.maternatrack.app.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.BulanCerita
import com.maternatrack.app.logic.BulanRiwayat
import com.maternatrack.app.logic.FilterStatus
import com.maternatrack.app.logic.ModeRiwayat
import com.maternatrack.app.logic.PANJANG_MINGGU
import com.maternatrack.app.logic.RekapMingguan
import com.maternatrack.app.logic.Urutan
import com.maternatrack.app.logic.akhirMinggu
import com.maternatrack.app.logic.rekapMingguan
import com.maternatrack.app.logic.ringkasHarian
import com.maternatrack.app.logic.susunCerita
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
    val mode: ModeRiwayat = ModeRiwayat.HARI,
    val filter: FilterStatus = FilterStatus.SEMUA,
    val urutan: Urutan = Urutan.TERBARU,
    val kataCari: String = "",
    /** Bulan yang dibuka; null = bawaan (hanya bulan pertama di daftar). */
    val bulanTerbuka: Set<YearMonth>? = null
)

data class RiwayatState(
    val hariIni: LocalDate,
    val mundur: Int,
    val rekap: RekapMingguan,
    val pilihan: PilihanRiwayat,
    val tanggalDipilih: LocalDate?,
    /** Mode Per hari: kartu hari yang lolos filter, dikelompokkan per bulan sesuai urutan. */
    val bulan: List<BulanRiwayat>,
    /** Mode Cerita: catatan bercerita yang cocok dengan pencarian, per bulan. */
    val cerita: List<BulanCerita>,
    /** Bulan yang isinya ditampilkan pada mode aktif; bulan lain hanya judulnya. */
    val bulanTerbuka: Set<YearMonth>,
    /** Jumlah hari bercatatan sebelum filter status (untuk membedakan pesan kosong). */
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
 * Riwayat menampilkan seluruh catatan dalam dua mode: Per hari (kartu hari dengan filter
 * status) dan Cerita (jurnal semua cerita Bunda dengan pencarian). Keduanya dikelompokkan
 * per bulan yang bisa dibuka-tutup dan memakai urutan yang sama. Grafik di atas merangkum
 * satu minggu dan bisa digeser per minggu. Filter tanggal (batang grafik atau kalender)
 * diterapkan di database lewat query BETWEEN dan berlaku untuk kedua mode.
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
        val bulan = susunRiwayat(harian, p.filter, p.urutan)
        val cerita = susunCerita(daftar, p.kataCari, p.urutan)
        val bulanMode = when (p.mode) {
            ModeRiwayat.HARI -> bulan.map { it.bulan }
            ModeRiwayat.CERITA -> cerita.map { it.bulan }
        }
        // Daftar yang sudah disaring biasanya pendek, jadi semua bulannya langsung dibuka
        val tersaring = dipilih != null || when (p.mode) {
            ModeRiwayat.HARI -> p.filter != FilterStatus.SEMUA
            ModeRiwayat.CERITA -> p.kataCari.isNotBlank()
        }
        RiwayatState(
            hariIni = hariIni,
            mundur = m,
            rekap = rekap,
            pilihan = p,
            tanggalDipilih = dipilih,
            bulan = bulan,
            cerita = cerita,
            bulanTerbuka = p.bulanTerbuka
                ?: if (tersaring) bulanMode.toSet() else setOfNotNull(bulanMode.firstOrNull()),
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
        aturUlangBulan()
    }

    /** Dari kalender: grafik pindah ke minggu yang memuat [tanggal], daftar hanya tanggal itu. */
    fun lompatKeTanggal(tanggal: LocalDate) {
        val selisih = ChronoUnit.DAYS.between(tanggal, LocalDate.now()).coerceAtLeast(0)
        mundur.value = (selisih / PANJANG_MINGGU).toInt()
        tanggalDipilih.value = tanggal
        aturUlangBulan()
    }

    fun hapusPilihanTanggal() {
        tanggalDipilih.value = null
        aturUlangBulan()
    }

    fun pilihMode(baru: ModeRiwayat) {
        if (baru != pilihan.value.mode) pilihan.value = pilihan.value.copy(mode = baru, bulanTerbuka = null)
    }

    /** Chip status selalu membawa daftar kembali ke mode Per hari. */
    fun pilihFilter(baru: FilterStatus) {
        pilihan.value = pilihan.value.copy(mode = ModeRiwayat.HARI, filter = baru, bulanTerbuka = null)
    }

    fun cari(kata: String) {
        pilihan.value = pilihan.value.copy(kataCari = kata, bulanTerbuka = null)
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

    private fun aturUlangBulan() {
        pilihan.value = pilihan.value.copy(bulanTerbuka = null)
    }
}
