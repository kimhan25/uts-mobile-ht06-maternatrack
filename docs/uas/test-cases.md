# Test Case MaternaTrack (UAS)

Lingkungan uji: emulator Pixel (AVD MaternaPixel), Android 16 (API 36), build debug dan release. Tanggal perangkat: Kamis, 3 Desember 2026.

Data uji:

- **Database kosong** (uji 1, 2, 4–8): `./gradlew installDebug -PisiDataSimulasi=false` pada perangkat tanpa aplikasi terpasang.
- **Data simulasi** (uji lainnya): pemasangan biasa. Saat database dibuat, aplikasi mengisi 270 catatan dari 90 hari terakhir (83 hari bercatatan). Minggu 27 Nov – 3 Des berisi 23 catatan, dan hari ini baru berisi sarapan.

## Pengujian minimum (sesuai ketentuan UAS)

| No | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|---|
| 1 | Aplikasi pertama dibuka | Pasang aplikasi, buka | Dashboard tampil tanpa crash | Dashboard tampil: nama dan deskripsi aplikasi, Piring hari ini 0%, tombol "Catat Makan", Rekap 7 Hari "Belum ada catatan" | Lulus | [01](screenshots/01-dashboard-kosong.png) |
| 2 | Database kosong | Buka tab Riwayat saat belum ada catatan | Empty state ditampilkan | Kartu "Belum ada catatan makan" dengan tombol "Catat makan pertama"; Rekap di Dashboard menulis "Rekap kelengkapan 7 hari muncul setelah Bunda mencatat makan." | Lulus | [02](screenshots/02-riwayat-kosong.png), [01](screenshots/01-dashboard-kosong.png) |
| 3 | Membuka daftar | Pasang dengan data simulasi, Dashboard → "Lihat 23 catatan" | Daftar tampil | Riwayat: grafik minggu "27 Nov – 3 Des 2026", lalu seluruh catatan per bulan dalam mode Per hari. Bulan pertama "Desember 2026, 8 catatan" terbuka; November, Oktober, September tampil sebagai judul bulan yang terlipat beserta jumlah catatannya | Lulus | [10](screenshots/10-riwayat.png), [27](screenshots/27-riwayat-per-bulan.png) |
| 4 | Membuka form tambah | Ketuk "Catat Makan" di Dashboard | Komponen form tampil | Layar Catat Makan: strip tanggal 7 hari dan tombol bulan (kalender), waktu makan (Sarapan otomatis terpilih karena belum dicatat, tetap bisa diganti), 5 kelompok + suplemen, cerita, tombol Batal dan Simpan Catatan | Lulus | [03](screenshots/03-form-tambah.png) |
| 5 | Menyimpan input valid | Sarapan: Pokok 1, Hewani 1, Buah 1, centang Suplemen, Simpan | Data tersimpan | Kembali ke Dashboard, toast "Sarapan tercatat, Untuk hari ini" 67%, Piring hari ini 4 dari 6 dengan baris Sarapan berisi 4 ilustrasi, Rekap 7 Hari "Lihat 1 catatan", 4 dari 6 komponen, 67% | Lulus | [06](screenshots/06-toast-tersimpan.png) |
| 6 | Input wajib kosong | Di form tambah langsung tekan Simpan Catatan | Pesan kesalahan tampil | Layar menggulir ke Isi piring, muncul "Pilih minimal satu isi piring", field bergetar, data tidak tersimpan | Lulus | [04](screenshots/04-validasi-kosong.png) |
| 7 | Input angka berisi huruf | Tambah Makanan pokok, ganti porsi menjadi "a", Simpan | Data ditolak tanpa crash | Muncul "Porsi harus berupa angka" di bawah kartu Makanan pokok, aplikasi tetap berjalan | Lulus | [05](screenshots/05-porsi-huruf.png) |
| 8 | Nilai negatif/tidak wajar | Ketik porsi "-1", Simpan; lalu "0"; lalu "9"; tanggal di masa depan | Data ditolak sesuai konteks | "-1": "Porsi tidak boleh negatif"; "0" dan "9": "Porsi 1 sampai 5"; jumlah catatan tidak bertambah. Tanggal setelah hari ini tidak bisa dipilih di kalender dan ditolak validasi (unit test `tanggalMasaDepanDitolak`) | Lulus | [23](screenshots/23-porsi-luar-batas.png) |
| 9 | Membuka detail | Riwayat → ketuk batang 29 → ketuk waktu makan Siang | Data yang benar tampil | Detail Catatan: Makan siang, Minggu 29 Nov, Pokok 1, Hewani 1, Sayur 1, Nabati dan Buah "Tidak dicatat", Suplemen "Belum", cerita "Sup ayam jagung", Piring hari itu 83% (5 dari 6) | Lulus | [12](screenshots/12-filter-tanggal.png), [14](screenshots/14-detail.png) |
| 10 | Membuka form ubah | Detail → Ubah Catatan | Data lama dimuat | Form "Ubah Catatan": tanggal 29 terpilih dengan penanda "Mencatat untuk Minggu, 29 November", Siang terpilih, 3 kelompok dipilih dengan porsi masing-masing 1, cerita terisi | Lulus | [15](screenshots/15-form-ubah.png) |
| 11 | Menyimpan perubahan | Tambah Buah, Simpan Perubahan | Data diperbarui | Kembali ke Detail, toast "Makan siang diperbarui, Untuk Minggu, 29 November" 100%, Buah menjadi 1 porsi, Piring hari itu 100% (6 dari 6) | Lulus | [17](screenshots/17-toast-diperbarui.png) |
| 12 | Membatalkan hapus | Detail → Hapus → Batal | Data tidak terhapus | Dialog "Hapus catatan ini?" tertutup, Detail tetap tampil, data tetap ada | Lulus | [18](screenshots/18-dialog-hapus.png) |
| 13 | Mengonfirmasi hapus | Detail → Hapus → Hapus | Data terhapus | Kembali ke Riwayat, toast "Makan siang dihapus, Catatan Minggu, 29 November" dengan tombol Urungkan; kartu 29 Nov tinggal Sarapan, Malam, dan Camilan, "5 dari 6 kelompok gizi" (83%), judul bulan "November 2026, 3 catatan" | Lulus | [19](screenshots/19-toast-dihapus.png) |
| 14 | Pencarian/filter | Riwayat → chip Lengkap; lalu chip Semua dan ketuk batang 29 | Data sesuai kriteria tampil | Chip Lengkap: hanya hari 100% di seluruh riwayat dan semua bulan langsung terbuka (Desember: 2 Des, 4 catatan; November: 23 catatan). Ketuk batang 29: penanda "Minggu, 29 November 2026" muncul di bawah baris chip, hanya 29 Nov tampil, "November 2026, 4 catatan"; tombol × pada penanda kembali ke semua tanggal | Lulus | [11](screenshots/11-filter-lengkap.png), [12](screenshots/12-filter-tanggal.png) |
| 15 | Memeriksa dashboard | Bandingkan Rekap 7 Hari dengan Riwayat minggu yang sama | Ringkasan sesuai database | Rekap: 83%, 35 dari 42 komponen (7 hari × 6), "Lihat 23 catatan"; sama dengan jumlah di Riwayat dan jumlah komponen tiap batang (5+5+5+6+5+6+3). Grid menunjukkan Lauk nabati belum tercatat pada 27, 28 Nov dan 3 Des, sesuai "Paling sering terlewat: Lauk nabati, 3 dari 7 hari" | Lulus | [25](screenshots/25-rekap-7-hari.png) |
| 16 | Membuka ulang aplikasi | Tutup paksa (`am force-stop`) lalu buka lagi | Data tetap tersimpan | Dashboard kembali menampilkan jumlah catatan, grid, dan pengaturan yang sama seperti sebelum ditutup | Lulus | [24](screenshots/24-tanpa-suplemen.png) |

