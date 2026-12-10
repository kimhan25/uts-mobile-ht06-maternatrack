package com.maternatrack.app.ui.kenalan

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maternatrack.app.ui.components.ilustrasi
import com.maternatrack.app.R
import com.maternatrack.app.data.Akun
import com.maternatrack.app.data.NAMA_MAKS
import com.maternatrack.app.logic.HARI_KEHAMILAN
import com.maternatrack.app.logic.MINGGU_BAWAAN
import com.maternatrack.app.logic.MINGGU_PALING_AKHIR
import com.maternatrack.app.logic.MINGGU_PALING_AWAL
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.logic.hplDariMinggu
import com.maternatrack.app.logic.usiaKehamilan
import com.maternatrack.app.ui.components.DialogKalender
import com.maternatrack.app.ui.components.LepasFokusSaatKeyboardTutup
import com.maternatrack.app.ui.components.TombolBulatGaris
import com.maternatrack.app.ui.components.TombolUtama
import com.maternatrack.app.ui.components.kartu
import com.maternatrack.app.ui.components.ketukTekan
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.LocalDate
import kotlin.math.roundToInt

private const val JUMLAH_LANGKAH = 3

/** Jari-jari jempol bilah minggu; lintasan dimulai dan berakhir sejauh ini dari tepi agar jempol utuh. */
private val JARI_JARI_JEMPOL = 12.dp

/**
 * Perkenalan setelah login pertama, tiga langkah singkat: nama panggilan, usia kandungan
 * (menjadi HPL), dan arahan suplemen. Semua jawaban baru disimpan saat tombol terakhir diketuk,
 * lalu Bunda langsung masuk ke Beranda. Jawaban bisa diubah lagi kapan saja di Profil.
 */
