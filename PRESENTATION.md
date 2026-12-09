# Presentasi MaternaTrack (UAS)

Durasi disesuaikan dengan ketentuan dosen. Kedua anggota menyiapkan semua bagian karena defense bersifat individual.

## 1. Pembuka (1 menit)

- Studi kasus 6, HT-06: MaternaTrack, edukasi gizi ibu hamil.
- Dari UTS ke UAS: satu layar in-memory → enam tujuan Navigation Compose, Room, CRUD lengkap, filter, rekap.
- Batas keselamatan: data simulasi, bukan alat diagnosis, tidak menentukan dosis.

## 2. Evaluasi dan perancangan (2 menit)

- Kekurangan prototipe UTS dan penyelesaiannya: `docs/uas/evaluasi-uts.md`.
- Alur navigasi dan rancangan tabel `maternal_nutrition_record`: `docs/uas/perancangan.md`.
- Desain Riwayat dan Edukasi dari `docs/design/maternatrack.pen`.

## 3. Demo (5 menit)

Urutan mengikuti `docs/uas/test-cases.md`:

1. Buka aplikasi dengan database kosong: Dashboard dan empty state Riwayat (uji 1, 2).
2. Catat Sarapan: Simpan kosong → pesan kesalahan; porsi "a", "-1", "9" ditolak (uji 4, 6, 7, 8).
3. Isi valid lalu simpan: toast, Dashboard dan rekap berubah (uji 5).
4. Profil → Hapus semua → Isi data simulasi (uji 22).
5. Dashboard: 17 catatan, 34/42 komponen, 81%, paling sering terlewat Lauk nabati → ketuk ke materinya (uji 15, 23).
6. Riwayat: grafik mingguan, chip Lengkap, ketuk batang 29 Nov (uji 3, 14).
7. Ketuk Siang → Detail → Ubah → tambah Lauk hewani → Simpan Perubahan (uji 9, 10, 11).
8. Hapus → Batal, lalu Hapus → Hapus, lalu Urungkan (uji 12, 13, 17).
9. Tutup paksa aplikasi dan buka lagi: data tetap ada (uji 16).

## 4. Penjelasan kode (4 menit)

| Topik | File | Hal yang dijelaskan |
|---|---|---|
| Entity | `data/MaternalNutritionRecordEntity.kt` | `@Entity`, `@PrimaryKey(autoGenerate)`, `@ColumnInfo`, indeks tanggal |
| DAO | `data/MaternalNutritionDao.kt` | `@Insert`, `@Update`, `@Delete`, `@Query` read all / by id / rentang, `Flow` |
| Database | `data/MaternaTrackDatabase.kt`, `data/Converters.kt` | `@Database`, `@TypeConverters` (LocalDate ↔ epoch day) |
| Repository | `data/CatatanRepository.kt`, `data/Pemetaan.kt` | Pemetaan Entity ↔ model, urutan waktu makan |
| Navigasi | `ui/navigasi/Rute.kt`, `ui/MaternaTrackApp.kt` | Rute `@Serializable`, `NavHost`, `composable<Rute.Detail>`, `toRoute()`, perpindahan tab |
| ViewModel | `ui/form/FormViewModel.kt` | Mode tambah/ubah dari argumen rute, pemuatan data lama, `simpan()` |
| Filter | `ui/riwayat/RiwayatViewModel.kt`, `logic/Rekap.kt` | `flatMapLatest` + query `BETWEEN`, `FilterStatus.cocok` |
| Rekap | `logic/Rekap.kt` | `rekapCatatan`, `komponenTerlewat`, `rekapMingguan` |
| Hapus + konfirmasi | `ui/detail/DetailScreen.kt`, `ui/AppViewModel.kt` | `DialogKonfirmasi`, hapus di ViewModel aplikasi, Urungkan |
| Test | `app/src/test/`, `app/src/androidTest/` | 51 unit test, DAO test dengan database in-memory, alur CRUD UI |

## 5. Penutup (1 menit)

- Semua 16 skenario minimum dan 11 skenario tambahan lulus; 6 defect ditemukan dan diperbaiki.
- Batasan: arahan suplemen berlaku untuk semua hari, catatan baru dibatasi 7 hari terakhir.

## Persiapan live modification

| Permintaan | Yang diubah |
|---|---|
| Batas porsi menjadi 1–3 | `PORSI_MAKS` di `logic/Validasi.kt` |
| Batas catatan baru menjadi 14 hari | `HARI_MUNDUR_MAKS = 13L` di `logic/Validasi.kt` |
| Tambah filter "Hampir lengkap" | Konstanta baru di `FilterStatus` (`logic/Rekap.kt`), chip muncul otomatis |
| Tambah kolom baru di tabel | Field di `MaternalNutritionRecordEntity`, naikkan `version` di `MaternaTrackDatabase` + migrasi, pemetaan di `data/Pemetaan.kt` |
| Urutkan riwayat dari tanggal terlama | `ORDER BY tanggal ASC` di `observeByRentang` dan urutan di `ringkasHarian` |
| Durasi toast hapus | `delay(...)` di `MaternaTrackApp.kt` |
| Tambah materi edukasi | Item baru di `DAFTAR_MATERI` (`logic/MateriEdukasi.kt`) |
| Ganti warna utama | `MtColor.Primary` di `ui/theme/Color.kt` |
