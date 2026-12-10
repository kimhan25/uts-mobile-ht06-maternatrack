package com.maternatrack.app

import android.app.Application
import com.maternatrack.app.data.AppContainer
import com.maternatrack.app.ui.components.siapkanIlustrasi

/** Application dibuat sekali per proses, sehingga database juga hanya dibuka sekali. */
class MaternaTrackApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        // Ilustrasi di-decode di thread latar selagi Activity dan Compose bersiap
        Thread({ siapkanIlustrasi(resources) }, "siapkanIlustrasi").apply { priority = Thread.MIN_PRIORITY }.start()
    }
}
