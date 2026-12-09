package com.maternatrack.app.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.R
import com.maternatrack.app.logic.formatKartu
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.logic.formatWaktuSimpan
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.BarAtas
import com.maternatrack.app.ui.components.Bubble
import com.maternatrack.app.ui.components.ChipStatus
import com.maternatrack.app.ui.components.CincinProgres
import com.maternatrack.app.ui.components.DialogKonfirmasi
import com.maternatrack.app.ui.components.KartuKosong
import com.maternatrack.app.ui.components.Suplemen
import com.maternatrack.app.ui.components.TombolGaris
import com.maternatrack.app.ui.components.TombolUtama
import com.maternatrack.app.ui.components.gambar
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.namaLengkap
import com.maternatrack.app.ui.components.warna
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul

/**
 * Detail satu catatan: seluruh informasi, tombol Ubah, dan tombol Hapus yang
 * selalu meminta konfirmasi lebih dulu.
 */
@Composable
fun DetailScreen(
    onKembali: () -> Unit,
    onUbah: (Long) -> Unit,
    onHapus: (CatatanMakan) -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tanyaHapus by rememberSaveable { mutableStateOf(false) }

    // Isi terakhir diingat agar layar tidak berubah menjadi "tidak ditemukan"
    // selama animasi keluar setelah catatan dihapus
    var terakhir by remember { mutableStateOf<DetailState.Ada?>(null) }
    LaunchedEffect(state) { (state as? DetailState.Ada)?.let { terakhir = it } }
    val tampil = (state as? DetailState.Ada) ?: terakhir

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        BarAtas("Detail Catatan", onKembali = onKembali)
        when {
            tampil != null -> {
                Column(
                    Modifier
                        .weight(1f)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    KartuJudul(tampil)
                    KartuIsiPiring(tampil.catatan, tampil.adaArahanSuplemen)
                    KartuCerita(tampil.catatan.cerita)
                    KartuHariItu(tampil)
                    InfoWaktu(tampil.catatan)
                }
                BarAksi(
                    onUbah = { onUbah(tampil.catatan.id) },
                    onHapus = { tanyaHapus = true }
                )
                if (tanyaHapus) {
                    val c = tampil.catatan
                    DialogKonfirmasi(
                        judulDialog = "Hapus catatan ini?",
                        pesan = "${c.waktu.namaLengkap} pada ${formatPanjang(c.tanggal)} akan dihapus dari riwayat.",
                        teksKonfirmasi = "Hapus",
                        onKonfirmasi = {
                            tanyaHapus = false
                            onHapus(c)
                        },
                        onBatal = { tanyaHapus = false }
                    )
                }
            }
            state == DetailState.TidakDitemukan -> Box(Modifier.weight(1f).padding(20.dp)) {
                KartuKosong(
                    gambar = R.drawable.art_piring_kosong,
                    judulKosong = "Catatan tidak ditemukan",
                    pesan = "Catatan ini mungkin sudah dihapus.",
                    aksi = "Kembali",
                    onAksi = onKembali
                )
            }
            else -> Spacer(Modifier.weight(1f))
        }
    }
}

/** Ilustrasi waktu makan besar, nama waktu makan, dan tanggalnya. */
@Composable
private fun KartuJudul(d: DetailState.Ada) {
    val c = d.catatan
    Row(
        Modifier
            .fillMaxWidth()
            .background(c.waktu.warna.mid, RoundedCornerShape(MtRadius.Lg))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(72.dp)
                .background(MtColor.Surface, RoundedCornerShape(MtRadius.Md)),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(c.waktu.gambar), null, Modifier.size(56.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(c.waktu.namaLengkap, style = judul(24), color = MtColor.Ink)
            Spacer(Modifier.height(2.dp))
            Text(formatKartu(c.tanggal, d.hariIni), style = isi(14, 700), color = MtColor.Ink)
        }
    }
}

