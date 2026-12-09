package com.maternatrack.app.ui.form

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.maternatrack.app.data.CatatanRepository
import com.maternatrack.app.data.PengaturanRepository
import com.maternatrack.app.logic.FieldForm
import com.maternatrack.app.logic.FormInput
import com.maternatrack.app.logic.HasilValidasi
import com.maternatrack.app.logic.keCatatan
import com.maternatrack.app.logic.keFormInput
import com.maternatrack.app.logic.ringkasanHari
import com.maternatrack.app.logic.validasiCatatan
import com.maternatrack.app.logic.waktuBerikutnya
import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan
import com.maternatrack.app.model.WaktuMakan
import com.maternatrack.app.ui.navigasi.Rute
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class StatusForm { MEMUAT, SIAP, TIDAK_DITEMUKAN }

/** Hasil simpan yang diteruskan ke layar sebelumnya untuk toast atau pop-up perayaan. */
data class HasilSimpan(
    val catatan: CatatanMakan,
    val persenTanggal: Int,
    val diubah: Boolean,
    val hariIniJadiLengkap: Boolean
)

/**
 * Form tambah sekaligus ubah. Mode ditentukan argumen rute: id 0 = tambah, selain itu ubah.
 * Isian disimpan sebagai state Compose di ViewModel agar tidak hilang saat layar diputar,
 * dan agar ketikan pada kolom teks langsung tampil tanpa jeda.
 */
