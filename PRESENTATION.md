# Presentasi MaternaTrack (UAS)

Durasi disesuaikan dengan ketentuan dosen. Kedua anggota menyiapkan semua bagian karena defense bersifat individual.

## 1. Pembuka (1 menit)

- Studi kasus 6, HT-06: MaternaTrack, edukasi gizi ibu hamil.
- Dari UTS ke UAS: satu layar in-memory → enam tujuan Navigation Compose, Room, CRUD lengkap, filter, rekap.
- Batas keselamatan: data bawaan adalah data simulasi, bukan alat diagnosis, tidak menentukan dosis.

## 2. Evaluasi dan perancangan (2 menit)

- Kekurangan prototipe UTS dan penyelesaiannya: `docs/uas/evaluasi-uts.md`.
- Alur navigasi dan rancangan tabel `maternal_nutrition_record`: `docs/uas/perancangan.md`.
- Desain Riwayat dan Edukasi dari `docs/design/maternatrack.pen`.

## 3. Demo (5 menit)

Urutan mengikuti `docs/uas/test-cases.md`:

Siapkan dua perangkat/emulator: satu dipasang dengan `-PisiDataSimulasi=false` (database kosong), satu dipasang biasa (data simulasi 90 hari).

1. Database kosong: Dashboard dan empty state Riwayat (uji 1, 2).
2. Catat Makan: Simpan kosong → pesan kesalahan; porsi "a", "-1", "9" ditolak (uji 4, 6, 7, 8).
3. Isi valid lalu simpan: toast, Dashboard dan rekap berubah, catatan muncul di kartu Piring hari ini (uji 5, 35).
4. Pindah ke perangkat berdata simulasi. Dashboard: Rekap 7 Hari 83%, 35/42 komponen, grid komponen × tanggal, paling sering terlewat Lauk nabati → Baca materi (uji 15, 23).
5. "Lihat 23 catatan" → Riwayat: grafik mingguan, segmen Lengkap, ketuk batang 29 (uji 3, 14).
6. Gulir Riwayat: bulan terlipat dan judulnya menempel; tombol Terbaru/Terlama; mode Cerita → cari "tempe"; tombol kalender → 14 Oktober; geser ke samping untuk pindah tab (uji 20, 22, 30, 33, 34).
7. Baca isi kartu 29 Nov langsung di daftar → ketuk Siang → Detail → Ubah → tambah Buah → Simpan Perubahan (uji 9, 10, 11, 21).
8. Hapus → Batal, lalu Hapus → Hapus, lalu Urungkan (uji 12, 13, 17).
9. Profil: isi nama panggilan dan HPL, lihat sapaan, usia kehamilan, dan sisa hari menuju HPL di Beranda (uji 31, 36).
10. Tutup paksa aplikasi dan buka lagi: data tetap ada (uji 16).

## 4. Penjelasan kode (4 menit)

| Topik | File | Hal yang dijelaskan |
|---|---|---|
| Entity | `data/MaternalNutritionRecordEntity.kt` | `@Entity`, `@PrimaryKey(autoGenerate)`, `@ColumnInfo`, indeks tanggal |
| DAO | `data/MaternalNutritionDao.kt` | `@Insert`, `@Update`, `@Delete`, `@Query` read all / by id / rentang, `Flow` |
| Database | `data/MaternaTrackDatabase.kt`, `data/Converters.kt` | `@Database`, `@TypeConverters` (LocalDate ↔ epoch day), seed data simulasi di `RoomDatabase.Callback.onCreate` |
| Repository | `data/CatatanRepository.kt`, `data/Pemetaan.kt` | Pemetaan Entity ↔ model, urutan waktu makan |
| Navigasi | `ui/navigasi/Rute.kt`, `ui/MaternaTrackApp.kt`, `ui/components/FloatingNavBar.kt` | Rute `@Serializable`, `NavHost`, `composable<Rute.Detail>`, `toRoute()`, `HorizontalPager` tiga tab, navbar yang mengikuti posisi pager |
| ViewModel | `ui/form/FormViewModel.kt` | Mode tambah/ubah dari argumen rute, pemuatan data lama, `simpan()` |
| Filter | `ui/riwayat/RiwayatViewModel.kt`, `logic/Rekap.kt` | `flatMapLatest` + query `BETWEEN`, `FilterStatus.cocok`, `lompatKeTanggal` dari kalender |
| Rekap | `logic/Rekap.kt`, `ui/beranda/BerandaScreen.kt` | `rekapCatatan` (7 hari, grid `BarisKomponen`), `komponenTerlewat`, `rekapMingguan` |
| Hapus + konfirmasi | `ui/detail/DetailScreen.kt`, `ui/AppViewModel.kt` | `DialogKonfirmasi`, hapus di ViewModel aplikasi, Urungkan |
| Test | `app/src/test/`, `app/src/androidTest/` | 66 unit test, DAO test dengan database in-memory, test seed, alur CRUD UI |

## 5. Penutup (1 menit)

- Semua 16 skenario minimum dan 20 skenario tambahan lulus; 41 defect ditemukan dan diperbaiki.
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
| Panjang data simulasi menjadi 30 hari | `HARI_SIMULASI` di `logic/DataSimulasi.kt` (berlaku untuk pemasangan baru) |
| Rekap Dashboard menjadi 14 hari | Parameter `panjang` pada `rekapCatatan` di `BerandaViewModel` |
| Tambah materi edukasi | Item baru di `DAFTAR_MATERI` (`logic/MateriEdukasi.kt`) |
| Ganti warna utama | `MtColor.Primary` di `ui/theme/Color.kt` |
