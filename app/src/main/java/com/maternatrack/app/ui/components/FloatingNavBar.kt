package com.maternatrack.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maternatrack.app.ui.theme.MtColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

private val BentukBar = RoundedCornerShape(24.dp)
private val BentukTabRadius = 18.dp
private val BentukTab = RoundedCornerShape(BentukTabRadius)
private val LebarTab = 64.dp
private val TinggiTab = 52.dp
private val JarakTab = 8.dp

/** Tinggi navbar: tab 52dp + padding 10dp atas dan bawah. */
val TinggiNavBar = 72.dp

/** Tiga tab utama di navbar. Profil bukan tab, melainkan lembar bawah. */
enum class TabUtama(val label: String, val ikon: ImageVector) {
    BERANDA("Beranda", Icons.Rounded.Home),
    RIWAYAT("Riwayat", Icons.Rounded.History),
    EDUKASI("Edukasi", Icons.AutoMirrored.Rounded.MenuBook)
}

/**
 * Navbar pendek di tengah bawah layar: Beranda, Riwayat, Edukasi, lalu tombol Profil Bunda.
 * Kapsul putih penanda tab mengikuti [posisi] pager (0..2, boleh pecahan saat digeser), jadi
 * ikut bergerak bersama jari. Di antara dua tab kapsul sedikit memanjang, lalu kembali.
 * Warna ikon berpindah bertahap sesuai jarak kapsul ke tab itu.
 */
@Composable
fun FloatingNavBar(
    tampil: Boolean,
    posisi: () -> Float,
    onTab: (TabUtama) -> Unit,
    onProfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val langkah = LebarTab + JarakTab
    val tampakKapsul by animateFloatAsState(if (tampil) 1f else 0f, label = "tampakKapsul")

    Row(
        modifier
            .clip(BentukBar)
            .background(MtColor.Primary)
            // Ketukan di sela tab tidak boleh tembus ke kartu di belakang navbar
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(JarakTab),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.drawBehind {
                // Posisi dibaca di fase gambar saja, jadi menggeser pager tidak memicu komposisi ulang navbar
                val p = posisi().coerceIn(0f, (TabUtama.entries.size - 1).toFloat())
                val pecahan = p - floor(p)
                val regang = (sin(PI * pecahan) * langkah.toPx() * 0.3f).toFloat()
                val kiri = p * langkah.toPx() - regang / 2
                val radius = BentukTabRadius.toPx()
                drawRoundRect(
                    color = MtColor.Surface,
                    topLeft = Offset(kiri.coerceAtLeast(0f), 0f),
                    size = Size(LebarTab.toPx() + regang, size.height),
                    cornerRadius = CornerRadius(radius, radius),
                    alpha = tampakKapsul
                )
            },
            horizontalArrangement = Arrangement.spacedBy(JarakTab)
        ) {
            for (tab in TabUtama.entries) {
                ItemTab(tab, posisi, tampil, onKlik = { onTab(tab) })
            }
        }
        Box(
            Modifier
                .size(width = 60.dp, height = TinggiTab)
                .ketukTekan(BentukTab, onClickLabel = "Buka Profil Bunda", skalaTekan = 0.9f, onClick = onProfil)
                .semantics { contentDescription = "Profil Bunda" },
            contentAlignment = Alignment.Center
        ) {
            // Bulatan bergaris putih menandai Profil sebagai lembar, bukan tab
            Box(
                Modifier
                    .size(38.dp)
                    .border(2.dp, MtColor.Surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, null, tint = MtColor.Surface, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun ItemTab(tab: TabUtama, posisi: () -> Float, tampil: Boolean, onKlik: () -> Unit) {
    // 1 saat kapsul tepat di tab ini, turun ke 0 saat kapsul bergeser satu tab
    val dekat = if (tampil) (1f - abs(posisi() - tab.ordinal)).coerceIn(0f, 1f) else 0f
    Box(
        Modifier
            .size(width = LebarTab, height = TinggiTab)
            .clip(BentukTab)
            // Tanpa riak: kapsul yang bergeser sudah menjadi umpan balik ketukan
            .clickable(interactionSource = null, indication = null, onClick = onKlik)
            .semantics {
                role = Role.Tab
                selected = dekat > 0.5f
                contentDescription = tab.label
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            tab.ikon,
            null,
            tint = lerp(MtColor.Surface, MtColor.Primary, dekat),
            modifier = Modifier
                .size(26.dp)
                .graphicsLayer {
                    val skala = 1f + 0.08f * dekat
                    scaleX = skala
                    scaleY = skala
                }
        )
    }
}

/**
 * Padding isi layar utama: kiri-kanan 20dp. Bawah = jarak navbar dari tepi (12dp) + tinggi navbar
 * + 16dp, sehingga kartu terakhir berhenti tepat di atas navbar tanpa ruang putih berlebih.
 */
@Composable
fun paddingLayarUtama(): PaddingValues {
    val bawah = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(start = 20.dp, end = 20.dp, bottom = bawah + 12.dp + TinggiNavBar + 16.dp)
}

/**
 * Kerangka layar utama (Beranda, Riwayat, Edukasi): satu LazyColumn yang di layar lebar
 * tetap selebar ponsel dan berada di tengah. [jarak] = jarak antar item.
 */
@Composable
fun LayarUtama(listState: LazyListState, jarak: Dp = 24.dp, content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            contentPadding = paddingLayarUtama(),
            verticalArrangement = Arrangement.spacedBy(jarak),
            content = content
        )
    }
}
