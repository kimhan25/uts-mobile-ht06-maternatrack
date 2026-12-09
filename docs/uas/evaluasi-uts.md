# Evaluasi Prototipe UTS (Tahap 1)

Baseline: tag `v1.0-uts` (commit `581cdbe`). Daftar ini menjadi dasar pengembangan UAS.

| No | Kekurangan prototipe UTS | Dampak | Penyelesaian di UAS |
|---|---|---|---|
| 1 | Data disimpan di memori (`mutableStateListOf`) | Semua catatan hilang saat aplikasi ditutup | Room Database: `MaternalNutritionRecordEntity`, `MaternalNutritionDao`, `MaternaTrackDatabase` |
| 2 | Hanya satu layar; form, riwayat, dan edukasi bertumpuk di Beranda | Layar sangat panjang, sulit fokus | Navigation Compose dengan 6 tujuan: Dashboard, Riwayat, Edukasi, Materi, Form, Detail |
| 3 | Catatan tidak bisa diubah | Salah input harus dibiarkan | Form ubah memuat data lama, validasi tidak menganggap catatan itu duplikat dirinya sendiri |
| 4 | Catatan tidak bisa dihapus | Catatan keliru menumpuk | Tombol Hapus di Detail dengan dialog konfirmasi, toast dengan tombol Urungkan |
| 5 | Detail hanya per hari (lembar bawah), tidak per catatan | Tidak ada tempat untuk aksi ubah/hapus satu catatan | Layar Detail Catatan sesuai id, berisi seluruh informasi |
| 6 | Belum ada pencarian/filter | Riwayat panjang sulit ditelusuri | Filter tanggal (navigasi minggu + ketuk batang grafik) dan filter status kelengkapan |
| 7 | Ringkasan hanya untuk hari ini | Tidak terlihat pola jangka panjang | Rekap seluruh database di Dashboard (jumlah catatan, komponen tercatat, persentase checklist, komponen paling sering terlewat) dan rekap mingguan di Riwayat |
| 8 | Tab Riwayat dan Edukasi di navbar redup | Navbar setengah berfungsi | Ketiga tab aktif; mengetuk tab yang sedang aktif menggulir ke atas |
| 9 | Edukasi hanya satu pesan | Materi terbatas | Layar Edukasi berisi 7 materi dengan filter kategori, materi unggulan menyesuaikan komponen yang paling sering terlewat |
| 10 | Pengaturan arahan suplemen hilang saat aplikasi ditutup | Bunda harus mengatur ulang | Disimpan di SharedPreferences |
| 11 | Tombol Reset menghapus isian tanpa konfirmasi | Isian bisa hilang tidak sengaja | Form memakai Batal; jika ada perubahan, muncul dialog "Buang perubahan?" (juga untuk tombol back sistem) |
| 12 | Ketukan ganda bisa memicu aksi dua kali | — | Navigasi hanya diproses saat layar asal sudah aktif penuh; tombol Simpan nonaktif selama menyimpan |
| 13 | Ikon status bar bisa tidak terlihat saat ponsel memakai tema gelap | Jam dan baterai tidak terbaca | Gaya status bar dipaksa terang (ikon gelap) karena latar aplikasi selalu putih |

## Yang dipertahankan dari UTS

- Model `CatatanMakan` dan logika `ringkasanHari`, `statusDari`, `waktuBerikutnya`, `pesanEdukasi` (seluruh unit test UTS tetap lulus).
- Aturan validasi tanggal, waktu makan, isi piring, dan porsi.
- Komponen visual: strip tanggal, kartu waktu makan, kartu isi piring dengan stepper, cincin persentase, toast, pop-up hari lengkap, navbar mengambang.
- Batas keselamatan: tidak menghitung kebutuhan energi, tidak menentukan dosis, tidak mendiagnosis.

## Perubahan tampilan

- Latar halaman putih; setiap kartu dipisahkan garis tipis (`MtColor.Line`) tanpa bayangan.
- Subteks instruksi di bawah judul dihapus agar layar lebih ringkas.
