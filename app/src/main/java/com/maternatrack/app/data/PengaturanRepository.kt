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
 * Pengaturan Profil Bunda: arahan suplemen, nama panggilan, HPL, dan akun yang sudah menyelesaikan
 * perkenalan (onboarding) setelah login pertama. Hanya beberapa nilai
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
    private val _uidKenalan = MutableStateFlow(prefs.getString(KUNCI_UID_KENALAN, null))

    /** true jika Bunda mendapat arahan suplemen dari tenaga kesehatan (suplemen ikut dihitung). */
    val adaArahanSuplemen: StateFlow<Boolean> = _adaArahanSuplemen.asStateFlow()

    /** Nama panggilan untuk sapaan; kosong berarti cukup "Bunda". */
    val nama: StateFlow<String> = _nama.asStateFlow()

    /** Hari perkiraan lahir; null jika belum diisi. */
    val hpl: StateFlow<LocalDate?> = _hpl.asStateFlow()

    /**
     * UID akun Google yang sudah menyelesaikan perkenalan di ponsel ini; null jika belum ada.
     * Akun lain yang masuk di ponsel yang sama akan diajak berkenalan lagi.
     */
    val uidKenalan: StateFlow<String?> = _uidKenalan.asStateFlow()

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

    /** Menyimpan jawaban perkenalan sekaligus, lalu menandai [uid] sudah berkenalan. */
    fun selesaikanKenalan(uid: String, nama: String, hpl: LocalDate?, adaArahanSuplemen: Boolean) {
        ubahNama(nama.trim())
        ubahHpl(hpl)
        ubahArahanSuplemen(adaArahanSuplemen)
        prefs.edit { putString(KUNCI_UID_KENALAN, uid) }
        _uidKenalan.value = uid
    }

    private companion object {
        const val NAMA_FILE = "pengaturan"
        const val KUNCI_ARAHAN_SUPLEMEN = "ada_arahan_suplemen"
        const val KUNCI_NAMA = "nama_panggilan"
        const val KUNCI_HPL = "hpl_epoch_day"
        const val KUNCI_UID_KENALAN = "uid_kenalan"
        const val TANPA_HPL = Long.MIN_VALUE
    }
}
