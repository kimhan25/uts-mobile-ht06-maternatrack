package com.maternatrack.app.data

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan.BUAH
import com.maternatrack.app.model.KelompokMakanan.HEWANI
import com.maternatrack.app.model.KelompokMakanan.POKOK
import com.maternatrack.app.model.WaktuMakan
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PemetaanTest {

    private val catatan = CatatanMakan(
        id = 7,
        tanggal = LocalDate.parse("2026-10-27"),
        waktu = WaktuMakan.SIANG,
        porsi = mapOf(POKOK to 2, HEWANI to 1, BUAH to 3),
        minumSuplemen = true,
        cerita = "Sup ikan",
        dibuatPada = 100,
        diubahPada = 200
    )

    @Test
    fun kelompokTidakDipilihMenjadiPorsiNol() {
        val e = catatan.keEntity()
        assertEquals(2, e.porsiPokok)
        assertEquals(1, e.porsiHewani)
        assertEquals(0, e.porsiNabati)
        assertEquals(0, e.porsiSayur)
        assertEquals(3, e.porsiBuah)
        assertEquals("Sup ikan", e.catatan)
    }

    @Test
    fun bolakBalikEntityTidakMengubahData() {
        assertEquals(catatan, catatan.keEntity().keCatatan())
    }

    @Test
    fun konverterTanggalDanWaktu() {
        val k = Converters()
        val t = LocalDate.parse("2026-10-27")
        assertEquals(t, k.angkaKeTanggal(k.tanggalKeAngka(t)))
        assertEquals(WaktuMakan.CAMILAN, k.teksKeWaktu(k.waktuKeTeks(WaktuMakan.CAMILAN)))
    }
}
