package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan.BUAH
import com.maternatrack.app.model.KelompokMakanan.HEWANI
import com.maternatrack.app.model.KelompokMakanan.NABATI
import com.maternatrack.app.model.KelompokMakanan.POKOK
import com.maternatrack.app.model.KelompokMakanan.SAYUR
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.model.WaktuMakan
import com.maternatrack.app.model.WaktuMakan.CAMILAN
import com.maternatrack.app.model.WaktuMakan.MALAM
import com.maternatrack.app.model.WaktuMakan.SARAPAN
import com.maternatrack.app.model.WaktuMakan.SIANG
import java.time.LocalDate

/** Baris contoh: [mundur] hari sebelum hari ini. */
private class Contoh(
    val mundur: Long,
    val waktu: WaktuMakan,
    val porsi: Map<KelompokMakanan, Int>,
    val suplemen: Boolean = false,
    val cerita: String = ""
)

private val CONTOH = listOf(
    Contoh(0, SARAPAN, mapOf(POKOK to 1, HEWANI to 1, BUAH to 1), suplemen = true, cerita = "Mual pagi berkurang setelah makan pisang"),
    Contoh(1, SARAPAN, mapOf(POKOK to 1, HEWANI to 1, BUAH to 1), suplemen = true),
    Contoh(1, SIANG, mapOf(POKOK to 2, NABATI to 1, SAYUR to 2), cerita = "Sayur bening bayam buatan ibu"),
    Contoh(1, MALAM, mapOf(POKOK to 1, HEWANI to 1, SAYUR to 1)),
    Contoh(2, SARAPAN, mapOf(POKOK to 1, BUAH to 2), suplemen = true),
    Contoh(2, SIANG, mapOf(POKOK to 1, HEWANI to 1, SAYUR to 1)),
    Contoh(3, SARAPAN, mapOf(POKOK to 1, NABATI to 1)),
    Contoh(3, SIANG, mapOf(POKOK to 1, HEWANI to 2, SAYUR to 1), suplemen = true),
    Contoh(3, CAMILAN, mapOf(BUAH to 1), cerita = "Jus jeruk tanpa gula"),
    Contoh(4, SIANG, mapOf(POKOK to 1, NABATI to 2, SAYUR to 1)),
    Contoh(4, MALAM, mapOf(POKOK to 1, HEWANI to 1)),
    Contoh(5, SARAPAN, mapOf(POKOK to 1, HEWANI to 1), suplemen = true),
    Contoh(5, SIANG, mapOf(POKOK to 1, NABATI to 1, SAYUR to 2)),
    Contoh(5, MALAM, mapOf(POKOK to 1, HEWANI to 1, SAYUR to 1)),
    Contoh(5, CAMILAN, mapOf(BUAH to 1)),
    Contoh(6, SARAPAN, mapOf(POKOK to 1)),
    Contoh(6, MALAM, mapOf(POKOK to 1, HEWANI to 1, SAYUR to 1), cerita = "Makan sedikit karena perut terasa penuh")
)

/**
 * Data simulasi 7 hari terakhir (bukan data pasien nyata) untuk demonstrasi.
 * Isinya sengaja beragam: ada hari lengkap, hampir lengkap, dan masih kurang.
 */
fun dataSimulasi(hariIni: LocalDate, waktuDibuat: Long): List<CatatanMakan> = CONTOH.map {
    CatatanMakan(
        id = 0,
        tanggal = hariIni.minusDays(it.mundur),
        waktu = it.waktu,
        porsi = it.porsi,
        minumSuplemen = it.suplemen,
        cerita = it.cerita,
        dibuatPada = waktuDibuat,
        diubahPada = waktuDibuat
    )
}