class FormViewModel(
    savedStateHandle: SavedStateHandle,
    private val catatanRepository: CatatanRepository,
    pengaturanRepository: PengaturanRepository
) : ViewModel() {

    private val idDiubah: Long? = savedStateHandle.toRoute<Rute.Form>().id.takeIf { it != Rute.Form.BARU }
    val modeUbah: Boolean = idDiubah != null

    val hariIni: LocalDate = LocalDate.now()

    var status by mutableStateOf(StatusForm.MEMUAT)
        private set

    /** Catatan lama yang sedang diubah (null saat tambah). */
    var asli by mutableStateOf<CatatanMakan?>(null)
        private set

    var tanggal by mutableStateOf(hariIni)
        private set
    var waktu by mutableStateOf<WaktuMakan?>(null)
        private set
    val porsiTeks = mutableStateMapOf<KelompokMakanan, String>()
    var minumSuplemen by mutableStateOf(false)
        private set
    var cerita by mutableStateOf("")
        private set

    var hasil by mutableStateOf<HasilValidasi?>(null)
        private set
    /** Bertambah setiap Simpan ditolak, memicu getar dan guliran ke bagian yang salah. */
    var pemicuError by mutableIntStateOf(0)
        private set
    var menyimpan by mutableStateOf(false)
        private set

    private var isianAwal: FormInput? = null

    val adaArahanSuplemen: StateFlow<Boolean> = pengaturanRepository.adaArahanSuplemen

    /** Salinan isi database sebagai state Compose agar penanda di bawah ikut diperbarui. */
    private var semuaCatatan by mutableStateOf<List<CatatanMakan>>(emptyList())

    private val _selesai = Channel<HasilSimpan>(Channel.BUFFERED)
    /** Dipancarkan sekali setelah data tersimpan; layar lalu menutup form. */
    val selesai: Flow<HasilSimpan> = _selesai.receiveAsFlow()

    /** Catatan lain (tanpa catatan yang sedang diubah), untuk penanda di strip tanggal dan kartu waktu. */
    private val catatanLain by derivedStateOf { semuaCatatan.filter { it.id != idDiubah } }

    val tanggalBercatatan: Set<LocalDate> by derivedStateOf { catatanLain.map { it.tanggal }.toSet() }

    val waktuSudahDicatat: Set<WaktuMakan> by derivedStateOf {
        catatanLain.filter { it.tanggal == tanggal }.map { it.waktu }.toSet()
    }

    /** true jika isian berbeda dari saat form dibuka; dipakai untuk konfirmasi saat Batal. */
    val adaPerubahan: Boolean by derivedStateOf {
        val awal = isianAwal
        status == StatusForm.SIAP && awal != null && isianSekarang() != awal
    }

    init {
        viewModelScope.launch {
            catatanRepository.semuaCatatan.collect { semuaCatatan = it }
        }
        viewModelScope.launch {
            if (idDiubah == null) {
                val catatanHariIni = catatanRepository.catatanPadaTanggal(hariIni)
                waktu = waktuBerikutnya(hariIni, catatanHariIni)
                isianAwal = isianSekarang()
                status = StatusForm.SIAP
            } else {
                val catatan = catatanRepository.ambilCatatan(idDiubah)
                if (catatan == null) {
                    status = StatusForm.TIDAK_DITEMUKAN
                } else {
                    muat(catatan)
                    status = StatusForm.SIAP
                }
            }
        }
    }

    /** Pemuatan data lama saat ubah. */
    private fun muat(catatan: CatatanMakan) {
        asli = catatan
        val input = catatan.keFormInput()
        tanggal = input.tanggal
        waktu = input.waktu
        porsiTeks.clear()
        porsiTeks.putAll(input.porsiTeks)
        minumSuplemen = input.minumSuplemen
        cerita = input.cerita
        isianAwal = isianSekarang()
    }

    private fun isianSekarang() = FormInput(tanggal, waktu, porsiTeks.toMap(), minumSuplemen, cerita)

    // Pesan kesalahan sebuah field hilang begitu field itu diubah
    private fun hapusError(field: FieldForm? = null, kelompok: KelompokMakanan? = null) {
        val h = hasil ?: return
        hasil = h.copy(
            errorField = h.errorField.filterKeys { it != field },
            errorPorsi = h.errorPorsi.filterKeys { it != kelompok }
        )
    }

    fun ubahTanggal(baru: LocalDate) {
        tanggal = baru
        hapusError(FieldForm.TANGGAL)
        // Waktu yang sudah dicatat di tanggal baru tidak boleh tetap terpilih
        val w = waktu
        if (w != null && !w.bolehBerulang && catatanLain.any { it.tanggal == baru && it.waktu == w }) {
            waktu = null
        }
    }

    fun ubahWaktu(baru: WaktuMakan) {
        waktu = baru
        hapusError(FieldForm.WAKTU)
    }

    /** [teks] null berarti kelompok dibatalkan. */
    fun ubahPorsi(kelompok: KelompokMakanan, teks: String?) {
        if (teks == null) porsiTeks.remove(kelompok) else porsiTeks[kelompok] = teks
        hapusError(FieldForm.ISI_PIRING, kelompok)
    }

    fun ubahSuplemen(minum: Boolean) {
        minumSuplemen = minum
        hapusError(FieldForm.ISI_PIRING)
    }

    fun ubahCerita(teks: String) {
        cerita = teks
    }

    fun simpan() {
        if (menyimpan || status != StatusForm.SIAP) return
        val ada = adaArahanSuplemen.value
        // Tanpa arahan nakes suplemen tidak dicatat
        val input = isianSekarang().copy(minumSuplemen = minumSuplemen && ada)
        menyimpan = true
        viewModelScope.launch {
            try {
                val setanggal = catatanRepository.catatanPadaTanggal(input.tanggal)
                val h = validasiCatatan(input, setanggal, LocalDate.now(), idDiubah, asli?.tanggal)
                if (!h.valid) {
                    hasil = h
                    pemicuError++
                    return@launch
                }
                val hariIniSekarang = LocalDate.now()
                val persenHariIniSebelum =
                    ringkasanHari(hariIniSekarang, catatanRepository.catatanPadaTanggal(hariIniSekarang), ada).persentase

                val lama = asli
                val tersimpan = if (lama == null) {
                    val idBaru = catatanRepository.tambah(input.keCatatan(id = 0))
                    input.keCatatan(id = idBaru)
                } else {
                    val diubah = input.keCatatan(id = lama.id).copy(dibuatPada = lama.dibuatPada)
                    if (!catatanRepository.ubah(diubah)) {
                        status = StatusForm.TIDAK_DITEMUKAN
                        return@launch
                    }
                    diubah
                }

                val persenTanggal =
                    ringkasanHari(tersimpan.tanggal, catatanRepository.catatanPadaTanggal(tersimpan.tanggal), ada).persentase
                val persenHariIniSesudah = if (tersimpan.tanggal == hariIniSekarang) {
                    persenTanggal
                } else {
                    ringkasanHari(hariIniSekarang, catatanRepository.catatanPadaTanggal(hariIniSekarang), ada).persentase
                }
                hasil = null
                isianAwal = isianSekarang()
                _selesai.send(
                    HasilSimpan(
                        catatan = tersimpan,
                        persenTanggal = persenTanggal,
                        diubah = lama != null,
                        hariIniJadiLengkap = persenHariIniSebelum < 100 && persenHariIniSesudah == 100
                    )
                )
            } finally {
                menyimpan = false
            }
        }
    }
}
