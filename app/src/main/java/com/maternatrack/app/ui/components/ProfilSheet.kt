package com.maternatrack.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.border
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.ContentScale
import com.maternatrack.app.R
import com.maternatrack.app.data.NAMA_MAKS
import com.maternatrack.app.logic.HARI_KEHAMILAN
import com.maternatrack.app.logic.UsiaKehamilan
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.logic.usiaKehamilan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate

/**
 * Lembar Profil Bunda: sapaan, usia kehamilan dari HPL, nama panggilan, arahan suplemen,
 * info aplikasi, serta akun Google yang dipakai dan tombol keluar. Semua perubahan langsung tersimpan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilSheet(
    adaArahanSuplemen: Boolean,
    onUbahArahan: (Boolean) -> Unit,
    nama: String,
    onUbahNama: (String) -> Unit,
    hpl: LocalDate?,
    onUbahHpl: (LocalDate) -> Unit,
    email: String?,
    onKeluar: () -> Unit,
    onTutup: () -> Unit
) {
    val hariIni = LocalDate.now()
    val usia = hpl?.let { usiaKehamilan(it, hariIni) }
    var kalenderTerbuka by rememberSaveable { mutableStateOf(false) }
    var konfirmasiKeluar by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MtColor.Surface,
        dragHandle = { PegangSheet() }
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar Bunda: ilustrasi maskot utuh di ubin kuning, sama seperti ubin ilustrasi
                // waktu makan di Detail dan ubin materi di Edukasi
                Box(
                    Modifier
                        .size(64.dp)
                        .background(MtColor.Header, RoundedCornerShape(MtRadius.Md))
                        .padding(start = 4.dp, end = 4.dp, top = 6.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Image(
                        painterResource(R.drawable.art_maskot),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Halo, ${nama.trim().ifEmpty { "Bunda" }}!", style = judul(22), color = MtColor.Ink)
                    Text(
                        usia?.let { "Minggu ke-${it.minggu}, trimester ${it.trimester}" } ?: "Profil Bunda",
                        style = isi(13, 700),
                        color = MtColor.InkMuted
                    )
                }
            }

            KartuDataBunda(nama, onUbahNama, usia, hpl, onUbahHpl = { kalenderTerbuka = true })

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MtColor.SkyMid, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.art_suplemen), null, Modifier.size(56.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Saya mendapat arahan suplemen dari nakes", style = judul(16), color = MtColor.Ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Matikan jika tidak diresepkan. Suplemen tidak ikut dihitung dalam persentase.",
                        style = isi(12, 600),
                        color = MtColor.Ink
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = adaArahanSuplemen,
                    onCheckedChange = onUbahArahan,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MtColor.SkyDeep,
                        checkedThumbColor = MtColor.Surface,
                        uncheckedTrackColor = MtColor.Surface,
                        uncheckedBorderColor = MtColor.InkMuted,
                        uncheckedThumbColor = MtColor.InkMuted
                    )
                )
            }

            Column(Modifier.padding(top = 8.dp)) {
                Text("Tentang MaternaTrack", style = judul(16), color = MtColor.Ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Aplikasi edukasi untuk mencatat keragaman isi piring selama kehamilan. " +
                        "Catatan tersimpan di perangkat ini dan bisa dipakai tanpa internet. Bukan alat " +
                        "diagnosis dan tidak menentukan kebutuhan gizi atau dosis suplemen. Usia kehamilan " +
                        "dihitung dari HPL sebagai perkiraan. Selalu ikuti arahan tenaga kesehatan.",
                    style = isi(14, 600),
                    color = MtColor.InkMuted
                )
            }

            KartuAkun(email, onKeluar = { konfirmasiKeluar = true })

            TombolUtama("Selesai", onTutup)
        }
    }

    if (konfirmasiKeluar) {
        DialogKonfirmasi(
            judulDialog = "Keluar dari akun?",
            pesan = "Catatan makan tetap tersimpan di ponsel ini dan muncul lagi saat Bunda masuk kembali.",
            teksKonfirmasi = "Keluar",
            onKonfirmasi = {
                konfirmasiKeluar = false
                onKeluar()
            },
            onBatal = { konfirmasiKeluar = false }
        )
    }

    if (kalenderTerbuka) {
        DialogKalender(
            judulDialog = "Hari perkiraan lahir (HPL)",
            awal = hariIni,
            akhir = hariIni.plusDays(HARI_KEHAMILAN),
            terpilih = hpl ?: hariIni.plusDays(HARI_KEHAMILAN / 2),
            onPilih = { t ->
                kalenderTerbuka = false
                onUbahHpl(t)
            },
            onTutup = { kalenderTerbuka = false }
        )
    }
}

/**
 * Data Bunda dalam satu kartu bergaris: nama panggilan dan HPL (opsional). Usia kehamilan
 * dan bilah trimester baru muncul setelah HPL diisi, jadi kartu tetap ringkas bila dikosongkan.
 */
