package com.maternatrack.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.maternatrack.app.logic.dataSimulasi
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Seed data lewat callback Room: hanya berjalan saat file database baru dibuat.
 * Memakai file database terpisah agar database aplikasi di perangkat tidak tersentuh.
 */
@RunWith(AndroidJUnit4::class)
class DataSimulasiDatabaseTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val namaFile = "uji-data-simulasi.db"

    @After
    fun hapusFile() {
        context.deleteDatabase(namaFile)
    }

    @Test
    fun databaseBaruBerisiDataSimulasi() = runTest {
        val db = MaternaTrackDatabase.buat(context, isiDataSimulasi = true, namaFile = namaFile)
        val semua = db.maternalNutritionDao().observeAll().first()
        val hariIni = LocalDate.now()
        assertEquals(dataSimulasi(hariIni).size, semua.size)
        assertTrue(semua.all { it.tanggal <= hariIni })
        // Data hasil seed bisa dibaca kembali menjadi model tanpa kehilangan isi
        assertTrue(semua.all { it.keCatatan().porsi.isNotEmpty() || it.minumSuplemen })
        db.close()
    }

    @Test
    fun seedTidakDiulangSaatDatabaseDibukaLagi() = runTest {
        val pertama = MaternaTrackDatabase.buat(context, isiDataSimulasi = true, namaFile = namaFile)
        val dao = pertama.maternalNutritionDao()
        val jumlahAwal = dao.observeCount().first()
        dao.delete(dao.observeAll().first().first())
        pertama.close()

        // Dibuka lagi: callback onCreate tidak berjalan, jadi data pengguna tidak ditimpa
        val kedua = MaternaTrackDatabase.buat(context, isiDataSimulasi = true, namaFile = namaFile)
        assertEquals(jumlahAwal - 1, kedua.maternalNutritionDao().observeCount().first())
        kedua.close()
    }

    @Test
    fun tanpaSeedDatabaseKosong() = runTest {
        val db = MaternaTrackDatabase.buat(context, isiDataSimulasi = false, namaFile = namaFile)
        assertEquals(0, db.maternalNutritionDao().observeCount().first())
        db.close()
    }
}