/** Kelima kelompok makanan beserta porsinya, ditambah status suplemen. */
@Composable
private fun KartuIsiPiring(c: CatatanMakan, adaArahanSuplemen: Boolean) {
    Column(
        Modifier
            .kartu()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Isi piring", style = judul(16), color = MtColor.Ink)
        for (k in KelompokMakanan.entries) {
            val porsi = c.porsi[k]
            BarisKomponen(
                gambar = k.gambar,
                warnaMid = k.warna.mid,
                nama = k.label,
                contoh = k.contoh,
                nilai = if (porsi == null) "Tidak dicatat" else "$porsi porsi",
                menyala = porsi != null
            )
        }
        // Suplemen ditampilkan jika dihitung, atau jika catatan lama sempat mencatatnya
        if (adaArahanSuplemen || c.minumSuplemen) {
            HorizontalDivider(color = MtColor.Line)
            BarisKomponen(
                gambar = Suplemen.GAMBAR,
                warnaMid = Suplemen.warna.mid,
                nama = Suplemen.LABEL,
                contoh = "Sesuai arahan nakes",
                nilai = if (c.minumSuplemen) "Sudah diminum" else "Belum",
                menyala = c.minumSuplemen
            )
        }
    }
}

@Composable
private fun BarisKomponen(gambar: Int, warnaMid: Color, nama: String, contoh: String, nilai: String, menyala: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Bubble(gambar, if (menyala) warnaMid else MtColor.DayEmpty, ukuran = 40.dp, ukuranGambar = 26.dp, redup = !menyala)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(nama, style = isi(14, 800), color = if (menyala) MtColor.Ink else MtColor.InkMuted)
            Text(contoh, style = isi(12, 600), color = MtColor.InkMuted)
        }
        Text(nilai, style = isi(13, 800), color = if (menyala) MtColor.Ink else MtColor.InkMuted)
    }
}

@Composable
private fun KartuCerita(cerita: String) {
    Column(
        Modifier
            .kartu()
            .padding(16.dp)
    ) {
        Text("Cerita Bunda", style = judul(16), color = MtColor.Ink)
        Spacer(Modifier.height(10.dp))
        if (cerita.isBlank()) {
            Text("Tidak ada cerita untuk catatan ini.", style = isi(13, 600), color = MtColor.InkMuted)
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MtColor.Tint, RoundedCornerShape(MtRadius.Sm))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ChatBubbleOutline, null, tint = MtColor.Primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "“$cerita”",
                    style = isi(14, 700).copy(fontStyle = FontStyle.Italic),
                    color = MtColor.Ink
                )
            }
        }
    }
}

/** Kelengkapan seluruh hari pada tanggal catatan ini (gabungan semua waktu makan). */
@Composable
private fun KartuHariItu(d: DetailState.Ada) {
    val r = d.hariItu
    Row(
        Modifier
            .kartu()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CincinProgres(r.persentase)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Piring hari itu", style = judul(16), color = MtColor.Ink)
            Text(
                "${r.jumlahTerpenuhi} dari ${r.jumlahKomponen} kelompok gizi terpenuhi",
                style = isi(12, 700),
                color = MtColor.InkMuted
            )
        }
        ChipStatus(r)
    }
}

@Composable
private fun InfoWaktu(c: CatatanMakan) {
    if (c.dibuatPada <= 0L) return
    Column(Modifier.padding(horizontal = 4.dp)) {
        Text("Dicatat ${formatWaktuSimpan(c.dibuatPada)}", style = isi(12, 600), color = MtColor.InkMuted)
        if (c.diubahPada > c.dibuatPada) {
            Text("Terakhir diubah ${formatWaktuSimpan(c.diubahPada)}", style = isi(12, 600), color = MtColor.InkMuted)
        }
    }
}

@Composable
private fun BarAksi(onUbah: () -> Unit, onHapus: () -> Unit) {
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
            TombolGaris("Hapus", Icons.Rounded.DeleteOutline, onHapus, warna = MtColor.Error)
            TombolUtama("Ubah Catatan", onUbah, Modifier.weight(1f), ikon = Icons.Rounded.Edit)
        }
    }
}
