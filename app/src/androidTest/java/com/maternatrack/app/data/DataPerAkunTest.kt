package com.maternatrack.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.model.WaktuMakan
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Data dipisah per akun: akun yang baru mendaftar mulai kosong (tanpa data simulasi) dan
 * catatan serta pengaturan akun lain di ponsel yang sama tidak ikut terlihat.
 */
@RunWith(AndroidJUnit4::class)
class DataPerAkunTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val akunA = "uji_akun_a"
    private val akunB = "uji_akun_b"
    private val dibuka = mutableListOf<MaternaTrackDatabase>()

    private fun buka(uid: String) =
        MaternaTrackDatabase.buat(context, MaternaTrackDatabase.namaFileUntuk(uid)).also { dibuka += it }

    @After
    fun bersihkan() {
        dibuka.forEach { it.close() }
        for (uid in listOf(akunA, akunB)) {
            context.deleteDatabase(MaternaTrackDatabase.namaFileUntuk(uid))
            context.deleteSharedPreferences("pengaturan_$uid")
        }
    }

    @Test
    fun akunBaruMulaiKosongDanCatatanTidakTercampur() = runTest {
        val dbA = buka(akunA)
        val dbB = buka(akunB)
        val aktif = MutableStateFlow(dbA.maternalNutritionDao())
        val repo = CatatanRepository(aktif)

        assertTrue(repo.semuaCatatan.first().isEmpty())
        repo.tambah(
            CatatanMakan(
                id = 0,
                tanggal = LocalDate.parse("2026-12-10"),
                waktu = WaktuMakan.SARAPAN,
                porsi = mapOf(KelompokMakanan.POKOK to 1),
                minumSuplemen = false,
                cerita = "Nasi dan sayur"
            )
        )
        assertEquals(1, repo.semuaCatatan.first().size)

        // Beralih ke akun B: daftar yang sama langsung membaca database B yang masih kosong
        aktif.value = dbB.maternalNutritionDao()
        assertTrue(repo.semuaCatatan.first().isEmpty())

        // Kembali ke akun A: catatannya masih ada
        aktif.value = dbA.maternalNutritionDao()
        assertEquals("Nasi dan sayur", repo.semuaCatatan.first().single().cerita)
    }

    @Test
    fun pengaturanDanTandaPerkenalanTerpisahPerAkun() {
        val pengaturan = PengaturanRepository(context)
        pengaturan.gunakanAkun(akunA)
        pengaturan.selesaikanKenalan("Mei", LocalDate.parse("2027-04-01"), adaArahanSuplemen = false)
        assertTrue(pengaturan.sudahKenalan.value)

        pengaturan.gunakanAkun(akunB)
        assertFalse(pengaturan.sudahKenalan.value)
        assertEquals("", pengaturan.nama.value)
        assertEquals(null, pengaturan.hpl.value)
        assertTrue(pengaturan.adaArahanSuplemen.value)

        pengaturan.gunakanAkun(akunA)
        assertTrue(pengaturan.sudahKenalan.value)
        assertEquals("Mei", pengaturan.nama.value)
        assertFalse(pengaturan.adaArahanSuplemen.value)
    }
}
