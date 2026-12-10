package com.maternatrack.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.Akun
import com.maternatrack.app.data.AkunRepository
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.model.CatatanMakan
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel tingkat aplikasi (hidup selama Activity): akun yang masuk, perkenalan, pengaturan
 * Profil, serta hapus dan urungkan.
 * Hapus dijalankan di sini, bukan di DetailViewModel, karena layar Detail langsung ditutup
 * setelah konfirmasi; ViewModel milik layar yang ditutup ikut berhenti.
 */
class AppViewModel(
    private val catatanRepository: CatatanRepository,
    private val pengaturanRepository: PengaturanRepository,
    private val akunRepository: AkunRepository
) : ViewModel() {

    val akun: StateFlow<Akun?> = akunRepository.akun
    val uidKenalan: StateFlow<String?> = pengaturanRepository.uidKenalan

    val adaArahanSuplemen: StateFlow<Boolean> = pengaturanRepository.adaArahanSuplemen
    val nama: StateFlow<String> = pengaturanRepository.nama
    val hpl: StateFlow<LocalDate?> = pengaturanRepository.hpl

    fun ubahArahanSuplemen(ada: Boolean) = pengaturanRepository.ubahArahanSuplemen(ada)

    fun ubahNama(baru: String) = pengaturanRepository.ubahNama(baru)

    fun ubahHpl(baru: LocalDate?) = pengaturanRepository.ubahHpl(baru)

    fun selesaikanKenalan(uid: String, nama: String, hpl: LocalDate?, adaArahanSuplemen: Boolean) =
        pengaturanRepository.selesaikanKenalan(uid, nama, hpl, adaArahanSuplemen)

    fun keluar() {
        viewModelScope.launch { akunRepository.keluar() }
    }

    fun hapus(catatan: CatatanMakan) {
        viewModelScope.launch { catatanRepository.hapus(catatan) }
    }

    fun pulihkan(catatan: CatatanMakan) {
        viewModelScope.launch { catatanRepository.pulihkan(catatan) }
    }
}
