# Test Case MaternaTrack (UAS)

Lingkungan uji: emulator Pixel (AVD MaternaPixel), Android 16 (API 36), build debug dan release. Tanggal perangkat: Kamis, 3 Desember 2026. Data uji memakai tombol **Isi data simulasi** di Profil Bunda (17 catatan, 7 hari terakhir).

## Pengujian minimum (sesuai ketentuan UAS)

| No | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|---|
| 1 | Aplikasi pertama dibuka | Pasang aplikasi, buka | Dashboard tampil tanpa crash | Dashboard tampil: nama, deskripsi, Piring hari ini 0%, tombol "Catat Sarapan", Rekap Catatan 0 catatan | Lulus | [01](screenshots/01-dashboard-kosong.png) |
| 2 | Database kosong | Buka tab Riwayat saat belum ada catatan | Empty state ditampilkan | Kartu "Belum ada catatan makan" dengan tombol "Catat makan pertama"; Rekap di Dashboard menulis "Rekap muncul setelah Bunda menyimpan catatan makan pertama." | Lulus | [02](screenshots/02-riwayat-kosong.png), [01](screenshots/01-dashboard-kosong.png) |
| 3 | Membuka daftar | Isi data simulasi, buka tab Riwayat | Daftar tampil | Kartu mingguan (grafik 7 batang) dan `LazyColumn` kartu per hari, terbaru di atas, tiap baris waktu makan bisa diketuk | Lulus | [10](screenshots/10-riwayat.png) |
| 4 | Membuka form tambah | Ketuk "Catat Sarapan" di Dashboard | Komponen form tampil | Layar Catat Makan: strip tanggal, waktu makan (Sarapan otomatis terpilih), 5 kelompok + suplemen, cerita, tombol Batal dan Simpan Catatan | Lulus | [03](screenshots/03-form-tambah.png) |
| 5 | Menyimpan input valid | Sarapan: Pokok 1, Hewani 1, Buah 1, centang Suplemen, Simpan | Data tersimpan | Kembali ke Dashboard, toast "Sarapan tercatat" 67%, Piring hari ini 4 dari 6, Rekap 1 catatan 4/6 | Lulus | [06](screenshots/06-toast-tersimpan.png) |
| 6 | Input wajib kosong | Di form tambah langsung tekan Simpan Catatan | Pesan kesalahan tampil | Layar menggulir ke Isi piring, muncul "Pilih minimal satu isi piring", field bergetar, data tidak tersimpan | Lulus | [04](screenshots/04-validasi-kosong.png) |
| 7 | Input angka berisi huruf | Tambah Makanan pokok, ganti porsi menjadi "a", Simpan | Data ditolak tanpa crash | Muncul "Porsi harus berupa angka" di bawah kartu Makanan pokok, aplikasi tetap berjalan | Lulus | [05](screenshots/05-porsi-huruf.png) |
| 8 | Nilai negatif/tidak wajar | Ketik porsi "-1", Simpan; lalu "0"; lalu "9"; tanggal di masa depan | Data ditolak sesuai konteks | "-1": "Porsi tidak boleh negatif"; "0" dan "9": "Porsi 1 sampai 5"; data tidak tersimpan. Tanggal setelah hari ini tidak bisa dipilih di kalender dan ditolak validasi (unit test `tanggalMasaDepanDitolak`) | Lulus | [23](screenshots/23-porsi-luar-batas.png) |
| 9 | Membuka detail | Riwayat → ketuk baris Siang, Minggu 29 Nov | Data yang benar tampil | Detail Catatan: Makan siang, Minggu 29 Nov, Pokok 1, Nabati 2, Sayur 1, Hewani/Buah "Tidak dicatat", Suplemen "Belum", kelengkapan hari itu 67% | Lulus | [14](screenshots/14-detail.png) |
| 10 | Membuka form ubah | Detail → Ubah Catatan | Data lama dimuat | Form "Ubah Catatan": tanggal 29 Nov terpilih dengan penanda "Mencatat untuk Minggu, 29 November", Siang terpilih, porsi Pokok 1, Nabati 2, Sayur 1 terisi | Lulus | [15](screenshots/15-form-ubah.png) |
| 11 | Menyimpan perubahan | Tambah Lauk hewani, Simpan Perubahan | Data diperbarui | Kembali ke Detail, toast "Makan siang diperbarui", Lauk hewani menjadi 1 porsi, muncul "Terakhir diubah …" | Lulus | [17](screenshots/17-toast-diperbarui.png) |
| 12 | Membatalkan hapus | Detail → Hapus → Batal | Data tidak terhapus | Dialog "Hapus catatan ini?" tertutup, Detail tetap tampil, data tetap ada | Lulus | [18](screenshots/18-dialog-hapus.png) |
| 13 | Mengonfirmasi hapus | Detail → Hapus → Hapus | Data terhapus | Kembali ke Riwayat, toast "Makan siang dihapus" dengan tombol Urungkan, kartu 29 Nov tinggal Malam (33%), rekap mingguan ikut turun (81% → 76%) | Lulus | [19](screenshots/19-toast-dihapus.png) |
| 14 | Pencarian/filter | Riwayat → chip Lengkap; lalu ketuk batang 29 Nov dan chip Semua | Data sesuai kriteria tampil | Chip Lengkap: hanya hari 100% (2 Des, 30 Nov, 28 Nov). Ketuk batang 29: hanya 29 Nov, penanda "Menampilkan Minggu, 29 November" dengan tautan Seminggu; kombinasi 29 Nov + Lengkap menampilkan "Tidak ada yang cocok" | Lulus | [11](screenshots/11-filter-lengkap.png), [12](screenshots/12-filter-tanggal.png) |
| 15 | Memeriksa dashboard | Bandingkan Rekap Catatan dengan data simulasi | Ringkasan sesuai database | 17 catatan; 34 dari 42 komponen (7 hari × 6); 34/42 = 81%; Lauk nabati belum tercatat di 3 dari 7 hari (3, 1 Des dan 27 Nov) | Lulus | [09](screenshots/09-dashboard-terisi.png) |
| 16 | Membuka ulang aplikasi | Tutup paksa (`am force-stop`) lalu buka lagi | Data tetap tersimpan | Dashboard kembali menampilkan 16 catatan dan rekap yang sama seperti sebelum ditutup | Lulus | — |

