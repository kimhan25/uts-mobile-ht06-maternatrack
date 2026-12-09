package com.maternatrack.app.data

import com.maternatrack.app.model.CatatanMakan
import com.maternatrack.app.model.KelompokMakanan

/**
 * Pemetaan dua arah antara baris database dan model yang dipakai layar.
 * Di database porsi disimpan per kolom; di aplikasi porsi berupa Map yang hanya berisi
 * kelompok yang dimakan (porsi 0 berarti kelompok itu tidak ada di Map).
 */
fun MaternalNutritionRecordEntity.keCatatan(): CatatanMakan {
    val porsi = buildMap {
        if (porsiPokok > 0) put(KelompokMakanan.POKOK, porsiPokok)
        if (porsiHewani > 0) put(KelompokMakanan.HEWANI, porsiHewani)
        if (porsiNabati > 0) put(KelompokMakanan.NABATI, porsiNabati)
        if (porsiSayur > 0) put(KelompokMakanan.SAYUR, porsiSayur)
        if (porsiBuah > 0) put(KelompokMakanan.BUAH, porsiBuah)
    }
    return CatatanMakan(
        id = id,
        tanggal = tanggal,
        waktu = waktuMakan,
        porsi = porsi,
        minumSuplemen = minumSuplemen,
        cerita = catatan,
        dibuatPada = dibuatPada,
        diubahPada = diubahPada
    )
}

fun CatatanMakan.keEntity(): MaternalNutritionRecordEntity = MaternalNutritionRecordEntity(
    id = id,
    tanggal = tanggal,
    waktuMakan = waktu,
    porsiPokok = porsi[KelompokMakanan.POKOK] ?: 0,
    porsiHewani = porsi[KelompokMakanan.HEWANI] ?: 0,
    porsiNabati = porsi[KelompokMakanan.NABATI] ?: 0,
    porsiSayur = porsi[KelompokMakanan.SAYUR] ?: 0,
    porsiBuah = porsi[KelompokMakanan.BUAH] ?: 0,
    minumSuplemen = minumSuplemen,
    catatan = cerita,
    dibuatPada = dibuatPada,
    diubahPada = diubahPada
)
