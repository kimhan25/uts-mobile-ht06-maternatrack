package com.maternatrack.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.maternatrack.app.data.Akun
import com.maternatrack.app.logic.materiUntuk
import com.maternatrack.app.logic.namaPanggilanDari
import com.maternatrack.app.ui.beranda.BerandaScreen
import com.maternatrack.app.ui.components.FloatingNavBar
import com.maternatrack.app.ui.components.PesanOperasi
import com.maternatrack.app.ui.components.PopupHariLengkap
import com.maternatrack.app.ui.components.ProfilSheet
import com.maternatrack.app.ui.components.TabUtama
import com.maternatrack.app.ui.components.ToastOperasi
import com.maternatrack.app.ui.detail.DetailScreen
import com.maternatrack.app.ui.edukasi.EdukasiScreen
import com.maternatrack.app.ui.edukasi.MateriScreen
import com.maternatrack.app.ui.form.FormScreen
import com.maternatrack.app.ui.form.HasilSimpan
import com.maternatrack.app.ui.kenalan.LayarKenalan
import com.maternatrack.app.ui.masuk.LayarMasuk
import com.maternatrack.app.ui.navigasi.Rute
import com.maternatrack.app.ui.riwayat.RiwayatScreen
import com.maternatrack.app.ui.theme.MtColor
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DURASI_TRANSISI = 260

/** Tahap yang tampil: layar Masuk, perkenalan untuk akun yang baru pertama masuk, atau aplikasi. */
private sealed interface Tahap {
    data object Masuk : Tahap
    data class Kenalan(val akun: Akun) : Tahap
    data object Aplikasi : Tahap
}

/**
 * Gerbang aplikasi: tanpa akun tampil layar Masuk (login Google); akun yang belum pernah
 * berkenalan di ponsel ini diajak mengisi nama, usia kandungan, dan arahan suplemen; setelah itu
 * aplikasi utama. Perpindahan tahap memudar lembut, bukan berganti mendadak.
 */
@Composable
fun MaternaTrackApp(appViewModel: AppViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    val akun by appViewModel.akun.collectAsStateWithLifecycle()
    val uidKenalan by appViewModel.uidKenalan.collectAsStateWithLifecycle()
    val tahap = akun.let {
        when {
            it == null -> Tahap.Masuk
            it.uid != uidKenalan -> Tahap.Kenalan(it)
            else -> Tahap.Aplikasi
        }
    }

    AnimatedContent(
        targetState = tahap,
        contentKey = { it::class },
        transitionSpec = {
            (fadeIn(tween(420, delayMillis = 80)) + scaleIn(tween(420, delayMillis = 80), initialScale = 0.97f))
                .togetherWith(fadeOut(tween(200)))
        },
        label = "tahapAplikasi",
        modifier = Modifier.background(MtColor.Bg)
    ) { t ->
        when (t) {
            Tahap.Masuk -> LayarMasuk()
            is Tahap.Kenalan -> {
                val nama by appViewModel.nama.collectAsStateWithLifecycle()
                val hpl by appViewModel.hpl.collectAsStateWithLifecycle()
                val arahan by appViewModel.adaArahanSuplemen.collectAsStateWithLifecycle()
                // Pengguna lama (sebelum ada login) sudah punya nama dan HPL: dipakai sebagai isian awal.
                // Akun lain di ponsel yang sama mulai dari nama akun Google-nya.
                val penggunaLama = uidKenalan == null
                LayarKenalan(
                    akun = t.akun,
                    namaAwal = if (penggunaLama && nama.isNotBlank()) nama else namaPanggilanDari(t.akun.namaLengkap),
                    hplAwal = if (penggunaLama) hpl else null,
                    arahanAwal = arahan,
                    onSelesai = { n, h, a -> appViewModel.selesaikanKenalan(t.akun.uid, n, h, a) },
                    onGantiAkun = appViewModel::keluar
                )
            }
            Tahap.Aplikasi -> AplikasiUtama(appViewModel)
        }
    }
}

