package com.maternatrack.app.logic

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private val NAMA_HARI = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
private val HARI_PENDEK = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
private val NAMA_BULAN = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)
private val BULAN_PENDEK = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

// dayOfWeek.value: Senin = 1 ... Minggu = 7, monthValue: Januari = 1
fun namaHari(t: LocalDate) = NAMA_HARI[t.dayOfWeek.value - 1]
fun hariPendek(t: LocalDate) = HARI_PENDEK[t.dayOfWeek.value - 1]
private fun bulanPendek(t: LocalDate) = BULAN_PENDEK[t.monthValue - 1]

/** "Selasa, 27 Oktober" */
fun formatPanjang(t: LocalDate) = "${namaHari(t)}, ${t.dayOfMonth} ${NAMA_BULAN[t.monthValue - 1]}"

/** "Senin, 26 Okt" atau "Hari ini, 27 Okt" */
fun formatKartu(t: LocalDate, hariIni: LocalDate): String {
    val depan = if (t == hariIni) "Hari ini" else namaHari(t)
    return "$depan, ${t.dayOfMonth} ${bulanPendek(t)}"
}

/** "26 Okt" */
fun formatPendek(t: LocalDate) = "${t.dayOfMonth} ${bulanPendek(t)}"

/** "Desember 2026" */
fun formatBulanPanjang(b: YearMonth) = "${NAMA_BULAN[b.monthValue - 1]} ${b.year}"

/** "Okt 2026" */
fun formatBulan(t: LocalDate) = "${bulanPendek(t)} ${t.year}"

/**
 * Rentang tanggal ringkas untuk judul minggu:
 * "21 – 27 Okt 2026", "28 Sep – 4 Okt 2026", atau "29 Des 2025 – 4 Jan 2026".
 */
fun formatRentang(awal: LocalDate, akhir: LocalDate): String = when {
    awal.year != akhir.year -> "${formatPendek(awal)} ${awal.year} – ${formatPendek(akhir)} ${akhir.year}"
    awal.month != akhir.month -> "${formatPendek(awal)} – ${formatPendek(akhir)} ${akhir.year}"
    else -> "${awal.dayOfMonth} – ${akhir.dayOfMonth} ${bulanPendek(akhir)} ${akhir.year}"
}

/** "Minggu ini", "1 minggu lalu", "3 minggu lalu" */
fun labelMinggu(mundur: Int): String = if (mundur == 0) "Minggu ini" else "$mundur minggu lalu"

/** "27 Okt 2026, 07.15" dari milidetik epoch, memakai zona waktu perangkat. */
fun formatWaktuSimpan(millis: Long, zona: ZoneId = ZoneId.systemDefault()): String {
    val waktu = Instant.ofEpochMilli(millis).atZone(zona)
    val t = waktu.toLocalDate()
    val jam = "%02d.%02d".format(waktu.hour, waktu.minute)
    return "${formatPendek(t)} ${t.year}, $jam"
}
