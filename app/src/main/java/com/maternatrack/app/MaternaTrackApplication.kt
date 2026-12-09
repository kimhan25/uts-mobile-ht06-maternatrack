package com.maternatrack.app

import android.app.Application
import com.maternatrack.app.data.AppContainer

/** Application dibuat sekali per proses, sehingga database juga hanya dibuka sekali. */
class MaternaTrackApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
