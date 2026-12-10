package com.maternatrack.app.ui.components

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.LocalContext
import com.maternatrack.app.R
import java.util.concurrent.ConcurrentHashMap

/**
 * Cache ilustrasi PNG untuk seluruh aplikasi. painterResource men-decode ulang PNG setiap kali
 * sebuah kartu masuk ke layar; dengan cache ini setiap gambar cukup di-decode sekali, sehingga
 * daftar Riwayat tetap mulus saat digulir cepat. Semua ilustrasi berukuran kecil (320 px),
 * jadi totalnya hanya beberapa MB.
 */
private val cacheIlustrasi = ConcurrentHashMap<Int, ImageBitmap>()

private fun ambilIlustrasi(res: Resources, @DrawableRes id: Int): ImageBitmap =
    cacheIlustrasi.getOrPut(id) { ImageBitmap.imageResource(res, id) }

/** Painter untuk ilustrasi PNG dari cache bersama. Ikon vektor tetap memakai painterResource. */
@Composable
fun ilustrasi(@DrawableRes id: Int): Painter {
    val res = LocalContext.current.resources
    return remember(id) { BitmapPainter(ambilIlustrasi(res, id)) }
}

/** Men-decode semua ilustrasi lebih dulu di thread latar agar layar pertama tidak menunggu. */
fun siapkanIlustrasi(res: Resources) {
    for (id in SEMUA_ILUSTRASI) ambilIlustrasi(res, id)
}

private val SEMUA_ILUSTRASI = intArrayOf(
    R.drawable.art_maskot, R.drawable.art_logo,
    R.drawable.art_pokok, R.drawable.art_hewani, R.drawable.art_nabati,
    R.drawable.art_sayur, R.drawable.art_buah, R.drawable.art_suplemen,
    R.drawable.art_sarapan, R.drawable.art_siang, R.drawable.art_malam, R.drawable.art_camilan,
    R.drawable.art_piring_kosong, R.drawable.art_lampu, R.drawable.art_buku
)