## Pengujian tambahan

| No | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual | Status | Bukti |
|---|---|---|---|---|---|---|
| 17 | Urungkan hapus | Hapus catatan, ketuk Urungkan pada toast (dalam 6 detik) | Catatan kembali | Jumlah catatan turun lalu kembali (19 → 18 → 19) dengan id dan waktu dicatat yang sama | Lulus | — |
| 18 | Keluar dari form yang sudah diubah | Form ubah → tambah kelompok → tombol back | Ada konfirmasi | Dialog "Buang perubahan?"; Batal tetap di form, Buang kembali tanpa menyimpan. Tanpa perubahan, back langsung keluar | Lulus | [16](screenshots/16-buang-perubahan.png) |
| 19 | Waktu makan ganda saat ubah | Ubah catatan Siang menjadi Sarapan di tanggal yang sudah punya Sarapan | Ditolak | Kartu Sarapan terkunci, "Sarapan tanggal ini sudah dicatat"; catatan yang diubah tidak dianggap duplikat dirinya sendiri (unit test) | Lulus | — |
| 20 | Riwayat panjang dan navigasi minggu | Gulir Riwayat ke bawah; ketuk judul November; panah grafik | Riwayat tetap ringkas dan bisa ditelusuri | Hanya Desember terbuka sehingga daftar pendek; bulan lain berupa judul terlipat ("November 2026, 89 catatan", "Oktober 2026, 91 catatan", "September 2026, 82 catatan"). Mengetuk judul membuka/menutup isinya dengan panah berputar. Panah grafik membuka minggu sebelumnya/berikutnya | Lulus | [27](screenshots/27-riwayat-per-bulan.png) |
| 21 | Isi catatan terbaca di daftar | Riwayat → gulir kartu hari | Isi catatan terlihat tanpa membuka Detail | Kartu Rabu, 2 Des: "6 dari 6 kelompok gizi", Hebat!; tiap waktu makan menampilkan ilustrasi isi piringnya (angka kecil bila porsi lebih dari 1) dan cerita dalam kotak kutipan lilac, misalnya Sarapan "Roti isi tempe dan selada"; garis pemisah membentang penuh dari tepi ke tepi kartu | Lulus | [13](screenshots/13-isi-catatan.png) |
| 22 | Pilih tanggal dari kalender | Riwayat → tombol kalender di samping urutan → bulan sebelumnya dua kali → ketuk 14 | Riwayat lompat ke tanggal itu | Kalender ringkas berbahasa Indonesia (Sen–Min), titik berwarna pada tanggal yang punya catatan. Mengetuk 14 langsung menutup kalender: grafik "9 – 15 Okt 2026, 7 minggu lalu" dengan batang 14 terpilih, penanda "Rabu, 14 Oktober 2026", "Oktober 2026, 4 catatan" | Lulus | [08](screenshots/08-kalender.png), [26](screenshots/26-pilih-tanggal-kalender.png) |
| 23 | Edukasi | Tab Edukasi → materi unggulan → filter Suplemen | Materi tampil | "Pilihan minggu ini" = "Tahu, tempe, dan kacang di piring Bunda" (Lauk nabati, sama dengan Rekap 7 Hari); filter Suplemen hanya menampilkan "Suplemen: ikuti arahan nakes" | Lulus | [20](screenshots/20-edukasi.png), [21](screenshots/21-materi.png), [22](screenshots/22-edukasi-filter.png) |
| 24 | Tanpa arahan suplemen | Profil → matikan switch, tutup paksa aplikasi, buka lagi | Suplemen tidak dihitung dan pengaturan tetap | Piring hari ini "3 dari 5 kelompok gizi terpenuhi" (60%) tanpa bubble Suplemen (setelah uji 13 sehingga 22 catatan); Rekap "29 dari 35 komponen" dan grid tanpa baris Suplemen; tetap begitu setelah dibuka ulang | Lulus | [07](screenshots/07-profil.png), [24](screenshots/24-tanpa-suplemen.png) |
| 25 | Ketuk tab aktif | Gulir Dashboard ke bawah, gulir sedikit ke atas agar navbar muncul, ketuk Beranda | Kembali ke atas | Daftar menggulir ke puncak (nama dan deskripsi aplikasi terlihat lagi) | Lulus | — |
| 26 | Tanpa internet | Aktifkan mode pesawat (build release), lalu hapus + Urungkan, buka kalender, tambah catatan Makan Siang | Berjalan normal | Semua berjalan normal: jumlah catatan 23 → 22 → 23, kalender terbuka, rekap naik menjadi 36 dari 42 komponen; aplikasi tidak meminta izin `INTERNET` sama sekali (dicek dengan `aapt2 dump permissions`) | Lulus | — |
| 27 | Build release | `./gradlew assembleRelease`, hapus aplikasi lama, pasang, jalankan alur 3, 9–11, 22, 23, 30, 32–35 | Tidak crash setelah R8 | Berjalan normal dengan data simulasi; APK 2,1 MB. Cold start diukur bergantian dengan build iterasi sebelumnya di emulator yang sama: saat emulator lengang keduanya sekitar 120–170 ms, saat emulator sibuk keduanya naik ke sekitar 400–750 ms; tidak ada perbedaan yang konsisten antara kedua build | Lulus | — |
| 28 | Seed data simulasi | Pasang aplikasi baru; lalu hapus satu catatan, tutup paksa, buka lagi | Data simulasi hanya diisi sekali | Dashboard langsung berisi data. Setelah dibuka ulang jumlah catatan tetap berkurang satu (seed tidak diulang dan data pengguna tidak ditimpa); juga diuji otomatis di `DataSimulasiDatabaseTest` | Lulus | [09](screenshots/09-dashboard-terisi.png) |
| 29 | Animasi navbar | Ketuk tab Edukasi dari Beranda, lalu ketuk Beranda | Penanda bergeser halus | Halaman bergeser bersama kapsul putih yang melewati tab Riwayat; kapsul sedikit memanjang di antara tab, warna ikon berpindah bertahap, tanpa lompatan dan tanpa riak abu-abu | Lulus | — |
| 30 | Geser antar tab | Di Beranda geser layar ke kiri, lalu ke kiri lagi; tombol back | Pindah tab dengan gestur | Beranda → Riwayat → Edukasi; kapsul navbar mengikuti jari di tengah geseran; posisi gulir tiap tab tetap; back dari Edukasi kembali ke Beranda | Lulus | [28](screenshots/28-geser-tab.png) |
| 31 | Profil Bunda | Ketuk ikon profil → isi nama "Rina" → ketuk baris HPL (opsional) → ketuk 22 April 2027; tutup paksa aplikasi, buka lagi | Profil tersimpan dan dipakai | Avatar ilustrasi Bunda utuh di ubin kuning. Tanpa HPL baris hanya menulis "Opsional". Setelah diisi: "Halo, Rina!", "Minggu ke-20, trimester 2", bilah 40 minggu dengan trimester aktif ditandai; Beranda menyapa "Halo, Rina!" (lihat uji 36); semua tetap setelah dibuka ulang. Perhitungan minggu dan trimester diuji di `KehamilanTest` | Lulus | [07](screenshots/07-profil.png) |
| 32 | Urutan daftar | Riwayat → tombol "Terbaru" | Urutan terbalik | Tombol menjadi "Terlama"; daftar dimulai dari "September 2026" dengan Sabtu, 5 Sep di atas; dalam satu hari tetap Sarapan, Siang, Malam, Camilan (unit test `SusunRiwayatTest`) | Lulus | [29](screenshots/29-urutan-terlama.png) |
| 33 | Semua cerita sekaligus | Riwayat → chip "Cerita" | Jurnal semua cerita | Chip Cerita menjadi pink muda dan kolom cari putih muncul di bawah baris chip; ketuk chip status mana pun kembali ke mode Per hari. Tiap cerita menjadi satu kartu: waktu makan, tanggal, cerita utuh dalam kotak kutipan, ilustrasi isi piring; "Desember 2026, 7 cerita", bulan lain terlipat; ketuk kartu membuka Detail (unit test `ceritaHanyaBerisiCatatanBerceritaDariYangTerbaru`) | Lulus | [30](screenshots/30-cerita.png) |
| 34 | Cari cerita | Mode Cerita → ketik "tempe", tutup keyboard; lalu "tempexx" | Hanya cerita yang memuat kata itu | "tempe": Desember 2 cerita, November 4 cerita, semua bulan terbuka, kata "tempe" ditandai stabilo kuning; setelah keyboard ditutup bingkai kolom kembali abu-abu dan navbar muncul lagi. "tempexx": "Tidak ada cerita yang memuat “tempexx”." Tombol × mengosongkan pencarian (unit test `pencarianCeritaTidakMembedakanHurufBesarDanMengabaikanSpasi`, `tandaiKataMenandaiSemuaKemunculan`) | Lulus | [31](screenshots/31-cari-cerita.png) |
| 35 | Catatan hari ini di Dashboard | Dashboard berdata simulasi → ketuk baris Sarapan di kartu Piring hari ini | Catatan hari ini terlihat tanpa membuka Riwayat | Kartu Piring hari ini memuat baris Sarapan dengan ilustrasi isi piring dan cerita "Roti gandum, telur rebus, dan pisang" dengan garis pemisah penuh; ketuk membuka Detail catatan itu. Diuji juga di `AlurCrudTest` | Lulus | [09](screenshots/09-dashboard-terisi.png) |
| 36 | HPL berpengaruh di Beranda | Profil → HPL 22 April 2027 → Selesai; lalu hapus HPL | Usia kehamilan terlihat tanpa membuka Profil | Kartu sapaan: "Halo, Rina!", "Minggu ke-20, trimester 2", bilah 40 minggu (celah di batas trimester), "140 hari menuju HPL"; tanpa HPL kembali ke kalimat ajakan isi piring. Hitungan diuji di `KehamilanTest` (`sisaHariMenujuHplUntukSapaanBeranda`) | Lulus | [32](screenshots/32-hpl-beranda.png) |

