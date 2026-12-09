package com.maternatrack.app.ui.riwayat

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.ui.graphics.graphicsLayer
import com.maternatrack.app.logic.Urutan
import com.maternatrack.app.logic.formatPendek
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.R
import com.maternatrack.app.logic.FilterStatus
import com.maternatrack.app.logic.formatBulanPanjang
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.AppBar
import com.maternatrack.app.ui.components.ChipFilter
import com.maternatrack.app.ui.components.DialogKalender
import com.maternatrack.app.ui.components.JudulLayar
import com.maternatrack.app.ui.components.KartuKosong
import com.maternatrack.app.ui.components.LayarUtama
import com.maternatrack.app.ui.components.RiwayatHariCard
import com.maternatrack.app.ui.components.ketukTekan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul

/**
 * Riwayat: grafik minggu di atas, lalu seluruh catatan dikelompokkan per bulan. Judul bulan
 * menempel saat digulir dan bisa diketuk untuk membuka atau menutup isinya (bawaan: hanya bulan
 * pertama terbuka). Urutan Terbaru/Terlama. Filter: tanggal (batang grafik atau kalender),
 * status kelengkapan, dan "Ada cerita" untuk melihat semua cerita Bunda sekaligus.
 */
@Composable
fun RiwayatScreen(
    listState: LazyListState,
    onCatat: () -> Unit,
    onBukaCatatan: (Long) -> Unit,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state
    var kalenderTerbuka by rememberSaveable { mutableStateOf(false) }

    // Jarak lebih rapat karena daftar berisi banyak kartu hari
    LayarUtama(listState, jarak = 16.dp) {
        item(key = "appbar") { AppBar() }
        item(key = "judul") {
            JudulLayar("Riwayat Makan")
        }
        if (s == null) return@LayarUtama

        if (s.databaseKosong) {
            item(key = "kosong") {
                KartuKosong(
                    gambar = R.drawable.art_piring_kosong,
                    judulKosong = "Belum ada catatan makan",
                    pesan = "Catatan makan Bunda akan muncul di sini, dikelompokkan per hari.",
                    aksi = "Catat makan pertama",
                    onAksi = onCatat
                )
            }
            return@LayarUtama
        }

        item(key = "minggu") {
            KartuMingguan(
                rekap = s.rekap,
                mundur = s.mundur,
                hariIni = s.hariIni,
                tanggalDipilih = s.tanggalDipilih,
                bisaMundur = s.bisaMundur,
                bisaMaju = s.bisaMaju,
                onMundur = viewModel::mingguSebelumnya,
                onMaju = viewModel::mingguBerikutnya,
                onPilihTanggal = viewModel::pilihTanggal
            )
        }
        item(key = "filter") {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Catatan Makan",
                        style = judul(20),
                        color = MtColor.Ink,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    TombolUrutan(s.pilihan.urutan, onKlik = viewModel::ubahUrutan)
                }
                Spacer(Modifier.height(12.dp))
                // Semua filter terlihat sekaligus dalam dua baris (tidak digeser ke samping agar tidak
                // berebut gestur dengan geser antar tab): status kelengkapan, lalu tanggal dan cerita
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (f in FilterStatus.entries) {
                        ChipFilter(f.label, dipilih = f == s.pilihan.filter, onKlik = { viewModel.pilihFilter(f) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val t = s.tanggalDipilih
                    if (t == null) {
                        ChipFilter("Tanggal", dipilih = false, onKlik = { kalenderTerbuka = true }, ikon = Icons.Rounded.CalendarMonth)
                    } else {
                        ChipFilter(
                            formatPendek(t),
                            dipilih = true,
                            onKlik = viewModel::hapusPilihanTanggal,
                            ikon = Icons.Rounded.CalendarMonth,
                            ikonAkhir = Icons.Rounded.Close
                        )
                    }
                    ChipFilter(
                        "Ada cerita",
                        dipilih = s.pilihan.hanyaBercerita,
                        onKlik = viewModel::ubahHanyaBercerita,
                        ikon = Icons.Rounded.ChatBubbleOutline
                    )
                }
            }
        }

        if (s.bulan.isEmpty()) {
            item(key = "kosong_filter") {
                val pesan = when {
                    s.hariSebelumFilter == 0 -> "Belum ada catatan pada tanggal ini."
                    s.pilihan.hanyaBercerita -> "Belum ada catatan yang berisi cerita di sini."
                    s.pilihan.filter == FilterStatus.LENGKAP -> "Belum ada hari yang lengkap di sini."
                    else -> "Semua hari di sini sudah lengkap. Hebat, Bunda!"
                }
                KartuKosong(
                    gambar = R.drawable.art_piring_kosong,
                    judulKosong = "Tidak ada yang cocok",
                    pesan = pesan
                )
            }
        } else {
            for (b in s.bulan) {
                val terbuka = b.bulan in s.bulanTerbuka
                // Judul bulan menempel di puncak layar dan bisa diketuk untuk membuka atau menutup isinya
                stickyHeader(key = "bulan_${b.bulan}") {
                    JudulBulan(
                        formatBulanPanjang(b.bulan),
                        b.jumlahCatatan,
                        terbuka = terbuka,
                        onKlik = { viewModel.bukaTutupBulan(b.bulan, s.bulanTerbuka) }
                    )
                }
                if (terbuka) {
                    // animateItem membuat kartu bergeser halus saat filter, urutan, atau bulan berubah
                    items(b.hari, key = { "hari_${it.ringkasan.tanggal}" }) { hari ->
                        RiwayatHariCard(
                            ringkasan = hari.ringkasan,
                            catatan = hari.tampil,
                            hariIni = s.hariIni,
                            onBukaCatatan = onBukaCatatan,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    val pertama = s?.tanggalPertama
    if (kalenderTerbuka && pertama != null) {
        DialogKalender(
            judulDialog = "Lihat catatan tanggal",
            awal = pertama,
            akhir = s.hariIni,
            // Kalender dibuka pada tanggal yang sedang ditampilkan, bukan selalu hari ini
            terpilih = s.tanggalDipilih ?: s.rekap.akhir,
            onPilih = { t ->
                kalenderTerbuka = false
                viewModel.lompatKeTanggal(t)
            },
            onTutup = { kalenderTerbuka = false },
            penanda = s.persenPerTanggal
        )
    }
}

/** Tombol urutan: Terbaru atau Terlama, ketuk untuk membalik. */
@Composable
private fun TombolUrutan(urutan: Urutan, onKlik: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 40.dp)
            .ketukTekan(CircleShape, onClickLabel = "Ubah urutan", onClick = onKlik)
            .border(1.5.dp, MtColor.Line, CircleShape)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.SwapVert, null, tint = MtColor.Primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        AnimatedContent(targetState = urutan.label, label = "labelUrutan") { label ->
            Text(label, style = isi(13, 800), color = MtColor.Ink)
        }
    }
}

/** Judul bulan yang menempel: nama bulan, jumlah catatan, dan panah buka/tutup. */
@Composable
private fun JudulBulan(bulan: String, jumlah: Int, terbuka: Boolean, onKlik: () -> Unit) {
    val putar by animateFloatAsState(if (terbuka) 180f else 0f, label = "panahBulan")
    Row(
        Modifier
            .fillMaxWidth()
            .background(MtColor.Bg)
            .padding(vertical = 4.dp)
            .ketukTekan(
                RoundedCornerShape(MtRadius.Sm),
                onClickLabel = if (terbuka) "Tutup $bulan" else "Buka $bulan",
                skalaTekan = 0.98f,
                onClick = onKlik
            )
            .padding(vertical = 8.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(bulan, style = judul(17), color = MtColor.Ink, modifier = Modifier.weight(1f))
        Text("$jumlah catatan", style = isi(13, 800), color = MtColor.InkMuted)
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Rounded.KeyboardArrowDown,
            null,
            tint = MtColor.InkMuted,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = putar }
        )
    }
}

/** Ilustrasi kecil + pesan di kotak hijau muda, dipakai oleh kartu mingguan. */
@Composable
internal fun PesanMingguan(pesan: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MtColor.LimeMid, RoundedCornerShape(MtRadius.Md))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.art_sayur), null, Modifier.size(32.dp))
        Spacer(Modifier.width(10.dp))
        Text(pesan, style = isi(13, 700), color = MtColor.Ink)
    }
}

/** Jarak vertikal standar antar bagian kartu mingguan. */
internal val JarakKartu = 16.dp

@Composable
internal fun Spasi() = Spacer(Modifier.height(JarakKartu))
