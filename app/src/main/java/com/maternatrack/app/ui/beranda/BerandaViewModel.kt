package com.maternatrack.app.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.RekapCatatan
import com.maternatrack.app.logic.UsiaKehamilan
import com.maternatrack.app.logic.usiaKehamilan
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
    val adaArahanSuplemen: Boolean,
    val nama: String,
    /** Usia kehamilan dari HPL di Profil; null jika HPL belum diisi. */
    val usia: UsiaKehamilan?
)

class BerandaViewModel(
    catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    /** null selama data pertama dari database belum datang. */
    val state: StateFlow<BerandaState?> = combine(
        catatanRepository.semuaCatatan,
        pengaturanRepository.adaArahanSuplemen,
        pengaturanRepository.nama,
        pengaturanRepository.hpl
    ) { catatan, ada, nama, hpl ->
        val hariIni = LocalDate.now()
        val ringkasan = ringkasanHari(hariIni, catatan, ada)
        BerandaState(
            hariIni = hariIni,
            ringkasanHariIni = ringkasan,
            rekap = rekapCatatan(catatan, ada, akhir = hariIni),
            pesanEdukasi = pesanEdukasi(ringkasan),
            adaArahanSuplemen = ada,
            nama = nama,
            usia = hpl?.let { usiaKehamilan(it, hariIni) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
