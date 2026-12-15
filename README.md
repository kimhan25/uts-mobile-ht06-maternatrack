# MaternaTrack

**Studi kasus 6 | HT-06 — Edukasi gizi ibu hamil**
Proyek UAS Pemrograman Bergerak, Program Studi Sistem Informasi, Universitas Ma Chung.

<p>
  <img src="docs/uas/screenshots/09-dashboard-terisi.png" width="200">
  <img src="docs/uas/screenshots/10-riwayat.png" width="200">
  <img src="docs/uas/screenshots/14-detail.png" width="200">
  <img src="docs/uas/screenshots/20-edukasi.png" width="200">
</p>

## Identitas aplikasi dan anggota kelompok

| | |
|---|---|
| Nama aplikasi | MaternaTrack |
| Studi kasus | 6 — Edukasi gizi ibu hamil (checklist Isi Piringku dan suplemen) |
| Kode kelompok | HT-06 |
| Platform | Android (Kotlin, Jetpack Compose), minSdk 26, targetSdk 37 |
| Versi | `2.0-uas` (versi UTS: tag `v1.0-uts`) |
| APK | `UAS_PemrogramanBergerak_HT06_MaternaTrack.apk` |

| Anggota | NIM | GitHub |
|---|---|---|
| Bintang Yodisa Suta | 322410002 | [kimhan25](https://github.com/kimhan25) |
| Michael Azarya Samputra | 322410011 | [Michael-Azarya](https://github.com/Michael-Azarya) |

## Latar belakang

Ibu hamil dianjurkan makan beragam setiap hari: makanan pokok, lauk hewani, lauk nabati, sayur, dan buah, ditambah suplemen jika diarahkan tenaga kesehatan. Tanpa catatan, sulit melihat kelompok mana yang sudah atau belum terpenuhi, apalagi pola selama seminggu atau sebulan. Prototipe UTS sudah bisa mencatat, tetapi datanya hilang saat aplikasi ditutup dan semua fitur bertumpuk di satu layar.

## Pengguna sasaran

- Ibu hamil dan calon ibu
- Kader kesehatan
- Peserta edukasi maternal

## Tujuan

- Mencatat isi piring per waktu makan (Sarapan, Siang, Malam, Camilan) dan status suplemen sesuai arahan tenaga kesehatan.
- Menyimpan catatan di perangkat sehingga bisa dilihat, diubah, dan dihapus kapan saja, tanpa internet.
- Menunjukkan kelengkapan harian, rekap 7 hari, dan pola mingguan secara visual agar kelompok yang sering terlewat mudah dikenali.
- Memberi materi edukasi gizi umum yang relevan dengan kebiasaan pengguna.

## Batas keselamatan

- Aplikasi bersifat **edukatif**: tidak menghitung kebutuhan energi klinis, tidak menentukan dosis suplemen, dan tidak mendiagnosis risiko kehamilan.
- Suplemen hanya dicatat jika ada arahan tenaga kesehatan (diatur di Profil Bunda); tanpa arahan, suplemen tidak ikut dihitung.
- Setiap materi diberi keterangan "Info edukasi umum, bukan saran medis."
- Tidak ada data bawaan: setiap akun mulai dari catatan kosong. Semua data tersimpan lokal di perangkat, terpisah per akun Google.

## Perubahan dari UTS ke UAS

| No | Prototipe UTS | Versi UAS |
|---|---|---|
| 1 | Data di memori (`mutableStateListOf`), hilang saat aplikasi ditutup | Database Room `maternatrack.db`, tabel `maternal_nutrition_record` |
| 2 | Satu layar; form, riwayat, dan edukasi bertumpuk | Navigation Compose: Dashboard, Riwayat, Edukasi (pager tiga tab), Form, Detail, Materi |
| 3 | Catatan tidak bisa diubah atau dihapus | CRUD lengkap: form ubah memuat data lama, hapus dengan dialog konfirmasi dan Urungkan |
| 4 | Belum ada pencarian atau filter | Filter status, filter tanggal (kalender/batang grafik), urutan, pencarian cerita |
| 5 | Ringkasan hanya hari ini | Rekap 7 hari di Dashboard dan grafik mingguan di Riwayat |
| 6 | Edukasi satu pesan | 7 materi dengan filter kategori; materi unggulan mengikuti komponen yang paling sering terlewat |
| 7 | Pengaturan suplemen hilang saat ditutup | Profil Bunda (nama, HPL, arahan suplemen) tersimpan di SharedPreferences |
| 8 | State di Composable | MVVM: ViewModel per layar, Repository, DAO |

Rincian per versi ada di [CHANGELOG.md](CHANGELOG.md), evaluasi lengkap di [`docs/uas/evaluasi-uts.md`](docs/uas/evaluasi-uts.md).

## Daftar layar

| No | Layar | Rute Navigation Compose | Isi |
|---|---|---|---|
| — | Masuk | Gerbang sebelum NavHost | Ilustrasi, nama aplikasi, tombol "Masuk dengan Google" (Firebase Authentication) |
| — | Perkenalan | Gerbang sebelum NavHost | Tiga langkah setelah login pertama: nama panggilan, usia kandungan (menjadi HPL), arahan suplemen |
| 1 | Dashboard | `Rute.Utama`, tab 1 | Sapaan, Piring hari ini, tombol Catat Makan, Rekap 7 Hari, kartu edukasi |
| 2 | Riwayat (daftar) | `Rute.Utama`, tab 2 | Grafik mingguan, chip filter, kalender, urutan, seluruh catatan per bulan, mode Cerita |
| 3 | Form tambah/ubah | `Rute.Form(id)` | Tanggal, waktu makan, isi piring + porsi, suplemen, cerita, validasi |
| 4 | Detail | `Rute.Detail(id)` | Seluruh isi satu catatan, kelengkapan hari itu, Ubah dan Hapus |
| 5 | Edukasi | `Rute.Utama`, tab 3 | Materi unggulan, filter kategori, daftar 7 materi |
| 6 | Materi | `Rute.Materi(id)` | Isi satu materi dan batas keselamatan |
| — | Profil Bunda | Lembar bawah | Nama panggilan, HPL opsional, arahan suplemen, info aplikasi, akun Google dan Keluar |
| — | Kalender, dialog hapus, buang perubahan | Dialog | Pilih tanggal, konfirmasi hapus, konfirmasi batal |

Rincian isi tiap layar:

| Layar | Isi |
|---|---|
| **Masuk** | Tampil bila belum ada akun yang masuk. Ilustrasi Bunda dengan empat kelompok makanan yang melayang pelan, nama aplikasi, dan tombol "Masuk dengan Google". Pemilih akun Google ditampilkan Credential Manager; ID token-nya ditukar menjadi sesi Firebase Authentication. Sesi tersimpan, jadi cukup masuk sekali. Selama menunggu tombol menampilkan indikator berputar; bila gagal (tanpa internet, belum ada akun Google) muncul pesan di bawah tombol, bila pemilih akun ditutup tidak ada pesan |
| **Perkenalan** | Tampil sekali untuk tiap akun yang baru pertama masuk di ponsel itu. Langkah 1: nama panggilan (terisi kata pertama nama akun Google, maks. 12 huruf) dan email akun dengan tautan "Ganti akun". Langkah 2: usia kandungan dalam minggu (tombol −/+ atau ketuk/geser bilah 40 minggu bertanda trimester); HPL hasil hitungan tampil di bawahnya dan bisa diganti tanggal pasti lewat kalender; "Nanti saja" melewati HPL. Langkah 3: arahan suplemen dari bidan/dokter (Ya/Tidak). Jawaban disimpan saat "Mulai mencatat" diketuk, lalu Beranda langsung menyapa dengan nama dan usia kehamilan. Tombol back kembali ke langkah sebelumnya |
| **Dashboard** | Nama dan deskripsi aplikasi, sapaan dengan nama panggilan (jika HPL diisi: usia kehamilan, bilah 40 minggu, dan sisa hari menuju HPL), Piring hari ini (cincin persen + 6 kelompok, lalu setiap waktu makan yang sudah dicatat hari ini; ketuk untuk Detail), tombol "Catat Makan" (form otomatis memilih waktu makan berikutnya, tetapi tanggal dan waktu makan tetap bisa diganti), **Rekap 7 Hari** dari database: persentase checklist (cincin), jumlah komponen tercatat, grid komponen × tanggal, komponen yang paling sering belum dicatat (ketuk untuk membaca materinya), dan tautan "Lihat N catatan" ke Riwayat |
| **Riwayat** (daftar) | Grafik batang kelengkapan per minggu (panah untuk minggu lain) dan pesan mingguan. Di bawahnya **seluruh catatan** dalam dua mode yang dipilih lewat satu baris chip Semua, Lengkap, Belum lengkap, Cerita: **Per hari** (kartu hari; tiap waktu makan tampil dengan ilustrasi isi piringnya, angka kecil bila porsi lebih dari 1, dan cerita dalam kotak kutipan) dengan **filter status** Semua, Lengkap, Belum lengkap; dan **Cerita** (jurnal semua cerita Bunda) dengan **pencarian** yang menandai kata yang dicari. Keduanya dikelompokkan per bulan; judul bulan menempel saat digulir, menampilkan jumlahnya, dan bisa diketuk untuk membuka/menutup isinya (bawaan: hanya bulan pertama terbuka). **Urutan** Terbaru/Terlama. **Filter tanggal**: tombol kalender (titik pada tanggal bercatatan) atau ketuk batang grafik; tanggal terpilih tampil sebagai penanda yang bisa dihapus. Ketuk catatan untuk Detail. Empty state |
| **Form tambah/ubah** | Tanggal, waktu makan, isi piring + porsi, suplemen, cerita. Validasi dengan pesan di bawah field. Mode ubah memuat data lama. Batal meminta konfirmasi jika ada perubahan |
| **Detail** | Seluruh informasi satu catatan, kelengkapan hari itu, waktu dicatat/diubah, tombol Ubah dan Hapus (dialog konfirmasi) |
| **Edukasi** | Materi unggulan yang menyesuaikan komponen paling sering terlewat, filter kategori (baris chip yang sama dengan Riwayat), 7 materi singkat |
| Profil Bunda | Avatar ilustrasi Bunda, nama panggilan (dipakai di sapaan Beranda), HPL opsional (jika diisi muncul usia kehamilan dan bilah trimester di Profil, serta usia kehamilan dan sisa hari menuju HPL di sapaan Beranda), arahan suplemen dari nakes, informasi aplikasi, email akun Google yang dipakai dan tombol Keluar (dengan konfirmasi; catatan tetap tersimpan di ponsel); semua tersimpan |
| Umpan balik | Toast "Sarapan tercatat" / "Makan siang diperbarui" / "Makan siang dihapus" + Urungkan, pop-up "Hebat, Bunda!" saat hari ini lengkap |
| Navigasi tab | Beranda, Riwayat, dan Edukasi bisa digeser ke samping (pager) atau dipilih di navbar. Kapsul penanda tab mengikuti jari saat digeser; ikon profil (ukuran sama dengan ikon tab) membuka Profil Bunda. Navbar bersembunyi saat menggulir ke bawah dan muncul lagi di puncak atau akhir daftar |
| Sentuhan | Semua kartu dan baris yang bisa diketuk memberi riak dan sedikit mengecil saat ditekan |

## Model data

Model domain di `model/Model.kt` (dipakai UI dan logika, dipetakan dari/ke Entity di `data/Pemetaan.kt`):

| Tipe | Isi |
|---|---|
| `enum WaktuMakan` | `SARAPAN`, `SIANG`, `MALAM` (sekali per tanggal), `CAMILAN` (boleh berulang) |
| `enum KelompokMakanan` | `POKOK`, `HEWANI`, `NABATI`, `SAYUR`, `BUAH` beserta label dan contoh |
| `enum KomponenGizi` | Lima kelompok + `SUPLEMEN` (komponen checklist harian) |
| `data class CatatanMakan` | `id`, `tanggal`, `waktu`, `porsi: Map<KelompokMakanan, Int>`, `minumSuplemen`, `cerita`, `dibuatPada`, `diubahPada` |
| `data class RingkasanHarian` | Kelompok terpenuhi, jumlah komponen, persentase, `StatusHarian` per tanggal |
| `RekapCatatan`, `RekapMingguan` | Hasil rekap 7 hari dan grafik mingguan |

## Struktur Room

Database `maternatrack.db` versi 1, skema diekspor ke [`app/schemas`](app/schemas).

**Entity `MaternalNutritionRecordEntity`**, tabel `maternal_nutrition_record`:

| Kolom | Tipe | Elemen data studi kasus |
|---|---|---|
| `id` | INTEGER, primary key auto increment | ID |
| `tanggal` | INTEGER (epoch day), berindeks | Tanggal |
| `waktu_makan` | TEXT (nama enum) | — |
| `porsi_pokok` | INTEGER 0–5 | Kelompok makanan |
| `porsi_sayur`, `porsi_buah` | INTEGER 0–5 | Sayur dan buah |
| `porsi_hewani`, `porsi_nabati` | INTEGER 0–5 | Sumber protein |
| `minum_suplemen` | INTEGER (0/1) | Status suplemen sesuai arahan tenaga kesehatan |
| `catatan` | TEXT, maks. 100 karakter | Catatan |
| `dibuat_pada`, `diubah_pada` | INTEGER (milidetik) | — |

**DAO `MaternalNutritionDao`**: `insert`, `observeAll` (read all, `Flow`), `getById`/`observeById` (read by ID), `update`, `delete`, `observeByRentang` (filter tanggal `BETWEEN`), `getByTanggal`, `observeTanggalPertama`, `observeCount`, `deleteAll`.

**Database `MaternaTrackDatabase`** dengan `TypeConverter` (`LocalDate` ↔ epoch day, `WaktuMakan` ↔ nama enum). Setiap akun Google memakai file database sendiri (`maternatrack_<uid>.db`) dan file pengaturan sendiri, sehingga akun yang baru mendaftar mulai kosong dan catatan akun lain di ponsel yang sama tidak tercampur. Saat akun berganti, `AppContainer` membuka database akun itu lebih dulu, lalu semua `Flow` di `CatatanRepository` beralih otomatis (`flatMapLatest`).

Arsitektur: `UI (Compose) → ViewModel → Repository → DAO → Room`. Rancangan lengkap ada di [`docs/uas/perancangan.md`](docs/uas/perancangan.md).

## Fitur CRUD

| Operasi | Di aplikasi | Kode |
|---|---|---|
| Create | Form Catat Makan → Simpan Catatan | `FormViewModel.simpan()` → `CatatanRepository.tambah()` → `dao.insert` |
| Read (daftar) | Riwayat, Dashboard | `RiwayatViewModel` / `BerandaViewModel` ← `dao.observeAll` |
| Read (detail) | Ketuk waktu makan → Detail Catatan | `DetailViewModel` ← `CatatanRepository.pantauCatatan()` ← `dao.observeById` |
| Update | Detail → Ubah Catatan → Simpan Perubahan (data lama dimuat) | `FormViewModel` mode ubah → `CatatanRepository.ubah()` → `dao.update` |
| Delete | Detail → Hapus → dialog konfirmasi → Hapus, lalu bisa Urungkan | `AppViewModel.hapus()` → `CatatanRepository.hapus()` → `dao.delete`; Urungkan → `pulihkan()` → `dao.insert` |

Daftar dan ringkasan memakai `Flow` dari Room sehingga langsung diperbarui setelah tambah, ubah, atau hapus.

## Pencarian dan filter

| Fitur | Cara pakai | Implementasi |
|---|---|---|
| Filter status | Chip Semua, Lengkap, Belum lengkap | `FilterStatus` + `susunRiwayat` |
| Filter tanggal | Tombol kalender atau ketuk batang grafik; ketuk lagi untuk menghapus | Query `BETWEEN` lewat `flatMapLatest` di `RiwayatViewModel` |
| Navigasi minggu | Panah di kartu grafik | `observeByRentang` 7 hari |
| Urutan | Terbaru / Terlama | `Urutan` |
| Cari cerita | Chip Cerita → kolom cari; kata yang dicari ditandai | `susunCerita` |
| Kategori edukasi | Chip kategori di Edukasi | `EdukasiViewModel`, `DAFTAR_MATERI` |

## Ringkasan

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

## Teknologi dan arsitektur

Kotlin, Jetpack Compose (BOM 2026.02.01), Material 3, Navigation Compose 2.10 (rute type-safe), Room 2.8 (KSP), Lifecycle ViewModel 2.11, Firebase Authentication (BoM 34.8.0) + Credential Manager 1.6 untuk login Google, AGP 9.4.1, Gradle 9.6.0, minSdk 26, targetSdk 37.

Login: `AkunRepository` meminta ID token akun Google lewat Credential Manager (`GetSignInWithGoogleOption`), menukarnya menjadi sesi Firebase (`GoogleAuthProvider` + `signInWithCredential`), dan menyediakan `akun` sebagai `StateFlow`. `MaternaTrackApp` memilih tahap yang tampil: Masuk (belum ada akun), Perkenalan (akun belum pernah berkenalan di ponsel ini, dicatat di `PengaturanRepository`), atau aplikasi utama. Catatan makan tetap di Room lokal.

```
UI (Compose) ──► ViewModel ──► Repository ──► DAO ──► Room (maternatrack.db)
                     └──► logic/ (Kotlin murni: ringkasan, rekap, validasi, filter)
```

```
app/src/main/java/com/maternatrack/app/
  MaternaTrackApplication.kt   membuat AppContainer (database + repository) sekali
  MainActivity.kt              memanggil MaternaTrackApp
  data/                        Entity, DAO, Database, Converters, Repository, pengaturan, akun (Firebase Auth)
  model/Model.kt               enum dan data class domain
  logic/                       Ringkasan, Rekap, SusunRiwayat, Validasi, Kehamilan, Kenalan, Edukasi, MateriEdukasi, Tanggal
  ui/MaternaTrackApp.kt        gerbang Masuk/Perkenalan, lalu NavHost dengan pager tiga tab, navbar, toast, pop-up, lembar Profil
  ui/masuk/                    layar Masuk (login Google) + MasukViewModel
  ui/kenalan/                  perkenalan tiga langkah setelah login pertama
  ui/navigasi/Rute.kt          rute Navigation Compose
  ui/beranda|riwayat|form|detail|edukasi/   layar + ViewModel masing-masing
  ui/components/               komponen Compose bersama
  ui/theme/                    warna, font, tema Material 3
app/schemas/                   skema Room yang diekspor
app/src/test/                  unit test JVM
app/src/androidTest/           instrumented test Room dan alur UI
```

## Cara menjalankan

1. Siapkan `app/google-services.json`. Berkas ini tidak disimpan di Git karena berisi API key, dan tanpanya build gagal. Unduh dari Firebase Console (Project settings > Your apps) pada proyek dengan login Google aktif dan SHA-1 kunci debug terdaftar, atau minta ke anggota tim lewat jalur pribadi. Untuk sekadar build dan unit test, salin contohnya: `cp app/google-services.example.json app/google-services.json` (login Google tidak akan berfungsi).
2. Buka folder proyek di Android Studio dan tunggu Gradle sync selesai.
3. Jalankan konfigurasi `app` di emulator atau HP Android 8.0 (API 26) ke atas yang memiliki Google Play Services dan akun Google. Login memerlukan internet; setelah masuk, aplikasi bisa dipakai tanpa internet.
4. Akun yang baru masuk mulai dari catatan kosong. Setelah perkenalan selesai, catat makan pertama lewat tombol Catat Makan di Dashboard.

```bash
./gradlew assembleRelease              # APK pengumpulan (R8) di app/build/outputs/apk/release/app-release.apk,
                                       # diganti nama menjadi UAS_PemrogramanBergerak_HT06_MaternaTrack.apk
./gradlew testDebugUnitTest            # 67 unit test
./gradlew connectedDebugAndroidTest    # 12 instrumented test (mengosongkan database aplikasi di perangkat)
./gradlew installDebug                 # pasang build debug
```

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

## Hasil pengujian

| Jenis | Jumlah | Hasil |
|---|---|---|
| Skenario minimum UAS | 16 | Semua lulus |
| Skenario tambahan | 20 | Semua lulus |
| Unit test JVM (`./gradlew testDebugUnitTest`) | 67 | Semua lulus |
| Instrumented test (`./gradlew connectedDebugAndroidTest`): DAO Room, data per akun, alur CRUD, perkenalan | 12 | Semua lulus |
| Defect yang ditemukan selama pengujian | 47 | Semua diperbaiki |

| No | Skenario minimum | Status |
|---|---|---|
| 1 | Aplikasi pertama dibuka | Lulus |
| 2 | Database kosong (empty state) | Lulus |
| 3 | Membuka daftar | Lulus |
| 4 | Membuka form tambah | Lulus |
| 5 | Menyimpan input valid | Lulus |
| 6 | Input wajib kosong | Lulus |
| 7 | Input angka berisi huruf | Lulus |
| 8 | Nilai negatif/tidak wajar | Lulus |
| 9 | Membuka detail | Lulus |
| 10 | Membuka form ubah | Lulus |
| 11 | Menyimpan perubahan | Lulus |
| 12 | Membatalkan hapus | Lulus |
| 13 | Mengonfirmasi hapus | Lulus |
| 14 | Pencarian/filter | Lulus |
| 15 | Memeriksa dashboard | Lulus |
| 16 | Membuka ulang aplikasi | Lulus |

Langkah, hasil aktual, bukti screenshot, dan daftar defect lengkap: [`docs/uas/test-cases.md`](docs/uas/test-cases.md).

## Kontribusi

| Anggota | UTS | UAS | Bagian utama |
|---|---|---|---|
| Bintang Yodisa Suta | 9 commit | 29 commit | UTS: model, validasi, form, penyempurnaan UI. UAS: evaluasi dan perancangan, Room, navigasi dan layar CRUD, rekap, filter, Profil, pengujian, dokumentasi |
| Michael Azarya Samputra | 9 commit | — | UTS: riwayat per hari, detail hari, kartu edukasi, navbar, profil, toast, README, test case |

Rincian di [CONTRIBUTIONS.md](CONTRIBUTIONS.md); penggunaan AI di [AI_USAGE.md](AI_USAGE.md).

## Keterbatasan aplikasi

- Edukatif saja: tidak menghitung energi klinis, dosis suplemen, atau diagnosis.
- Pengaturan arahan suplemen berlaku untuk semua hari, termasuk hari sebelumnya.
- Catatan baru hanya untuk 7 hari terakhir (catatan lama tetap bisa diubah isinya); porsi dibatasi 1–5.
- Login Google hanya menandai pemilik aplikasi; catatan masih tersimpan di satu perangkat (belum ada sinkronisasi atau cadangan ke cloud), dan akun lain yang masuk di ponsel yang sama melihat catatan yang sama.
- Belum ada pengingat waktu makan dan rekap bulanan.

## Dokumen lain

- [CHANGELOG.md](CHANGELOG.md) — perubahan dari versi UTS ke UAS
- [docs/uas/evaluasi-uts.md](docs/uas/evaluasi-uts.md) — evaluasi prototipe UTS
- [docs/uas/perancangan.md](docs/uas/perancangan.md) — struktur layar, alur navigasi, rancangan database
- [docs/uas/test-cases.md](docs/uas/test-cases.md) — skenario uji dan defect
- [PRESENTATION.md](PRESENTATION.md) — alur presentasi dan demo
- Dokumen UTS: [`docs/test-cases.md`](docs/test-cases.md), [`docs/screenshots/`](docs/screenshots)

Wireframe (SVG), diagram use case/class/sitemap, slide presentasi, APK, dan laporan disertakan di berkas pengumpulan, terpisah dari repository kode.
