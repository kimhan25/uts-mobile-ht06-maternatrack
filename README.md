# MaternaTrack

**Studi kasus 6 | HT-06 — Edukasi gizi ibu hamil**
Proyek UAS Pemrograman Bergerak, Program Studi Sistem Informasi, Universitas Ma Chung.

MaternaTrack adalah aplikasi Android untuk mencatat checklist edukatif keragaman isi piring (Isi Piringku) dan suplemen selama kehamilan. Versi UAS dikembangkan dari prototipe UTS (tag `v1.0-uts`) menjadi aplikasi beberapa layar dengan Navigation Compose, penyimpanan lokal Room, dan CRUD lengkap. Aplikasi berjalan tanpa internet dan memakai data simulasi.

<p>
  <img src="docs/uas/screenshots/09-dashboard-terisi.png" width="200">
  <img src="docs/uas/screenshots/10-riwayat.png" width="200">
  <img src="docs/uas/screenshots/14-detail.png" width="200">
  <img src="docs/uas/screenshots/20-edukasi.png" width="200">
</p>

## Masalah

Ibu hamil dianjurkan makan beragam: makanan pokok, lauk hewani, lauk nabati, sayur, dan buah, ditambah suplemen jika diarahkan tenaga kesehatan. Tanpa catatan, sulit melihat kelompok mana yang sudah atau belum terpenuhi. MaternaTrack mencatat isi piring per waktu makan, menyimpannya di perangkat, dan menunjukkan kelengkapan harian serta pola mingguan secara visual, disertai materi edukasi umum.

## Pengguna sasaran

- Ibu hamil / calon ibu
- Kader kesehatan
- Peserta edukasi maternal

## Fitur

| Layar | Isi |
|---|---|
| **Dashboard** | Nama dan deskripsi aplikasi, Piring hari ini (cincin persen + 6 kelompok), tombol "Catat …" yang memilih waktu makan berikutnya, **Rekap Catatan** dari database: jumlah catatan, komponen tercatat, persentase checklist, komponen yang paling sering belum dicatat (ketuk untuk membaca materinya) |
| **Riwayat** (daftar) | Rekap mingguan: grafik batang 7 hari, rata-rata isi, hari tercatat, hari lengkap, pesan mingguan. **Filter tanggal** (panah minggu + ketuk batang untuk satu tanggal) dan **filter status** (Semua, Lengkap, Belum lengkap). `LazyColumn` kartu per hari, empty state, ketuk waktu makan untuk Detail, "Lihat detail" untuk rincian hari |
| **Form tambah/ubah** | Tanggal, waktu makan, isi piring + porsi, suplemen, cerita. Validasi dengan pesan di bawah field. Mode ubah memuat data lama. Batal meminta konfirmasi jika ada perubahan |
| **Detail** | Seluruh informasi satu catatan, kelengkapan hari itu, waktu dicatat/diubah, tombol Ubah dan Hapus (dialog konfirmasi) |
| **Edukasi** | Materi unggulan yang menyesuaikan komponen paling sering terlewat, filter kategori, 7 materi singkat |
| Profil Bunda | Arahan suplemen dari nakes (tersimpan), isi data simulasi, hapus semua catatan (dengan konfirmasi) |
| Umpan balik | Toast "Sarapan tercatat" / "Makan siang diperbarui" / "Makan siang dihapus" + Urungkan, pop-up "Hebat, Bunda!" saat hari ini lengkap |

## Teknologi dan arsitektur

Kotlin, Jetpack Compose (BOM 2026.02.01), Material 3, Navigation Compose 2.10 (rute type-safe), Room 2.8 (KSP), Lifecycle ViewModel 2.11, AGP 9.4.1, Gradle 9.6.0, minSdk 26, targetSdk 37.

```
UI (Compose) ──► ViewModel ──► Repository ──► DAO ──► Room (maternatrack.db)
                     └──► logic/ (Kotlin murni: ringkasan, rekap, validasi, filter)
```

