package com.maternatrack.app.ui.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.R
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.logic.formatPendek
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.BarAtas
import com.maternatrack.app.ui.components.DialogKonfirmasi
import com.maternatrack.app.ui.components.FormCatatan
import com.maternatrack.app.ui.components.KartuKosong
import com.maternatrack.app.ui.components.TombolGaris
import com.maternatrack.app.ui.components.TombolUtama
import com.maternatrack.app.ui.components.namaLengkap
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.isi

/**
 * Layar Form tambah/ubah. Tombol Batal (dan tombol kembali sistem) meminta konfirmasi
 * jika ada isian yang belum disimpan. Setelah tersimpan, [onSelesai] menutup layar.
 */
@Composable
fun FormScreen(
    onKembali: () -> Unit,
    onSelesai: (HasilSimpan) -> Unit,
    onBukaProfil: () -> Unit,
    viewModel: FormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val adaArahanSuplemen by viewModel.adaArahanSuplemen.collectAsStateWithLifecycle()
    var tanyaBuang by rememberSaveable { mutableStateOf(false) }
    val haptik = LocalHapticFeedback.current

    LaunchedEffect(viewModel) {
        viewModel.selesai.collect {
            haptik.performHapticFeedback(HapticFeedbackType.Confirm)
            onSelesai(it)
        }
    }
    // Getaran menolak setiap Simpan gagal validasi
    LaunchedEffect(viewModel.pemicuError) {
        if (viewModel.pemicuError > 0) haptik.performHapticFeedback(HapticFeedbackType.Reject)
    }

    fun cobaKeluar() {
        if (viewModel.adaPerubahan) tanyaBuang = true else onKembali()
    }
    BackHandler(enabled = viewModel.adaPerubahan) { tanyaBuang = true }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BarAtas(if (viewModel.modeUbah) "Ubah Catatan" else "Catat Makan", onKembali = ::cobaKeluar)

        when (viewModel.status) {
            StatusForm.MEMUAT -> Spacer(Modifier.weight(1f))
            StatusForm.TIDAK_DITEMUKAN -> Box(Modifier.weight(1f).padding(20.dp)) {
                KartuKosong(
                    gambar = R.drawable.art_piring_kosong,
                    judulKosong = "Catatan tidak ditemukan",
                    pesan = "Catatan ini mungkin sudah dihapus.",
                    aksi = "Kembali",
                    onAksi = onKembali
                )
            }
            StatusForm.SIAP -> {
                Column(
                    Modifier
                        .weight(1f)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    FormCatatan(
                        hariIni = viewModel.hariIni,
                        tanggal = viewModel.tanggal,
                        onTanggal = viewModel::ubahTanggal,
                        tanggalBercatatan = viewModel.tanggalBercatatan,
                        waktu = viewModel.waktu,
                        onWaktu = viewModel::ubahWaktu,
                        waktuSudahDicatat = viewModel.waktuSudahDicatat,
                        porsiTeks = viewModel.porsiTeks,
                        onPorsi = viewModel::ubahPorsi,
                        minumSuplemen = viewModel.minumSuplemen,
                        onSuplemen = viewModel::ubahSuplemen,
                        adaArahanSuplemen = adaArahanSuplemen,
                        onBukaProfil = onBukaProfil,
                        cerita = viewModel.cerita,
                        onCerita = viewModel::ubahCerita,
                        hasil = viewModel.hasil,
                        pemicuError = viewModel.pemicuError
                    )
                    Spacer(Modifier.height(20.dp))
                }
                BarAksi(
                    labelSimpan = when {
                        viewModel.modeUbah -> "Simpan Perubahan"
                        viewModel.tanggal == viewModel.hariIni -> "Simpan Catatan"
                        // Tombol menyebut tanggalnya saat Bunda mencatat untuk hari lain
                        else -> "Simpan untuk ${formatPendek(viewModel.tanggal)}"
                    },
                    modeUbah = viewModel.modeUbah,
                    menyimpan = viewModel.menyimpan,
                    onBatal = ::cobaKeluar,
                    onSimpan = viewModel::simpan
                )
            }
        }
    }

    if (tanyaBuang) {
        DialogKonfirmasi(
            judulDialog = "Buang perubahan?",
            pesan = "Isian yang belum disimpan akan hilang.",
            teksKonfirmasi = "Buang",
            onKonfirmasi = {
                tanyaBuang = false
                onKembali()
            },
            onBatal = { tanyaBuang = false }
        )
    }
}

/** Bar tombol di bawah layar: Batal dan Simpan, tetap terlihat saat isi digulir. */
@Composable
private fun BarAksi(
    labelSimpan: String,
    modeUbah: Boolean,
    menyimpan: Boolean,
    onBatal: () -> Unit,
    onSimpan: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MtColor.Bg)
    ) {
        HorizontalDivider(color = MtColor.Line)
        Row(
            Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TombolGaris("Batal", Icons.Rounded.Close, onBatal)
            TombolUtama(
                labelSimpan,
                onSimpan,
                Modifier.weight(1f),
                ikon = if (modeUbah) Icons.Rounded.CheckCircleOutline else Icons.Rounded.AddCircleOutline,
                aktif = !menyimpan
            )
        }
    }
}
