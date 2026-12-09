package com.maternatrack.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Database lokal aplikasi. Menghubungkan Entity dengan DAO.
 * Skema setiap versi diekspor ke folder app/schemas agar perubahan tabel bisa dilacak.
 */
@Database(entities = [MaternalNutritionRecordEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class MaternaTrackDatabase : RoomDatabase() {

    abstract fun maternalNutritionDao(): MaternalNutritionDao

    companion object {
        private const val NAMA_FILE = "maternatrack.db"

        fun buat(context: Context): MaternaTrackDatabase =
            Room.databaseBuilder(context.applicationContext, MaternaTrackDatabase::class.java, NAMA_FILE)
                .build()
    }
}