## Pengujian tambahan

| No | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|---|
| 17 | Urungkan hapus | Hapus catatan, ketuk Urungkan pada toast | Catatan kembali | Catatan kembali dengan id dan waktu dicatat yang sama | Lulus | — |
| 18 | Keluar dari form yang sudah diubah | Form ubah → tambah kelompok → tombol back | Ada konfirmasi | Dialog "Buang perubahan?"; Batal tetap di form, Buang kembali tanpa menyimpan. Tanpa perubahan, back langsung keluar | Lulus | [16](screenshots/16-buang-perubahan.png) |
| 19 | Waktu makan ganda saat ubah | Ubah catatan Siang menjadi Sarapan di tanggal yang sudah punya Sarapan | Ditolak | Kartu Sarapan terkunci, "Sarapan tanggal ini sudah dicatat"; catatan yang diubah tidak dianggap duplikat dirinya sendiri (unit test) | Lulus | — |
| 20 | Navigasi minggu | Riwayat → panah kiri/kanan | Rentang berganti sesuai data | Dengan data simulasi (7 hari terakhir) kedua panah tampil redup: panah kanan karena sudah minggu ini, panah kiri karena tidak ada catatan lebih lama. Perhitungan rentang dan label "n minggu lalu" diuji unit test (`akhirMingguMundur`, `labelMingguMundur`, `rentangBedaBulan`) | Lulus | [10](screenshots/10-riwayat.png) |
| 21 | Rincian hari | Riwayat → Lihat detail | Total porsi per hari | Lembar bawah: 67%, "Sedikit lagi lengkap", total porsi per kelompok, kartu per waktu makan yang bisa diketuk ke Detail | Lulus | [13](screenshots/13-rincian-hari.png) |
| 22 | Hapus semua | Profil → Hapus semua catatan → Hapus semua | Konfirmasi lalu kosong | Dialog menyebut jumlah catatan; setelah konfirmasi Dashboard dan Riwayat kembali ke empty state | Lulus | [08](screenshots/08-dialog-hapus-semua.png) |
| 23 | Edukasi | Tab Edukasi → materi unggulan → filter Suplemen | Materi tampil | Materi unggulan = Lauk nabati (komponen paling sering terlewat); filter Suplemen hanya menampilkan "Suplemen: ikuti arahan nakes" | Lulus | [20](screenshots/20-edukasi.png), [21](screenshots/21-materi.png), [22](screenshots/22-edukasi-filter.png) |
| 24 | Tanpa arahan suplemen | Profil → matikan switch, tutup paksa aplikasi, buka lagi | Suplemen tidak dihitung dan pengaturan tetap | Piring hari ini menjadi "3 dari 5 kelompok gizi terpenuhi" tanpa bubble Suplemen, tetap begitu setelah dibuka ulang | Lulus | [07](screenshots/07-profil.png), [24](screenshots/24-tanpa-suplemen.png) |
| 25 | Ketuk tab aktif | Gulir Dashboard ke bawah, gulir sedikit ke atas agar navbar muncul, ketuk Beranda | Kembali ke atas | Daftar menggulir ke puncak (nama dan deskripsi aplikasi terlihat lagi) | Lulus | — |
| 26 | Tanpa internet | Aktifkan mode pesawat, jalankan uji 8, 24, dan 25 | Berjalan normal | Semua berjalan normal; aplikasi tidak meminta izin `INTERNET` sama sekali | Lulus | — |
| 27 | Build release | `./gradlew assembleRelease`, pasang, jalankan alur 3, 9–11, 23 | Tidak crash setelah R8 | Berjalan normal, cold start 111 ms, APK 2,2 MB | Lulus | — |

