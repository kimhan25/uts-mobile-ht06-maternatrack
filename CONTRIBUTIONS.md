# Kontribusi Anggota

Kelompok HT-06 — MaternaTrack

| Anggota | NIM | Akun GitHub |
|---|---|---|
| Bintang Yodisa Suta | 322410002 | [kimhan25](https://github.com/kimhan25) |
| Michael Azarya Samputra | 322410011 | [Michael-Azarya](https://github.com/Michael-Azarya) |

## Tahap UTS (prototipe satu layar, tag `v1.0-uts`)

### Pembagian kerja

Pekerjaan dibagi rata dan mengikuti riwayat commit.

| Bagian | Bintang Yodisa Suta | Michael Azarya Samputra |
|---|---|---|
| Analisis kebutuhan & wireframe | Model data, aturan validasi, dan wireframe form | Alur riwayat, detail hari, navbar, dan rencana layar UAS |
| Model data & logika (`model/`, `logic/`) | `CatatanMakan`, ringkasan harian, validasi, pesan edukasi, unit test | Total porsi per hari dan pemakaian ringkasan di riwayat dan detail hari |
| Form & validasi | Pemilih tanggal dan waktu makan, kartu isi piring, simpan, reset, pesan kesalahan | Perbaikan animasi kartu pilihan, dialog kalender berbahasa Indonesia |
| Riwayat, detail hari, navbar, profil | Penyempurnaan akhir: navbar pendek, toast dari atas, pop-up hari lengkap, batas tanggal, ikon aplikasi | Riwayat per hari, empty state, sheet detail hari, kartu edukasi, navbar, sheet profil, toast dan confetti |
| Pengujian & dokumentasi | Uji performa build release, screenshot akhir, wireframe final | README, test case, screenshot awal, `AI_USAGE.md`, `PRESENTATION.md` |

### Riwayat commit UTS

| Anggota | Jumlah | Commit |
|---|---|---|
| Bintang Yodisa Suta (kimhan25) | 9 | scaffold proyek; model & ringkasan harian; validasi; pesan edukasi; header & kartu piring hari ini; pemilih tanggal & waktu makan; kartu isi piring; simpan, reset, dan pesan kesalahan; penyempurnaan akhir UI, ikon aplikasi, dan dokumentasi |
| Michael Azarya Samputra (Michael-Azarya) | 9 | perbaikan animasi kartu pilihan; riwayat makan per hari; sheet detail hari; kartu edukasi & floating navbar; sheet profil bunda; toast, confetti, dan maskot melompat; judul kalender berbahasa Indonesia; README, test case, dan berkas pengumpulan; pembaruan `AI_USAGE.md` (tercatat atas nama "mike.") |

## Tahap UAS (Room, Navigation Compose, CRUD)

Seluruh commit tahap UAS dikerjakan oleh Bintang Yodisa Suta (kimhan25). Commit dikelompokkan per bagian pekerjaan berikut:

| No | Bagian | Jumlah | Isi |
|---|---|---|---|
| 1 | Evaluasi dan perancangan | 1 | Evaluasi kekurangan prototipe UTS, struktur layar, alur navigasi, rancangan tabel `maternal_nutrition_record` |
| 2 | Database dan logika | 3 | Entity `MaternalNutritionRecordEntity`, DAO, `MaternaTrackDatabase`, repository; rekap dashboard, filter status, validasi form, materi edukasi beserta unit test; data simulasi 90 hari lewat `RoomDatabase.Callback` |
| 3 | Navigasi dan layar CRUD | 4 | Komponen UI bersama, `NavHost` dengan rute type-safe, ViewModel tiap layar (Dashboard, Riwayat, Form tambah/ubah, Detail, Edukasi, Materi), navbar bergeser, pager antartab |
| 4 | Fitur Riwayat, rekap, dan Profil | 7 | Rekap 7 hari di Beranda, kalender dan filter tanggal, seluruh catatan per bulan, urutan Terbaru/Terlama, mode Cerita dengan pencarian, Profil Bunda dengan nama panggilan dan HPL |
| 5 | Penyempurnaan tampilan | 3 | Kontrol sejajar, baris chip tunggal, kolom isian putih, form tanpa kartu bertumpuk |
| 6 | Pengujian dan dokumentasi | 11 | Instrumented test DAO dan alur CRUD, test case dan screenshot per iterasi, README, alur presentasi, CHANGELOG, dan dokumen pengumpulan |
| | **Total** | **29** | |

## Ringkasan seluruh commit

| Anggota | UTS | UAS | Total |
|---|---|---|---|
| Bintang Yodisa Suta (kimhan25) | 9 | 29 | 38 |
| Michael Azarya Samputra (Michael-Azarya) | 9 | 0 | 9 |

Daftar lengkap ada di [halaman commit GitHub](https://github.com/kimhan25/uts-mobile-ht06-maternatrack/commits/main).