## Pengujian otomatis

| Jenis | Lokasi | Jumlah | Hasil |
|---|---|---|---|
| Unit test (JVM) | `app/src/test/` — `RingkasanTest`, `ValidasiTest`, `EdukasiTest`, `RekapTest`, `TanggalTest`, `PemetaanTest`, `KehamilanTest`, `SusunRiwayatTest` | 66 | Semua lulus |
| Instrumented test Room | `app/src/androidTest/.../data/MaternalNutritionDaoTest` — insert, read all, read by id, update, delete, filter rentang, Flow diperbarui, urutan repository | 7 | Semua lulus |
| Instrumented test seed | `app/src/androidTest/.../data/DataSimulasiDatabaseTest` — database baru berisi data simulasi, seed tidak diulang saat dibuka lagi, tanpa seed database kosong | 3 | Semua lulus |
| Instrumented test UI | `app/src/androidTest/.../ui/AlurCrudTest` — tambah dengan validasi, catatan hari ini di Dashboard, daftar dan jumlah catatan, detail, ubah, batal hapus, hapus | 1 | Lulus |

```bash
./gradlew testDebugUnitTest            # unit test
./gradlew connectedDebugAndroidTest    # instrumented test (emulator/HP terhubung; database aplikasi dikosongkan)
```

