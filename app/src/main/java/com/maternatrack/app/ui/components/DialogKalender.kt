package com.maternatrack.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.maternatrack.app.logic.formatBulanPanjang
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import com.maternatrack.app.ui.theme.warnaProgres
import java.time.LocalDate
import java.time.YearMonth

private val NAMA_HARI_KALENDER = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

/**
 * Kalender ringkas berbahasa Indonesia (dipakai Riwayat dan Profil). Hanya tanggal [awal]
 * sampai [akhir] yang bisa dipilih; mengetuk tanggal langsung memilihnya. [penanda] berisi
 * persentase kelengkapan per tanggal: tanggal yang punya catatan diberi titik berwarna,
 * sehingga terlihat hari mana saja yang sudah dicatat sebelum memilih.
 */
@Composable
fun DialogKalender(
    judulDialog: String,
    awal: LocalDate,
    akhir: LocalDate,
    terpilih: LocalDate,
    onPilih: (LocalDate) -> Unit,
    onTutup: () -> Unit,
    penanda: Map<LocalDate, Int> = emptyMap()
) {
    val bulanAwal = YearMonth.from(awal)
    val bulanAkhir = YearMonth.from(akhir)
    var bulanTampil by rememberSaveable { mutableStateOf(YearMonth.from(terpilih)) }
    val hariIni = LocalDate.now()

    Dialog(onDismissRequest = onTutup) {
        Column(
            Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .background(MtColor.Surface, RoundedCornerShape(MtRadius.Lg))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Text(
                judulDialog,
                style = isi(13, 800),
                color = MtColor.InkMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatBulanPanjang(bulanTampil),
                    style = judul(20),
                    color = MtColor.Ink,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                )
                TombolBulatGaris(
                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    "Bulan sebelumnya",
                    aktif = bulanTampil > bulanAwal,
                    onKlik = { bulanTampil = bulanTampil.minusMonths(1) }
                )
                Spacer(Modifier.width(8.dp))
                TombolBulatGaris(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    "Bulan berikutnya",
                    aktif = bulanTampil < bulanAkhir,
                    onKlik = { bulanTampil = bulanTampil.plusMonths(1) }
                )
            }
            Spacer(Modifier.height(14.dp))
            Row {
                for (h in NAMA_HARI_KALENDER) {
                    Text(
                        h,
                        style = isi(12, 800),
                        color = MtColor.InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            // Bulan baru masuk dari arah tombol yang diketuk
            AnimatedContent(
                targetState = bulanTampil,
                transitionSpec = {
                    val arah = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(220)) { it * arah / 4 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(220)) { -it * arah / 4 } + fadeOut(tween(160)))
                },
                label = "bulanKalender"
            ) { bulan ->
                GridBulan(bulan, awal, akhir, terpilih, hariIni, penanda, onPilih)
            }
            if (penanda.isNotEmpty()) {
                Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).background(MtColor.Lime, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text("Ada catatan", style = isi(12, 700), color = MtColor.InkMuted)
                }
            }
        }
    }
}

@Composable
private fun GridBulan(
    bulan: YearMonth,
    awal: LocalDate,
    akhir: LocalDate,
    terpilih: LocalDate,
    hariIni: LocalDate,
    penanda: Map<LocalDate, Int>,
    onPilih: (LocalDate) -> Unit
) {
    // Senin = kolom pertama; sel kosong sebelum tanggal 1
    val kosongAwal = bulan.atDay(1).dayOfWeek.value - 1
    Column {
        // Selalu 6 baris agar tinggi dialog dan posisi tombol bulan tidak melompat antarbulan
        for (baris in 0 until 6) {
            Row {
                for (kolom in 0 until 7) {
                    val hari = baris * 7 + kolom - kosongAwal + 1
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (hari in 1..bulan.lengthOfMonth()) {
                            val t = bulan.atDay(hari)
                            SelTanggal(t, t in awal..akhir, t == terpilih, t == hariIni, penanda[t], onPilih)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelTanggal(
    tanggal: LocalDate,
    bisaDipilih: Boolean,
    dipilih: Boolean,
    hariIni: Boolean,
    persen: Int?,
    onPilih: (LocalDate) -> Unit
) {
    val keterangan = formatPanjang(tanggal) + (persen?.let { ", ada catatan $it persen" } ?: "")
    Box(
        Modifier
            .size(40.dp)
            .alpha(if (bisaDipilih) 1f else 0.35f)
            .then(
                if (bisaDipilih) {
                    Modifier.ketukTekan(CircleShape, role = Role.Button, skalaTekan = 0.9f) { onPilih(tanggal) }
                } else {
                    Modifier
                }
            )
            .background(if (dipilih) MtColor.Primary else MtColor.Surface, CircleShape)
            .semantics(mergeDescendants = true) {
                contentDescription = keterangan
                selected = dipilih
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            "${tanggal.dayOfMonth}",
            style = isi(14, if (dipilih || hariIni) 800 else 600),
            color = when {
                dipilih -> MtColor.Surface
                hariIni -> MtColor.Primary
                else -> MtColor.Ink
            }
        )
        if (persen != null && !dipilih) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .size(5.dp)
                    .background(warnaProgres(persen), CircleShape)
            )
        }
    }
}