@Composable
private fun KartuDataBunda(
    nama: String,
    onUbahNama: (String) -> Unit,
    usia: UsiaKehamilan?,
    hpl: LocalDate?,
    onUbahHpl: () -> Unit
) {
    Column(
        Modifier
            .kartu()
            .animateContentSize()
    ) {
        FieldNama(nama, onUbahNama, Modifier.padding(16.dp))
        HorizontalDivider(color = MtColor.Line)
        Row(
            Modifier
                .fillMaxWidth()
                .ketukTekan(RoundedCornerShape(MtRadius.Lg), onClickLabel = "Atur HPL", skalaTekan = 0.98f, onClick = onUbahHpl)
                .padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Hari perkiraan lahir (HPL)", style = judul(15), color = MtColor.Ink)
                Text(
                    hpl?.let { formatPanjang(it) + " ${it.year}" } ?: "Opsional",
                    style = isi(13, 700),
                    color = if (hpl == null) MtColor.InkMuted else MtColor.Ink
                )
            }
            Text(
                if (hpl == null) "Atur" else "Ubah",
                style = isi(13, 800),
                color = MtColor.Primary
            )
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MtColor.Primary, modifier = Modifier.size(20.dp))
        }
        if (usia != null) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                BilahKehamilan(usia.kemajuan, Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row {
                    for (t in 1..3) {
                        Text(
                            "Trimester $t",
                            style = isi(11, if (t == usia.trimester) 800 else 700),
                            color = if (t == usia.trimester) MtColor.Primary else MtColor.InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/** Akun Google yang sedang dipakai (logo G + email) dengan tombol keluar di kanan. */
@Composable
private fun KartuAkun(email: String?, onKeluar: () -> Unit) {
    Row(
        Modifier
            .kartu()
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Masuk dengan Google", style = isi(12, 700), color = MtColor.InkMuted)
            Text(email ?: "Akun Google", style = judul(15), color = MtColor.Ink, maxLines = 1)
        }
        Text(
            "Keluar",
            style = isi(14, 800),
            color = MtColor.Error,
            modifier = Modifier
                .clip(RoundedCornerShape(MtRadius.Sm))
                .clickable(role = Role.Button, onClick = onKeluar)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }
}

/** Bilah 40 minggu: lintasan lilac, isi pink beranimasi, garis putih di batas minggu 14 dan 28. */
@Composable
internal fun BilahKehamilan(
    kemajuan: Float,
    modifier: Modifier = Modifier,
    tinggi: Dp = 12.dp,
    lintasan: Color = MtColor.Tint,
    pemisah: Color = MtColor.Surface
) {
    val isi by animateFloatAsState(kemajuan, tween(700), label = "kemajuanKehamilan")
    // Bilah 40 minggu; celah tipis berwarna latar menandai batas trimester (minggu 14 dan 28)
    Canvas(modifier.height(tinggi)) {
        val r = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(lintasan, cornerRadius = r)
        drawRoundRect(MtColor.Primary, size = Size(size.width * isi, size.height), cornerRadius = r)
        for (minggu in listOf(14, 28)) {
            val x = size.width * minggu * 7 / HARI_KEHAMILAN
            drawRect(pemisah, topLeft = Offset(x - 1.5f, 0f), size = Size(3f, size.height))
        }
    }
}

/** Kolom nama panggilan untuk sapaan di Beranda; kosong berarti "Bunda". */
@Composable
private fun FieldNama(nama: String, onUbah: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Nama panggilan", style = judul(15), color = MtColor.Ink, modifier = Modifier.weight(1f))
            Text("${nama.length}/$NAMA_MAKS", style = isi(12, 700), color = MtColor.InkMuted)
        }
        Spacer(Modifier.height(8.dp))
        val sumber = remember { MutableInteractionSource() }
        val fokus by sumber.collectIsFocusedAsState()
        val garis by animateColorAsState(if (fokus) MtColor.Primary else MtColor.Line, label = "garisNama")
        LepasFokusSaatKeyboardTutup(fokus)
        BasicTextField(
            value = nama,
            onValueChange = { onUbah(it.take(NAMA_MAKS)) },
            singleLine = true,
            interactionSource = sumber,
            textStyle = isi(15, 700).copy(color = MtColor.Ink),
            cursorBrush = SolidColor(MtColor.Primary),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            decorationBox = { teks ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .background(MtColor.Surface, RoundedCornerShape(MtRadius.Md))
                        .border(1.dp, garis, RoundedCornerShape(MtRadius.Md))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (nama.isEmpty()) Text("Bunda", style = isi(15, 700), color = MtColor.InkMuted)
                    teks()
                }
            }
        )
    }
}
