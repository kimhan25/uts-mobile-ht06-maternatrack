package com.maternatrack.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
 * dengan ilustrasi isi piringnya dan cerita Bunda. Garis pemisah membentang penuh dari tepi ke
 * tepi kartu. Mengetuk satu waktu makan membuka Detail untuk melihat porsi, mengubah, atau menghapus.
 */
@Composable
fun RiwayatHariCard(
    ringkasan: RingkasanHarian,
    catatan: List<CatatanMakan>,
    hariIni: LocalDate,
    onBukaCatatan: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.kartu()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
        for ((i, c) in catatan.withIndex()) {
            HorizontalDivider(thickness = 1.dp, color = MtColor.Line)
            BarisCatatan(
                c,
                onKlik = { onBukaCatatan(c.id) },
                // Riak baris terakhir mengikuti sudut bawah kartu
                bentuk = if (i == catatan.lastIndex) {
                    RoundedCornerShape(bottomStart = MtRadius.Lg, bottomEnd = MtRadius.Lg)
                } else {
                    RectangleShape
                }
            )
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

/**
 * Satu waktu makan: ilustrasi waktu, nama, ilustrasi isi piring (angka kecil jika porsi lebih
 * dari 1), lalu cerita dalam kotak kutipan. Ketuk untuk membuka Detail. Dipakai kartu hari di
 * Riwayat dan kartu piring hari ini di Beranda.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarisCatatan(c: CatatanMakan, onKlik: () -> Unit, bentuk: Shape) {
    Column(
        Modifier
            .fillMaxWidth()
            .ketukTekan(bentuk, onClickLabel = "Buka detail ${c.waktu.label}", skalaTekan = 0.98f, onClick = onKlik)
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(c.waktu.gambar), null, Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text(c.waktu.label, style = isi(14, 800), color = MtColor.Ink, modifier = Modifier.width(68.dp))
            FlowRow(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Urutkan sesuai urutan enum agar tampilan konsisten
                IsiPiringThumb(c)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MtColor.InkMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        if (c.cerita.isNotBlank()) KutipanCerita(c.cerita)
    }
}

/**
 * Cerita Bunda dalam kotak kutipan lilac dengan ikon balon pesan, sama di Riwayat dan Detail.
 * Kata yang sedang dicari ([sorot]) ditandai stabilo kuning agar mudah ditemukan.
 */
@Composable
fun KutipanCerita(cerita: String, modifier: Modifier = Modifier, maksBaris: Int = 3, sorot: String = "") {
    Row(
        modifier
            .fillMaxWidth()
            .background(MtColor.Tint, RoundedCornerShape(MtRadius.Sm))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Rounded.ChatBubbleOutline,
            null,
            tint = MtColor.Primary,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            tandaiKata("“$cerita”", sorot),
            style = isi(13, 700).copy(fontStyle = FontStyle.Italic),
            color = MtColor.Ink,
            maxLines = maksBaris,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Menandai setiap kemunculan [kata] (tanpa membedakan huruf besar-kecil) dengan stabilo kuning. */
internal fun tandaiKata(teks: String, kata: String): AnnotatedString {
    val cari = kata.trim()
    if (cari.isEmpty()) return AnnotatedString(teks)
    return buildAnnotatedString {
        append(teks)
        var mulai = teks.indexOf(cari, ignoreCase = true)
        while (mulai >= 0) {
            addStyle(
                SpanStyle(background = MtColor.LemonMid, fontWeight = FontWeight.ExtraBold),
                mulai,
                mulai + cari.length
            )
            mulai = teks.indexOf(cari, mulai + cari.length, ignoreCase = true)
        }
    }
}

/**
 * Kartu jurnal satu cerita: ilustrasi dan nama waktu makan, tanggal, cerita dalam kotak kutipan
 * (tidak dipotong), lalu ilustrasi isi piringnya. Ketuk untuk membuka Detail.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KartuCerita(
    c: CatatanMakan,
    hariIni: LocalDate,
    sorot: String,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .kartu()
            .ketukTekan(
                RoundedCornerShape(MtRadius.Lg),
                onClickLabel = "Buka detail ${c.waktu.label}",
                skalaTekan = 0.98f,
                onClick = onKlik
            )
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(c.waktu.gambar), null, Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text(c.waktu.label, style = isi(14, 800), color = MtColor.Ink, modifier = Modifier.weight(1f))
            Text(formatKartu(c.tanggal, hariIni), style = isi(12, 800), color = MtColor.InkMuted)
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MtColor.InkMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        KutipanCerita(c.cerita, Modifier.padding(end = 4.dp), maksBaris = Int.MAX_VALUE, sorot = sorot)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IsiPiringThumb(c)
        }
    }
}

/** Ilustrasi isi piring satu catatan, urut sesuai urutan kelompok, suplemen paling akhir. */
@Composable
private fun IsiPiringThumb(c: CatatanMakan) {
    for (k in KelompokMakanan.entries.filter { it in c.porsi }) {
        ThumbPorsi(k.gambar, k.warna.mid, c.porsi.getValue(k))
    }
    if (c.minumSuplemen) ThumbPorsi(Suplemen.GAMBAR, Suplemen.warna.mid, 1)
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
