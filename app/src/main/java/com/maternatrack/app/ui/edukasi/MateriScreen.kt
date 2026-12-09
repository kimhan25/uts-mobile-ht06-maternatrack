package com.maternatrack.app.ui.edukasi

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maternatrack.app.R
import com.maternatrack.app.logic.BagianMateri
import com.maternatrack.app.logic.DISCLAIMER
import com.maternatrack.app.logic.Materi
import com.maternatrack.app.logic.materiDenganId
import com.maternatrack.app.ui.components.BarAtas
import com.maternatrack.app.ui.components.KartuKosong
import com.maternatrack.app.ui.components.Peach
import com.maternatrack.app.ui.components.WarnaKategori
import com.maternatrack.app.ui.components.gambar
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.warna
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul

/** Ilustrasi materi: gambar komponennya, atau maskot Bunda untuk materi umum. */
fun gambarMateri(materi: Materi): Int = materi.komponen?.gambar ?: R.drawable.art_maskot

/** Warna materi mengikuti komponennya; materi umum memakai Peach. */
fun warnaMateri(materi: Materi): WarnaKategori = materi.komponen?.warna ?: Peach

/** Isi satu materi edukasi. */
@Composable
fun MateriScreen(id: String, onKembali: () -> Unit) {
    val materi = materiDenganId(id)
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        BarAtas("Edukasi Gizi", onKembali = onKembali)
        if (materi == null) {
            Box(Modifier.padding(20.dp)) {
                KartuKosong(
                    gambar = R.drawable.art_buku,
                    judulKosong = "Materi tidak ditemukan",
                    pesan = "Materi ini tidak tersedia.",
                    aksi = "Kembali",
                    onAksi = onKembali
                )
            }
            return@Column
        }
        val warna = warnaMateri(materi)
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .background(warna.mid, RoundedCornerShape(MtRadius.Lg)),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(gambarMateri(materi)), null, Modifier.size(140.dp))
            }
            Column {
                Text(
                    materi.kategori.label,
                    style = isi(11, 800),
                    color = warna.deep,
                    modifier = Modifier
                        .background(warna.mid, RoundedCornerShape(MtRadius.Xs))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(materi.judul, style = judul(26), color = MtColor.Ink, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = MtColor.InkMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${materi.menitBaca} menit baca", style = isi(13, 700), color = MtColor.InkMuted)
                }
            }
            Column(
                Modifier
                    .kartu()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                for (b in materi.bagian) Bagian(b, warna)
            }
            Text(
                "$DISCLAIMER Kebutuhan porsi dan suplemen tiap ibu berbeda, jadi ikuti arahan tenaga kesehatan.",
                style = isi(12, 700),
                color = MtColor.InkMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MtColor.LemonMid, RoundedCornerShape(MtRadius.Md))
                    .padding(14.dp)
            )
        }
    }
}

@Composable
private fun Bagian(bagian: BagianMateri, warna: WarnaKategori) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        bagian.subjudul?.let {
            Text(it, style = judul(17), color = MtColor.Ink, modifier = Modifier.semantics { heading() })
        }
        Text(bagian.paragraf, style = isi(15, 600).copy(lineHeight = isi(15).fontSize * 1.5f), color = MtColor.Ink)
        for (poin in bagian.poin) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .padding(top = 8.dp)
                        .size(8.dp)
                        .background(warna.kuat, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Text(poin, style = isi(14, 600).copy(lineHeight = isi(14).fontSize * 1.45f), color = MtColor.Ink)
            }
        }
    }
}
