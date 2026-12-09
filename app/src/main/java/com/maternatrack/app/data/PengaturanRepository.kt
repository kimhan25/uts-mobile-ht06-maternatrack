package com.maternatrack.app.data

import android.content.Context
import androidx.core.content.edit
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Panjang maksimal nama panggilan agar sapaan di Beranda tetap satu baris. */
const val NAMA_MAKS = 12

/**
 * Pengaturan Profil Bunda: arahan suplemen, nama panggilan, dan HPL. Hanya beberapa nilai
 * sederhana, jadi cukup SharedPreferences (bukan tabel Room). Nilainya tetap ada setelah
 * aplikasi ditutup.
 */
class PengaturanRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)

    private val _adaArahanSuplemen = MutableStateFlow(prefs.getBoolean(KUNCI_ARAHAN_SUPLEMEN, true))
    private val _nama = MutableStateFlow(prefs.getString(KUNCI_NAMA, "").orEmpty())
    private val _hpl = MutableStateFlow(
        prefs.getLong(KUNCI_HPL, TANPA_HPL).takeIf { it != TANPA_HPL }?.let(LocalDate::ofEpochDay)
    )

    /** true jika Bunda mendapat arahan suplemen dari tenaga kesehatan (suplemen ikut dihitung). */
    val adaArahanSuplemen: StateFlow<Boolean> = _adaArahanSuplemen.asStateFlow()

    /** Nama panggilan untuk sapaan; kosong berarti cukup "Bunda". */
    val nama: StateFlow<String> = _nama.asStateFlow()

    /** Hari perkiraan lahir; null jika belum diisi. */
    val hpl: StateFlow<LocalDate?> = _hpl.asStateFlow()

    fun ubahArahanSuplemen(ada: Boolean) {
        prefs.edit { putBoolean(KUNCI_ARAHAN_SUPLEMEN, ada) }
        _adaArahanSuplemen.value = ada
    }

    fun ubahNama(baru: String) {
        val bersih = baru.take(NAMA_MAKS)
        prefs.edit { putString(KUNCI_NAMA, bersih) }
        _nama.value = bersih
    }

    fun ubahHpl(baru: LocalDate?) {
        prefs.edit { putLong(KUNCI_HPL, baru?.toEpochDay() ?: TANPA_HPL) }
        _hpl.value = baru
    }

    private companion object {
        const val NAMA_FILE = "pengaturan"
        const val KUNCI_ARAHAN_SUPLEMEN = "ada_arahan_suplemen"
        const val KUNCI_NAMA = "nama_panggilan"
        const val KUNCI_HPL = "hpl_epoch_day"
        const val TANPA_HPL = Long.MIN_VALUE
    }
}
