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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RiwayatState(
    val hariIni: LocalDate,
    val mundur: Int,
    val rekap: RekapMingguan,
    val filter: FilterStatus,
    val tanggalDipilih: LocalDate?,
    /** Kartu hari yang lolos filter tanggal dan status. */
    val hari: List<RingkasanHarian>,
    /** Jumlah hari bercatatan di minggu ini sebelum filter status (untuk pesan kosong). */
    val hariDalamRentang: Int,
    val bisaMaju: Boolean,
    val bisaMundur: Boolean,
    val databaseKosong: Boolean
)

/**
 * Filter tanggal (minggu yang dibuka atau satu tanggal yang diketuk di grafik) diterapkan
 * di database lewat query BETWEEN; filter status kelengkapan diterapkan pada ringkasan harian
 * karena status baru diketahui setelah semua waktu makan dalam sehari digabung.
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
        catatanRepository.catatanDalamRentang(akhir.minusDays(PANJANG_MINGGU - 1), akhir).map { m to it }
    }

    val state: StateFlow<RiwayatState?> = combine(
        catatanMinggu,
        tanggalDipilih,
        filter,
        pengaturanRepository.adaArahanSuplemen,
        catatanRepository.tanggalPertama
    ) { (m, catatan), dipilih, f, ada, pertama ->
        val hariIni = LocalDate.now()
        val rekap = rekapMingguan(akhirMinggu(hariIni, m), catatan, ada)
        val harian = ringkasHarian(catatan, ada)
        val dalamRentang = if (dipilih == null) harian else harian.filter { it.tanggal == dipilih }
        RiwayatState(
            hariIni = hariIni,
            mundur = m,
            rekap = rekap,
            filter = f,
            tanggalDipilih = dipilih,
            hari = dalamRentang.filter { f.cocok(it) },
            hariDalamRentang = dalamRentang.size,
            bisaMaju = m > 0,
            bisaMundur = pertama != null && pertama < rekap.awal,
            databaseKosong = pertama == null
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun mingguSebelumnya() {
        mundur.value += 1
        tanggalDipilih.value = null
    }

    fun mingguBerikutnya() {
        if (mundur.value > 0) mundur.value -= 1
        tanggalDipilih.value = null
    }

    /** Mengetuk batang yang sama dua kali mengembalikan tampilan satu minggu penuh. */
    fun pilihTanggal(tanggal: LocalDate) {
        tanggalDipilih.value = if (tanggalDipilih.value == tanggal) null else tanggal
    }

    fun hapusPilihanTanggal() {
        tanggalDipilih.value = null
    }

    fun pilihFilter(baru: FilterStatus) {
        filter.value = baru
    }
}
