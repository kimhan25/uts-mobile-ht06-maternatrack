package com.maternatrack.app.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.maternatrack.app.MaternaTrackApplication
import com.maternatrack.app.ui.theme.MaternaTrackTheme
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Alur utama dari ujung ke ujung: tambah (dengan validasi), lihat daftar, buka detail,
 * ubah, batal hapus, lalu hapus. Database dikosongkan dan pengaturan dikembalikan ke default
 * sebelum test dimulai. Yang diuji adalah aplikasi setelah masuk ([AplikasiUtama]), sehingga
 * test tidak bergantung pada akun Google di perangkat uji.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AlurCrudTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun kosongkanDatabase() {
        val app = ApplicationProvider.getApplicationContext<MaternaTrackApplication>()
        runBlocking { app.container.catatanRepository.hapusSemua() }
        // Pengaturan default agar teks "x dari 6 kelompok" tidak bergantung pada sisa uji manual
        app.container.pengaturanRepository.ubahArahanSuplemen(true)
    }

    private fun tunggu(teks: String) = compose.waitUntilAtLeastOneExists(hasText(teks), 5_000)

    @Test
    fun tambahUbahHapus() {
        compose.setContent { MaternaTrackTheme { AplikasiUtama() } }
        // Dashboard memuat data dari database
        tunggu("Rekap 7 Hari")
        compose.onNodeWithText("Catat Makan").performClick()

        // Simpan tanpa isi piring ditolak dengan pesan kesalahan
        tunggu("Simpan Catatan")
        compose.onNodeWithText("Simpan Catatan").performClick()
        tunggu("Pilih minimal satu isi piring")

        // Isi valid tersimpan lalu kembali ke Dashboard dengan toast
        compose.onNodeWithContentDescription("Tambah Makanan pokok").performScrollTo().performClick()
        compose.onNodeWithText("Simpan Catatan").performClick()
        tunggu("Sarapan tercatat")
        // Catatan hari ini langsung tampil di kartu Piring hari ini di Beranda
        compose.onNode(hasText("Sarapan") and hasClickAction()).assertExists()

        // Daftar Riwayat menampilkan catatan; buka detailnya
        compose.onNodeWithContentDescription("Riwayat").performClick()
        tunggu("1 dari 6 kelompok gizi")
        compose.onNodeWithText("1 catatan").assertExists()
        // Baris yang sama juga ada di halaman Beranda yang masih tersusun di pager; keduanya
        // membuka catatan yang sama. Aksi klik lewat semantics: baris bisa di bawah navbar
        compose.onAllNodes(hasText("Sarapan") and hasClickAction())
            .onLast()
            .performSemanticsAction(SemanticsActions.OnClick)
        tunggu("Detail Catatan")
        compose.onNodeWithText("1 porsi").assertExists()

        // Form ubah memuat data lama dan menyimpan perubahan
        compose.onNodeWithText("Ubah Catatan").performClick()
        tunggu("Simpan Perubahan")
        compose.onNodeWithContentDescription("Tambah Sayur").performScrollTo().performClick()
        compose.onNodeWithText("Simpan Perubahan").performClick()
        tunggu("Sarapan diperbarui")
        tunggu("Detail Catatan")

        // Batal hapus: data tetap ada
        compose.onNodeWithText("Hapus").performClick()
        tunggu("Hapus catatan ini?")
        compose.onNode(hasText("Batal") and hasAnyAncestor(isDialog())).performClick()
        compose.onNodeWithText("Detail Catatan").assertExists()

        // Konfirmasi hapus: kembali ke daftar yang kini kosong
        compose.onNodeWithText("Hapus").performClick()
        tunggu("Hapus catatan ini?")
        compose.onNode(hasText("Hapus") and hasAnyAncestor(isDialog())).performClick()
        tunggu("Sarapan dihapus")
        tunggu("Belum ada catatan makan")
    }
}
