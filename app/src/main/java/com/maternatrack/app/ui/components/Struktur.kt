package com.maternatrack.app.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maternatrack.app.R
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul

/** Kartu standar: putih dengan garis tipis di atas latar putih, sudut besar, tanpa bayangan. */
fun Modifier.kartu(): Modifier = fillMaxWidth()
    .background(MtColor.Surface, RoundedCornerShape(MtRadius.Lg))
    .border(1.dp, MtColor.Line, RoundedCornerShape(MtRadius.Lg))

/** Logo dan nama aplikasi di puncak layar utama, dengan deskripsi singkat opsional. */
@Composable
fun AppBar(deskripsi: String? = null) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.art_logo), contentDescription = null, modifier = Modifier.size(32.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("MaternaTrack", style = judul(20), color = MtColor.Ink)
            if (deskripsi != null) {
                Text(deskripsi, style = isi(12, 700), color = MtColor.InkMuted)
            }
        }
    }
}

/** Judul besar layar utama (Riwayat Makan, Edukasi Gizi). */
@Composable
fun JudulLayar(judulLayar: String) {
    Text(judulLayar, style = judul(26), color = MtColor.Ink, modifier = Modifier.semantics { heading() })
}

/** Judul bagian di dalam layar, dengan tautan teks opsional di kanan. */
@Composable
fun JudulBagian(teks: String, subjudul: String? = null, tautan: String? = null, onTautan: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(teks, style = judul(20), color = MtColor.Ink, modifier = Modifier.semantics { heading() })
            if (subjudul != null) {
                Spacer(Modifier.height(2.dp))
                Text(subjudul, style = isi(13, 600), color = MtColor.InkMuted)
            }
        }
        if (tautan != null) {
            Text(
                tautan,
                style = isi(13, 800),
                color = MtColor.Primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(MtRadius.Xs))
                    .clickable(role = Role.Button, onClick = onTautan)
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
    }
}

/** Bar atas layar turunan (Form, Detail, Materi): tombol kembali bulat dan judul. */
@Composable
fun BarAtas(judulBar: String, onKembali: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TombolBulatGaris(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onKlik = onKembali)
        Spacer(Modifier.width(14.dp))
        Text(judulBar, style = judul(20), color = MtColor.Ink, modifier = Modifier.semantics { heading() })
    }
}

/** Tombol ikon bulat putih bergaris (kembali, minggu sebelumnya/berikutnya). */
@Composable
fun TombolBulatGaris(
    ikon: ImageVector,
    deskripsi: String,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    onKlik: () -> Unit
) {
    Box(
        modifier
            .size(44.dp)
            .alpha(if (aktif) 1f else 0.4f)
            .clip(CircleShape)
            .background(MtColor.Surface)
            .border(1.5.dp, MtColor.Line, CircleShape)
            .clickable(enabled = aktif, role = Role.Button, onClickLabel = deskripsi, onClick = onKlik),
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, contentDescription = deskripsi, tint = MtColor.Ink, modifier = Modifier.size(22.dp))
    }
}

/**
 * Chip filter: terpilih pink penuh, lainnya putih bergaris. Satu baris chip dibuat sama lebar
 * lewat [modifier] `weight(1f)` sehingga tepi kiri dan kanannya sejajar dengan kartu.
 * [ikon] opsional di depan label, [ikonAkhir] opsional di belakang.
 */
@Composable
fun ChipFilter(
    label: String,
    dipilih: Boolean,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    ikonAkhir: ImageVector? = null
) {
    val latar by animateColorAsState(if (dipilih) MtColor.Primary else MtColor.Surface, label = "latarChip")
    val warnaIsi by animateColorAsState(if (dipilih) MtColor.Surface else MtColor.Ink, label = "isiChip")
    Row(
        modifier
            .heightIn(min = 40.dp)
            .ketukTekan(CircleShape, role = Role.Tab, skalaTekan = 0.94f, onClick = onKlik)
            .background(latar, CircleShape)
            .border(1.5.dp, if (dipilih) MtColor.Primary else MtColor.Line, CircleShape)
            .padding(start = if (ikon != null) 12.dp else 10.dp, end = if (ikonAkhir != null) 10.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (ikon != null) {
            Icon(ikon, null, tint = if (dipilih) MtColor.Surface else MtColor.Primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = isi(13, 800), color = warnaIsi, maxLines = 1)
        if (ikonAkhir != null) {
            Spacer(Modifier.width(4.dp))
            Icon(ikonAkhir, null, tint = warnaIsi, modifier = Modifier.size(18.dp))
        }
    }
}

/** Kartu kosong bergambar dengan tombol aksi opsional. */
@Composable
fun KartuKosong(
    gambar: Int,
    judulKosong: String,
    pesan: String,
    modifier: Modifier = Modifier,
    aksi: String? = null,
    onAksi: () -> Unit = {}
) {
    Column(
        modifier
            .kartu()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(gambar), null, Modifier.size(120.dp))
        Spacer(Modifier.height(12.dp))
        Text(judulKosong, style = judul(19), color = MtColor.Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(pesan, style = isi(13, 600), color = MtColor.InkMuted, textAlign = TextAlign.Center)
        if (aksi != null) {
            Spacer(Modifier.height(18.dp))
            TombolUtama(aksi, onAksi)
        }
    }
}

/** Dialog konfirmasi dengan dua pilihan; tombol konfirmasi merah untuk aksi yang menghapus. */
@Composable
fun DialogKonfirmasi(
    judulDialog: String,
    pesan: String,
    teksKonfirmasi: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    berbahaya: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onBatal,
        containerColor = MtColor.Surface,
        shape = RoundedCornerShape(MtRadius.Lg),
        title = { Text(judulDialog, style = judul(20), color = MtColor.Ink) },
        text = { Text(pesan, style = isi(14, 600), color = MtColor.InkMuted) },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(teksKonfirmasi, style = isi(14, 800), color = if (berbahaya) MtColor.Error else MtColor.Primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text("Batal", style = isi(14, 800), color = MtColor.Ink)
            }
        }
    )
}