/**
 * Aplikasi utama setelah masuk: NavHost (Utama, Materi, Form, Detail). Tujuan Utama berisi pager tiga layar
 * (Beranda, Riwayat, Edukasi) yang bisa digeser ke samping. Di atasnya: navbar mengambang yang
 * mengikuti pager, toast hasil operasi, pop-up hari lengkap, dan lembar Profil.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AplikasiUtama(appViewModel: AppViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    val nav = rememberNavController()
    val entri by nav.currentBackStackEntryAsState()
    val tujuan = entri?.destination
    // Tiga tab utama berada dalam satu pager agar bisa digeser ke samping seperti aplikasi ponsel
    val pager = rememberPagerState { TabUtama.entries.size }
    val diUtama = tujuan?.hasRoute<Rute.Utama>() == true
    val tabAktif = if (diUtama) TabUtama.entries[pager.currentPage] else null

    val adaArahanSuplemen by appViewModel.adaArahanSuplemen.collectAsStateWithLifecycle()
    val nama by appViewModel.nama.collectAsStateWithLifecycle()
    val hpl by appViewModel.hpl.collectAsStateWithLifecycle()
    val akun by appViewModel.akun.collectAsStateWithLifecycle()

    // Toast hasil operasi; pesan hapus tampil lebih lama agar sempat diurungkan
    var pesan by remember { mutableStateOf<PesanOperasi?>(null) }
    LaunchedEffect(pesan) {
        val p = pesan ?: return@LaunchedEffect
        delay(if (p is PesanOperasi.Dihapus) 6000 else 2500)
        pesan = null
    }
    var popupLengkap by rememberSaveable { mutableStateOf(false) }
    var pemicuLompat by remember { mutableIntStateOf(0) }
    var profilTerbuka by rememberSaveable { mutableStateOf(false) }

    fun tampilkanHasil(hasil: HasilSimpan) {
        if (hasil.hariIniJadiLengkap) {
            // Pop-up menggantikan toast agar perayaan tidak bertumpuk dengan notifikasi biasa
            pemicuLompat++
            popupLengkap = true
        } else {
            pesan = PesanOperasi.Disimpan(hasil.catatan, hasil.persenTanggal, hasil.diubah)
        }
    }

    // Posisi gulir tiap tab disimpan di sini agar tab yang diketuk ulang bisa kembali ke atas
    val gulirBeranda = rememberLazyListState()
    val gulirRiwayat = rememberLazyListState()
    val gulirEdukasi = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Navbar sembunyi saat menggulir ke bawah dan muncul lagi saat menggulir ke atas
    var navDiminta by remember { mutableStateOf(true) }
    val ambangGulir = with(LocalDensity.current) { 16.dp.toPx() }
    val pantauGulir = remember {
        object : NestedScrollConnection {
            var akumulasi = 0f
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy != 0f && (dy > 0f) != (akumulasi > 0f)) akumulasi = 0f
                akumulasi += dy
                if (akumulasi < -ambangGulir) navDiminta = false
                if (akumulasi > ambangGulir) navDiminta = true
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(tujuan, pager.currentPage) { navDiminta = true }
    // Di puncak dan di akhir daftar navbar selalu tampil, sehingga ruang kosong di bawah terisi navbar
    val gulirAktif = when (tabAktif) {
        TabUtama.BERANDA -> gulirBeranda
        TabUtama.RIWAYAT -> gulirRiwayat
        TabUtama.EDUKASI -> gulirEdukasi
        null -> null
    }
    val diUjung = gulirAktif != null && (!gulirAktif.canScrollBackward || !gulirAktif.canScrollForward)
    val keyboardTerbuka = WindowInsets.isImeVisible
    // Setelah mengetik (misalnya mencari cerita) daftar bisa memendek; navbar dimunculkan kembali
    LaunchedEffect(keyboardTerbuka) { if (!keyboardTerbuka) navDiminta = true }
    val geserNav = animateFloatAsState(
        if (tabAktif != null && (navDiminta || diUjung) && !keyboardTerbuka) 0f else 1f,
        spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "geserNav"
    )
    val bawah = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun pindahTab(tab: TabUtama) {
        if (tab == tabAktif) {
            // Mengetuk tab yang sedang aktif menggulir kembali ke atas
            navDiminta = true
            val gulir = when (tab) {
                TabUtama.BERANDA -> gulirBeranda
                TabUtama.RIWAYAT -> gulirRiwayat
                TabUtama.EDUKASI -> gulirEdukasi
            }
            scope.launch { gulir.animateScrollToItem(0) }
            return
        }
        scope.launch {
            pager.animateScrollToPage(tab.ordinal, animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f))
        }
    }

    // Tombol back dari Riwayat atau Edukasi kembali ke Beranda dulu sebelum keluar aplikasi
    BackHandler(enabled = diUtama && pager.currentPage != TabUtama.BERANDA.ordinal) {
        pindahTab(TabUtama.BERANDA)
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MtColor.Bg)
                .statusBarsPadding()
                .nestedScroll(pantauGulir)
        ) {
            NavHost(
                navController = nav,
                startDestination = Rute.Utama,
                enterTransition = { fadeIn(tween(DURASI_TRANSISI)) },
                exitTransition = { fadeOut(tween(DURASI_TRANSISI)) }
            ) {
                composable<Rute.Utama> { e ->
                    HorizontalPager(
                        state = pager,
                        key = { TabUtama.entries[it] }
                    ) { halaman ->
                        when (TabUtama.entries[halaman]) {
                            TabUtama.BERANDA -> BerandaScreen(
                                listState = gulirBeranda,
                                pemicuLompat = pemicuLompat,
                                onCatat = { nav.bukaDari(e, Rute.Form()) },
                                onRiwayat = { pindahTab(TabUtama.RIWAYAT) },
                                onBukaCatatan = { id -> nav.bukaDari(e, Rute.Detail(id)) },
                                onEdukasi = { pindahTab(TabUtama.EDUKASI) },
                                onMateriKomponen = { k -> nav.bukaDari(e, Rute.Materi(materiUntuk(k).id)) }
                            )
                            TabUtama.RIWAYAT -> RiwayatScreen(
                                listState = gulirRiwayat,
                                onCatat = { nav.bukaDari(e, Rute.Form()) },
                                onBukaCatatan = { id -> nav.bukaDari(e, Rute.Detail(id)) }
                            )
                            TabUtama.EDUKASI -> EdukasiScreen(
                                listState = gulirEdukasi,
                                onBukaMateri = { id -> nav.bukaDari(e, Rute.Materi(id)) }
                            )
                        }
                    }
                }
                composable<Rute.Materi>(
                    enterTransition = { masukGeser() },
                    popExitTransition = { keluarGeser() }
                ) { e ->
                    MateriScreen(e.toRoute<Rute.Materi>().id, onKembali = { nav.kembaliDari(e) })
                }
                composable<Rute.Form>(
                    enterTransition = { masukGeser() },
                    popExitTransition = { keluarGeser() }
                ) { e ->
                    FormScreen(
                        onKembali = { nav.kembaliDari(e) },
                        onSelesai = { hasil ->
                            nav.kembaliDari(e)
                            tampilkanHasil(hasil)
                        },
                        onBukaProfil = { profilTerbuka = true }
                    )
                }
                composable<Rute.Detail>(
                    enterTransition = { masukGeser() },
                    popExitTransition = { keluarGeser() }
                ) { e ->
                    DetailScreen(
                        onKembali = { nav.kembaliDari(e) },
                        onUbah = { id -> nav.bukaDari(e, Rute.Form(id)) },
                        onHapus = { catatan ->
                            appViewModel.hapus(catatan)
                            nav.kembaliDari(e)
                            pesan = PesanOperasi.Dihapus(catatan)
                        }
                    )
                }
            }

            FloatingNavBar(
                tampil = diUtama,
                posisi = { pager.currentPage + pager.currentPageOffsetFraction },
                onTab = ::pindahTab,
                onProfil = { profilTerbuka = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
                    .graphicsLayer {
                        // Turun sejauh tinggi navbar + jarak bawah; nilai animasi dibaca di fase gambar saja
                        translationY = geserNav.value * (size.height + 12.dp.toPx() + bawah.toPx())
                    }
            )

            // Toast turun dari atas; data terakhir diingat agar animasi keluar tetap berisi
            var pesanTerakhir by remember { mutableStateOf<PesanOperasi?>(null) }
            if (pesan != null) pesanTerakhir = pesan
            AnimatedVisibility(
                visible = pesan != null,
                enter = slideInVertically(spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)) { -it } +
                    fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 560.dp)
                    .padding(start = 12.dp, end = 12.dp, top = 8.dp)
            ) {
                pesanTerakhir?.let { p ->
                    ToastOperasi(
                        pesan = p,
                        hariIni = LocalDate.now(),
                        onTutup = { pesan = null },
                        onUrungkan = { catatan ->
                            appViewModel.pulihkan(catatan)
                            pesan = null
                        }
                    )
                }
            }
        }

        AnimatedVisibility(visible = popupLengkap, enter = fadeIn(), exit = fadeOut()) {
            PopupHariLengkap(adaArahanSuplemen, onTutup = { popupLengkap = false })
        }
    }

    if (profilTerbuka) {
        ProfilSheet(
            adaArahanSuplemen = adaArahanSuplemen,
            onUbahArahan = appViewModel::ubahArahanSuplemen,
            nama = nama,
            onUbahNama = appViewModel::ubahNama,
            hpl = hpl,
            onUbahHpl = appViewModel::ubahHpl,
            email = akun?.email,
            onKeluar = {
                profilTerbuka = false
                appViewModel.keluar()
            },
            onTutup = { profilTerbuka = false }
        )
    }
}

private fun androidx.compose.animation.AnimatedContentTransitionScope<NavBackStackEntry>.masukGeser() =
    slideIntoContainer(SlideDirection.Start, tween(DURASI_TRANSISI)) + fadeIn(tween(DURASI_TRANSISI))

private fun androidx.compose.animation.AnimatedContentTransitionScope<NavBackStackEntry>.keluarGeser() =
    slideOutOfContainer(SlideDirection.End, tween(DURASI_TRANSISI)) + fadeOut(tween(DURASI_TRANSISI))

/** Layar asal sudah tampil penuh (bukan sedang transisi); mencegah ketukan ganda membuka layar dua kali. */
private fun NavBackStackEntry.siap() = lifecycle.currentState == Lifecycle.State.RESUMED

private fun NavHostController.bukaDari(asal: NavBackStackEntry, rute: Rute) {
    if (asal.siap()) navigate(rute)
}

private fun NavHostController.kembaliDari(asal: NavBackStackEntry) {
    if (asal.siap()) popBackStack()
}