@Composable
fun LayarKenalan(
    akun: Akun,
    namaAwal: String,
    hplAwal: LocalDate?,
    arahanAwal: Boolean,
    onSelesai: (nama: String, hpl: LocalDate?, adaArahanSuplemen: Boolean) -> Unit,
    onGantiAkun: () -> Unit
) {
    val hariIni = remember { LocalDate.now() }
    val fokus = LocalFocusManager.current
    var langkah by rememberSaveable { mutableIntStateOf(0) }
    var nama by rememberSaveable { mutableStateOf(namaAwal) }
    // Usia dipilih per minggu; HPL yang dipilih langsung dari kalender lebih tepat, jadi diutamakan
    val usiaAwal = hplAwal?.let { usiaKehamilan(it, hariIni) }
    var minggu by rememberSaveable { mutableIntStateOf(usiaAwal?.minggu?.coerceAtLeast(MINGGU_PALING_AWAL) ?: MINGGU_BAWAAN) }
    var hplPasti by rememberSaveable { mutableStateOf(if (usiaAwal != null) hplAwal?.toEpochDay() else null) }
    var arahan by rememberSaveable { mutableStateOf(arahanAwal) }
    var kalenderTerbuka by rememberSaveable { mutableStateOf(false) }
    var hplDilewati by rememberSaveable { mutableStateOf(false) }

    val hpl = hplPasti?.let(LocalDate::ofEpochDay) ?: hplDariMinggu(minggu, hariIni)

    fun lanjut() {
        fokus.clearFocus()
        if (langkah < JUMLAH_LANGKAH - 1) {
            langkah++
        } else {
            onSelesai(nama, if (hplDilewati) null else hpl, arahan)
        }
    }

    BackHandler(enabled = langkah > 0) { langkah-- }

    Column(
        Modifier
            .fillMaxSize()
            .background(MtColor.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        BarLangkah(
            langkah,
            onKembali = { langkah-- },
            // Usia kandungan boleh dikosongkan, sama seperti HPL di Profil
            teksLewati = if (langkah == 1) "Nanti saja" else null,
            onLewati = {
                hplDilewati = true
                lanjut()
            }
        )

        AnimatedContent(
            targetState = langkah,
            transitionSpec = {
                val maju = targetState > initialState
                (slideInHorizontally(tween(320)) { if (maju) it / 3 else -it / 3 } + fadeIn(tween(320)))
                    .togetherWith(slideOutHorizontally(tween(240)) { if (maju) -it / 3 else it / 3 } + fadeOut(tween(200)))
            },
            label = "langkahKenalan",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { l ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (l) {
                    0 -> LangkahNama(
                        nama = nama,
                        onUbah = { nama = it.take(NAMA_MAKS) },
                        akun = akun,
                        onLanjut = ::lanjut,
                        onGantiAkun = onGantiAkun
                    )
                    1 -> LangkahUsia(
                        minggu = usiaKehamilan(hpl, hariIni)?.minggu ?: minggu,
                        lebihHari = if (hplPasti != null) usiaKehamilan(hpl, hariIni)?.hari ?: 0 else 0,
                        hpl = hpl,
                        onPilihMinggu = {
                            minggu = it.coerceIn(MINGGU_PALING_AWAL, MINGGU_PALING_AKHIR)
                            hplPasti = null
                        },
                        onBukaKalender = { kalenderTerbuka = true }
                    )
                    else -> LangkahSuplemen(arahan, onPilih = { arahan = it })
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp)
        ) {
            TombolUtama(
                if (langkah == JUMLAH_LANGKAH - 1) "Mulai mencatat" else "Lanjut",
                onKlik = {
                    if (langkah == 1) hplDilewati = false
                    lanjut()
                }
            )
        }
    }

    if (kalenderTerbuka) {
        DialogKalender(
            judulDialog = "Hari perkiraan lahir (HPL)",
            awal = hariIni,
            akhir = hariIni.plusDays(HARI_KEHAMILAN),
            terpilih = hpl,
            onPilih = { t ->
                kalenderTerbuka = false
                hplPasti = t.toEpochDay()
                usiaKehamilan(t, hariIni)?.let { minggu = it.minggu.coerceAtLeast(MINGGU_PALING_AWAL) }
            },
            onTutup = { kalenderTerbuka = false }
        )
    }
}

/**
 * Tombol kembali (mulai langkah kedua), tiga ruas kemajuan yang terisi pink, dan tautan lewati
 * di kanan untuk langkah yang boleh dikosongkan. Tombol utama di bawah tetap di posisi yang sama.
 */
@Composable
private fun BarLangkah(langkah: Int, onKembali: () -> Unit, teksLewati: String?, onLewati: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(width = 92.dp, height = 44.dp)) {
            androidx.compose.animation.AnimatedVisibility(langkah > 0, modifier = Modifier.align(Alignment.CenterStart), enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                TombolBulatGaris(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onKlik = onKembali)
            }
        }
        Row(
            Modifier
                .weight(1f)
                .semantics { contentDescription = "Langkah ${langkah + 1} dari $JUMLAH_LANGKAH" },
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(JUMLAH_LANGKAH) { i ->
                val warna by animateColorAsState(
                    if (i <= langkah) MtColor.Primary else MtColor.Tint,
                    tween(300),
                    label = "ruasLangkah"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(warna, CircleShape)
                )
            }
        }
        // Kolom kanan selebar kolom kiri agar ruas kemajuan tepat di tengah layar
        Box(Modifier.size(width = 92.dp, height = 44.dp), contentAlignment = Alignment.CenterEnd) {
            androidx.compose.animation.AnimatedVisibility(teksLewati != null, enter = fadeIn(), exit = fadeOut()) {
                Text(
                    teksLewati.orEmpty(),
                    style = isi(14, 800),
                    color = MtColor.Primary,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(MtRadius.Sm))
                        .clickable(role = Role.Button, onClick = onLewati)
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                )
            }
        }
    }
}

/** Judul pertanyaan tiap langkah: besar, di tengah, dibaca pembaca layar sebagai judul. */
@Composable
private fun JudulPertanyaan(teks: String) {
    Text(
        teks,
        style = judul(26).copy(lineBreak = LineBreak.Heading),
        color = MtColor.Ink,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .widthIn(max = 360.dp)
            .semantics { heading() }
    )
}

/** Ilustrasi di atas pertanyaan, berdiri di atas lingkaran berwarna lembut. */
@Composable
private fun IlustrasiLangkah(gambar: Int, latar: androidx.compose.ui.graphics.Color, ukuran: Int = 168) {
    Box(Modifier.size(ukuran.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size((ukuran * 0.86f).dp)
                .background(latar, CircleShape)
        )
        Image(ilustrasi(gambar), contentDescription = null, modifier = Modifier.size(ukuran.dp))
    }
}

