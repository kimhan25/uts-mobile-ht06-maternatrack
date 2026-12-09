package com.maternatrack.app.ui.edukasi

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.logic.KategoriMateri
import com.maternatrack.app.logic.Materi
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.AppBar
import com.maternatrack.app.ui.components.ChipFilter
import com.maternatrack.app.ui.components.JudulLayar
import com.maternatrack.app.ui.components.LayarUtama
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.ketukTekan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul

/** Daftar materi edukasi gizi dengan filter kategori dan satu materi unggulan. */
@Composable
fun EdukasiScreen(
    listState: LazyListState,
    onBukaMateri: (String) -> Unit,
    viewModel: EdukasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LayarUtama(listState) {
        item(key = "appbar") { AppBar() }
        item(key = "judul") { JudulLayar("Edukasi Gizi") }
        if (state.kategori == null) {
            item(key = "unggulan") { KartuUnggulan(state.unggulan, onKlik = { onBukaMateri(state.unggulan.id) }) }
        }
        item(key = "kategori") {
            // Chip sama lebar agar tepi kiri dan kanannya sejajar dengan kartu
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipFilter(
                    "Semua",
                    dipilih = state.kategori == null,
                    onKlik = { viewModel.pilihKategori(null) },
                    modifier = Modifier.weight(1f)
                )
                for (k in KategoriMateri.entries) {
                    ChipFilter(
                        k.label,
                        dipilih = state.kategori == k,
                        onKlik = { viewModel.pilihKategori(k) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        items(state.daftar, key = { "materi_${it.id}" }) { materi ->
            KartuMateri(materi, onKlik = { onBukaMateri(materi.id) }, modifier = Modifier.animateItem())
        }
        item(key = "disclaimer") { Disclaimer() }
    }
}

/** Kartu besar materi pilihan dengan ilustrasi di kanan. */
@Composable
private fun KartuUnggulan(materi: Materi, onKlik: () -> Unit) {
    val warna = warnaMateri(materi)
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 188.dp)
            .ketukTekan(RoundedCornerShape(MtRadius.Lg), onClickLabel = "Baca ${materi.judul}", skalaTekan = 0.98f, onClick = onKlik)
            .background(warna.mid)
    ) {
        // Dekorasi mengikuti tinggi kartu; tinggi kartu ditentukan oleh teks agar judul panjang tetap muat
        Box(Modifier.matchParentSize()) {
            // Lingkaran terang di belakang ilustrasi
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 60.dp)
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(lerp(warna.mid, MtColor.Surface, 0.5f))
            )
            Image(
                painterResource(gambarMateri(materi)),
                null,
                Modifier
                    .align(Alignment.CenterEnd)
                    // Ilustrasi kelompok makanan utuh di dalam kartu; maskot boleh terpotong di tepi
                    .offset(x = if (materi.komponen == null) 18.dp else (-12).dp)
                    .size(if (materi.komponen == null) 180.dp else 124.dp)
            )
        }
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 20.dp, top = 20.dp, bottom = 20.dp)
                .width(200.dp)
        ) {
            Text("Pilihan minggu ini", style = isi(13, 800), color = warna.deep)
            Spacer(Modifier.height(6.dp))
            Text(materi.judul, style = judul(22), color = MtColor.Ink)
            Spacer(Modifier.height(6.dp))
            Text(materi.ringkasan, style = isi(13, 600), color = MtColor.Ink)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(28.dp)
                        .background(warna.deep, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = MtColor.Surface, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text("Baca ${materi.menitBaca} menit", style = isi(13, 800), color = MtColor.Ink)
            }
        }
    }
}

@Composable
private fun KartuMateri(materi: Materi, onKlik: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .ketukTekan(RoundedCornerShape(MtRadius.Lg), onClickLabel = "Baca ${materi.judul}", onClick = onKlik)
            .kartu()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(76.dp)
                .background(warnaMateri(materi).mid, RoundedCornerShape(MtRadius.Md)),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(gambarMateri(materi)), null, Modifier.size(60.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(materi.judul, style = judul(15), color = MtColor.Ink)
            Spacer(Modifier.height(4.dp))
            Text(materi.ringkasan, style = isi(12, 600), color = MtColor.InkMuted)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, null, tint = MtColor.InkMuted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("${materi.menitBaca} menit baca", style = isi(11, 700), color = MtColor.InkMuted)
            }
        }
    }
}

@Composable
private fun Disclaimer() {
    Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Rounded.Info, null, tint = MtColor.InkMuted, modifier = Modifier.size(16.dp).padding(top = 1.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            "Info edukasi umum, bukan saran medis. Kebutuhan khusus dikonsultasikan dengan tenaga kesehatan.",
            style = isi(12, 600),
            color = MtColor.InkMuted
        )
    }
}
