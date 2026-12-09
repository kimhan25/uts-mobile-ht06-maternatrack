package com.maternatrack.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.maternatrack.app.model.WaktuMakan
import java.time.LocalDate

/**
 * Satu baris tabel catatan gizi: satu kali makan pada satu tanggal.
 *
 * Kolom porsi bernilai 0 jika kelompok itu tidak dimakan, 1 sampai 5 jika dimakan.
 * - Kelompok makanan pokok: [porsiPokok]
 * - Sayur dan buah: [porsiSayur], [porsiBuah]
 * - Sumber protein: [porsiHewani], [porsiNabati]
 *
 * Indeks pada tanggal mempercepat filter rentang tanggal di layar Riwayat.
 */
@Entity(
    tableName = "maternal_nutrition_record",
    indices = [Index(value = ["tanggal"])]
)
data class MaternalNutritionRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tanggal: LocalDate,
    @ColumnInfo(name = "waktu_makan")
    val waktuMakan: WaktuMakan,
    @ColumnInfo(name = "porsi_pokok")
    val porsiPokok: Int,
    @ColumnInfo(name = "porsi_hewani")
    val porsiHewani: Int,
    @ColumnInfo(name = "porsi_nabati")
    val porsiNabati: Int,
    @ColumnInfo(name = "porsi_sayur")
    val porsiSayur: Int,
    @ColumnInfo(name = "porsi_buah")
    val porsiBuah: Int,
    /** Status suplemen sesuai arahan tenaga kesehatan (sudah diminum atau belum). */
    @ColumnInfo(name = "minum_suplemen")
    val minumSuplemen: Boolean,
    val catatan: String,
    /** Waktu dibuat dan terakhir diubah, dalam milidetik sejak epoch. */
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long,
    @ColumnInfo(name = "diubah_pada")
    val diubahPada: Long
)
