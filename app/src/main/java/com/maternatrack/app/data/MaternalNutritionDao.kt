package com.maternatrack.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/**
 * Akses tabel catatan gizi.
 * Fungsi yang mengembalikan Flow akan memancarkan ulang hasilnya setiap tabel berubah,
 * sehingga daftar dan ringkasan di layar otomatis diperbarui setelah tambah, ubah, atau hapus.
 */
@Dao
interface MaternalNutritionDao {

    @Insert
    suspend fun insert(record: MaternalNutritionRecordEntity): Long

    @Insert
    suspend fun insertAll(records: List<MaternalNutritionRecordEntity>)

    @Query("SELECT * FROM maternal_nutrition_record ORDER BY tanggal DESC, id ASC")
    fun observeAll(): Flow<List<MaternalNutritionRecordEntity>>

    @Query("SELECT * FROM maternal_nutrition_record WHERE id = :id")
    fun observeById(id: Long): Flow<MaternalNutritionRecordEntity?>

    @Query("SELECT * FROM maternal_nutrition_record WHERE id = :id")
    suspend fun getById(id: Long): MaternalNutritionRecordEntity?

    @Query("SELECT * FROM maternal_nutrition_record WHERE tanggal = :tanggal ORDER BY id ASC")
    suspend fun getByTanggal(tanggal: LocalDate): List<MaternalNutritionRecordEntity>

    /** Filter tanggal: semua catatan dari [awal] sampai [akhir] (keduanya ikut). */
    @Query(
        "SELECT * FROM maternal_nutrition_record " +
            "WHERE tanggal BETWEEN :awal AND :akhir ORDER BY tanggal DESC, id ASC"
    )
    fun observeByRentang(awal: LocalDate, akhir: LocalDate): Flow<List<MaternalNutritionRecordEntity>>

    @Query("SELECT MIN(tanggal) FROM maternal_nutrition_record")
    fun observeTanggalPertama(): Flow<LocalDate?>

    @Query("SELECT COUNT(*) FROM maternal_nutrition_record")
    fun observeCount(): Flow<Int>

    @Update
    suspend fun update(record: MaternalNutritionRecordEntity): Int

    @Delete
    suspend fun delete(record: MaternalNutritionRecordEntity): Int

    @Query("DELETE FROM maternal_nutrition_record")
    suspend fun deleteAll()
}
