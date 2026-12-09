package com.maternatrack.app.ui.riwayat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.EditCalendar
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
import com.maternatrack.app.logic.formatPanjang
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
import java.time.LocalDate

/**
 * Riwayat: grafik minggu di atas, lalu seluruh catatan dari yang terbaru, dikelompokkan per
 * bulan dengan judul bulan yang menempel saat digulir. Filter tanggal: ketuk batang grafik
 * atau tombol "Pilih tanggal". Filter status: Semua, Lengkap, Belum lengkap.
 */
@Composable
fun RiwayatScreen(
    listState: LazyListState,
    onCatat: () -> Unit,
    onBukaCatatan: (Long) -> Unit,
    onRincianHari: (LocalDate) -> Unit,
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
                    TombolPilihTanggal(onKlik = { kalenderTerbuka = true })
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (f in FilterStatus.entries) {
                        ChipFilter(f.label, dipilih = f == s.filter, onKlik = { viewModel.pilihFilter(f) })
                    }
                }
                AnimatedVisibility(
                    visible = s.tanggalDipilih != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    s.tanggalDipilih?.let { PenandaTanggal(it, onHapus = viewModel::hapusPilihanTanggal) }
                }
            }
        }

        if (s.bulan.isEmpty()) {
            item(key = "kosong_filter") {
                val pesan = when {
                    s.hariSebelumFilterStatus == 0 -> "Belum ada catatan pada tanggal ini."
                    s.filter == FilterStatus.LENGKAP -> "Belum ada hari yang lengkap di sini."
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
                // Judul bulan menempel di puncak layar selama kartu bulan itu masih terlihat
                stickyHeader(key = "bulan_${b.bulan}") {
                    JudulBulan(formatBulanPanjang(b.bulan), b.jumlahCatatan)
                }
                // animateItem membuat kartu bergeser halus saat filter berubah
                items(b.hari, key = { "hari_${it.tanggal}" }) { hari ->
                    RiwayatHariCard(
                        ringkasan = hari,
                        hariIni = s.hariIni,
                        onBukaCatatan = onBukaCatatan,
                        onRincianHari = { onRincianHari(hari.tanggal) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    val pertama = s?.tanggalPertama
    if (kalenderTerbuka && pertama != null) {
        DialogKalender(
            judulDialog = "Lihat catatan tanggal",
            teksKonfirmasi = "Tampilkan",
            awal = pertama,
            akhir = s.hariIni,
            // Kalender dibuka pada tanggal yang sedang ditampilkan, bukan selalu hari ini
            terpilih = s.tanggalDipilih ?: s.rekap.akhir,
            onPilih = { t ->
                kalenderTerbuka = false
                viewModel.lompatKeTanggal(t)
            },
            onTutup = { kalenderTerbuka = false }
        )
    }
}

/** Tombol bergaris kecil di samping judul "Catatan Makan" untuk membuka kalender. */
@Composable
private fun TombolPilihTanggal(onKlik: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 40.dp)
            .ketukTekan(CircleShape, onClickLabel = "Pilih tanggal", onClick = onKlik)
            .border(1.5.dp, MtColor.Line, CircleShape)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.CalendarMonth, null, tint = MtColor.Primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Pilih tanggal", style = isi(13, 800), color = MtColor.Ink)
    }
}

/** Judul bulan yang menempel: nama bulan dan jumlah catatan di bulan itu. */
@Composable
private fun JudulBulan(bulan: String, jumlah: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MtColor.Bg)
            .padding(top = 8.dp, bottom = 4.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(bulan, style = judul(17), color = MtColor.Ink, modifier = Modifier.weight(1f))
        Text("$jumlah catatan", style = isi(13, 800), color = MtColor.InkMuted)
    }
}

/** Penanda filter satu tanggal, dengan jalan pintas kembali ke semua tanggal. */
@Composable
private fun PenandaTanggal(tanggal: LocalDate, onHapus: () -> Unit) {
    Row(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .background(MtColor.SkyTint, RoundedCornerShape(MtRadius.Sm))
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.EditCalendar, null, tint = MtColor.SkyDeep, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Menampilkan", style = isi(11, 700), color = MtColor.SkyDeep)
            Text(formatPanjang(tanggal), style = isi(13, 800), color = MtColor.SkyDeep)
        }
        Text(
            "Semua tanggal",
            style = isi(13, 800),
            color = MtColor.Primary,
            modifier = Modifier
                .ketukTekan(RoundedCornerShape(MtRadius.Xs), onClickLabel = "Tampilkan semua tanggal", onClick = onHapus)
                .padding(horizontal = 10.dp, vertical = 12.dp)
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
