# Changelog

Semua perubahan penting MaternaTrack dicatat di sini. Versi mengikuti `versionName` di `app/build.gradle.kts`.

## [2.0-uas] — 9 Desember 2026

Pengembangan prototipe UTS menjadi aplikasi beberapa layar dengan penyimpanan lokal dan CRUD lengkap.

### Ditambahkan

- **Database Room** `maternatrack.db` dengan tabel `maternal_nutrition_record` (Entity `MaternalNutritionRecordEntity`), DAO (insert, read all, read by ID, filter rentang tanggal, update, delete), `TypeConverter` tanggal ↔ epoch day, dan skema yang diekspor ke `app/schemas/`.
- **Repository dan ViewModel** per layar dengan `StateFlow`; data dari Room memakai `Flow` sehingga tampilan langsung diperbarui setelah tambah, ubah, atau hapus.
- **Navigation Compose** dengan rute type-safe: `Utama` (pager Dashboard, Riwayat, Edukasi), `Form(id)`, `Detail(id)`, dan `Materi(id)`.
- **Form tambah/ubah**: mode ubah memuat data lama, validasi per field, dan konfirmasi saat membatalkan perubahan.
- **Detail catatan** dengan tombol Ubah dan Hapus (dialog konfirmasi), serta toast dengan tombol Urungkan.
- **Rekap 7 Hari** di Dashboard: persentase checklist, jumlah komponen tercatat, grid komponen × tanggal, dan komponen yang paling sering terlewat.
- **Riwayat**: grafik kelengkapan per minggu, seluruh catatan dikelompokkan per bulan (judul bulan menempel dan bisa dilipat), filter status (Semua, Lengkap, Belum lengkap), filter tanggal lewat kalender atau batang grafik, urutan Terbaru/Terlama, dan mode Cerita dengan pencarian.
- **Edukasi**: materi unggulan yang mengikuti komponen paling sering terlewat, filter kategori, dan 7 materi singkat.
- **Profil Bunda**: nama panggilan, HPL opsional (usia kehamilan dan trimester), dan arahan suplemen dari nakes, disimpan di SharedPreferences.
- **Data simulasi 90 hari** lewat `RoomDatabase.Callback.onCreate`; bisa dimatikan dengan `-PisiDataSimulasi=false`.
- **Pengujian**: 66 unit test, 11 instrumented test (DAO Room, seed data simulasi, alur CRUD), 16 skenario minimum dan 20 skenario tambahan.
- **Dokumen**: evaluasi UTS, perancangan (struktur layar, alur navigasi, rancangan database), dan `CHANGELOG.md`.

### Diubah

- State in-memory (`remember`, `mutableStateListOf`) diganti database Room; data tetap ada setelah aplikasi ditutup.
- Tab Beranda, Riwayat, dan Edukasi bisa digeser ke samping; kapsul navbar mengikuti posisi geseran, dan navbar bersembunyi saat menggulir ke bawah.
- Tampilan dibuat lebih ringan: latar putih, kartu bergaris tipis, satu baris chip pilihan, kolom isian putih, dan form tanpa kartu bertumpuk.
- Tombol "Catat Sarapan/Makan Siang" menjadi "Catat Makan"; tanggal dan waktu makan tetap bisa diganti di form.
- Catatan baru dibatasi 7 hari terakhir dan tidak boleh di masa depan; porsi 1 sampai 5.

### Diperbaiki

- 47 defect yang ditemukan selama pengujian UAS, antara lain toast hapus yang terlalu cepat hilang, label rekap yang terpotong, kalender yang tidak berbahasa Indonesia, cold start yang melambat karena pager, dan kolom isian yang tetap bergaris pink setelah keyboard ditutup. Daftar lengkap di [`docs/uas/test-cases.md`](docs/uas/test-cases.md).

## [1.0-uts] — 28 Oktober 2026

Prototipe UTS satu layar (tag `v1.0-uts`).

### Ditambahkan

- Form catatan makan: tanggal, waktu makan (Sarapan, Siang, Malam, Camilan), porsi lima kelompok Isi Piringku, suplemen, dan catatan.
- Validasi input dengan pesan kesalahan di bawah field.
- Ringkasan kelengkapan harian dan pesan edukasi.
- Riwayat makan per hari dengan `LazyColumn`, empty state, dan sheet detail hari.
- Kartu edukasi gizi, floating navbar, sheet profil dengan pengaturan arahan suplemen.
- Toast simpan, confetti, dan maskot saat checklist hari ini lengkap.
- 25 unit test dan 21 skenario uji manual.
