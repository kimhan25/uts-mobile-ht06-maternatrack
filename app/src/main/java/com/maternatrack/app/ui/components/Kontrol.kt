package com.maternatrack.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.isi

/** Tinggi bersama kontrol di atas daftar (segmen, kolom cari, penanda tanggal) agar sejajar dan seirama. */
val TinggiKontrol = 44.dp

/**
 * Pemilih bersegmen ringan: lintasan lilac muda selebar kartu dengan penanda putih bergaris tipis
 * yang bergeser ke pilihan baru. Satu kesatuan, jadi tepinya selalu sejajar dengan kartu di bawahnya.
 */
@Composable
fun PilihanSegmen(
    pilihan: List<String>,
    terpilih: Int,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(TinggiKontrol)
            .background(MtColor.Tint, CircleShape)
            .padding(4.dp)
    ) {
        val lebar = maxWidth / pilihan.size
        val geser by animateDpAsState(
            lebar * terpilih,
            spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
            label = "penandaSegmen"
        )
        Box(
            Modifier
                .offset { IntOffset(geser.roundToPx(), 0) }
                .width(lebar)
                .fillMaxHeight()
                .background(MtColor.Surface, CircleShape)
                .border(1.dp, MtColor.Line, CircleShape)
        )
        Row(Modifier.fillMaxSize().selectableGroup()) {
            pilihan.forEachIndexed { i, label ->
                val dipilih = i == terpilih
                val warna by animateColorAsState(if (dipilih) MtColor.Ink else MtColor.InkMuted, label = "teksSegmen")
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(selected = dipilih, role = Role.Tab, onClick = { onPilih(i) }),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = isi(13, 800), color = warna, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Kolom pencarian berbentuk kapsul lilac, seirama dengan [PilihanSegmen]: ikon kaca pembesar,
 * petunjuk, dan tombol hapus saat terisi. Garis pink tipis muncul saat sedang diketik.
 */
@OptIn(ExperimentalLayoutApi::class)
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
    val garis by animateColorAsState(if (sedangFokus) MtColor.Primary else MtColor.Tint, label = "garisCari")
    // Keyboard ditutup (tombol back atau gestur) berarti selesai mengetik: lepaskan fokus
    val keyboardTerbuka = WindowInsets.isImeVisible
    LaunchedEffect(keyboardTerbuka) { if (!keyboardTerbuka && sedangFokus) fokus.clearFocus() }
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
                    .background(MtColor.Tint, CircleShape)
                    .border(1.dp, garis, CircleShape)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, null, tint = MtColor.Primary, modifier = Modifier.size(20.dp))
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
