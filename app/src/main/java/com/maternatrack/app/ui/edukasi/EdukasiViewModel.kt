package com.maternatrack.app.ui.edukasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.DAFTAR_MATERI
import com.maternatrack.app.logic.KategoriMateri
import com.maternatrack.app.logic.Materi
import com.maternatrack.app.logic.komponenTerlewat
import com.maternatrack.app.logic.materiUntuk
import com.maternatrack.app.logic.ringkasHarian
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class EdukasiState(
    /** Materi unggulan (tampil saat tanpa filter): menyesuaikan komponen yang paling sering terlewat. */
    val unggulan: Materi,
    val kategori: KategoriMateri?,
    val daftar: List<Materi>
)

class EdukasiViewModel(
    catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    /** null = semua kategori. */
    private val kategori = MutableStateFlow<KategoriMateri?>(null)

    val state: StateFlow<EdukasiState> = combine(
        catatanRepository.semuaCatatan,
        pengaturanRepository.adaArahanSuplemen,
        kategori
    ) { catatan, ada, k ->
        val terlewat = komponenTerlewat(ringkasHarian(catatan, ada), ada)
        val unggulan = materiUntuk(terlewat?.komponen)
        EdukasiState(
            unggulan = unggulan,
            kategori = k,
            // Tanpa filter, materi unggulan sudah tampil di kartu besar sehingga tidak diulang
            daftar = if (k == null) DAFTAR_MATERI.filter { it.id != unggulan.id } else DAFTAR_MATERI.filter { it.kategori == k }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), awal())

    fun pilihKategori(baru: KategoriMateri?) {
        kategori.value = baru
    }

    private fun awal(): EdukasiState {
        val unggulan = materiUntuk(null)
        return EdukasiState(unggulan, null, DAFTAR_MATERI.filter { it.id != unggulan.id })
    }
}
