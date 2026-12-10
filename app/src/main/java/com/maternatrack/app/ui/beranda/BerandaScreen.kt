package com.maternatrack.app.ui.beranda

import com.maternatrack.app.logic.usiaKehamilan
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.logic.BarisKomponen
import com.maternatrack.app.logic.KomponenTerlewat
import com.maternatrack.app.logic.RekapCatatan
import com.maternatrack.app.model.KomponenGizi
import com.maternatrack.app.model.StatusHarian
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.components.AppBar
import com.maternatrack.app.ui.components.Bubble
import com.maternatrack.app.ui.components.CentangHijau
import com.maternatrack.app.ui.components.CincinProgres
import com.maternatrack.app.ui.components.EdukasiCard
import com.maternatrack.app.ui.components.HeaderCard
import com.maternatrack.app.ui.components.JudulBagian
import com.maternatrack.app.ui.components.LayarUtama
import com.maternatrack.app.ui.components.PiringHariIniCard
import com.maternatrack.app.ui.components.TombolUtama
import com.maternatrack.app.ui.components.gambar
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.ketukTekan
import com.maternatrack.app.ui.components.warna
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate

/**
 * Dashboard: nama dan deskripsi aplikasi, piring hari ini beserta catatan hari ini, tombol ke form,
 * dan rekap 7 hari terakhir dari database (jumlah catatan, komponen tercatat,
 * persentase checklist, komponen yang paling sering belum dicatat).
 */
@Composable
fun BerandaScreen(
    listState: LazyListState,
    pemicuLompat: Int,
    onCatat: () -> Unit,
    onRiwayat: () -> Unit,
    onBukaCatatan: (Long) -> Unit,
    onEdukasi: () -> Unit,
    onMateriKomponen: (KomponenGizi) -> Unit,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state
    val nama by viewModel.nama.collectAsStateWithLifecycle()
    val hpl by viewModel.hpl.collectAsStateWithLifecycle()
    val hariIni = s?.hariIni ?: remember { LocalDate.now() }
    val usia = remember(hpl, hariIni) { hpl?.let { usiaKehamilan(it, hariIni) } }

    LayarUtama(listState) {
        item(key = "appbar") { AppBar(deskripsi = "Checklist edukatif gizi selama hamil") }
        item(key = "header") {
            HeaderCard(
                hariIni = hariIni,
                lengkap = s?.ringkasanHariIni?.status == StatusHarian.LENGKAP,
                pemicuLompat = pemicuLompat,
                nama = nama,
                usia = usia
            )
        }
        // Konten berbasis database baru tampil setelah data pertama datang agar tidak berkedip "0"
        if (s != null) {
            item(key = "piring") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PiringHariIniCard(s.ringkasanHariIni, s.adaArahanSuplemen, onBukaCatatan)
                    // Label umum: form tetap bisa memilih tanggal dan waktu makan mana pun
                    TombolUtama("Catat Makan", onCatat, ikon = Icons.Rounded.AddCircleOutline)
                }
            }
            item(key = "rekap") {
                Column {
                    JudulBagian(
                        "Rekap 7 Hari",
                        tautan = if (s.rekap.jumlahCatatan > 0) "Lihat ${s.rekap.jumlahCatatan} catatan" else "Lihat riwayat",
                        onTautan = onRiwayat
                    )
                    Spacer(Modifier.height(12.dp))
                    KartuRekap(s.rekap, s.hariIni, onMateriKomponen)
                }
            }
            item(key = "edukasi") {
                EdukasiCard(s.pesanEdukasi, onLihatSemua = onEdukasi)
            }
        }
    }
}

/**
 * Rekap 7 hari: cincin persentase checklist, grid komponen x tanggal (warna = tercatat,
 * abu = belum, bergaris = hari tanpa catatan), dan komponen yang paling sering terlewat.
 * Setiap baris grid bisa diketuk untuk membaca materi komponennya.
 */
