package com.maternatrack.app.ui.riwayat

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.R
import com.maternatrack.app.logic.FilterStatus
import com.maternatrack.app.logic.ModeRiwayat
import com.maternatrack.app.logic.formatBulanPanjang
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.AppBar
import com.maternatrack.app.ui.components.DialogKalender
import com.maternatrack.app.ui.components.JudulLayar
import com.maternatrack.app.ui.components.KartuCerita
import com.maternatrack.app.ui.components.KartuKosong
import com.maternatrack.app.ui.components.KolomCari
import com.maternatrack.app.ui.components.LayarUtama
import com.maternatrack.app.ui.components.PilihanSegmen
import com.maternatrack.app.ui.components.TinggiKontrol
import com.maternatrack.app.ui.components.RiwayatHariCard
import com.maternatrack.app.ui.components.TombolIkonKecil
import com.maternatrack.app.ui.components.ketukTekan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate

/**
 * Riwayat: grafik minggu di atas, lalu seluruh catatan dalam dua mode. Per hari menampilkan
 * kartu hari dengan filter status kelengkapan; Cerita menampilkan jurnal semua cerita Bunda
 * dengan pencarian. Keduanya dikelompokkan per bulan (judul menempel saat digulir, bisa
 * dibuka-tutup; bawaan hanya bulan pertama terbuka), memakai urutan Terbaru/Terlama yang
 * sama, dan bisa dibatasi ke satu tanggal lewat batang grafik atau kalender.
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
    // Teks pencarian disimpan di layar agar kursor tidak melompat; ViewModel menerima salinannya
    var kataCari by rememberSaveable { mutableStateOf("") }

    // Jarak lebih rapat karena daftar berisi banyak kartu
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
        item(key = "kontrol") {
            KontrolCatatan(
                s = s,
                kataCari = kataCari,
                onCari = {
                    kataCari = it
                    viewModel.cari(it)
                },
                onKalender = { kalenderTerbuka = true },
                viewModel = viewModel
            )
        }

        val mode = s.pilihan.mode
        val kosong = when (mode) {
            ModeRiwayat.HARI -> s.bulan.isEmpty()
            ModeRiwayat.CERITA -> s.cerita.isEmpty()
        }
        if (kosong) {
            item(key = "kosong_${mode.name}") {
                KartuKosong(
                    gambar = R.drawable.art_piring_kosong,
                    judulKosong = if (mode == ModeRiwayat.CERITA && s.pilihan.kataCari.isBlank()) {
                        "Belum ada cerita"
                    } else {
                        "Tidak ada yang cocok"
                    },
                    pesan = pesanKosong(s),
                    modifier = Modifier.animateItem()
                )
            }
        } else if (mode == ModeRiwayat.HARI) {
            for (b in s.bulan) {
                val terbuka = b.bulan in s.bulanTerbuka
                // Judul bulan menempel di puncak layar dan bisa diketuk untuk membuka atau menutup isinya
                stickyHeader(key = "hari_bulan_${b.bulan}") {
                    JudulBulan(
                        formatBulanPanjang(b.bulan),
                        "${b.jumlahCatatan} catatan",
                        terbuka = terbuka,
                        onKlik = { viewModel.bukaTutupBulan(b.bulan, s.bulanTerbuka) }
                    )
                }
                if (terbuka) {
                    // animateItem membuat kartu bergeser halus saat filter, urutan, atau bulan berubah
                    items(b.hari, key = { "hari_${it.ringkasan.tanggal}" }) { hari ->
                        RiwayatHariCard(
                            ringkasan = hari.ringkasan,
                            catatan = hari.catatan,
                            hariIni = s.hariIni,
                            onBukaCatatan = onBukaCatatan,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        } else {
            for (b in s.cerita) {
                val terbuka = b.bulan in s.bulanTerbuka
                stickyHeader(key = "cerita_bulan_${b.bulan}") {
                    JudulBulan(
                        formatBulanPanjang(b.bulan),
                        "${b.catatan.size} cerita",
                        terbuka = terbuka,
                        onKlik = { viewModel.bukaTutupBulan(b.bulan, s.bulanTerbuka) }
                    )
                }
                if (terbuka) {
                    items(b.catatan, key = { "cerita_${it.id}" }) { c ->
                        KartuCerita(
                            c = c,
                            hariIni = s.hariIni,
                            sorot = s.pilihan.kataCari,
                            onKlik = { onBukaCatatan(c.id) },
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

/**
 * Kepala daftar catatan: judul dengan tombol kalender dan urutan, pemilih mode Per hari/Cerita,
 * lalu kontrol milik mode itu (chip status atau kolom cari), dan penanda tanggal bila dipilih.
 */
