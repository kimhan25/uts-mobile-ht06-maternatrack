package com.maternatrack.app.data

import androidx.room.TypeConverter
import com.maternatrack.app.model.WaktuMakan
import java.time.LocalDate

/**
 * SQLite hanya mengenal angka dan teks, jadi tipe Kotlin diubah sebelum disimpan.
 * - LocalDate disimpan sebagai epoch day (jumlah hari sejak 1 Jan 1970) agar bisa
 *   dibandingkan dengan BETWEEN dan diurutkan langsung oleh database.
 * - WaktuMakan disimpan sebagai nama enum ("SARAPAN") agar tetap terbaca dan aman
 *   walaupun urutan enum berubah.
 */
class Converters {
    @TypeConverter
    fun tanggalKeAngka(tanggal: LocalDate): Long = tanggal.toEpochDay()

    @TypeConverter
    fun angkaKeTanggal(hari: Long): LocalDate = LocalDate.ofEpochDay(hari)

    @TypeConverter
    fun waktuKeTeks(waktu: WaktuMakan): String = waktu.name

    @TypeConverter
    fun teksKeWaktu(teks: String): WaktuMakan = WaktuMakan.valueOf(teks)
}
