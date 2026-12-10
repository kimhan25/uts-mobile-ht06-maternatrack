package com.maternatrack.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.maternatrack.app.R
import com.maternatrack.app.logic.UsiaKehamilan
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.logic.labelSisaHpl
import com.maternatrack.app.logic.labelUsia
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate

/**
 * Kartu sapaan. Bagian kuning berisi tanggal, sapaan, satu kalimat, dan maskot Bunda yang utuh.
 * Jika HPL sudah diisi ([usia] tidak null), di bawahnya ada strip putih: minggu kehamilan dan
 * trimester di kiri, sisa hari menuju HPL di kanan, lalu bilah 40 minggu selebar kartu.
 * Maskot diam (tanpa animasi terus-menerus agar Beranda ringan) dan hanya melompat saat isi
 * piring hari ini menjadi lengkap. [nama] kosong berarti cukup "Bunda".
 */
@Composable
fun HeaderCard(
    hariIni: LocalDate,
    lengkap: Boolean,
    pemicuLompat: Int,
    modifier: Modifier = Modifier,
    nama: String = "",
    usia: UsiaKehamilan? = null
) {
    val panggilan = nama.trim().ifEmpty { "Bunda" }
    val sapaan = if (lengkap) "Hebat, $panggilan!" else "Halo, $panggilan!"
    val lompat = remember { Animatable(0f) }
    LaunchedEffect(pemicuLompat) {
        if (pemicuLompat > 0) {
            lompat.animateTo(-28f, tween(180))
            lompat.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    val bentuk = RoundedCornerShape(MtRadius.Lg)

    Column(
        modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(MtColor.Surface)
            .border(1.dp, if (usia != null) MtColor.Line else MtColor.Header, bentuk)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clipToBounds()
                .background(MtColor.Header)
        ) {
            // Lingkaran terang di belakang maskot, terpotong tepi kartu
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 44.dp, y = 28.dp)
                    .size(196.dp)
                    .background(MtColor.LemonMid, CircleShape)
            )
            // Maskot berdiri di tepi bawah bagian kuning, tidak terpotong di kanan
            Image(
                painter = ilustrasi(R.drawable.art_maskot),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp)
                    .size(152.dp)
                    .graphicsLayer {
                        translationY = lompat.value.dp.toPx()
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
            )
            Column(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 20.dp, end = 160.dp)
            ) {
                Text(formatPanjang(hariIni), style = isi(13, 600), color = MtColor.Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    sapaan,
                    // Nama panjang memakai huruf lebih kecil agar tetap satu baris di samping maskot
                    style = judul(if (sapaan.length > 13) 24 else 30),
                    color = MtColor.Ink,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (lengkap) "Isi piring hari ini sudah lengkap" else "Yuk lengkapi isi piring hari ini",
                    style = isi(14, 600).copy(lineBreak = LineBreak.Heading),
                    color = MtColor.Ink,
                    maxLines = 2
                )
            }
        }
        if (usia != null) StripKehamilan(usia)
    }
}

/** Minggu kehamilan, trimester, dan sisa hari menuju HPL di atas bilah 40 minggu. */
@Composable
private fun StripKehamilan(usia: UsiaKehamilan) {
    Column(
        Modifier
            .fillMaxWidth()
            // Pembaca layar membaca satu kalimat utuh, bukan potongan angka
            .clearAndSetSemantics { contentDescription = "${labelUsia(usia)}, ${labelSisaHpl(usia)}" }
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("Minggu ke-${usia.minggu}", style = judul(17), color = MtColor.Ink)
                Text("Trimester ${usia.trimester}", style = isi(12, 600), color = MtColor.InkMuted)
            }
            Column(horizontalAlignment = Alignment.End) {
                if (usia.sisaHari == 0) {
                    Text("Hari ini", style = judul(17), color = MtColor.Primary)
                    Text("hari perkiraan lahir", style = isi(12, 600), color = MtColor.InkMuted)
                } else {
                    Text("${usia.sisaHari} hari", style = judul(17), color = MtColor.Ink)
                    Text("menuju HPL", style = isi(12, 600), color = MtColor.InkMuted)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        BilahKehamilan(usia.kemajuan, Modifier.fillMaxWidth(), tinggi = 8.dp)
    }
}