@Composable
private fun KontrolCatatan(
    s: RiwayatState,
    kataCari: String,
    onCari: (String) -> Unit,
    onKalender: () -> Unit,
    viewModel: RiwayatViewModel
) {
    Column {
        // Mode dipilih lewat judul bagian: judul aktif hitam, judul lain abu
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .weight(1f)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (m in ModeRiwayat.entries) {
                    JudulTab(m.label, dipilih = m == s.pilihan.mode, onKlik = { viewModel.pilihMode(m) })
                }
            }
            TombolPil(Icons.Rounded.CalendarMonth, label = null, deskripsi = "Pilih tanggal", onKlik = onKalender)
            Spacer(Modifier.width(8.dp))
            TombolPil(Icons.Rounded.SwapVert, label = s.pilihan.urutan.label, deskripsi = "Ubah urutan", onKlik = viewModel::ubahUrutan)
        }
        Spacer(Modifier.height(12.dp))
        // Chip status hanya berarti untuk kartu hari; mode Cerita menggantinya dengan pencarian
        AnimatedContent(
            targetState = s.pilihan.mode,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "kontrolMode"
        ) { mode ->
            when (mode) {
                ModeRiwayat.HARI -> PilihanSegmen(
                    pilihan = FilterStatus.entries.map { it.label },
                    terpilih = s.pilihan.filter.ordinal,
                    onPilih = { viewModel.pilihFilter(FilterStatus.entries[it]) }
                )
                ModeRiwayat.CERITA -> KolomCari(kataCari, onCari, petunjuk = "Cari cerita, misal: tempe")
            }
        }
        val t = s.tanggalDipilih
        AnimatedVisibility(t != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            // Simpan tanggal terakhir agar teks tidak hilang selama animasi keluar
            var terakhir by remember { mutableStateOf(t) }
            if (t != null) terakhir = t
            PenandaTanggal(terakhir ?: s.hariIni, onHapus = viewModel::hapusPilihanTanggal)
        }
    }
}

/**
 * Kapsul lilac yang menyatakan daftar sedang dibatasi ke satu tanggal, dengan tombol hapus.
 * Bentuk dan tingginya sama dengan [PilihanSegmen] dan kolom cari.
 */
@Composable
private fun PenandaTanggal(tanggal: LocalDate, onHapus: () -> Unit) {
    Row(
        Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .heightIn(min = TinggiKontrol)
            .background(MtColor.Tint, CircleShape)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.CalendarMonth, null, tint = MtColor.Primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "${formatPanjang(tanggal)} ${tanggal.year}",
            style = isi(13, 800),
            color = MtColor.Ink,
            modifier = Modifier.weight(1f)
        )
        TombolIkonKecil(Icons.Rounded.Close, "Tampilkan semua tanggal", onHapus)
    }
}

private fun pesanKosong(s: RiwayatState): String {
    val p = s.pilihan
    return when (p.mode) {
        ModeRiwayat.CERITA -> when {
            p.kataCari.isNotBlank() -> "Tidak ada cerita yang memuat “${p.kataCari.trim()}”."
            s.tanggalDipilih != null -> "Tidak ada cerita pada tanggal ini."
            else -> "Cerita yang Bunda tulis saat mencatat makan akan terkumpul di sini."
        }
        ModeRiwayat.HARI -> when {
            s.hariSebelumFilter == 0 -> "Belum ada catatan pada tanggal ini."
            p.filter == FilterStatus.LENGKAP -> "Belum ada hari yang lengkap di sini."
            else -> "Semua hari di sini sudah lengkap. Hebat, Bunda!"
        }
    }
}

/** Tombol pil bergaris (kalender, urutan): ikon pink dan label opsional yang beranimasi. */
@Composable
private fun TombolPil(ikon: ImageVector, label: String?, deskripsi: String, onKlik: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 40.dp)
            .widthIn(min = 40.dp)
            .ketukTekan(CircleShape, onClickLabel = deskripsi, onClick = onKlik)
            .border(1.5.dp, MtColor.Line, CircleShape)
            .semantics { if (label == null) contentDescription = deskripsi }
            .padding(start = if (label == null) 11.dp else 12.dp, end = if (label == null) 11.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = MtColor.Primary, modifier = Modifier.size(18.dp))
        if (label != null) {
            Spacer(Modifier.width(6.dp))
            AnimatedContent(targetState = label, label = "labelTombol") { l ->
                Text(l, style = isi(13, 800), color = MtColor.Ink)
            }
        }
    }
}

/** Judul bagian yang sekaligus tab: aktif berwarna Ink, lainnya abu. */
@Composable
private fun JudulTab(label: String, dipilih: Boolean, onKlik: () -> Unit) {
    val warna by animateColorAsState(if (dipilih) MtColor.Ink else MtColor.InkMuted, label = "judulTab")
    Text(
        label,
        style = judul(20),
        color = warna,
        modifier = Modifier
            .clip(RoundedCornerShape(MtRadius.Sm))
            .selectable(selected = dipilih, role = Role.Tab, onClick = onKlik)
            // Tanpa padding samping agar tepi kiri teks sejajar dengan judul bulan dan kartu
            .padding(vertical = 10.dp)
            .semantics { heading() }
    )
}

/** Judul bulan yang menempel: nama bulan, jumlah isi, dan panah buka/tutup. */
@Composable
private fun JudulBulan(bulan: String, jumlah: String, terbuka: Boolean, onKlik: () -> Unit) {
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
        Text(jumlah, style = isi(13, 800), color = MtColor.InkMuted)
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
