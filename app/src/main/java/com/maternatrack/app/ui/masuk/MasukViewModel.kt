package com.maternatrack.app.ui.masuk

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maternatrack.app.data.AkunRepository
import com.maternatrack.app.data.HasilMasuk
import kotlinx.coroutines.launch

/** Keadaan layar Masuk: sedang menunggu akun Google dan pesan bila gagal. */
class MasukViewModel(private val akunRepository: AkunRepository) : ViewModel() {

    var sedangMasuk by mutableStateOf(false)
        private set

    var pesanGagal by mutableStateOf<String?>(null)
        private set

    /** Ketukan ganda diabaikan selama pemilih akun masih terbuka. */
    fun masuk(konteksActivity: Context) {
        if (sedangMasuk) return
        sedangMasuk = true
        pesanGagal = null
        viewModelScope.launch {
            val hasil = akunRepository.masukDenganGoogle(konteksActivity)
            // Saat berhasil, layar Masuk langsung diganti oleh perkenalan atau Beranda
            if (hasil is HasilMasuk.Gagal) pesanGagal = hasil.pesan
            sedangMasuk = false
        }
    }
}
