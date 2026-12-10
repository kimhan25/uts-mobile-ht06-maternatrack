package com.maternatrack.app.data

import com.maternatrack.app.model.CatatanMakan
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Satu pintu untuk membaca dan mengubah catatan makan.
 * Layar tidak memanggil DAO langsung, sehingga pemetaan Entity ke model
 * dan aturan seperti urutan waktu makan cukup ditulis sekali di sini.
 *
 * [daoAktif] adalah DAO milik akun yang sedang masuk. Saat akun berganti, semua Flow di bawah
 * otomatis beralih ke database akun baru (flatMapLatest), jadi layar tidak perlu dibuat ulang.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CatatanRepository(private val daoAktif: StateFlow<MaternalNutritionDao>) {

    private val dao: MaternalNutritionDao get() = daoAktif.value

    /** Semua catatan, tanggal terbaru dulu; dalam satu tanggal diurutkan Sarapan, Siang, Malam, Camilan. */
    val semuaCatatan: Flow<List<CatatanMakan>> =
        daoAktif.flatMapLatest { it.observeAll() }.map { it.keDaftarCatatan() }

    /** Tanggal catatan paling awal, null jika database kosong. */
    val tanggalPertama: Flow<LocalDate?> = daoAktif.flatMapLatest { it.observeTanggalPertama() }

    fun catatanDalamRentang(awal: LocalDate, akhir: LocalDate): Flow<List<CatatanMakan>> =
        daoAktif.flatMapLatest { it.observeByRentang(awal, akhir) }.map { it.keDaftarCatatan() }

    fun pantauCatatan(id: Long): Flow<CatatanMakan?> =
        daoAktif.flatMapLatest { it.observeById(id) }.map { it?.keCatatan() }

    suspend fun ambilCatatan(id: Long): CatatanMakan? = dao.getById(id)?.keCatatan()

    suspend fun catatanPadaTanggal(tanggal: LocalDate): List<CatatanMakan> =
        dao.getByTanggal(tanggal).keDaftarCatatan()

    /** Menyimpan catatan baru dan mengembalikan id yang dibuat database. */
    suspend fun tambah(catatan: CatatanMakan): Long {
        val sekarang = System.currentTimeMillis()
        return dao.insert(catatan.copy(id = 0, dibuatPada = sekarang, diubahPada = sekarang).keEntity())
    }

    /** Mengembalikan false jika catatan sudah tidak ada (misalnya terhapus saat form ubah terbuka). */
    suspend fun ubah(catatan: CatatanMakan): Boolean =
        dao.update(catatan.copy(diubahPada = System.currentTimeMillis()).keEntity()) > 0

    suspend fun hapus(catatan: CatatanMakan) {
        dao.delete(catatan.keEntity())
    }

    /** Mengembalikan catatan yang baru dihapus (tombol Urungkan) dengan id dan waktu aslinya. */
    suspend fun pulihkan(catatan: CatatanMakan) {
        dao.insert(catatan.keEntity())
    }

    /** Mengosongkan tabel; dipakai test end-to-end agar mulai dari keadaan bersih. */
    suspend fun hapusSemua() {
        dao.deleteAll()
    }

    private fun List<MaternalNutritionRecordEntity>.keDaftarCatatan(): List<CatatanMakan> =
        map { it.keCatatan() }
            .sortedWith(
                compareByDescending<CatatanMakan> { it.tanggal }
                    .thenBy { it.waktu.ordinal }
                    .thenBy { it.id }
            )
}