## Pengujian otomatis

| Jenis | Lokasi | Jumlah | Hasil |
|---|---|---|---|
| Unit test (JVM) | `app/src/test/` — `RingkasanTest`, `ValidasiTest`, `EdukasiTest`, `RekapTest`, `TanggalTest`, `PemetaanTest` | 51 | Semua lulus |
| Instrumented test Room | `app/src/androidTest/.../data/MaternalNutritionDaoTest` — insert, read all, read by id, update, delete, filter rentang, Flow diperbarui, urutan repository | 7 | Semua lulus |
| Instrumented test UI | `app/src/androidTest/.../ui/AlurCrudTest` — tambah dengan validasi, daftar, detail, ubah, batal hapus, hapus | 1 | Lulus |

```bash
./gradlew testDebugUnitTest            # unit test
./gradlew connectedDebugAndroidTest    # instrumented test (emulator/HP terhubung; database aplikasi dikosongkan)
```

## Defect yang ditemukan dan diperbaiki selama pengujian

| No | Defect | Perbaikan |
|---|---|---|
| 1 | Label tombol "Catat Makan siang" (huruf kecil di tengah) | Nama khusus tombol `namaJudul`: "Catat Makan Siang" |
| 2 | Petak "Komponen tercatat" lebih tinggi dari petak di sebelahnya | Baris petak memakai `IntrinsicSize.Min` sehingga tingginya sama |
| 3 | Judul materi unggulan tiga baris membuat "Baca 2 menit" mepet ke tepi kartu | Tinggi kartu mengikuti isi (`heightIn`), dekorasi memakai `matchParentSize` |
| 4 | Toast hapus berbunyi "Untuk Minggu, 29 November" | Diubah menjadi "Catatan Minggu, 29 November" |
| 5 | Ilustrasi kalender dipakai ulang untuk hasil filter kosong | Diganti ilustrasi piring kosong |
| 6 | Konflik versi coroutines dan concurrent-futures saat menjalankan instrumented test | `kotlinx-coroutines-android` dideklarasikan eksplisit, versi androidx.test diselaraskan |
