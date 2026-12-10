package com.maternatrack.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.maternatrack.app.model.WaktuMakan
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Menguji CRUD dan query DAO pada database di memori (terhapus setelah setiap test). */
@RunWith(AndroidJUnit4::class)
class MaternalNutritionDaoTest {

    private lateinit var db: MaternaTrackDatabase
    private lateinit var dao: MaternalNutritionDao

    private val hariIni = LocalDate.parse("2026-10-27")

    private fun record(
        tanggal: LocalDate = hariIni,
        waktu: WaktuMakan = WaktuMakan.SARAPAN,
        pokok: Int = 1,
        catatan: String = ""
    ) = MaternalNutritionRecordEntity(
        tanggal = tanggal,
        waktuMakan = waktu,
        porsiPokok = pokok,
        porsiHewani = 0,
        porsiNabati = 0,
        porsiSayur = 1,
        porsiBuah = 0,
        minumSuplemen = false,
        catatan = catatan,
        dibuatPada = 1,
        diubahPada = 1
    )

    @Before
    fun buka() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MaternaTrackDatabase::class.java).build()
        dao = db.maternalNutritionDao()
    }

    @After
    fun tutup() = db.close()

    @Test
    fun insertLaluReadById() = runTest {
        val id = dao.insert(record(catatan = "Sup bayam"))
        val hasil = dao.getById(id)
        assertEquals("Sup bayam", hasil?.catatan)
        assertEquals(hariIni, hasil?.tanggal)
        assertEquals(WaktuMakan.SARAPAN, hasil?.waktuMakan)
    }

    @Test
    fun readAllUrutTanggalTerbaru() = runTest {
        dao.insert(record(tanggal = hariIni.minusDays(2)))
        dao.insert(record(tanggal = hariIni))
        dao.insert(record(tanggal = hariIni.minusDays(1)))
        val semua = dao.observeAll().first()
        assertEquals(listOf(hariIni, hariIni.minusDays(1), hariIni.minusDays(2)), semua.map { it.tanggal })
    }

    @Test
    fun updateMengubahBaris() = runTest {
        val id = dao.insert(record())
        val lama = dao.getById(id)!!
        val baris = dao.update(lama.copy(porsiPokok = 3, catatan = "Diubah"))
        assertEquals(1, baris)
        val baru = dao.getById(id)!!
        assertEquals(3, baru.porsiPokok)
        assertEquals("Diubah", baru.catatan)
    }

    @Test
    fun deleteMenghapusBaris() = runTest {
        val id = dao.insert(record())
        dao.delete(dao.getById(id)!!)
        assertNull(dao.getById(id))
        assertEquals(0, dao.observeCount().first())
    }

    @Test
    fun filterRentangTanggal() = runTest {
        for (mundur in 0L..9L) dao.insert(record(tanggal = hariIni.minusDays(mundur)))
        val minggu = dao.observeByRentang(hariIni.minusDays(6), hariIni).first()
        assertEquals(7, minggu.size)
        assertTrue(minggu.all { it.tanggal >= hariIni.minusDays(6) && it.tanggal <= hariIni })
        assertEquals(hariIni.minusDays(9), dao.observeTanggalPertama().first())
    }

    @Test
    fun flowDiperbaruiSetelahPerubahan() = runTest {
        assertEquals(0, dao.observeCount().first())
        dao.insert(record())
        dao.insert(record(waktu = WaktuMakan.SIANG))
        assertEquals(2, dao.observeCount().first())
        dao.deleteAll()
        assertEquals(0, dao.observeCount().first())
    }

    @Test
    fun repositoryMengurutkanWaktuMakanDanMemetakanPorsi() = runTest {
        val repo = CatatanRepository(MutableStateFlow(dao))
        dao.insert(record(waktu = WaktuMakan.MALAM))
        dao.insert(record(waktu = WaktuMakan.SARAPAN, pokok = 2))
        val catatan = repo.catatanPadaTanggal(hariIni)
        assertEquals(listOf(WaktuMakan.SARAPAN, WaktuMakan.MALAM), catatan.map { it.waktu })
        assertEquals(2, catatan.first().porsi.values.first())
        assertEquals(2, catatan.first().porsi.size)
    }
}
