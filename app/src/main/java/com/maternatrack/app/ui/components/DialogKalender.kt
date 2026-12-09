package com.maternatrack.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maternatrack.app.logic.formatPanjang
import com.maternatrack.app.ui.theme.MtColor
import com.maternatrack.app.ui.theme.MtRadius
import com.maternatrack.app.ui.theme.isi
import com.maternatrack.app.ui.theme.judul
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

// DatePicker bekerja dalam milidetik UTC tengah malam, bukan zona waktu perangkat
private fun LocalDate.keMilidetikUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.keTanggalUtc(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/**
 * Dialog kalender bersama (form dan Riwayat). Hanya tanggal [awal] sampai [akhir] yang bisa
 * dipilih; nama bulan dan hari selalu berbahasa Indonesia, apa pun bahasa perangkat.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogKalender(
    judulDialog: String,
    teksKonfirmasi: String,
    awal: LocalDate,
    akhir: LocalDate,
    terpilih: LocalDate,
    onPilih: (LocalDate) -> Unit,
    onTutup: () -> Unit
) {
    val bolehDipilih = remember(awal, akhir) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis.keTanggalUtc() in awal..akhir
            override fun isSelectableYear(year: Int) = year in awal.year..akhir.year
        }
    }
    val state = remember(bolehDipilih) {
        DatePickerState(
            locale = Locale.forLanguageTag("id-ID"),
            initialSelectedDateMillis = terpilih.keMilidetikUtc(),
            initialDisplayedMonthMillis = null,
            yearRange = awal.year..akhir.year,
            initialDisplayMode = DisplayMode.Picker,
            selectableDates = bolehDipilih
        )
    }
    val warna = DatePickerDefaults.colors(
        containerColor = MtColor.Surface,
        titleContentColor = MtColor.InkMuted,
        headlineContentColor = MtColor.Ink,
        weekdayContentColor = MtColor.InkMuted,
        navigationContentColor = MtColor.Ink,
        selectedDayContainerColor = MtColor.Primary,
        selectedDayContentColor = MtColor.Surface,
        todayContentColor = MtColor.Primary,
        todayDateBorderColor = MtColor.Primary,
        dayContentColor = MtColor.Ink,
        disabledDayContentColor = MtColor.Line,
        selectedYearContainerColor = MtColor.Primary,
        selectedYearContentColor = MtColor.Surface,
        dividerColor = MtColor.Line
    )

    DatePickerDialog(
        onDismissRequest = onTutup,
        shape = RoundedCornerShape(MtRadius.Lg),
        colors = warna,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPilih(it.keTanggalUtc()) } },
                enabled = state.selectedDateMillis != null
            ) {
                Text(teksKonfirmasi, style = isi(14, 800), color = MtColor.Primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) {
                Text("Batal", style = isi(14, 800), color = MtColor.Ink)
            }
        }
    ) {
        DatePicker(
            state = state,
            colors = warna,
            showModeToggle = false,
            title = {
                Text(
                    judulDialog,
                    style = isi(13, 800),
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                )
            },
            headline = {
                Text(
                    state.selectedDateMillis?.let { formatPanjang(it.keTanggalUtc()) } ?: "Pilih tanggal",
                    style = judul(24),
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp)
                )
            }
        )
    }
}
