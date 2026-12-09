package com.maternatrack.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.judul

/** Tombol primer: latar pink, teks putih (Simpan, Tutup, Mengerti). [aktif] false = sedang diproses. */
@Composable
fun TombolUtama(
    teks: String,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    aktif: Boolean = true
) {
    val sumber = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .mengecilSaatDitekan(sumber)
            .alpha(if (aktif) 1f else 0.6f)
            .clip(RoundedCornerShape(MtRadius.Md))
            .background(MtColor.Primary)
            .clickable(enabled = aktif, interactionSource = sumber, indication = ripple(), role = Role.Button, onClick = onKlik),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (ikon != null) {
            Icon(ikon, null, tint = MtColor.Surface, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(teks, style = judul(17), color = MtColor.Surface)
    }
}

/** Tombol sekunder: latar putih bergaris (Batal, Ubah, Hapus). [warna] untuk ikon dan teks. */
@Composable
fun TombolGaris(
    teks: String,
    ikon: ImageVector,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    warna: Color = MtColor.Ink
) {
    val sumber = remember { MutableInteractionSource() }
    Row(
        modifier
            .height(52.dp)
            .mengecilSaatDitekan(sumber)
            .clip(RoundedCornerShape(MtRadius.Md))
            .background(MtColor.Surface)
            .border(1.5.dp, MtColor.Line, RoundedCornerShape(MtRadius.Md))
            .clickable(interactionSource = sumber, indication = ripple(), role = Role.Button, onClick = onKlik)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = warna, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(teks, style = judul(16), color = warna)
    }
}

/** Pegangan kecil di atas lembar bawah. */
@Composable
fun PegangSheet() {
    Box(
        Modifier
            .padding(vertical = 12.dp)
            .size(width = 40.dp, height = 5.dp)
            .background(MtColor.Line, CircleShape)
    )
}

/** Tombol mengecil sedikit saat ditekan; skala dibaca di graphicsLayer agar tidak recompose per frame. */
@Composable
private fun Modifier.mengecilSaatDitekan(sumber: MutableInteractionSource, skalaTekan: Float = 0.96f): Modifier {
    val ditekan by sumber.collectIsPressedAsState()
    val skala = animateFloatAsState(
        if (ditekan) skalaTekan else 1f,
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "skalaTekan"
    )
    return graphicsLayer {
        scaleX = skala.value
        scaleY = skala.value
    }
}

/**
 * Kartu atau baris yang bisa diketuk: riak sesuai [bentuk] dan sedikit mengecil saat ditekan,
 * lalu memantul kembali. Dipakai seragam di semua daftar agar umpan balik sentuhan konsisten.
 */
@Composable
fun Modifier.ketukTekan(
    bentuk: Shape,
    onClickLabel: String? = null,
    role: Role = Role.Button,
    skalaTekan: Float = 0.97f,
    onClick: () -> Unit
): Modifier {
    val sumber = remember { MutableInteractionSource() }
    return this
        .mengecilSaatDitekan(sumber, skalaTekan)
        .clip(bentuk)
        .clickable(
            interactionSource = sumber,
            indication = ripple(),
            role = role,
            onClickLabel = onClickLabel,
            onClick = onClick
        )
}
