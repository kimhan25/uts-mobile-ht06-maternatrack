package com.maternatrack.app.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.RekapCatatan
import com.maternatrack.app.logic.pesanEdukasi
import com.maternatrack.app.logic.rekapCatatan
import com.maternatrack.app.logic.ringkasanHari
import com.maternatrack.app.model.RingkasanHarian
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Semua yang ditampilkan Dashboard, dihitung dari isi database. */
data class BerandaState(
    val hariIni: LocalDate,
    val ringkasanHariIni: RingkasanHarian,
    val rekap: RekapCatatan,
    val pesanEdukasi: String,
    val adaArahanSuplemen: Boolean
)

class BerandaViewModel(
    catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    /**
     * Nama dan usia kehamilan untuk kartu sapaan, dibaca langsung dari pengaturan (tanpa menunggu
     * database) sehingga sapaan sudah benar sejak frame pertama.
     */
    val nama: StateFlow<String> = pengaturanRepository.nama
    val hpl: StateFlow<LocalDate?> = pengaturanRepository.hpl

    /** null selama data pertama dari database belum datang. */
    val state: StateFlow<BerandaState?> = combine(
        catatanRepository.semuaCatatan,
        pengaturanRepository.adaArahanSuplemen
    ) { catatan, ada ->
        val hariIni = LocalDate.now()
        val ringkasan = ringkasanHari(hariIni, catatan, ada)
        BerandaState(
            hariIni = hariIni,
            ringkasanHariIni = ringkasan,
            rekap = rekapCatatan(catatan, ada, akhir = hariIni),
            pesanEdukasi = pesanEdukasi(ringkasan),
            adaArahanSuplemen = ada
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
