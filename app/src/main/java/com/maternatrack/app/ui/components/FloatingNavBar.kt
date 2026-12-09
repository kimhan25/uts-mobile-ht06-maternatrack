package com.maternatrack.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.maternatrack.app.R
import com.maternatrack.app.ui.theme.MtColor

private val BentukBar = RoundedCornerShape(24.dp)
private val BentukTab = RoundedCornerShape(18.dp)

/** Tinggi navbar: tab 52dp + padding 10dp atas dan bawah. */
val TinggiNavBar = 72.dp

/** Tiga tab utama di navbar. Profil bukan tab, melainkan lembar bawah. */
enum class TabUtama(val label: String, val ikon: ImageVector) {
    BERANDA("Beranda", Icons.Rounded.Home),
    RIWAYAT("Riwayat", Icons.Rounded.History),
    EDUKASI("Edukasi", Icons.AutoMirrored.Rounded.MenuBook)
}

/** Navbar pendek di tengah bawah layar: Beranda, Riwayat, Edukasi, lalu logo untuk Profil Bunda. */
@Composable
fun FloatingNavBar(
    tabAktif: TabUtama?,
    onTab: (TabUtama) -> Unit,
    onProfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .clip(BentukBar)
            .background(MtColor.Primary)
            // Ketukan di sela tab tidak boleh tembus ke kartu di belakang navbar
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (tab in TabUtama.entries) {
            ItemTab(tab, aktif = tab == tabAktif, onKlik = { onTab(tab) })
        }
        Box(
            Modifier
                .size(width = 60.dp, height = 52.dp)
                .clip(BentukTab)
                .clickable(role = Role.Button, onClick = onProfil)
                .semantics { contentDescription = "Profil Bunda" },
            contentAlignment = Alignment.Center
        ) {
            // Logo langsung di atas bar pink, dibingkai garis putih tipis agar terpisah dari latar
            Image(
                painterResource(R.drawable.art_logo),
                null,
                Modifier
                    .size(38.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
            )
        }
    }
}

@Composable
private fun ItemTab(tab: TabUtama, aktif: Boolean, onKlik: () -> Unit) {
    val latar by animateColorAsState(if (aktif) MtColor.Surface else Color.Transparent, label = "latarTab")
    val ikon by animateColorAsState(if (aktif) MtColor.Primary else MtColor.Surface, label = "ikonTab")
    Box(
        Modifier
            .size(width = 64.dp, height = 52.dp)
            .clip(BentukTab)
            .background(latar)
            .clickable(onClick = onKlik)
            .semantics {
                role = Role.Tab
                selected = aktif
                contentDescription = tab.label
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(tab.ikon, null, tint = ikon, modifier = Modifier.size(26.dp))
    }
}

/** Padding isi layar utama: kiri-kanan 20dp, bawah memberi ruang untuk navbar mengambang. */
@Composable
fun paddingLayarUtama(): PaddingValues {
    val bawah = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(start = 20.dp, end = 20.dp, bottom = bawah + TinggiNavBar + 36.dp)
}

/**
 * Kerangka layar utama (Beranda, Riwayat, Edukasi): satu LazyColumn yang di layar lebar
 * tetap selebar ponsel dan berada di tengah.
 */
@Composable
fun LayarUtama(listState: LazyListState, content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            contentPadding = paddingLayarUtama(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            content = content
        )
    }
}