@Composable
private fun LangkahNama(
    nama: String,
    onUbah: (String) -> Unit,
    akun: Akun,
    onLanjut: () -> Unit,
    onGantiAkun: () -> Unit
) {
    Spacer(Modifier.height(8.dp))
    IlustrasiLangkah(R.drawable.art_maskot, MtColor.PinkSoft, ukuran = 184)
    Spacer(Modifier.height(20.dp))
    JudulPertanyaan("Halo! Bunda ingin dipanggil siapa?")
    Spacer(Modifier.height(24.dp))

    val sumber = remember { MutableInteractionSource() }
    val sedangFokus by sumber.collectIsFocusedAsState()
    val garis by animateColorAsState(if (sedangFokus) MtColor.Primary else MtColor.Line, label = "garisNamaKenalan")
    LepasFokusSaatKeyboardTutup(sedangFokus)
    BasicTextField(
        value = nama,
        onValueChange = onUbah,
        singleLine = true,
        interactionSource = sumber,
        textStyle = judul(20, 500).copy(color = MtColor.Ink),
        cursorBrush = SolidColor(MtColor.Primary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { onLanjut() }),
        modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .semantics { contentDescription = "Nama panggilan" },
        decorationBox = { teks ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .background(MtColor.Surface, RoundedCornerShape(MtRadius.Md))
                    .border(1.dp, garis, RoundedCornerShape(MtRadius.Md))
                    .padding(start = 18.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    if (nama.isEmpty()) Text("Bunda", style = judul(20, 500), color = MtColor.InkMuted)
                    teks()
                }
                Text("${nama.length}/$NAMA_MAKS", style = isi(12, 700), color = MtColor.InkMuted)
            }
        }
    )

    // Akun yang dipakai terlihat jelas, dengan jalan keluar bila salah memilih akun
    if (akun.email != null) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                akun.email,
                style = isi(13, 700),
                color = MtColor.InkMuted,
                maxLines = 1,
                modifier = Modifier.weight(1f, fill = false)
            )
            Text(
                "Ganti akun",
                style = isi(13, 800),
                color = MtColor.Primary,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clip(RoundedCornerShape(MtRadius.Xs))
                    .clickable(role = Role.Button, onClick = onGantiAkun)
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun LangkahUsia(
    minggu: Int,
    lebihHari: Int,
    hpl: LocalDate,
    onPilihMinggu: (Int) -> Unit,
    onBukaKalender: () -> Unit
) {
    Spacer(Modifier.height(16.dp))
    JudulPertanyaan("Sudah berapa minggu usia kandungan Bunda?")
    Spacer(Modifier.height(28.dp))

    // Angka minggu besar diapit tombol kurang dan tambah
    Row(verticalAlignment = Alignment.CenterVertically) {
        TombolLangkah(Icons.Rounded.Remove, "Kurangi satu minggu", aktif = minggu > MINGGU_PALING_AWAL) {
            onPilihMinggu(minggu - 1)
        }
        Column(
            Modifier.width(150.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = minggu,
                transitionSpec = {
                    val naik = targetState > initialState
                    (slideInVertically(spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)) { if (naik) it / 2 else -it / 2 } + fadeIn())
                        .togetherWith(slideOutVertically { if (naik) -it / 2 else it / 2 } + fadeOut())
                },
                label = "angkaMinggu"
            ) { m ->
                Text("$m", style = judul(64, 600), color = MtColor.Ink)
            }
            Text(
                if (lebihHari > 0) "minggu $lebihHari hari" else "minggu",
                style = isi(15, 800),
                color = MtColor.InkMuted
            )
        }
        TombolLangkah(Icons.Rounded.Add, "Tambah satu minggu", aktif = minggu < MINGGU_PALING_AKHIR) {
            onPilihMinggu(minggu + 1)
        }
    }

    Spacer(Modifier.height(28.dp))
    Column(Modifier.widthIn(max = 480.dp)) {
        BilahPilihMinggu(minggu, lebihHari, onPilihMinggu)
        Spacer(Modifier.height(4.dp))
        val trimester = when {
            minggu < 14 -> 1
            minggu < 28 -> 2
            else -> 3
        }
        // Lebar label mengikuti panjang ruas bilah (14, 14, dan 12 minggu) agar tepat di bawahnya
        Row(Modifier.padding(horizontal = JARI_JARI_JEMPOL)) {
            for ((t, panjang) in listOf(1 to 14f, 2 to 14f, 3 to 12f)) {
                Text(
                    "Trimester $t",
                    style = isi(12, if (t == trimester) 800 else 700),
                    color = if (t == trimester) MtColor.Primary else MtColor.InkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(panjang)
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        // HPL hasil hitungan; bisa diganti tanggal pasti dari bidan atau dokter lewat kalender
        Row(
            Modifier
                .kartu()
                .ketukTekan(RoundedCornerShape(MtRadius.Lg), onClickLabel = "Pilih tanggal HPL", skalaTekan = 0.98f, onClick = onBukaKalender)
                .padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Hari perkiraan lahir (HPL)", style = isi(13, 700), color = MtColor.InkMuted)
                Spacer(Modifier.height(2.dp))
                Text("${formatPanjang(hpl)} ${hpl.year}", style = judul(17), color = MtColor.Ink)
            }
            Text("Ubah", style = isi(13, 800), color = MtColor.Primary)
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MtColor.Primary, modifier = Modifier.size(20.dp))
        }
    }
}

/** Tombol bulat besar untuk mengurangi atau menambah minggu. */
@Composable
private fun TombolLangkah(ikon: ImageVector, deskripsi: String, aktif: Boolean, onKlik: () -> Unit) {
    val haptik = LocalHapticFeedback.current
    Box(
        Modifier
            .size(56.dp)
            .alpha(if (aktif) 1f else 0.35f)
            .then(
                if (aktif) {
                    Modifier.ketukTekan(CircleShape, onClickLabel = deskripsi, skalaTekan = 0.9f) {
                        haptik.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onKlik()
                    }
                } else {
                    Modifier
                }
            )
            .background(MtColor.Surface, CircleShape)
            .border(1.dp, MtColor.Line, CircleShape)
            .semantics { contentDescription = deskripsi },
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, contentDescription = null, tint = MtColor.Ink, modifier = Modifier.size(26.dp))
    }
}

