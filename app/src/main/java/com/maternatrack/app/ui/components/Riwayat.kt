package com.maternatrack.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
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
 * Kartu satu hari: cincin persentase, tanggal, dan chip status, lalu setiap waktu makan
 * beserta isinya (kelompok + porsi, suplemen, cerita). Isi catatan terbaca langsung di sini;
 * mengetuk satu waktu makan membuka Detail untuk mengubah atau menghapusnya.
 */
@Composable
fun RiwayatHariCard(
    ringkasan: RingkasanHarian,
    hariIni: LocalDate,
    onBukaCatatan: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .kartu()
            .padding(8.dp)
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CincinProgres(ringkasan.persentase, ukuran = 48.dp, tebal = 6.dp, gayaTeks = judul(12))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(formatKartu(ringkasan.tanggal, hariIni), style = judul(16), color = MtColor.Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${ringkasan.jumlahTerpenuhi} dari ${ringkasan.jumlahKomponen} kelompok gizi",
                    style = isi(12, 700),
                    color = MtColor.InkMuted
                )
            }
            ChipStatus(ringkasan)
        }
        for (c in ringkasan.catatan) {
            HorizontalDivider(Modifier.padding(horizontal = 8.dp), thickness = 1.dp, color = MtColor.Line)
            BarisCatatan(c, onKlik = { onBukaCatatan(c.id) })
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

/** Satu waktu makan dengan seluruh isinya; ketuk untuk membuka Detail. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarisCatatan(c: CatatanMakan, onKlik: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .ketukTekan(
                RoundedCornerShape(MtRadius.Md),
                onClickLabel = "Ubah atau hapus ${c.waktu.label}",
                skalaTekan = 0.98f,
                onClick = onKlik
            )
            .padding(start = 8.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(c.waktu.gambar), null, Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(c.waktu.label, style = judul(15), color = MtColor.Ink)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Urutkan sesuai urutan enum agar tampilan konsisten
                for (k in KelompokMakanan.entries.filter { it in c.porsi }) {
                    ChipIsi(k.gambar, "${k.labelPendek} ${c.porsi.getValue(k)}", k.warna.mid)
                }
                if (c.minumSuplemen) ChipIsi(Suplemen.GAMBAR, Suplemen.LABEL, Suplemen.warna.mid)
            }
            if (c.cerita.isNotBlank()) {
                Text(
                    "“${c.cerita}”",
                    style = isi(13, 600).copy(fontStyle = FontStyle.Italic),
                    color = MtColor.InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MtColor.InkMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Chip isi piring: ilustrasi kecil dan label porsi, misalnya "Pokok 1". */
@Composable
fun ChipIsi(gambar: Int, label: String, warnaMid: Color) {
    Row(
        Modifier
            .background(warnaMid, CircleShape)
            .padding(start = 3.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Bubble(gambar, MtColor.Surface, ukuran = 22.dp)
        Spacer(Modifier.width(5.dp))
        Text(label, style = isi(12, 800), color = MtColor.Ink)
    }
}
