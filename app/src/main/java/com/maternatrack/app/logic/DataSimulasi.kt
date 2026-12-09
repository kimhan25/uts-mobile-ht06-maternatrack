package com.maternatrack.app.logic

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.model.KelompokMakanan.BUAH
import com.maternatrack.app.model.KelompokMakanan.HEWANI
import com.maternatrack.app.model.KelompokMakanan.NABATI
import com.maternatrack.app.model.KelompokMakanan.POKOK
import com.maternatrack.app.model.KelompokMakanan.SAYUR
import com.maternatrack.app.model.WaktuMakan
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

/** Panjang data simulasi: kira-kira tiga bulan terakhir. */
const val HARI_SIMULASI = 90

/** Benih acak tetap agar isi data simulasi selalu sama untuk tanggal yang sama. */
private const val BENIH = 20261203

/** Satu menu contoh: namanya dipakai sebagai catatan, isinya menentukan porsi tiap kelompok. */
private class Menu(val nama: String, vararg isi: Pair<KelompokMakanan, Int>) {
    val porsi: Map<KelompokMakanan, Int> = isi.toMap()
}

private val MENU_SARAPAN = listOf(
    Menu("Nasi uduk dan telur dadar", POKOK to 1, HEWANI to 1),
    Menu("Roti gandum, telur rebus, dan pisang", POKOK to 1, HEWANI to 1, BUAH to 1),
    Menu("Bubur ayam", POKOK to 1, HEWANI to 1),
    Menu("Oatmeal dengan potongan pepaya", POKOK to 1, BUAH to 1),
    Menu("Nasi goreng sayur dan telur", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Lontong sayur labu dan tahu", POKOK to 1, SAYUR to 1, NABATI to 1),
    Menu("Ubi rebus dan susu kedelai", POKOK to 1, NABATI to 1),
    Menu("Roti isi tempe dan selada", POKOK to 1, NABATI to 1, SAYUR to 1)
)

private val MENU_SIANG = listOf(
    Menu("Sayur asem dan tempe goreng", POKOK to 1, SAYUR to 1, NABATI to 1),
    Menu("Ikan kembung bakar dan lalapan", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Sayur bayam, tahu bacem, ayam goreng", POKOK to 2, SAYUR to 1, NABATI to 1, HEWANI to 1),
    Menu("Gado-gado dengan lontong", POKOK to 1, SAYUR to 2, NABATI to 1),
    Menu("Sup ayam jagung", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Pindang bandeng dan tumis kangkung", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Mi ayam", POKOK to 1, HEWANI to 1),
    Menu("Capcay dan telur ceplok", POKOK to 1, SAYUR to 2, HEWANI to 1),
    Menu("Rendang dan daun singkong", POKOK to 1, HEWANI to 1, SAYUR to 1)
)

private val MENU_MALAM = listOf(
    Menu("Sup daging dan perkedel tahu", POKOK to 1, HEWANI to 1, SAYUR to 1, NABATI to 1),
    Menu("Pepes ikan dan sayur labu", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Tumis buncis dan tempe orek", POKOK to 1, SAYUR to 1, NABATI to 1),
    Menu("Ayam bakar dan timun", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Kentang rebus, telur, dan brokoli", POKOK to 1, HEWANI to 1, SAYUR to 1),
    Menu("Sayur sop dan tahu goreng", POKOK to 1, SAYUR to 1, NABATI to 1),
    Menu("Bakso", POKOK to 1, HEWANI to 1),
    Menu("Udang saus tomat dan pakcoy", POKOK to 1, HEWANI to 1, SAYUR to 1)
)

private val MENU_CAMILAN = listOf(
    Menu("Jeruk", BUAH to 1),
    Menu("Pisang", BUAH to 1),
    Menu("Jus alpukat tanpa gula", BUAH to 1),
    Menu("Bubur kacang hijau", NABATI to 1),
    Menu("Semangka dan melon", BUAH to 2),
    Menu("Ubi kukus", POKOK to 1),
    Menu("Yoghurt dan stroberi", HEWANI to 1, BUAH to 1),
    Menu("Kacang rebus", NABATI to 1)
)

/** Keluhan yang kadang ditulis menggantikan nama menu. */
private val KELUHAN = listOf(
    "Mual pagi, hanya sanggup sedikit",
    "Porsi kecil karena perut terasa penuh",
    "Makan bersama keluarga",
    "Masak sendiri di rumah",
    "Beli di kantin kantor"
)

private class Jadwal(val waktu: WaktuMakan, val peluang: Double, val jam: IntRange, val menu: List<Menu>)

private val JADWAL = listOf(
    Jadwal(WaktuMakan.SARAPAN, 0.9, 6..8, MENU_SARAPAN),
    Jadwal(WaktuMakan.SIANG, 0.94, 12..13, MENU_SIANG),
    // Peluang camilan dihitung terpisah karena naik seiring waktu (lihat dataSimulasi)
    Jadwal(WaktuMakan.CAMILAN, 0.0, 15..16, MENU_CAMILAN),
    Jadwal(WaktuMakan.MALAM, 0.88, 18..20, MENU_MALAM)
)

/**
 * Data simulasi [jumlahHari] hari terakhir sampai [hariIni] (bukan data pasien nyata).
 * Polanya dibuat mirip pemakaian sungguhan: kadang ada hari yang terlewat, camilan tidak
 * selalu dicatat, buah paling sering kurang, dan suplemen sesekali lupa. Kebiasaan makin
 * baik di minggu-minggu terakhir (camilan buah dan suplemen lebih rutin). Hari ini hanya
 * berisi sarapan sehingga waktu makan berikutnya masih bisa dicoba.
 */
fun dataSimulasi(
    hariIni: LocalDate,
    jumlahHari: Int = HARI_SIMULASI,
    zona: ZoneId = ZoneId.systemDefault(),
    acak: Random = Random(BENIH)
): List<CatatanMakan> {
    val hasil = mutableListOf<CatatanMakan>()

    fun tambah(tanggal: LocalDate, jadwal: Jadwal, menu: Menu, suplemen: Boolean) {
        val jam = jadwal.jam.random(acak)
        val waktuSimpan = tanggal.atTime(jam, acak.nextInt(60)).atZone(zona).toInstant().toEpochMilli()
        val cerita = when {
            acak.nextDouble() < 0.1 -> KELUHAN.random(acak)
            acak.nextDouble() < 0.6 -> menu.nama
            else -> ""
        }
        hasil += CatatanMakan(
            id = 0,
            tanggal = tanggal,
            waktu = jadwal.waktu,
            porsi = menu.porsi,
            minumSuplemen = suplemen,
            cerita = cerita,
            dibuatPada = waktuSimpan,
            diubahPada = waktuSimpan
        )
    }

    for (mundur in jumlahHari - 1 downTo 1) {
        val tanggal = hariIni.minusDays(mundur.toLong())
        // Sesekali satu hari tidak dicatat sama sekali, kecuali beberapa hari terakhir
        if (mundur > 3 && acak.nextDouble() < 0.08) continue

        // 0 untuk hari paling lama, mendekati 1 untuk hari-hari terakhir
        val kemajuan = 1.0 - mundur.toDouble() / jumlahHari
        var terpilih = JADWAL.filter { j ->
            val peluang = if (j.waktu == WaktuMakan.CAMILAN) 0.3 + 0.5 * kemajuan else j.peluang
            acak.nextDouble() < peluang
        }
        if (terpilih.isEmpty()) terpilih = listOf(JADWAL[1])

        // Suplemen diminum sekali sehari, biasanya setelah makan malam
        val minumSuplemen = acak.nextDouble() < 0.7 + 0.25 * kemajuan
        val waktuSuplemen = terpilih.lastOrNull { it.waktu != WaktuMakan.CAMILAN } ?: terpilih.last()

        for (jadwal in terpilih) {
            tambah(tanggal, jadwal, jadwal.menu.random(acak), minumSuplemen && jadwal == waktuSuplemen)
        }
    }

    // Hari ini: baru sarapan
    tambah(hariIni, JADWAL[0], MENU_SARAPAN[1], suplemen = false)
    return hasil
}