/**
 * Bilah 40 minggu yang bisa diketuk atau digeser untuk memilih usia kandungan. Garis putih
 * menandai batas trimester (minggu 14 dan 28), sama seperti bilah di Beranda dan Profil.
 */
@Composable
private fun BilahPilihMinggu(minggu: Int, lebihHari: Int, onPilih: (Int) -> Unit) {
    val haptik = LocalHapticFeedback.current
    val pilih by rememberUpdatedState(onPilih)
    val mingguSekarang by rememberUpdatedState(minggu)
    val kemajuan = ((minggu * 7 + lebihHari) / HARI_KEHAMILAN.toFloat()).coerceIn(0f, 1f)
    val terisi by animateFloatAsState(kemajuan, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium), label = "bilahMinggu")
    val jariJari = JARI_JARI_JEMPOL

    fun pilihDari(x: Float, lebar: Float, sisi: Float) {
        val m = (((x - sisi) / (lebar - 2 * sisi)) * MINGGU_PALING_AKHIR).roundToInt()
            .coerceIn(MINGGU_PALING_AWAL, MINGGU_PALING_AKHIR)
        if (m != mingguSekarang) {
            haptik.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            pilih(m)
        }
    }

    Canvas(
        Modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(Unit) {
                detectTapGestures { pilihDari(it.x, size.width.toFloat(), jariJari.toPx()) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { perubahan, _ ->
                    perubahan.consume()
                    pilihDari(perubahan.position.x, size.width.toFloat(), jariJari.toPx())
                }
            }
            .semantics {
                contentDescription = "Usia kandungan"
                stateDescription = "$minggu minggu"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    minggu.toFloat(),
                    MINGGU_PALING_AWAL.toFloat()..MINGGU_PALING_AKHIR.toFloat(),
                    steps = MINGGU_PALING_AKHIR - MINGGU_PALING_AWAL - 1
                )
                setProgress { nilai ->
                    pilih(nilai.roundToInt().coerceIn(MINGGU_PALING_AWAL, MINGGU_PALING_AKHIR))
                    true
                }
            }
    ) {
        val sisi = jariJari.toPx()
        val tinggi = 12.dp.toPx()
        val lebar = size.width - 2 * sisi
        val atas = (size.height - tinggi) / 2
        val r = CornerRadius(tinggi / 2, tinggi / 2)
        drawRoundRect(MtColor.Tint, topLeft = Offset(sisi, atas), size = Size(lebar, tinggi), cornerRadius = r)
        drawRoundRect(MtColor.Primary, topLeft = Offset(sisi, atas), size = Size(lebar * terisi, tinggi), cornerRadius = r)
        for (batas in listOf(14, 28)) {
            val x = sisi + lebar * batas * 7 / HARI_KEHAMILAN
            drawRect(MtColor.Surface, topLeft = Offset(x - 1.5f, atas), size = Size(3f, tinggi))
        }
        val pusat = Offset(sisi + lebar * terisi, size.height / 2)
        drawCircle(MtColor.Surface, radius = sisi, center = pusat)
        drawCircle(MtColor.Primary, radius = sisi - 1.5.dp.toPx(), center = pusat, style = Stroke(3.dp.toPx()))
    }
}

