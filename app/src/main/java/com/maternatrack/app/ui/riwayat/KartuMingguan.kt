package com.maternatrack.app.ui.riwayat

import com.maternatrack.app.ui.components.ilustrasi
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maternatrack.app.logic.HariMingguan
import com.maternatrack.app.logic.RekapMingguan
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.logic.formatRentang
import com.maternatrack.app.logic.labelMinggu
import com.maternatrack.app.ui.components.TombolBulatGaris
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.ketukTekan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import com.maternatrack.app.ui.theme.warnaProgres
import java.time.LocalDate

private val TinggiBatang = 100.dp

/**
 * Rekap mingguan: navigasi minggu, grafik batang kelengkapan per hari (ketuk untuk filter
 * tanggal), dan satu kalimat penyemangat.
 */
@Composable
fun KartuMingguan(
    rekap: RekapMingguan,
    mundur: Int,
    hariIni: LocalDate,
    tanggalDipilih: LocalDate?,
    bisaMundur: Boolean,
    bisaMaju: Boolean,
    onMundur: () -> Unit,
    onMaju: () -> Unit,
    onPilihTanggal: (LocalDate) -> Unit,
    onCatat: () -> Unit
) {
    Column(
        Modifier
            .kartu()
            .padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TombolBulatGaris(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                "Minggu sebelumnya",
                aktif = bisaMundur,
                onKlik = onMundur
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatRentang(rekap.awal, rekap.akhir), style = judul(16), color = MtColor.Ink)
                Text(labelMinggu(mundur), style = isi(12, 700), color = MtColor.InkMuted)
            }
            TombolBulatGaris(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                "Minggu berikutnya",
                aktif = bisaMaju,
                onKlik = onMaju
            )
        }
        Spasi()
        // Minggu tanpa catatan: tujuh batang kosong tidak bercerita apa-apa, jadi diganti
        // ilustrasi dan ajakan dengan tinggi yang sama agar kartu tidak melompat saat berganti minggu
        val kosong = rekap.hari.all { it.persen == null }
        Crossfade(kosong, animationSpec = tween(220), label = "grafikMinggu") { tanpaCatatan ->
            if (tanpaCatatan) {
                MingguKosong(mingguIni = mundur == 0, onCatat = onCatat)
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(TinggiGrafik),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    for (h in rekap.hari) {
                        Batang(
                            hari = h,
                            hariIni = h.tanggal == hariIni,
                            dipilih = h.tanggal == tanggalDipilih,
                            onKlik = { onPilihTanggal(h.tanggal) }
                        )
                    }
                }
            }
        }
        val pesan = rekap.pesan
        if (pesan != null) {
            Spasi()
            PesanMingguan(pesan)
        }
    }
}

/** Tinggi area grafik: label persen, batang, dan lingkaran tanggal. */
private val TinggiGrafik = 162.dp

/** Pengganti grafik untuk minggu tanpa catatan: piring kosong, satu kalimat, dan ajakan mencatat. */
@Composable
private fun MingguKosong(mingguIni: Boolean, onCatat: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(TinggiGrafik),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(ilustrasi(R.drawable.art_piring_kosong), contentDescription = null, modifier = Modifier.size(72.dp))
        Spacer(Modifier.height(10.dp))
        Text(
            if (mingguIni) "Belum ada catatan minggu ini" else "Tidak ada catatan di minggu ini",
            style = judul(16),
            color = MtColor.Ink
        )
        if (mingguIni) {
            Text(
                "Catat makan",
                style = isi(14, 800),
                color = MtColor.Primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(MtRadius.Sm))
                    .clickable(role = Role.Button, onClick = onCatat)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

/** Satu batang: persentase di atas, batang di tengah, tanggal di bawah. Ketuk untuk filter tanggal. */
@Composable
private fun Batang(hari: HariMingguan, hariIni: Boolean, dipilih: Boolean, onKlik: () -> Unit) {
    val persen = hari.persen
    val tinggi by animateFloatAsState((persen ?: 0) / 100f, tween(500), label = "tinggiBatang")
    val latarTanggal by animateColorAsState(if (dipilih) MtColor.SkyMid else MtColor.Surface, label = "latarTanggal")
    val keterangan = "${formatPanjang(hari.tanggal)}, " + (persen?.let { "$it persen" } ?: "belum dicatat")

    Column(
        Modifier
            .width(40.dp)
            .ketukTekan(RoundedCornerShape(12.dp), role = Role.Tab, skalaTekan = 0.92f, onClick = onKlik)
            .semantics(mergeDescendants = true) {
                contentDescription = keterangan
                selected = dipilih
            }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            persen?.let { "$it%" } ?: "–",
            style = isi(11, 800),
            color = if (persen == null) MtColor.InkMuted else MtColor.Ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .width(32.dp)
                .height(TinggiBatang)
                .clip(RoundedCornerShape(12.dp))
                .background(MtColor.Tint),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (persen != null && persen > 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(tinggi.coerceAtLeast(0.08f))
                        .clip(RoundedCornerShape(12.dp))
                        .background(warnaProgres(persen))
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .size(28.dp)
                .background(latarTanggal, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${hari.tanggal.dayOfMonth}",
                style = if (hariIni || dipilih) isi(13, 800) else isi(13, 700),
                color = when {
                    dipilih -> MtColor.SkyDeep
                    hariIni -> MtColor.Ink
                    else -> MtColor.InkMuted
                }
            )
        }
    }
}
