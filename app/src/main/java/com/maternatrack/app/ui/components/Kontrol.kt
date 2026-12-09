package com.maternatrack.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.isi

/** Tinggi kolom isian satu baris (kolom cari, penanda tanggal). */
val TinggiKontrol = 44.dp

private val TinggiChip = 36.dp
private val JarakChip = 8.dp

/**
 * Baris chip pilihan tunggal yang ringan: putih bergaris tipis, yang terpilih pink muda dengan
 * teks pink. Lebar tiap chip = lebar labelnya ditambah sisa ruang yang dibagi rata, sehingga baris
 * selalu penuh dari tepi kiri ke tepi kanan kartu tanpa memotong label yang panjang.
 */
@Composable
fun BarisPilihan(
    pilihan: List<String>,
    terpilih: Int,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Layout(
        content = {
            pilihan.forEachIndexed { i, label -> ChipPilihan(label, dipilih = i == terpilih, onKlik = { onPilih(i) }) }
        },
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
    ) { ukur, batas ->
        val tinggi = TinggiChip.roundToPx()
        val jarak = JarakChip.roundToPx()
        val lebarLabel = ukur.map { it.maxIntrinsicWidth(tinggi) }
        val tersedia = batas.maxWidth - jarak * (ukur.size - 1)
        val tambahan = ((tersedia - lebarLabel.sum()) / ukur.size).coerceAtLeast(0)
        var sisa = tersedia
        val hasil = ukur.mapIndexed { i, u ->
            // Chip terakhir mengambil sisa piksel pembulatan agar tepi kanannya tepat di tepi baris
            val lebar = if (i == ukur.lastIndex) sisa else minOf(lebarLabel[i] + tambahan, sisa)
            sisa -= lebar
            u.measure(Constraints.fixed(lebar.coerceAtLeast(0), tinggi))
        }
        layout(batas.maxWidth, tinggi) {
            var x = 0
            hasil.forEach {
                it.placeRelative(x, 0)
                x += it.width + jarak
            }
        }
    }
}

@Composable
private fun ChipPilihan(label: String, dipilih: Boolean, onKlik: () -> Unit) {
    val latar by animateColorAsState(if (dipilih) MtColor.PinkSoft else MtColor.Surface, label = "latarChip")
    val garis by animateColorAsState(if (dipilih) MtColor.PinkSoft else MtColor.Line, label = "garisChip")
    val teks by animateColorAsState(if (dipilih) MtColor.Primary else MtColor.Ink, label = "teksChip")
    Box(
        Modifier
            .ketukTekan(CircleShape, role = Role.Tab, skalaTekan = 0.94f, onClick = onKlik)
            .semantics { selected = dipilih }
            .background(latar, CircleShape)
            .border(1.dp, garis, CircleShape)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = isi(13, 800), color = teks, maxLines = 1, softWrap = false)
    }
}

/**
 * Kolom pencarian berbentuk kapsul putih bergaris tipis: ikon kaca pembesar, petunjuk, dan
 * tombol hapus saat terisi. Garis berubah pink saat sedang diketik.
 */
@Composable
fun KolomCari(
    nilai: String,
    onUbah: (String) -> Unit,
    petunjuk: String,
    modifier: Modifier = Modifier
) {
    val fokus = LocalFocusManager.current
    val sumber = remember { MutableInteractionSource() }
    val sedangFokus by sumber.collectIsFocusedAsState()
    val garis by animateColorAsState(if (sedangFokus) MtColor.Primary else MtColor.Line, label = "garisCari")
    LepasFokusSaatKeyboardTutup(sedangFokus)
    BasicTextField(
        value = nilai,
        onValueChange = onUbah,
        singleLine = true,
        textStyle = isi(14, 700).copy(color = MtColor.Ink),
        cursorBrush = SolidColor(MtColor.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { fokus.clearFocus() }),
        interactionSource = sumber,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = petunjuk },
        decorationBox = { teks ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = TinggiKontrol)
                    .background(MtColor.Surface, CircleShape)
                    .border(1.dp, garis, CircleShape)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, null, tint = MtColor.InkMuted, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (nilai.isEmpty()) {
                        Text(petunjuk, style = isi(14, 600), color = MtColor.InkMuted, maxLines = 1)
                    }
                    teks()
                }
                AnimatedVisibility(nilai.isNotEmpty(), enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                    TombolIkonKecil(Icons.Rounded.Close, "Hapus pencarian") {
                        onUbah("")
                        fokus.clearFocus()
                    }
                }
                if (nilai.isEmpty()) Spacer(Modifier.width(10.dp))
            }
        }
    )
}

/** Melepas fokus kolom saat keyboard ditutup (tombol back atau gestur) agar garis pink hilang. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LepasFokusSaatKeyboardTutup(sedangFokus: Boolean) {
    val fokus = LocalFocusManager.current
    val keyboardTerbuka = WindowInsets.isImeVisible
    LaunchedEffect(keyboardTerbuka) { if (!keyboardTerbuka && sedangFokus) fokus.clearFocus() }
}

/** Tombol ikon kecil tanpa garis (hapus pencarian, hapus filter tanggal). */
@Composable
fun TombolIkonKecil(ikon: ImageVector, deskripsi: String, onKlik: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .ketukTekan(CircleShape, onClickLabel = deskripsi, role = Role.Button, skalaTekan = 0.88f, onClick = onKlik)
            .semantics { contentDescription = deskripsi },
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, null, tint = MtColor.Ink, modifier = Modifier.size(20.dp))
    }
}
