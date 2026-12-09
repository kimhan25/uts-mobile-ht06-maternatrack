package com.maternatrack.app.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pengaturan Profil Bunda. Hanya satu nilai sederhana, jadi cukup SharedPreferences
 * (bukan tabel Room). Nilainya tetap ada setelah aplikasi ditutup.
 */
class PengaturanRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)

    private val _adaArahanSuplemen = MutableStateFlow(prefs.getBoolean(KUNCI_ARAHAN_SUPLEMEN, true))

    /** true jika Bunda mendapat arahan suplemen dari tenaga kesehatan (suplemen ikut dihitung). */
    val adaArahanSuplemen: StateFlow<Boolean> = _adaArahanSuplemen.asStateFlow()

    fun ubahArahanSuplemen(ada: Boolean) {
        prefs.edit { putBoolean(KUNCI_ARAHAN_SUPLEMEN, ada) }
        _adaArahanSuplemen.value = ada
    }

    private companion object {
        const val NAMA_FILE = "pengaturan"
        const val KUNCI_ARAHAN_SUPLEMEN = "ada_arahan_suplemen"
    }
}
