package com.maternatrack.app.data

import android.content.Context
import com.maternatrack.app.BuildConfig

/**
 * Tempat membuat objek yang dipakai bersama satu kali saja (database, repository, dan akun).
 * Dibuat oleh [com.maternatrack.app.MaternaTrackApplication] lalu dipakai ViewModel.
 */
class AppContainer(context: Context) {
    private val database = MaternaTrackDatabase.buat(context, isiDataSimulasi = BuildConfig.ISI_DATA_SIMULASI)

    val catatanRepository = CatatanRepository(database.maternalNutritionDao())
    val pengaturanRepository = PengaturanRepository(context)
    val akunRepository = AkunRepository(context)
}
