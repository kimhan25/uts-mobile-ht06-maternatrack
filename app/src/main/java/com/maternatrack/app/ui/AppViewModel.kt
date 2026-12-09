package com.maternatrack.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.ringkasanHari
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.RingkasanHarian
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel tingkat aplikasi (hidup selama Activity): pengaturan Profil, data simulasi,
 * serta hapus dan urungkan. Hapus dijalankan di sini, bukan di DetailViewModel, karena layar
 * Detail langsung ditutup setelah konfirmasi; ViewModel milik layar yang ditutup ikut berhenti.
 */
class AppViewModel(
    private val catatanRepository: CatatanRepository,
    private val pengaturanRepository: PengaturanRepository
) : ViewModel() {

    val adaArahanSuplemen: StateFlow<Boolean> = pengaturanRepository.adaArahanSuplemen

    val jumlahCatatan: StateFlow<Int?> = catatanRepository.jumlahCatatan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Ringkasan satu tanggal untuk lembar rincian hari; null jika tanggal itu tidak punya catatan. */
    fun ringkasanPada(tanggal: LocalDate): Flow<RingkasanHarian?> = combine(
        catatanRepository.catatanDalamRentang(tanggal, tanggal),
        pengaturanRepository.adaArahanSuplemen
    ) { catatan, ada -> if (catatan.isEmpty()) null else ringkasanHari(tanggal, catatan, ada) }

    fun ubahArahanSuplemen(ada: Boolean) = pengaturanRepository.ubahArahanSuplemen(ada)

    fun hapus(catatan: CatatanMakan) {
        viewModelScope.launch { catatanRepository.hapus(catatan) }
    }

    fun pulihkan(catatan: CatatanMakan) {
        viewModelScope.launch { catatanRepository.pulihkan(catatan) }
    }

    fun isiDataSimulasi() {
        viewModelScope.launch { catatanRepository.isiDataSimulasi(LocalDate.now()) }
    }

    fun hapusSemua() {
        viewModelScope.launch { catatanRepository.hapusSemua() }
    }
}
