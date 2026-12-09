package com.maternatrack.app.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate
import kotlin.math.roundToInt

/** Pesan hasil operasi yang tampil sebagai toast di atas layar. */
sealed interface PesanOperasi {
    /** Catatan baru disimpan ([diubah] false) atau catatan lama diperbarui ([diubah] true). */
    data class Disimpan(val catatan: CatatanMakan, val persen: Int, val diubah: Boolean) : PesanOperasi

    /** Catatan dihapus; masih bisa diurungkan selama toast tampil. */
    data class Dihapus(val catatan: CatatanMakan) : PesanOperasi
}

/**
 * Kartu yang turun dari atas layar setelah operasi berhasil. Bisa diusap ke atas untuk menutup.
 * - Disimpan: waktu makan, tanggalnya, dan persentase isi piring di tanggal itu.
 * - Dihapus: waktu makan yang dihapus dan tombol Urungkan.
 */
@Composable
fun ToastOperasi(
    pesan: PesanOperasi,
    hariIni: LocalDate,
    onTutup: () -> Unit,
    onUrungkan: (CatatanMakan) -> Unit,
    modifier: Modifier = Modifier
) {
    var geser by remember { mutableFloatStateOf(0f) }
    val batasTutup = with(LocalDensity.current) { 32.dp.toPx() }
    val catatan = when (pesan) {
        is PesanOperasi.Disimpan -> pesan.catatan
        is PesanOperasi.Dihapus -> pesan.catatan
    }
    val hari = if (catatan.tanggal == hariIni) "hari ini" else formatPanjang(catatan.tanggal)
    val keterangan = if (pesan is PesanOperasi.Dihapus) "Catatan $hari" else "Untuk $hari"
    val garis = if (pesan is PesanOperasi.Dihapus) MtColor.Line else MtColor.LimeMid

    Column(
        modifier
            .fillMaxWidth()
            .offset { IntOffset(0, geser.roundToInt()) }
            .draggable(
                orientation = Orientation.Vertical,
                // Hanya bisa ditarik ke atas; tarikan ke bawah diredam
                state = rememberDraggableState { d -> geser = (geser + if (d > 0) d * 0.2f else d).coerceAtMost(12f) },
                onDragStopped = {
                    if (geser < -batasTutup) onTutup()
                    else animate(geser, 0f, animationSpec = spring()) { v, _ -> geser = v }
                }
            )
            .semantics { liveRegion = LiveRegionMode.Polite }
            .background(MtColor.Surface, RoundedCornerShape(MtRadius.Lg))
            .border(2.dp, garis, RoundedCornerShape(MtRadius.Lg))
            .padding(start = 12.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).background(catatan.waktu.warna.mid, RoundedCornerShape(MtRadius.Md)),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(catatan.waktu.gambar), null, Modifier.size(40.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val judulToast = when (pesan) {
                        is PesanOperasi.Disimpan ->
                            "${catatan.waktu.namaLengkap} ${if (pesan.diubah) "diperbarui" else "tercatat"}"
                        is PesanOperasi.Dihapus -> "${catatan.waktu.namaLengkap} dihapus"
                    }
                    Text(
                        judulToast,
                        style = judul(16),
                        color = MtColor.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (pesan is PesanOperasi.Disimpan) {
                        Spacer(Modifier.width(6.dp))
                        CentangHijau(ukuran = 20.dp)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    keterangan,
                    style = isi(13, 700),
                    color = MtColor.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            when (pesan) {
                is PesanOperasi.Disimpan ->
                    CincinProgres(pesan.persen, ukuran = 46.dp, tebal = 6.dp, gayaTeks = judul(12))
                is PesanOperasi.Dihapus -> Text(
                    "Urungkan",
                    style = isi(14, 800),
                    color = MtColor.Primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(MtRadius.Xs))
                        .clickable(role = Role.Button) { onUrungkan(catatan) }
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        // Pegangan kecil sebagai petunjuk bahwa kartu bisa diusap ke atas
        Box(Modifier.size(width = 36.dp, height = 4.dp).background(MtColor.Line, CircleShape))
    }
}
