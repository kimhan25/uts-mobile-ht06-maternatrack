package com.maternatrack.app.ui.navigasi

import kotlinx.serialization.Serializable

/**
 * Daftar tujuan Navigation Compose. Memakai rute type-safe: argumen (id) ikut
 * diperiksa compiler, bukan disusun manual sebagai string "detail/{id}".
 */
sealed interface Rute {
    /** Dashboard edukasi maternal. */
    @Serializable
    data object Beranda : Rute

    /** Daftar checklist harian dengan filter tanggal dan status. */
    @Serializable
    data object Riwayat : Rute

    /** Daftar materi edukasi. */
    @Serializable
    data object Edukasi : Rute

    /** Isi satu materi edukasi. */
    @Serializable
    data class Materi(val id: String) : Rute

    /** Form tambah ([id] = [BARU]) atau ubah ([id] catatan yang diubah). */
    @Serializable
    data class Form(val id: Long = BARU) : Rute {
        companion object {
            const val BARU = 0L
        }
    }

    /** Detail satu catatan sesuai id. */
    @Serializable
    data class Detail(val id: Long) : Rute
}
