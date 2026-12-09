package com.maternatrack.app.ui.riwayat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.R
import com.maternatrack.app.logic.FilterStatus
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.AppBar
import com.maternatrack.app.ui.components.ChipFilter
import com.maternatrack.app.ui.components.DialogKalender
import com.maternatrack.app.ui.components.JudulLayar
import com.maternatrack.app.ui.components.KartuKosong
import com.maternatrack.app.ui.components.LayarUtama
import com.maternatrack.app.ui.components.RiwayatHariCard
import com.maternatrack.app.ui.components.TombolGaris
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * Daftar checklist harian dari database. Filter tanggal: minggu (panah), satu tanggal
 * (ketuk batang grafik atau pilih dari kalender). Filter status: Semua, Lengkap, Belum lengkap.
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
    val scope = rememberCoroutineScope()

    LayarUtama(listState) {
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
                onPilihTanggal = viewModel::pilihTanggal,
                onBukaKalender = { kalenderTerbuka = true }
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
                    Text(
                        "${s.jumlahCatatan} catatan",
                        style = isi(13, 800),
                        color = MtColor.InkMuted
                    )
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

        if (s.hari.isEmpty()) {
            item(key = "kosong_filter") {
                val pesan = when {
                    s.hariDalamRentang == 0 && s.tanggalDipilih != null -> "Belum ada catatan pada tanggal ini."
                    s.hariDalamRentang == 0 -> "Belum ada catatan di rentang tanggal ini."
                    s.filter == FilterStatus.LENGKAP -> "Belum ada hari yang lengkap di rentang ini."
                    else -> "Semua hari di rentang ini sudah lengkap. Hebat, Bunda!"
                }
                KartuKosong(
                    gambar = R.drawable.art_piring_kosong,
                    judulKosong = "Tidak ada yang cocok",
                    pesan = pesan
                )
            }
        } else {
            // Satu kartu per tanggal; animateItem membuat kartu bergeser halus saat filter berubah
            items(s.hari, key = { "hari_${it.tanggal}" }) { hari ->
                RiwayatHariCard(
                    ringkasan = hari,
                    hariIni = s.hariIni,
                    onBukaCatatan = onBukaCatatan,
                    onRincianHari = { onRincianHari(hari.tanggal) },
                    modifier = Modifier.animateItem()
                )
            }
        }

        // Menelusuri riwayat lebih lama tanpa harus naik ke tombol panah di atas
        if (s.bisaMundur && s.tanggalDipilih == null) {
            item(key = "minggu_sebelumnya") {
                TombolGaris(
                    "Lihat minggu sebelumnya",
                    Icons.Rounded.History,
                    onKlik = {
                        viewModel.mingguSebelumnya()
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                )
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

/** Penanda filter satu tanggal, dengan jalan pintas kembali ke tampilan satu minggu. */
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
            "Seminggu",
            style = isi(13, 800),
            color = MtColor.Primary,
            modifier = Modifier
                .clip(RoundedCornerShape(MtRadius.Xs))
                .clickable(role = Role.Button, onClickLabel = "Tampilkan satu minggu", onClick = onHapus)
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
