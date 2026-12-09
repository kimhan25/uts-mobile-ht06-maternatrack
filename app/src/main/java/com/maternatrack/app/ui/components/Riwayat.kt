package com.maternatrack.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.maternatrack.app.logic.formatKartu
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.model.RingkasanHarian
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import com.maternatrack.app.ui.theme.warnaTeksStatus
import com.maternatrack.app.ui.theme.warnaTrack
import java.time.LocalDate

/**
 * Kartu satu hari: cincin persentase, tanggal, chip status, lalu baris per waktu makan.
 * Setiap baris bisa diketuk untuk membuka detail catatan itu; tombol bawah membuka rincian hari.
 */
@Composable
fun RiwayatHariCard(
    ringkasan: RingkasanHarian,
    hariIni: LocalDate,
    onBukaCatatan: (Long) -> Unit,
    onRincianHari: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .kartu()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CincinProgres(ringkasan.persentase)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(formatKartu(ringkasan.tanggal, hariIni), style = judul(16), color = MtColor.Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${ringkasan.catatan.size} waktu makan dicatat",
                    style = isi(12, 700),
                    color = MtColor.InkMuted
                )
            }
            ChipStatus(ringkasan)
        }
        HorizontalDivider(thickness = 1.dp, color = MtColor.Line)
        Column {
            for (c in ringkasan.catatan) BarisWaktu(c, onKlik = { onBukaCatatan(c.id) })
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(MtRadius.Sm))
                .border(1.5.dp, MtColor.Line, RoundedCornerShape(MtRadius.Sm))
                .clickable(role = Role.Button, onClick = onRincianHari),
            contentAlignment = Alignment.Center
        ) {
            Text("Lihat detail", style = isi(13, 800), color = MtColor.Ink)
        }
    }
}

/** Chip status kelengkapan, warnanya mengikuti persentase seperti cincin. */
@Composable
fun ChipStatus(ringkasan: RingkasanHarian, modifier: Modifier = Modifier) {
    Text(
        ringkasan.status.labelChip,
        style = isi(11, 800),
        color = warnaTeksStatus(ringkasan.persentase),
        modifier = modifier
            .background(warnaTrack(ringkasan.persentase), RoundedCornerShape(MtRadius.Xs))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

/** Satu baris waktu makan berisi thumbnail isi piringnya, dapat diketuk. */
@Composable
private fun BarisWaktu(c: CatatanMakan, onKlik: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(MtRadius.Sm))
            .clickable(role = Role.Button, onClickLabel = "Buka detail ${c.waktu.label}", onClick = onKlik)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(c.waktu.gambar), null, Modifier.size(28.dp))
        Spacer(Modifier.width(10.dp))
        Text(c.waktu.label, style = isi(13, 800), color = MtColor.Ink, modifier = Modifier.width(64.dp))
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            // Urutkan sesuai urutan enum agar tampilan konsisten
            for (k in KelompokMakanan.entries.filter { it in c.porsi }) {
                ThumbPorsi(k.gambar, k.warna.mid, c.porsi.getValue(k))
            }
            if (c.minumSuplemen) ThumbPorsi(Suplemen.GAMBAR, Suplemen.warna.mid, 1)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MtColor.InkMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Thumbnail kelompok dengan badge porsi jika lebih dari 1. */
@Composable
fun ThumbPorsi(gambar: Int, latar: Color, porsi: Int, ukuran: Int = 30) {
    Box {
        Bubble(gambar, latar, ukuran = ukuran.dp)
        if (porsi > 1) {
            BadgePorsi(porsi, Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-5).dp))
        }
    }
}
