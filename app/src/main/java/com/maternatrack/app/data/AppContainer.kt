package com.maternatrack.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Tempat membuat objek yang dipakai bersama satu kali saja (database, repository, dan akun).
 * Dibuat oleh [com.maternatrack.app.MaternaTrackApplication] lalu dipakai ViewModel.
 *
 * Data dipisah per akun: setiap kali akun yang masuk berganti, database dan pengaturan milik
 * akun itu dibuka lebih dulu, baru kemudian layar menerima akun barunya.
 */
class AppContainer(context: Context) {
    private val aplikasi = context.applicationContext

    private var uidAktif: String? = null
    private var database = MaternaTrackDatabase.buat(aplikasi, MaternaTrackDatabase.namaFileUntuk(null))
    private val daoAktif = MutableStateFlow(database.maternalNutritionDao())

    val catatanRepository = CatatanRepository(daoAktif)
    val pengaturanRepository = PengaturanRepository(aplikasi)
    val akunRepository = AkunRepository(aplikasi, saatAkunBerganti = ::gunakanDataAkun)

    init {
        // Database bersama dari versi sebelum login hanya berisi data simulasi
        aplikasi.deleteDatabase(MaternaTrackDatabase.NAMA_FILE_LAMA)
    }

    /**
     * Membuka data milik [uid]. Saat keluar (uid null) data akun terakhir dibiarkan terbuka
     * karena layar Masuk tidak menampilkannya; database baru dibuka saat akun lain masuk.
     */
    private fun gunakanDataAkun(uid: String?) {
        if (uid == null || uid == uidAktif) return
        val lama = database
        database = MaternaTrackDatabase.buat(aplikasi, MaternaTrackDatabase.namaFileUntuk(uid))
        uidAktif = uid
        pengaturanRepository.gunakanAkun(uid)
        // Flow beralih ke database baru dulu, baru database lama ditutup
        daoAktif.value = database.maternalNutritionDao()
        lama.close()
    }
}