@Composable
private fun KartuRekap(rekap: RekapCatatan, hariIni: LocalDate, onMateriKomponen: (KomponenGizi) -> Unit) {
    Column(
        Modifier
            .kartu()
            .padding(16.dp)
    ) {
        // Tanpa catatan, cincin 0% akan terbaca "tercatat tapi kosong"; cukup kalimat penjelas
        if (rekap.jumlahHari == 0) {
            Text("Belum ada catatan", style = judul(17), color = MtColor.Ink)
            Spacer(Modifier.height(2.dp))
            Text(
                "Rekap kelengkapan 7 hari muncul setelah Bunda mencatat makan.",
                style = isi(13, 700),
                color = MtColor.InkMuted
            )
            return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            CincinProgres(rekap.persentase, ukuran = 60.dp, tebal = 8.dp, gayaTeks = judul(15))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Kelengkapan piring", style = judul(17), color = MtColor.Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${rekap.komponenTercatat} dari ${rekap.komponenTarget} komponen tercatat",
                    style = isi(13, 700),
                    color = MtColor.InkMuted
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        GridKomponen(rekap, hariIni, onMateriKomponen)
        Spacer(Modifier.height(14.dp))

        val terlewat = rekap.terlewat
        if (terlewat == null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, MtColor.Line, RoundedCornerShape(MtRadius.Md))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CentangHijau(animasi = false, ukuran = 28.dp)
                Spacer(Modifier.width(10.dp))
                Text("Semua komponen tercatat setiap hari. Hebat, Bunda!", style = isi(14, 600), color = MtColor.Ink)
            }
        } else {
            SeringTerlewat(terlewat, onKlik = { onMateriKomponen(terlewat.komponen) })
        }
    }
}

private val LebarKepalaBaris = 108.dp

@Composable
private fun GridKomponen(rekap: RekapCatatan, hariIni: LocalDate, onMateriKomponen: (KomponenGizi) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.padding(bottom = 4.dp)) {
            Spacer(Modifier.width(LebarKepalaBaris))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(JarakSel)) {
                for (t in rekap.tanggal) {
                    val hariIniKah = t == hariIni
                    Text(
                        "${t.dayOfMonth}",
                        style = isi(11, if (hariIniKah) 800 else 700),
                        color = if (hariIniKah) MtColor.Primary else MtColor.InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        for (baris in rekap.perKomponen) {
            BarisGrid(baris, rekap.jumlahHari, onKlik = { onMateriKomponen(baris.komponen) })
        }
    }
}

private val JarakSel = 4.dp

@Composable
private fun BarisGrid(baris: BarisKomponen, hariTercatat: Int, onKlik: () -> Unit) {
    val k = baris.komponen
    Row(
        Modifier
            .fillMaxWidth()
            .ketukTekan(RoundedCornerShape(MtRadius.Xs), onClickLabel = "Baca materi ${k.label}", onClick = onKlik)
            .semantics(mergeDescendants = true) {
                contentDescription = "${k.label}, tercatat ${baris.jumlahTercatat} dari $hariTercatat hari"
            }
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Bubble(k.gambar, k.warna.mid, ukuran = 28.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            k.labelPendek,
            style = isi(13, 800),
            color = MtColor.Ink,
            maxLines = 1,
            modifier = Modifier.width(LebarKepalaBaris - 36.dp)
        )
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(JarakSel)) {
            for (nilai in baris.perHari) {
                val bentuk = RoundedCornerShape(6.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .height(18.dp)
                        .then(
                            when (nilai) {
                                true -> Modifier.background(k.warna.kuat, bentuk)
                                false -> Modifier.background(MtColor.DayEmpty, bentuk)
                                null -> Modifier.border(1.dp, MtColor.Line, bentuk)
                            }
                        )
                )
            }
        }
    }
}

/** Komponen yang paling sering belum dicatat; ketuk untuk membaca materinya. */
@Composable
private fun SeringTerlewat(terlewat: KomponenTerlewat, onKlik: () -> Unit) {
    val warna = terlewat.komponen.warna
    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, MtColor.Line, RoundedCornerShape(MtRadius.Md))
            .ketukTekan(RoundedCornerShape(MtRadius.Md), onClickLabel = "Baca materi ${terlewat.komponen.label}", onClick = onKlik)
            .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Bubble(terlewat.komponen.gambar, warna.mid, ukuran = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Paling sering terlewat", style = isi(12, 700), color = MtColor.InkMuted)
            Text(
                "${terlewat.komponen.label}, ${terlewat.jumlahHari} dari ${terlewat.dariHari} hari",
                style = judul(15),
                color = MtColor.Ink
            )
        }
        Text("Baca materi", style = isi(13, 800), color = warna.deep)
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = warna.deep,
            modifier = Modifier.size(22.dp)
        )
    }
}
