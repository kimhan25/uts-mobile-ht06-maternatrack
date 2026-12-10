package com.maternatrack.app.logic

import com.maternatrack.app.data.NAMA_MAKS
import java.time.LocalDate

/** Rentang usia kandungan yang bisa dipilih saat perkenalan (minggu ke-1 sampai ke-40). */
const val MINGGU_PALING_AWAL = 1
const val MINGGU_PALING_AKHIR = 40

/** Usia kandungan awal di pemilih minggu bila HPL belum pernah diisi. */
const val MINGGU_BAWAAN = 12

/**
 * Nama panggilan awal dari nama akun Google: kata pertama saja ("Siti Aminah" menjadi "Siti"),
 * dipotong sesuai batas panjang nama. Kosong bila akun tidak punya nama.
 */
fun namaPanggilanDari(namaLengkap: String?): String =
    namaLengkap.orEmpty().trim().substringBefore(' ').take(NAMA_MAKS)

/**
 * HPL dari usia kandungan dalam minggu penuh pada [hariIni]: sisa hari sampai 40 minggu
 * ditambahkan ke hari ini. Kebalikan dari [usiaKehamilan] untuk hari ke-0 minggu itu.
 */
fun hplDariMinggu(minggu: Int, hariIni: LocalDate): LocalDate {
    val m = minggu.coerceIn(MINGGU_PALING_AWAL, MINGGU_PALING_AKHIR)
    return hariIni.plusDays(HARI_KEHAMILAN - m * 7L)
}