## Defect yang ditemukan dan diperbaiki selama pengujian

| No | Defect | Perbaikan |
|---|---|---|
| 1 | Label tombol "Catat Makan siang" (huruf kecil di tengah) | Nama khusus tombol `namaJudul`: "Catat Makan Siang" |
| 2 | Petak statistik rekap tidak sama tinggi dan sulit dibaca sebagai ringkasan | Petak angka diganti cincin persentase dan grid komponen × tanggal |
| 3 | Judul materi unggulan tiga baris membuat "Baca 2 menit" mepet ke tepi kartu | Tinggi kartu mengikuti isi (`heightIn`), dekorasi memakai `matchParentSize` |
| 4 | Toast hapus berbunyi "Untuk Minggu, 29 November" | Diubah menjadi "Catatan Minggu, 29 November" |
| 5 | Ilustrasi kalender dipakai ulang untuk hasil filter kosong | Diganti ilustrasi piring kosong |
| 6 | Konflik versi coroutines dan concurrent-futures saat menjalankan instrumented test | `kotlinx-coroutines-android` dideklarasikan eksplisit, versi androidx.test diselaraskan |
| 7 | Materi "Pilihan minggu ini" (seluruh data) berbeda dengan "Paling sering terlewat" di Dashboard (7 hari) | Edukasi memakai `rekapCatatan` 7 hari yang sama dengan Dashboard |
| 8 | Pesan mingguan tetap menulis "minggu ini" saat membuka minggu lalu | Kalimat diganti "tercatat di X dari Y hari" |
| 9 | Setelah "Lihat minggu sebelumnya" daftar naik ke atas tetapi navbar tetap tersembunyi | Navbar selalu tampil saat daftar berada di puncak |
| 10 | Kalender di form mengikuti bahasa perangkat, sedangkan kalender Riwayat berbahasa Indonesia | Satu komponen `DialogKalender` dengan locale `id-ID` untuk keduanya |
| 11 | Label "Suplemen" di grid rekap terpotong menjadi dua baris | Kolom label diperlebar dan dibatasi satu baris |
| 12 | Rekap kosong menampilkan cincin 0% yang terbaca seperti "tercatat tetapi kosong" | Diganti kalimat "Belum ada catatan" |
| 13 | Toast hapus hilang setelah 4,5 detik sehingga Urungkan mudah terlewat | Durasi menjadi 6 detik |
| 14 | Cache KSP rusak setelah file dipindahkan sehingga build gagal ("Number of loaded files in snapshots differs") | `./gradlew clean` lalu build ulang; bukan kesalahan kode |
| 15 | Tombol "Catat Sarapan/Makan Siang" terkesan hanya untuk satu waktu makan hari ini | Label menjadi "Catat Makan"; form tetap memilih waktu makan berikutnya tetapi tanggal dan waktu bisa diganti |
| 16 | Catatan sulit ditemukan: Riwayat hanya menampilkan satu minggu dan isi catatan baru terlihat setelah dibuka satu per satu | Riwayat menampilkan seluruh catatan per bulan dan isi tiap waktu makan langsung di kartu; lembar rincian hari dihapus; kalender lewat tombol "Pilih tanggal" |
| 17 | Ruang putih berlebih di akhir daftar saat navbar tersembunyi | Padding bawah disesuaikan tinggi navbar dan navbar tampil lagi di akhir daftar |
| 18 | Test UI mengetuk baris yang tepat berada di bawah navbar mengambang | Test memakai aksi klik semantics (`SemanticsActions.OnClick`); bukan bug aplikasi |
| 19 | Cold start naik sekitar 2 kali lipat karena pager ikut menyusun halaman Riwayat (seluruh catatan) saat aplikasi dibuka | Pager hanya menyusun halaman yang tampil; halaman tetangga disusun saat mulai digeser |
| 20 | Kartu usia kehamilan yang kosong terlihat besar dan terkesan wajib | HPL menjadi baris opsional di kartu Data Bunda; bilah trimester hanya muncul setelah HPL diisi |
| 21 | Ikon profil di navbar memakai lingkaran putih dan lebih kecil dari ikon tab | Ikon profil polos seukuran ikon tab |
| 22 | Tombol bulan dan kalender di form tidak berguna karena hanya 7 hari terakhir yang boleh dicatat | Dihapus; label bulan tetap tampil di atas strip tanggal |
| 23 | Kalender Material bawaan menyisakan ruang putih besar di antara judul dan tanggal | Kalender ringkas buatan sendiri dengan tinggi tetap 6 baris, titik penanda catatan, dan sekali ketuk untuk memilih |
| 24 | Test UI gagal bila pengaturan "tanpa suplemen" dari uji manual masih tersimpan | Test mengembalikan pengaturan ke default di `@Before` |
| 25 | Daftar Riwayat sangat panjang tanpa cara menyusunnya | Tombol urutan Terbaru/Terlama dan bulan yang bisa dilipat (bawaan hanya bulan pertama terbuka) |
| 26 | Cerita tampil sebagai teks abu biasa dan sulit dikumpulkan | Cerita dalam kotak kutipan (sama dengan Detail) dan chip "Ada cerita" untuk melihat semua cerita sekaligus |
| 27 | Chip "Pokok 1, Hewani 1" membuat baris waktu makan penuh dan tidak rapi | Kembali ke ilustrasi isi piring dengan angka kecil bila porsi lebih dari 1; nama dan porsi lengkap ada di Detail |
| 28 | Garis pemisah di kartu Riwayat dan Detail berhenti sebelum tepi kartu, berbeda dengan kartu Profil | Semua garis di dalam kartu membentang penuh dari tepi ke tepi |
| 29 | Baris chip filter yang bisa digeser ke samping berebut gestur dengan geser antar tab | Chip disusun dalam baris tetap yang tidak bisa digeser |
| 30 | Chip "Ada cerita" hanya menyembunyikan baris tanpa cerita; cerita tetap tersebar di kartu hari dan tidak bisa dicari | Mode Cerita: jurnal satu kartu per cerita dengan pencarian dan stabilo pada kata yang dicari |
| 31 | Catatan hari ini hanya bisa dilihat dengan membuka Riwayat | Kartu Piring hari ini di Dashboard memuat baris tiap waktu makan hari ini, sama dengan kartu hari di Riwayat |
| 32 | Lima chip filter dalam dua baris terlalu ramai dan chip tanggal melebar saat terpilih | Kalender menjadi tombol ikon di samping tombol urutan; tanggal terpilih tampil sebagai penanda selebar layar dengan tombol × |
| 33 | Setelah mencari, keyboard ditutup tetapi navbar tetap tersembunyi dan bingkai kolom cari tetap pink | Navbar dimunculkan lagi dan fokus kolom cari dilepas saat keyboard tertutup |
| 34 | Test UI menemukan dua baris "Sarapan" (Dashboard dan Riwayat di pager) | Test memilih baris di Riwayat dan menambah pemeriksaan baris di Dashboard; bukan bug aplikasi |
| 35 | Pemilih Per hari/Cerita berbingkai dengan indikator menjorok 4 dp tidak sejajar dengan chip di bawahnya | Lihat defect 42 |
| 36 | Baris chip kategori Edukasi berhenti sebelum tepi kanan kartu unggulan | Baris chip selebar kartu (defect 42) |
| 37 | Gaya tag berlatar (Pilihan minggu ini, kategori materi, Yuk lengkapi/Hebat!/Sedikit lagi, "0 kelompok dipilih", "6 dari 6 terpenuhi") membuat tampilan ramai | Diganti teks berwarna tanpa latar; tag status di kartu hari dan Detail dihapus karena cincin persentase sudah menunjukkan kelengkapan |
| 38 | Avatar Profil hanya menampilkan potongan wajah | Ilustrasi Bunda utuh di ubin kuning, sama dengan ubin ilustrasi lain |
| 39 | HPL hanya tampil di Profil sehingga terkesan tidak berfungsi | Sapaan Beranda menampilkan usia kehamilan, bilah 40 minggu, dan sisa hari menuju HPL |
| 40 | Ilustrasi tahu tempe di kartu unggulan Edukasi terpotong tepi kartu | Ilustrasi kelompok makanan digeser masuk sehingga utuh |
| 41 | Tab bergaris di atas tiga chip pil (pink pekat, garis tebal) terasa berat: dua lapis kontrol bertumpuk | Mode dipilih lewat judul bagian "Catatan"/"Cerita"; filter status dan kategori Edukasi menjadi satu kontrol bersegmen ringan (lintasan lilac, penanda putih); kolom cari dan penanda tanggal memakai kapsul lilac setinggi 44 dp yang sama |
| 42 | Judul-tab "Catatan/Cerita" tidak terlihat bisa diketuk dan kontrol bersegmen berlatar lilac terasa berat | Mode dan filter digabung dalam satu baris chip ringan (putih bergaris 1 dp, terpilih pink muda): Semua, Lengkap, Belum lengkap, Cerita. Lebar chip = lebar label + sisa ruang dibagi rata sehingga baris tepat dari tepi ke tepi; dipakai juga untuk kategori Edukasi |
| 43 | Kolom cari, kolom nama, dan penanda tanggal berlatar lilac terlihat seperti blok | Semua kolom isian putih bergaris tipis; garis pink hanya saat sedang diketik |
| 44 | Jarak antarkartu materi Edukasi 24 dp terlalu renggang | Kartu daftar (Edukasi dan Riwayat) berjarak 12 dp; antarbagian tetap 24 dp |
| 45 | Garis pemisah sebelum "Tentang MaternaTrack" di Profil tidak berguna | Dihapus; pemisahan cukup dengan jarak |
| 46 | Form Catat Makan berupa kartu besar berisi kartu-kartu pilihan (kartu di dalam kartu) | Bingkai luar dilepas, tiap bagian langsung di latar putih dengan judul bagian yang sama dengan Profil; garis tepi tombol dan pilihan yang belum dipilih diseragamkan 1 dp |
| 47 | Kolom nama dan cerita tetap bergaris pink setelah keyboard ditutup | Fokus dilepas saat keyboard tertutup, sama dengan kolom cari |
