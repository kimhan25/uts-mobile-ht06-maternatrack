package com.maternatrack.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.maternatrack.app.data.Akun
import com.maternatrack.app.logic.hplDariMinggu
import com.maternatrack.app.ui.kenalan.LayarKenalan
import com.maternatrack.app.ui.theme.MaternaTrackTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Perkenalan setelah login pertama: tiga langkah dan jawaban yang dikirim saat selesai. */
@RunWith(AndroidJUnit4::class)
class PerkenalanTest {

    @get:Rule
    val compose = createComposeRule()

    private val akun = Akun(uid = "uji", namaLengkap = "Siti Aminah", email = "siti@contoh.id")

    private data class Jawaban(val nama: String, val hpl: LocalDate?, val arahan: Boolean)

    private fun tampilkan(onSelesai: (Jawaban) -> Unit) {
        compose.setContent {
            MaternaTrackTheme {
                LayarKenalan(
                    akun = akun,
                    namaAwal = "Siti",
                    hplAwal = null,
                    arahanAwal = true,
                    onSelesai = { n, h, a -> onSelesai(Jawaban(n, h, a)) },
                    onGantiAkun = {}
                )
            }
        }
    }

    @Test
    fun usiaKandunganMenjadiHpl() {
        var hasil: Jawaban? = null
        tampilkan { hasil = it }

        // Langkah 1: nama awal dari akun Google bisa diganti
        compose.onNodeWithText("Halo! Bunda ingin dipanggil siapa?").assertIsDisplayed()
        compose.onNodeWithContentDescription("Nama panggilan").performTextReplacement("Ina")
        compose.onNodeWithText("Lanjut").performClick()

        // Langkah 2: bawaan 12 minggu, ditambah satu menjadi 13 minggu (trimester 1)
        compose.onNodeWithText("12").assertIsDisplayed()
        compose.onNodeWithContentDescription("Tambah satu minggu").performClick()
        compose.onNodeWithText("13").assertIsDisplayed()
        compose.onNodeWithText("Lanjut").performClick()

        // Langkah 3: arahan suplemen awal "Ya", diganti "Tidak ada"
        compose.onNodeWithText("Ya, ada arahan").assertIsSelected()
        compose.onNodeWithText("Tidak ada").performClick()
        compose.onNodeWithText("Mulai mencatat").performClick()

        assertEquals(Jawaban("Ina", hplDariMinggu(13, LocalDate.now()), false), hasil)
    }

    @Test
    fun usiaKandunganBolehDikosongkan() {
        var hasil: Jawaban? = null
        tampilkan { hasil = it }

        compose.onNodeWithText("Lanjut").performClick()
        compose.onNodeWithText("Nanti saja").performClick()
        compose.onNodeWithText("Mulai mencatat").performClick()

        assertEquals("Siti", hasil?.nama)
        assertNull(hasil?.hpl)
        assertEquals(true, hasil?.arahan)
    }
}
