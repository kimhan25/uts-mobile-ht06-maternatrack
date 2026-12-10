package com.maternatrack.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Panjang maksimal nama panggilan agar sapaan di Beranda tetap satu baris. */
const val NAMA_MAKS = 12

/**
 * Pengaturan Profil Bunda: arahan suplemen, nama panggilan, HPL, dan tanda sudah menyelesaikan
 * perkenalan. Hanya beberapa nilai sederhana, jadi cukup SharedPreferences (bukan tabel Room).
 * Setiap akun punya file sendiri ([gunakanAkun]); nilainya tetap ada setelah aplikasi ditutup.
 */
class PengaturanRepository(private val context: Context) {

    private var prefs: SharedPreferences = bukaFile(null)

    private val _adaArahanSuplemen = MutableStateFlow(true)
    private val _nama = MutableStateFlow("")
    private val _hpl = MutableStateFlow<LocalDate?>(null)
    private val _sudahKenalan = MutableStateFlow(false)

    init {
        muat()
    }

    /** true jika Bunda mendapat arahan suplemen dari tenaga kesehatan (suplemen ikut dihitung). */
    val adaArahanSuplemen: StateFlow<Boolean> = _adaArahanSuplemen.asStateFlow()

    /** Nama panggilan untuk sapaan; kosong berarti cukup "Bunda". */
    val nama: StateFlow<String> = _nama.asStateFlow()

    /** Hari perkiraan lahir; null jika belum diisi. */
    val hpl: StateFlow<LocalDate?> = _hpl.asStateFlow()

    /** true setelah akun ini menyelesaikan perkenalan (nama, usia kandungan, arahan suplemen). */
    val sudahKenalan: StateFlow<Boolean> = _sudahKenalan.asStateFlow()

    /** Beralih ke pengaturan milik akun [uid]; semua StateFlow langsung berisi nilai akun itu. */
    fun gunakanAkun(uid: String) {
        prefs = bukaFile(uid)
        muat()
    }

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

    /** Menyimpan jawaban perkenalan sekaligus, lalu menandai akun ini sudah berkenalan. */
    fun selesaikanKenalan(nama: String, hpl: LocalDate?, adaArahanSuplemen: Boolean) {
        ubahNama(nama.trim())
        ubahHpl(hpl)
        ubahArahanSuplemen(adaArahanSuplemen)
        prefs.edit { putBoolean(KUNCI_SUDAH_KENALAN, true) }
        _sudahKenalan.value = true
    }

    private fun bukaFile(uid: String?): SharedPreferences =
        context.getSharedPreferences("pengaturan_${uid ?: "tamu"}", Context.MODE_PRIVATE)

    private fun muat() {
        _adaArahanSuplemen.value = prefs.getBoolean(KUNCI_ARAHAN_SUPLEMEN, true)
        _nama.value = prefs.getString(KUNCI_NAMA, "").orEmpty()
        _hpl.value = prefs.getLong(KUNCI_HPL, TANPA_HPL).takeIf { it != TANPA_HPL }?.let(LocalDate::ofEpochDay)
        _sudahKenalan.value = prefs.getBoolean(KUNCI_SUDAH_KENALAN, false)
    }

    private companion object {
        const val KUNCI_ARAHAN_SUPLEMEN = "ada_arahan_suplemen"
        const val KUNCI_NAMA = "nama_panggilan"
        const val KUNCI_HPL = "hpl_epoch_day"
        const val KUNCI_SUDAH_KENALAN = "sudah_kenalan"
        const val TANPA_HPL = Long.MIN_VALUE
    }
}
