package com.maternatrack.app.ui.riwayat

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.maternatrack.app.ui.components.BarisPetak
import com.maternatrack.app.ui.components.PetakStatistik
import com.maternatrack.app.ui.components.TombolBulatGaris
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import com.maternatrack.app.ui.theme.warnaProgres
import java.time.LocalDate

private val TinggiBatang = 100.dp

/**
 * Rekap mingguan: navigasi minggu (filter tanggal), grafik batang kelengkapan per hari,
 * tiga petak ringkasan, dan satu kalimat penyemangat.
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
    onPilihTanggal: (LocalDate) -> Unit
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (h in rekap.hari) {
                Batang(
                    hari = h,
                    hariIni = h.tanggal == hariIni,
                    dipilih = h.tanggal == tanggalDipilih,
                    onKlik = { onPilihTanggal(h.tanggal) }
                )
            }
        }
        Spasi()
        BarisPetak {
            PetakStatistik(rekap.rataRata?.let { "$it%" } ?: "–", "Rata-rata isi", Modifier.weight(1f))
            PetakStatistik("${rekap.hariTercatat}/${rekap.hari.size}", "Hari tercatat", Modifier.weight(1f))
            PetakStatistik("${rekap.hariLengkap}", "Hari lengkap", Modifier.weight(1f))
        }
        val pesan = rekap.pesan
        if (pesan != null) {
            Spasi()
            PesanMingguan(pesan)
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab, onClick = onKlik)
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
