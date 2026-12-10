package com.maternatrack.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Database lokal aplikasi. Menghubungkan Entity dengan DAO.
 * Skema setiap versi diekspor ke folder app/schemas agar perubahan tabel bisa dilacak.
 *
 * Setiap akun Google punya file database sendiri ([namaFileUntuk]), sehingga akun yang baru
 * mendaftar mulai dari catatan kosong dan catatan akun lain di ponsel yang sama tidak tercampur.
 */
@Database(entities = [MaternalNutritionRecordEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class MaternaTrackDatabase : RoomDatabase() {

    abstract fun maternalNutritionDao(): MaternalNutritionDao

    companion object {
        /** File database bersama dari versi sebelum ada login; berisi data simulasi, dihapus. */
        const val NAMA_FILE_LAMA = "maternatrack.db"

        /** File database satu akun; tanpa akun (hanya dipakai test) memakai file "tamu". */
        fun namaFileUntuk(uid: String?): String = "maternatrack_${uid ?: "tamu"}.db"

        fun buat(context: Context, namaFile: String): MaternaTrackDatabase =
            Room.databaseBuilder(context.applicationContext, MaternaTrackDatabase::class.java, namaFile).build()
    }
}
