package com.maternatrack.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.ringkasanHari
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.RingkasanHarian
import com.maternatrack.app.ui.navigasi.Rute
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface DetailState {
    data object Memuat : DetailState
    data object TidakDitemukan : DetailState
    data class Ada(
        val catatan: CatatanMakan,
        /** Ringkasan seluruh tanggal catatan ini, untuk konteks kelengkapan hari itu. */
        val hariItu: RingkasanHarian,
        val hariIni: LocalDate,
        val adaArahanSuplemen: Boolean
    ) : DetailState
}

/** Detail satu catatan sesuai id dari rute; otomatis diperbarui setelah catatan diubah. */
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    val id: Long = savedStateHandle.toRoute<Rute.Detail>().id

    val state: StateFlow<DetailState> = combine(
        catatanRepository.pantauCatatan(id),
        catatanRepository.semuaCatatan,
        pengaturanRepository.adaArahanSuplemen
    ) { catatan, semua, ada ->
        if (catatan == null) {
            DetailState.TidakDitemukan
        } else {
            DetailState.Ada(catatan, ringkasanHari(catatan.tanggal, semua, ada), LocalDate.now(), ada)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Memuat)
}
