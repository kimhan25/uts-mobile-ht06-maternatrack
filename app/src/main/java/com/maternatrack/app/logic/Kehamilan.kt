package com.maternatrack.app.logic

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Lama kehamilan cukup bulan yang dipakai rumus HPL: 280 hari (40 minggu). */
const val HARI_KEHAMILAN = 280L

/** Usia kehamilan pada satu tanggal, dihitung mundur dari hari perkiraan lahir (HPL). */
data class UsiaKehamilan(val minggu: Int, val hari: Int, val trimester: Int) {
    /** Bagian dari 40 minggu, 0..1, untuk bilah kemajuan. */
    val kemajuan: Float get() = ((minggu * 7 + hari) / HARI_KEHAMILAN.toFloat()).coerceIn(0f, 1f)

    /** Hari tersisa sampai HPL. */
    val sisaHari: Int get() = (HARI_KEHAMILAN - (minggu * 7 + hari)).toInt()
}

/**
 * Usia kehamilan pada [hariIni] berdasarkan [hpl]. Trimester 1 sampai minggu ke-13,
 * trimester 2 minggu ke-14 sampai 27, trimester 3 mulai minggu ke-28.
 * Null jika HPL tidak masuk akal (sudah lewat atau lebih dari 40 minggu lagi).
 */
fun usiaKehamilan(hpl: LocalDate, hariIni: LocalDate): UsiaKehamilan? {
    val sisa = ChronoUnit.DAYS.between(hariIni, hpl)
    if (sisa < 0 || sisa > HARI_KEHAMILAN) return null
    val berjalan = (HARI_KEHAMILAN - sisa).toInt()
    val minggu = berjalan / 7
    val trimester = when {
        minggu < 14 -> 1
        minggu < 28 -> 2
        else -> 3
    }
    return UsiaKehamilan(minggu, berjalan % 7, trimester)
}

/** "140 hari menuju HPL"; pada hari HPL sendiri "Hari ini HPL Bunda". */
fun labelSisaHpl(usia: UsiaKehamilan): String =
    if (usia.sisaHari == 0) "Hari ini HPL Bunda" else "${usia.sisaHari} hari menuju HPL"

/** "Minggu ke-24, trimester 2" */
fun labelUsia(usia: UsiaKehamilan): String = "Minggu ke-${usia.minggu}, trimester ${usia.trimester}"
