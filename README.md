# MaternaTrack

**Studi kasus 6 | HT-06 — Edukasi gizi ibu hamil**
Proyek UAS Pemrograman Bergerak, Program Studi Sistem Informasi, Universitas Ma Chung.

MaternaTrack adalah aplikasi Android untuk mencatat checklist edukatif keragaman isi piring (Isi Piringku) dan suplemen selama kehamilan. Versi UAS dikembangkan dari prototipe UTS (tag `v1.0-uts`) menjadi aplikasi beberapa layar dengan Navigation Compose, penyimpanan lokal Room, dan CRUD lengkap. Aplikasi berjalan tanpa internet. Pemasangan baru langsung berisi data simulasi 90 hari (bukan data pasien nyata) agar riwayat dan rekap bisa dicoba.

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
| **Dashboard** | Nama dan deskripsi aplikasi, sapaan dengan nama panggilan (jika HPL diisi: usia kehamilan, bilah 40 minggu, dan sisa hari menuju HPL), Piring hari ini (cincin persen + 6 kelompok, lalu setiap waktu makan yang sudah dicatat hari ini; ketuk untuk Detail), tombol "Catat Makan" (form otomatis memilih waktu makan berikutnya, tetapi tanggal dan waktu makan tetap bisa diganti), **Rekap 7 Hari** dari database: persentase checklist (cincin), jumlah komponen tercatat, grid komponen × tanggal, komponen yang paling sering belum dicatat (ketuk untuk membaca materinya), dan tautan "Lihat N catatan" ke Riwayat |
| **Riwayat** (daftar) | Grafik batang kelengkapan per minggu (panah untuk minggu lain) dan pesan mingguan. Di bawahnya **seluruh catatan** dalam dua mode yang dipilih lewat satu baris chip Semua, Lengkap, Belum lengkap, Cerita: **Per hari** (kartu hari; tiap waktu makan tampil dengan ilustrasi isi piringnya, angka kecil bila porsi lebih dari 1, dan cerita dalam kotak kutipan) dengan **filter status** Semua, Lengkap, Belum lengkap; dan **Cerita** (jurnal semua cerita Bunda) dengan **pencarian** yang menandai kata yang dicari. Keduanya dikelompokkan per bulan; judul bulan menempel saat digulir, menampilkan jumlahnya, dan bisa diketuk untuk membuka/menutup isinya (bawaan: hanya bulan pertama terbuka). **Urutan** Terbaru/Terlama. **Filter tanggal**: tombol kalender (titik pada tanggal bercatatan) atau ketuk batang grafik; tanggal terpilih tampil sebagai penanda yang bisa dihapus. Ketuk catatan untuk Detail. Empty state |
| **Form tambah/ubah** | Tanggal, waktu makan, isi piring + porsi, suplemen, cerita. Validasi dengan pesan di bawah field. Mode ubah memuat data lama. Batal meminta konfirmasi jika ada perubahan |
| **Detail** | Seluruh informasi satu catatan, kelengkapan hari itu, waktu dicatat/diubah, tombol Ubah dan Hapus (dialog konfirmasi) |
| **Edukasi** | Materi unggulan yang menyesuaikan komponen paling sering terlewat, filter kategori (baris chip yang sama dengan Riwayat), 7 materi singkat |
| Profil Bunda | Avatar ilustrasi Bunda, nama panggilan (dipakai di sapaan Beranda), HPL opsional (jika diisi muncul usia kehamilan dan bilah trimester di Profil, serta usia kehamilan dan sisa hari menuju HPL di sapaan Beranda), arahan suplemen dari nakes, informasi aplikasi; semua tersimpan |
| Umpan balik | Toast "Sarapan tercatat" / "Makan siang diperbarui" / "Makan siang dihapus" + Urungkan, pop-up "Hebat, Bunda!" saat hari ini lengkap |
| Navigasi tab | Beranda, Riwayat, dan Edukasi bisa digeser ke samping (pager) atau dipilih di navbar. Kapsul penanda tab mengikuti jari saat digeser; ikon profil (ukuran sama dengan ikon tab) membuka Profil Bunda. Navbar bersembunyi saat menggulir ke bawah dan muncul lagi di puncak atau akhir daftar |
| Sentuhan | Semua kartu dan baris yang bisa diketuk memberi riak dan sedikit mengecil saat ditekan |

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
  ui/MaternaTrackApp.kt        NavHost dengan pager tiga tab, navbar, toast, pop-up, lembar Profil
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

**Data simulasi (seed).** `RoomDatabase.Callback.onCreate` mengisi sekitar 270 catatan dari 90 hari terakhir (`logic/DataSimulasi.kt`) tepat saat file database pertama kali dibuat. Isinya menu sehari-hari yang realistis: ada hari terlewat, camilan tidak selalu dicatat, buah paling sering kurang, dan hari ini baru berisi sarapan. Database yang sudah ada tidak pernah ditimpa. Untuk memulai dari database kosong: `./gradlew installDebug -PisiDataSimulasi=false` (setelah aplikasi lama dihapus).

## Logika ringkasan

- **Kelengkapan harian** (`ringkasanHari`): gabungan kelompok dari semua waktu makan di tanggal itu + suplemen (jika ada arahan nakes). Persentase = terpenuhi × 100 / komponen (6, atau 5 tanpa arahan suplemen).
- **Rekap Dashboard** (`rekapCatatan`, 7 hari terakhir): jumlah catatan; komponen tercatat = jumlah komponen terpenuhi tiap hari yang punya catatan; persentase checklist = komponen tercatat / (komponen × jumlah hari tercatat); grid per komponen per tanggal (tercatat, belum, atau hari tanpa catatan); komponen paling sering terlewat = komponen yang belum terpenuhi di hari terbanyak. Materi unggulan di Edukasi memakai komponen yang sama.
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
3. Pemasangan baru sudah berisi data simulasi 90 hari, jadi Dashboard, Riwayat, dan kalender langsung bisa dicoba. Jika aplikasi versi lama pernah terpasang, hapus dulu agar database dibuat ulang.

