package com.maternatrack.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.maternatrack.app.MaternaTrackApplication
import com.maternatrack.app.ui.beranda.BerandaViewModel
import com.maternatrack.app.ui.detail.DetailViewModel
import com.maternatrack.app.ui.edukasi.EdukasiViewModel
import com.maternatrack.app.ui.form.FormViewModel
import com.maternatrack.app.ui.masuk.MasukViewModel
import com.maternatrack.app.ui.riwayat.RiwayatViewModel

/**
 * Pabrik semua ViewModel. Repository diambil dari AppContainer di Application,
 * sehingga ViewModel tidak membuat database sendiri (dan mudah diganti saat pengujian).
 */
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val c = aplikasi().container
            AppViewModel(c.catatanRepository, c.pengaturanRepository, c.akunRepository)
        }
        initializer {
            MasukViewModel(aplikasi().container.akunRepository)
        }
        initializer {
            val c = aplikasi().container
            BerandaViewModel(c.catatanRepository, c.pengaturanRepository)
        }
        initializer {
            val c = aplikasi().container
            RiwayatViewModel(c.catatanRepository, c.pengaturanRepository)
        }
        initializer {
            val c = aplikasi().container
            FormViewModel(createSavedStateHandle(), c.catatanRepository, c.pengaturanRepository)
        }
        initializer {
            val c = aplikasi().container
            DetailViewModel(createSavedStateHandle(), c.catatanRepository, c.pengaturanRepository)
        }
        initializer {
            val c = aplikasi().container
            EdukasiViewModel(c.catatanRepository, c.pengaturanRepository)
        }
    }
}

private fun CreationExtras.aplikasi(): MaternaTrackApplication = this[APPLICATION_KEY] as MaternaTrackApplication