```
app/src/main/java/com/maternatrack/app/
  MaternaTrackApplication.kt   membuat AppContainer (database + repository) sekali
  MainActivity.kt              memanggil MaternaTrackApp
  data/                        Entity, DAO, Database, Converters, Repository, pengaturan
  model/Model.kt               enum dan data class domain
  logic/                       Ringkasan, Rekap, Validasi, Edukasi, MateriEdukasi, Tanggal, DataSimulasi
  ui/MaternaTrackApp.kt        NavHost, navbar, toast, pop-up, lembar Profil dan rincian hari
  ui/navigasi/Rute.kt          rute Navigation Compose
  ui/beranda|riwayat|form|detail|edukasi/   layar + ViewModel masing-masing
  ui/components/               komponen Compose bersama
  ui/theme/                    warna, font, tema Material 3
app/schemas/                   skema Room yang diekspor
app/src/test/                  unit test JVM
app/src/androidTest/           instrumented test Room dan alur UI
```

Rancangan layar, alur navigasi, dan rancangan database: [`docs/uas/perancangan.md`](docs/uas/perancangan.md).

## Database

Entity `MaternalNutritionRecordEntity`, tabel `maternal_nutrition_record`:

| Elemen data studi kasus | Kolom |
|---|---|
| ID | `id` (primary key, auto increment) |
| Tanggal | `tanggal` (epoch day, berindeks) |
| Kelompok makanan | `porsi_pokok` |
| Sayur dan buah | `porsi_sayur`, `porsi_buah` |
| Sumber protein | `porsi_hewani`, `porsi_nabati` |
| Status suplemen sesuai arahan tenaga kesehatan | `minum_suplemen` |
| Catatan | `catatan` |
| (tambahan) | `waktu_makan`, `dibuat_pada`, `diubah_pada` |

DAO: `insert`, `observeAll` (read all), `getById`/`observeById` (read by ID), `update`, `delete`, ditambah `observeByRentang` (filter tanggal), `getByTanggal`, `observeCount`, `observeTanggalPertama`, `deleteAll`.

## Logika ringkasan

- **Kelengkapan harian** (`ringkasanHari`): gabungan kelompok dari semua waktu makan di tanggal itu + suplemen (jika ada arahan nakes). Persentase = terpenuhi × 100 / komponen (6, atau 5 tanpa arahan suplemen).
- **Rekap Dashboard** (`rekapCatatan`): jumlah catatan; komponen tercatat = jumlah komponen terpenuhi tiap hari; persentase checklist = komponen tercatat / (komponen × jumlah hari); komponen paling sering terlewat = komponen yang belum terpenuhi di hari terbanyak.
- **Rekap mingguan** (`rekapMingguan`): persen per hari, rata-rata hari tercatat, jumlah hari lengkap, pesan komponen terbanyak dan tersedikit (suplemen tidak pernah disarankan "ditambah").

## Validasi

| Field | Aturan | Pesan |
|---|---|---|
| Tanggal | Tidak boleh setelah hari ini | Tanggal tidak boleh di masa depan |
| Tanggal | Catatan baru: 7 hari terakhir. Saat ubah, tanggal asli catatan tetap boleh | Pilih tanggal dalam 7 hari terakhir |
| Waktu makan | Wajib | Pilih waktu makan |
| Waktu makan | Sarapan/Siang/Malam sekali per tanggal (catatan yang sedang diubah tidak dihitung) | Sarapan tanggal ini sudah dicatat |
| Isi piring | Minimal satu kelompok atau suplemen | Pilih minimal satu isi piring |
| Porsi | Wajib, bilangan bulat, tidak negatif, 1–5 | Porsi wajib diisi / Porsi harus berupa angka / Porsi tidak boleh negatif / Porsi 1 sampai 5 |
| Cerita | Maksimal 100 karakter | — |

## Cara menjalankan

1. Buka folder proyek di Android Studio, tunggu Gradle sync selesai.
2. Jalankan konfigurasi `app` di emulator atau HP Android 8.0 (API 26) ke atas.
3. Untuk demo, buka Profil Bunda (logo di navbar) → **Isi data simulasi**.