```bash
./gradlew assembleRelease              # APK pengumpulan (R8) di app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest            # 66 unit test
./gradlew connectedDebugAndroidTest    # 11 instrumented test (mengosongkan database aplikasi di perangkat)
./gradlew installDebug                 # pasang build debug (berisi data simulasi)
./gradlew installDebug -PisiDataSimulasi=false   # pasang tanpa data simulasi (database kosong)
```

## Hasil uji

- 16 skenario pengujian minimum + 20 skenario tambahan: semua **lulus**, beserta defect yang diperbaiki. Rincian di [`docs/uas/test-cases.md`](docs/uas/test-cases.md).
- 66 unit test dan 11 instrumented test (7 DAO Room, 3 seed data simulasi, 1 alur CRUD end-to-end): semua **lulus**.

## Screenshot

| | | |
|---|---|---|
| ![Dashboard kosong](docs/uas/screenshots/01-dashboard-kosong.png) | ![Riwayat kosong](docs/uas/screenshots/02-riwayat-kosong.png) | ![Form tambah](docs/uas/screenshots/03-form-tambah.png) |
| Dashboard kosong | Empty state daftar | Form tambah |
| ![Validasi](docs/uas/screenshots/04-validasi-kosong.png) | ![Porsi huruf](docs/uas/screenshots/05-porsi-huruf.png) | ![Tersimpan](docs/uas/screenshots/06-toast-tersimpan.png) |
| Validasi input kosong | Porsi berisi huruf | Data tersimpan |
| ![Dashboard](docs/uas/screenshots/09-dashboard-terisi.png) | ![Rekap](docs/uas/screenshots/25-rekap-7-hari.png) | ![Riwayat](docs/uas/screenshots/10-riwayat.png) |
| Dashboard | Rekap 7 hari | Riwayat mingguan |
| ![Per bulan](docs/uas/screenshots/27-riwayat-per-bulan.png) | ![Kalender](docs/uas/screenshots/08-kalender.png) | ![Profil](docs/uas/screenshots/07-profil.png) |
| Semua catatan per bulan | Pilih tanggal dari kalender | Profil Bunda |
| ![Terlama](docs/uas/screenshots/29-urutan-terlama.png) | ![Cerita](docs/uas/screenshots/30-cerita.png) | ![Cari cerita](docs/uas/screenshots/31-cari-cerita.png) |
| Urutan Terlama | Mode Cerita | Cari cerita |
| ![HPL di Beranda](docs/uas/screenshots/32-hpl-beranda.png) | ![Filter Edukasi](docs/uas/screenshots/22-edukasi-filter.png) | ![Porsi luar batas](docs/uas/screenshots/23-porsi-luar-batas.png) |
| Usia kehamilan dari HPL | Filter kategori Edukasi | Porsi di luar batas |
| ![Isi catatan](docs/uas/screenshots/13-isi-catatan.png) | ![Filter tanggal](docs/uas/screenshots/12-filter-tanggal.png) | ![Lengkap](docs/uas/screenshots/11-filter-lengkap.png) |
| Isi catatan di kartu hari | Filter tanggal | Filter Lengkap |
| ![Detail](docs/uas/screenshots/14-detail.png) | ![Form ubah](docs/uas/screenshots/15-form-ubah.png) | ![Dialog hapus](docs/uas/screenshots/18-dialog-hapus.png) |
| Detail | Form ubah memuat data lama | Konfirmasi hapus |
| ![Dihapus](docs/uas/screenshots/19-toast-dihapus.png) | ![Edukasi](docs/uas/screenshots/20-edukasi.png) | ![Materi](docs/uas/screenshots/21-materi.png) |
| Terhapus + Urungkan | Edukasi | Materi |

Semua screenshot ada di [`docs/uas/screenshots/`](docs/uas/screenshots).

## Batasan

- Aplikasi bersifat edukatif: tidak menghitung kebutuhan energi klinis, tidak menentukan dosis suplemen, dan tidak mendiagnosis risiko kehamilan.
- Pengaturan arahan suplemen berlaku untuk semua hari, termasuk hari sebelumnya.
- Catatan baru hanya untuk 7 hari terakhir (catatan lama tetap bisa diubah isinya).

## Dokumen lain

- [docs/uas/evaluasi-uts.md](docs/uas/evaluasi-uts.md) — daftar kekurangan prototipe UTS dan penyelesaiannya
- [docs/uas/perancangan.md](docs/uas/perancangan.md) — struktur layar, alur navigasi, rancangan database
- [docs/uas/test-cases.md](docs/uas/test-cases.md) — skenario uji dan defect
- [PRESENTATION.md](PRESENTATION.md) — alur presentasi dan demo
- [CONTRIBUTIONS.md](CONTRIBUTIONS.md) — kontribusi tiap anggota
- [AI_USAGE.md](AI_USAGE.md) — penggunaan AI
- Desain: [`docs/design/maternatrack.pen`](docs/design/maternatrack.pen), wireframe di [`docs/wireframe/`](docs/wireframe)
- Dokumen UTS: [`docs/test-cases.md`](docs/test-cases.md), [`docs/screenshots/`](docs/screenshots)

> Batas keselamatan dan etika: data bawaan adalah data simulasi, bukan data pasien nyata, dan aplikasi tidak menggantikan tenaga kesehatan.
