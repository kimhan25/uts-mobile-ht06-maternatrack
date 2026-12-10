package com.maternatrack.app.ui.masuk

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maternatrack.app.ui.components.ilustrasi
import com.maternatrack.app.R
import com.maternatrack.app.ui.PenyediaViewModel
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Layar Masuk: ilustrasi Bunda dikelilingi makanan yang melayang pelan, nama aplikasi, dan satu
 * tombol "Masuk dengan Google". Setelah berhasil, kerangka aplikasi otomatis berpindah ke
 * perkenalan (login pertama) atau langsung ke Beranda.
 */
@Composable
fun LayarMasuk(viewModel: MasukViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    val konteks = LocalContext.current
    // Elemen muncul bergantian: ilustrasi, judul, lalu tombol
    val muncul = remember { List(3) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        muncul.forEachIndexed { i, a ->
            launch {
                delay(90L * i)
                a.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MtColor.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ilustrasi dan judul berkelompok di tengah ruang di atas tombol. Ilustrasi tetap persegi
        // dan boleh mengecil (fill = false), sehingga pas di ponsel pendek maupun tinggi.
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IlustrasiSambutan(
                Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 340.dp)
                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
                    .muncul(muncul[0].value, geser = 24.dp)
            )
            Spacer(Modifier.height(20.dp))
            JudulSambutan(Modifier.muncul(muncul[1].value, geser = 16.dp))
        }
        Spacer(Modifier.height(32.dp))
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .muncul(muncul[2].value, geser = 12.dp)
                .padding(bottom = 20.dp)
        ) {
            TombolGoogle(
                sedangMasuk = viewModel.sedangMasuk,
                onKlik = { viewModel.masuk(konteks) }
            )
            AnimatedVisibility(
                visible = viewModel.pesanGagal != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    viewModel.pesanGagal.orEmpty(),
                    style = isi(14, 700),
                    color = MtColor.Error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
    }
}

/** Logo, nama aplikasi, dan satu kalimat ajakan; baris kalimat diseimbangkan agar tidak ada kata yatim. */
@Composable
private fun JudulSambutan(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(ilustrasi(R.drawable.art_logo), contentDescription = null, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(10.dp))
            Text("MaternaTrack", style = judul(32), color = MtColor.Ink)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Catat isi piring setiap hari dan pantau keragaman gizi selama kehamilan.",
            style = isi(16, 600).copy(lineBreak = LineBreak.Heading),
            color = MtColor.InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )
    }
}

/** Naik sedikit sambil memudar masuk; nilai dibaca di graphicsLayer agar tidak recompose per frame. */
private fun Modifier.muncul(nilai: Float, geser: Dp) = graphicsLayer {
    alpha = nilai
    translationY = (1f - nilai) * geser.toPx()
}

/**
 * Tombol masuk sesuai pedoman Google: latar putih bergaris tipis, logo "G" berwarna, dan teks
 * "Masuk dengan Google". Selama pemilih akun terbuka, logo diganti indikator berputar.
 */
@Composable
private fun TombolGoogle(sedangMasuk: Boolean, onKlik: () -> Unit) {
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState()
    val skala by animateFloatAsState(
        if (ditekan) 0.97f else 1f,
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "skalaGoogle"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = skala
                scaleY = skala
            }
            .clip(RoundedCornerShape(MtRadius.Md))
            .background(MtColor.Surface)
            .border(1.dp, MtColor.Line, RoundedCornerShape(MtRadius.Md))
            .clickable(
                enabled = !sedangMasuk,
                interactionSource = sumber,
                indication = ripple(),
                role = Role.Button,
                onClick = onKlik
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
            if (sedangMasuk) {
                CircularProgressIndicator(
                    color = MtColor.Primary,
                    trackColor = MtColor.PinkSoft,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            if (sedangMasuk) "Menunggu akun Google" else "Masuk dengan Google",
            style = judul(17),
            color = MtColor.Ink
        )
    }
}

/** Satu makanan yang melayang di sekitar Bunda: posisi relatif (0..1) terhadap kotak ilustrasi. */
private data class Melayang(val gambar: Int, val x: Float, val y: Float, val ukuran: Float, val miring: Float, val jeda: Int)

private val makananMelayang = listOf(
    Melayang(R.drawable.art_sayur, x = 0.02f, y = 0.10f, ukuran = 0.22f, miring = -8f, jeda = 0),
    Melayang(R.drawable.art_pokok, x = 0.00f, y = 0.58f, ukuran = 0.20f, miring = 6f, jeda = 700),
    Melayang(R.drawable.art_hewani, x = 0.78f, y = 0.06f, ukuran = 0.20f, miring = 8f, jeda = 350),
    Melayang(R.drawable.art_nabati, x = 0.80f, y = 0.62f, ukuran = 0.19f, miring = -6f, jeda = 1050)
)

/**
 * Ilustrasi pembuka: lingkaran pink muda, Bunda di tengah, dan empat kelompok makanan yang naik
 * turun pelan dengan irama berbeda, sehingga terasa hidup tanpa ramai.
 */
@Composable
private fun IlustrasiSambutan(modifier: Modifier = Modifier) {
    val gerak = rememberInfiniteTransition(label = "melayang")
    BoxWithConstraints(modifier) {
        val sisi = minOf(maxWidth, maxHeight)
        Box(
            Modifier
                .align(Alignment.Center)
                .size(sisi * 0.80f)
                .background(MtColor.PinkSoft, CircleShape)
        )
        Image(
            ilustrasi(R.drawable.art_maskot),
            contentDescription = "Ilustrasi Bunda membawa semangkuk buah",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = sisi * 0.06f)
                .size(sisi * 0.78f)
        )
        for (m in makananMelayang) {
            val naik by gerak.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(2400, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse,
                    StartOffset(m.jeda)
                ),
                label = "naikTurun"
            )
            Image(
                ilustrasi(m.gambar),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = sisi * m.x, y = sisi * m.y)
                    .size(sisi * m.ukuran)
                    .graphicsLayer {
                        translationY = -naik * 8.dp.toPx()
                        rotationZ = m.miring + naik * 4f
                    }
            )
        }
    }
}
