package com.maternatrack.app.ui.beranda

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.logic.KomponenTerlewat
import com.maternatrack.app.logic.RekapCatatan
import com.maternatrack.app.model.KomponenGizi
import com.maternatrack.app.model.StatusHarian
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.AppBar
import com.maternatrack.app.ui.components.BarisPetak
import com.maternatrack.app.ui.components.Bubble
import com.maternatrack.app.ui.components.CentangHijau
import com.maternatrack.app.ui.components.EdukasiCard
import com.maternatrack.app.ui.components.HeaderCard
import com.maternatrack.app.ui.components.JudulBagian
import com.maternatrack.app.ui.components.PetakStatistik
import com.maternatrack.app.ui.components.PiringHariIniCard
import com.maternatrack.app.ui.components.TombolUtama
import com.maternatrack.app.ui.components.gambar
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.namaJudul
import com.maternatrack.app.ui.components.LayarUtama
import com.maternatrack.app.ui.components.warna
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate

/**
 * Dashboard: nama dan deskripsi aplikasi, piring hari ini, tombol ke form,
 * dan rekap seluruh catatan dari database (jumlah catatan, komponen tercatat,
 * persentase checklist, komponen yang paling sering belum dicatat).
 */
@Composable
fun BerandaScreen(
    listState: LazyListState,
    pemicuLompat: Int,
    onCatat: () -> Unit,
    onRiwayat: () -> Unit,
    onEdukasi: () -> Unit,
    onMateriKomponen: (KomponenGizi?) -> Unit,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state

    LayarUtama(listState) {
        item(key = "appbar") { AppBar(deskripsi = "Checklist edukatif gizi selama hamil") }
        item(key = "header") {
            HeaderCard(
                hariIni = s?.hariIni ?: LocalDate.now(),
                lengkap = s?.ringkasanHariIni?.status == StatusHarian.LENGKAP,
                pemicuLompat = pemicuLompat
            )
        }
        // Konten berbasis database baru tampil setelah data pertama datang agar tidak berkedip "0"
        if (s != null) {
            item(key = "piring") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PiringHariIniCard(s.ringkasanHariIni, s.adaArahanSuplemen)
                    TombolUtama(
                        "Catat ${s.waktuBerikutnya.namaJudul}",
                        onCatat,
                        ikon = Icons.Rounded.AddCircleOutline
                    )
                }
            }
            item(key = "rekap") {
                Column {
                    JudulBagian(
                        "Rekap Catatan",
                        tautan = "Lihat riwayat",
                        onTautan = onRiwayat
                    )
                    Spacer(Modifier.height(12.dp))
                    KartuRekap(s.rekap, onMateriKomponen)
                }
            }
            item(key = "edukasi") {
                EdukasiCard(s.pesanEdukasi, onLihatSemua = onEdukasi)
            }
        }
    }
}

@Composable
private fun KartuRekap(rekap: RekapCatatan, onMateriKomponen: (KomponenGizi?) -> Unit) {
    Column(
        Modifier
            .kartu()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BarisPetak {
            PetakStatistik("${rekap.jumlahCatatan}", "Catatan makan", Modifier.weight(1f))
            PetakStatistik("${rekap.komponenTercatat}/${rekap.komponenTarget}", "Komponen tercatat", Modifier.weight(1f))
            PetakStatistik("${rekap.persentase}%", "Kelengkapan", Modifier.weight(1f))
        }
        HorizontalDivider(color = MtColor.Line)
        val terlewat = rekap.terlewat
        when {
            rekap.jumlahHari == 0 -> Text(
                "Rekap muncul setelah Bunda menyimpan catatan makan pertama.",
                style = isi(13, 600),
                color = MtColor.InkMuted
            )
            terlewat == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CentangHijau(animasi = false)
                Spacer(Modifier.width(12.dp))
                Text(
                    "Semua komponen tercatat di setiap hari. Hebat, Bunda!",
                    style = isi(13, 700),
                    color = MtColor.Ink
                )
            }
            else -> BarisTerlewat(terlewat, onKlik = { onMateriKomponen(terlewat.komponen) })
        }
    }
}

/** Komponen yang paling sering belum dicatat; ketuk untuk membaca materinya. */
@Composable
private fun BarisTerlewat(terlewat: KomponenTerlewat, onKlik: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(MtRadius.Sm))
            .clickable(role = Role.Button, onClickLabel = "Baca materi ${terlewat.komponen.label}", onClick = onKlik),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Bubble(terlewat.komponen.gambar, terlewat.komponen.warna.mid, ukuran = 48.dp, ukuranGambar = 32.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Paling sering terlewat", style = isi(12, 700), color = MtColor.InkMuted)
            Text(terlewat.komponen.label, style = judul(16), color = MtColor.Ink)
            Text(
                "Belum tercatat di ${terlewat.jumlahHari} dari ${terlewat.dariHari} hari",
                style = isi(12, 700),
                color = terlewat.komponen.warna.deep
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MtColor.InkMuted,
            modifier = Modifier.size(24.dp)
        )
    }
}
