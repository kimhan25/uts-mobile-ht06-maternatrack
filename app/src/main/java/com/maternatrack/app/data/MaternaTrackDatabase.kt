package com.maternatrack.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.maternatrack.app.logic.dataSimulasi
import java.time.LocalDate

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

        /**
         * @param isiDataSimulasi true untuk mengisi data simulasi sekali saja, tepat saat file
         * database pertama kali dibuat (pemasangan baru). Data milik pengguna tidak pernah ditimpa.
         * @param namaFile hanya diganti oleh test agar tidak menyentuh database aplikasi.
         */
        fun buat(context: Context, isiDataSimulasi: Boolean, namaFile: String = NAMA_FILE): MaternaTrackDatabase =
            Room.databaseBuilder(context.applicationContext, MaternaTrackDatabase::class.java, namaFile)
                .apply { if (isiDataSimulasi) addCallback(IsiDataSimulasi) }
                .build()
    }
}

/**
 * Seed data: dijalankan Room di dalam transaksi pembuatan tabel, sebelum query pertama
 * dijawab, sehingga layar langsung menerima data lengkap tanpa berkedip kosong.
 */
private object IsiDataSimulasi : RoomDatabase.Callback() {
    private const val TABEL = "maternal_nutrition_record"

    override fun onCreate(db: SupportSQLiteDatabase) {
        val konversi = Converters()
        for (catatan in dataSimulasi(LocalDate.now())) {
            val e = catatan.keEntity()
            val nilai = ContentValues().apply {
                put("tanggal", konversi.tanggalKeAngka(e.tanggal))
                put("waktu_makan", konversi.waktuKeTeks(e.waktuMakan))
                put("porsi_pokok", e.porsiPokok)
                put("porsi_hewani", e.porsiHewani)
                put("porsi_nabati", e.porsiNabati)
                put("porsi_sayur", e.porsiSayur)
                put("porsi_buah", e.porsiBuah)
                put("minum_suplemen", e.minumSuplemen)
                put("catatan", e.catatan)
                put("dibuat_pada", e.dibuatPada)
                put("diubah_pada", e.diubahPada)
            }
            db.insert(TABEL, SQLiteDatabase.CONFLICT_ABORT, nilai)
        }
    }
}