```bash
./gradlew assembleRelease              # APK pengumpulan (R8) di app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest            # 51 unit test
./gradlew connectedDebugAndroidTest    # 8 instrumented test (mengosongkan database aplikasi di perangkat)
./gradlew installDebug                 # pasang build debug
```

## Hasil uji

- 16 skenario pengujian minimum + 11 skenario tambahan: semua **lulus**, beserta defect yang diperbaiki. Rincian di [`docs/uas/test-cases.md`](docs/uas/test-cases.md).
- 51 unit test dan 8 instrumented test (7 DAO Room, 1 alur CRUD end-to-end): semua **lulus**.

## Screenshot

| | | |
|---|---|---|
| ![Dashboard kosong](docs/uas/screenshots/01-dashboard-kosong.png) | ![Riwayat kosong](docs/uas/screenshots/02-riwayat-kosong.png) | ![Form tambah](docs/uas/screenshots/03-form-tambah.png) |
| Dashboard kosong | Empty state daftar | Form tambah |
| ![Validasi](docs/uas/screenshots/04-validasi-kosong.png) | ![Porsi huruf](docs/uas/screenshots/05-porsi-huruf.png) | ![Tersimpan](docs/uas/screenshots/06-toast-tersimpan.png) |
| Validasi input kosong | Porsi berisi huruf | Data tersimpan |
| ![Dashboard](docs/uas/screenshots/09-dashboard-terisi.png) | ![Riwayat](docs/uas/screenshots/10-riwayat.png) | ![Filter](docs/uas/screenshots/12-filter-tanggal.png) |
| Dashboard dengan rekap | Riwayat mingguan | Filter tanggal |
| ![Detail](docs/uas/screenshots/14-detail.png) | ![Form ubah](docs/uas/screenshots/15-form-ubah.png) | ![Dialog hapus](docs/uas/screenshots/18-dialog-hapus.png) |
| Detail | Form ubah memuat data lama | Konfirmasi hapus |
| ![Dihapus](docs/uas/screenshots/19-toast-dihapus.png) | ![Edukasi](docs/uas/screenshots/20-edukasi.png) | ![Materi](docs/uas/screenshots/21-materi.png) |
| Terhapus + Urungkan | Edukasi | Materi |

Semua screenshot ada di [`docs/uas/screenshots/`](docs/uas/screenshots).

## Batasan

- Aplikasi bersifat edukatif: tidak menghitung kebutuhan energi klinis, tidak menentukan dosis suplemen, dan tidak mendiagnosis risiko kehamilan.
- Pengaturan arahan suplemen berlaku untuk semua hari, termasuk hari sebelumnya.
- Catatan baru hanya untuk 7 hari terakhir (catatan lama tetap bisa diubah isinya).
- Nama hari dan bulan di dalam dialog kalender mengikuti bahasa perangkat.

## Dokumen lain

- [docs/uas/evaluasi-uts.md](docs/uas/evaluasi-uts.md) — daftar kekurangan prototipe UTS dan penyelesaiannya
- [docs/uas/perancangan.md](docs/uas/perancangan.md) — struktur layar, alur navigasi, rancangan database
- [docs/uas/test-cases.md](docs/uas/test-cases.md) — skenario uji dan defect
- [PRESENTATION.md](PRESENTATION.md) — alur presentasi dan demo
- [CONTRIBUTIONS.md](CONTRIBUTIONS.md) — kontribusi tiap anggota
- [AI_USAGE.md](AI_USAGE.md) — penggunaan AI
- Desain: [`docs/design/maternatrack.pen`](docs/design/maternatrack.pen), wireframe di [`docs/wireframe/`](docs/wireframe)
- Dokumen UTS: [`docs/test-cases.md`](docs/test-cases.md), [`docs/screenshots/`](docs/screenshots)

> Batas keselamatan dan etika: aplikasi memakai data simulasi dan tidak menggantikan tenaga kesehatan.