@Composable
private fun LangkahSuplemen(arahan: Boolean, onPilih: (Boolean) -> Unit) {
    Spacer(Modifier.height(8.dp))
    IlustrasiLangkah(R.drawable.art_suplemen, MtColor.SkyMid, ukuran = 150)
    Spacer(Modifier.height(20.dp))
    JudulPertanyaan("Apakah bidan atau dokter memberi arahan suplemen?")
    Spacer(Modifier.height(24.dp))
    Column(
        Modifier
            .widthIn(max = 480.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PilihanJawaban(
            judulPilihan = "Ya, ada arahan",
            keterangan = "Suplemen ikut dihitung di checklist harian.",
            dipilih = arahan,
            onPilih = { onPilih(true) }
        )
        PilihanJawaban(
            judulPilihan = "Tidak ada",
            keterangan = "Checklist cukup lima kelompok makanan.",
            dipilih = !arahan,
            onPilih = { onPilih(false) }
        )
        Text(
            "Bisa diubah kapan saja di Profil.",
            style = isi(13, 700),
            color = MtColor.InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

/** Kartu jawaban pilihan tunggal: yang dipilih berlatar biru muda dengan tanda centang. */
@Composable
private fun PilihanJawaban(judulPilihan: String, keterangan: String, dipilih: Boolean, onPilih: () -> Unit) {
    val latar by animateColorAsState(if (dipilih) MtColor.SkyTint else MtColor.Surface, label = "latarJawaban")
    val garis by animateColorAsState(if (dipilih) MtColor.Sky else MtColor.Line, label = "garisJawaban")
    val bentuk = RoundedCornerShape(MtRadius.Lg)
    Row(
        Modifier
            .fillMaxWidth()
            .ketukTekan(bentuk, role = Role.RadioButton, skalaTekan = 0.98f, onClick = onPilih)
            .semantics { selected = dipilih }
            .background(latar, bentuk)
            .border(if (dipilih) 2.dp else 1.dp, garis, bentuk)
            .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(judulPilihan, style = judul(17), color = MtColor.Ink)
            Spacer(Modifier.height(2.dp))
            Text(keterangan, style = isi(13, 600), color = MtColor.InkMuted)
        }
        Spacer(Modifier.width(12.dp))
        val skala by animateFloatAsState(if (dipilih) 1f else 0f, spring(dampingRatio = 0.5f), label = "centangJawaban")
        Box(
            Modifier
                .size(26.dp)
                .border(if (dipilih) 0.dp else 1.5.dp, if (dipilih) MtColor.SkyDeep else MtColor.Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(26.dp)
                    .scale(skala)
                    .background(MtColor.SkyDeep, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, null, tint = MtColor.Surface, modifier = Modifier.size(18.dp))
            }
        }
    }
}
