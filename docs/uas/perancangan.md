# Perancangan UAS (Tahap 2)

Desain visual mengikuti file pen.dev [`docs/design/maternatrack.pen`](../design/maternatrack.pen): layar `Riwayat (UAS)` dan `Edukasi (UAS)` ([wireframe riwayat](../wireframe/uas-riwayat.png), [wireframe edukasi](../wireframe/uas-edukasi.png)). Layar Form dan Detail disusun dari komponen yang sama dengan Beranda UTS (kartu isi piring, strip tanggal, kartu waktu makan, cincin persentase).

## Struktur layar

| No | Layar | Rute | Komponen |
|---|---|---|---|
| 1 | Dashboard edukasi maternal | `Rute.Utama`, halaman 1 | Nama dan deskripsi aplikasi, sapaan dengan nama panggilan (jika HPL diisi: usia kehamilan, bilah 40 minggu, sisa hari menuju HPL), Piring hari ini beserta baris tiap waktu makan yang dicatat hari ini (ke Detail), tombol "Catat Makan", Rekap 7 Hari (cincin persentase checklist, jumlah komponen tercatat, grid komponen × tanggal, komponen paling sering terlewat, tautan "Lihat N catatan"), kartu Tahukah Bunda, tautan ke Edukasi |
| 2 | Daftar checklist harian | `Rute.Utama`, halaman 2 | Kartu mingguan (navigasi minggu, grafik batang, pesan mingguan), tombol kalender dan urutan Terbaru/Terlama, judul bagian "Catatan"/"Cerita" yang sekaligus tab mode, kontrol bersegmen filter status (`PilihanSegmen`, juga dipakai untuk kategori Edukasi) atau kolom cari cerita, penanda tanggal terpilih, `LazyColumn` seluruh catatan dengan judul bulan menempel (`stickyHeader`) yang bisa dibuka/ditutup, kartu hari berisi ilustrasi isi piring dan kutipan cerita tiap waktu makan atau kartu jurnal satu cerita dengan kata yang dicari ditandai, empty state, akses ke Detail |
| 3 | Form tambah/ubah | `Rute.Form(id)` | Tanggal, waktu makan, isi piring + porsi, suplemen, cerita; validasi dan pesan kesalahan; tombol Batal dan Simpan; memuat data lama saat ubah |
| 4 | Detail checklist | `Rute.Detail(id)` | Waktu makan, tanggal, 5 kelompok + porsi, status suplemen, cerita, kelengkapan hari itu, waktu dicatat/diubah; tombol Ubah dan Hapus (dialog konfirmasi) |
| 5 | Edukasi | `Rute.Utama`, halaman 3 | Materi unggulan, filter kategori, daftar materi |
| 6 | Materi | `Rute.Materi(id)` | Isi satu materi dan batas keselamatan |

Lembar bawah dan dialog (bukan rute): **Profil Bunda** (nama panggilan, HPL opsional dan usia kehamilan, arahan suplemen, info aplikasi) dan **Kalender** (`DialogKalender`: kalender ringkas buatan sendiri, berbahasa Indonesia, mulai Senin, titik berwarna pada tanggal yang punya catatan; dipakai Riwayat dan Profil). Form tidak memakai kalender karena seluruh tanggal yang boleh dicatat (7 hari terakhir) sudah tampil di strip tanggal.

## Alur navigasi

```mermaid
flowchart LR
    subgraph Tab[Rute.Utama: pager, geser atau navbar]
        B[Dashboard]
        R[Riwayat]
        E[Edukasi]
    end
    B -- Catat Makan --> F[Form tambah]
    B -- Lihat N catatan --> R
    B -- Paling sering terlewat --> M[Materi]
    B -- Lihat materi --> E
    R -- ketuk waktu makan --> D[Detail]
    R -- chip Tanggal --> K((Kalender))
    K -- ketuk tanggal --> R
    R -- empty state --> F
    D -- Ubah Catatan --> FU[Form ubah]
    D -- Hapus + konfirmasi --> R
    F -- Simpan --> B
    FU -- Simpan --> D
    E --> M
    B & R & E -- ikon profil --> P((Profil Bunda))
```

- NavHost punya empat tujuan: `Utama`, `Form(id)`, `Detail(id)`, dan `Materi(id)`. `Utama` berisi `HorizontalPager` tiga halaman (Dashboard, Riwayat, Edukasi) sehingga tab bisa digeser ke samping seperti aplikasi ponsel pada umumnya. Posisi gulir dan filter tiap halaman tetap saat berpindah, dan tombol back dari Riwayat atau Edukasi kembali ke Dashboard dulu.
- Form, Detail, dan Materi masuk dengan animasi geser; navbar disembunyikan di layar-layar ini.
- Kapsul penanda tab membaca posisi pager (termasuk pecahan saat digeser), jadi ikut bergerak bersama jari dan sedikit memanjang di antara dua tab; warna ikon berpindah bertahap. Navbar bersembunyi saat menggulir ke bawah dan selalu tampil di puncak dan akhir daftar.
- Susunan daftar Riwayat (filter status, filter cerita, urutan, kelompok bulan) dihitung oleh fungsi murni `susunRiwayat` di `logic/SusunRiwayat.kt` sehingga bisa diuji tanpa emulator.
- Hasil simpan dikirim kembali ke `MaternaTrackApp` untuk menampilkan toast atau pop-up hari lengkap; hapus dijalankan oleh `AppViewModel` supaya tidak ikut batal saat layar Detail ditutup.

## Rancangan database

Database `maternatrack.db`, versi 1, skema diekspor ke [`app/schemas`](../../app/schemas).

**Tabel `maternal_nutrition_record`** (Entity `MaternalNutritionRecordEntity`)

| Kolom | Tipe SQLite | Tipe Kotlin | Keterangan | Elemen data studi kasus |
|---|---|---|---|---|
| `id` | INTEGER PK AUTOINCREMENT | `Long` | Primary key | ID |
| `tanggal` | INTEGER (epoch day), indeks | `LocalDate` | Tanggal makan | Tanggal |
| `waktu_makan` | TEXT | `WaktuMakan` | SARAPAN, SIANG, MALAM, CAMILAN | — |
| `porsi_pokok` | INTEGER | `Int` | 0 = tidak dimakan, 1–5 porsi | Kelompok makanan |
| `porsi_sayur` | INTEGER | `Int` | 0–5 | Sayur dan buah |
| `porsi_buah` | INTEGER | `Int` | 0–5 | Sayur dan buah |
| `porsi_hewani` | INTEGER | `Int` | 0–5 | Sumber protein |
| `porsi_nabati` | INTEGER | `Int` | 0–5 | Sumber protein |
| `minum_suplemen` | INTEGER (0/1) | `Boolean` | Suplemen dari nakes sudah diminum | Status suplemen sesuai arahan tenaga kesehatan |
| `catatan` | TEXT | `String` | Cerita Bunda, maks. 100 karakter | Catatan |
| `dibuat_pada` | INTEGER | `Long` | Milidetik epoch | — |
| `diubah_pada` | INTEGER | `Long` | Milidetik epoch | — |

`TypeConverter`: `LocalDate` ↔ epoch day (agar `BETWEEN` dan `ORDER BY` bekerja), `WaktuMakan` ↔ nama enum.

**DAO `MaternalNutritionDao`**

| Fungsi | Operasi | Dipakai untuk |
|---|---|---|
| `insert` | Create | Simpan catatan baru, urungkan hapus |
| `observeAll(): Flow` | Read all | Dashboard, Edukasi, penanda form |
| `getById`, `observeById(): Flow` | Read by ID | Form ubah, Detail |
| `getByTanggal` | Read | Validasi waktu makan ganda, persentase setelah simpan |
| `observeByRentang(awal, akhir): Flow` | Read (filter tanggal) | Grafik minggu dan filter satu tanggal di Riwayat |
| `observeTanggalPertama` | Read | Batas navigasi minggu dan batas awal kalender Riwayat |
| `observeCount` | Read | Instrumented test (jumlah baris) |
| `update` | Update | Form ubah |
| `delete` | Delete | Hapus di Detail |
| `deleteAll` | Delete | Instrumented test (mulai dari tabel kosong) |

**Data simulasi (seed).** `MaternaTrackDatabase.buat()` memasang `RoomDatabase.Callback`. Di `onCreate`, yang hanya berjalan sekali saat file database dibuat, callback memasukkan sekitar 270 baris dari `dataSimulasi()` (90 hari terakhir, menu sehari-hari dengan benih acak tetap) di dalam transaksi pembuatan tabel. Database yang sudah berisi data pengguna tidak pernah disentuh. Seed bisa dimatikan lewat properti Gradle `-PisiDataSimulasi=false` (`BuildConfig.ISI_DATA_SIMULASI`).

Pengaturan Profil (arahan suplemen, nama panggilan, HPL) hanya beberapa nilai tunggal, jadi disimpan di SharedPreferences (`PengaturanRepository`), bukan tabel. Usia kehamilan dihitung dari HPL oleh `logic/Kehamilan.kt` (280 hari, trimester 1 sampai minggu ke-13, trimester 2 minggu ke-14 sampai 27, trimester 3 mulai minggu ke-28).

## Arsitektur

```
UI (Compose)  ──►  ViewModel (StateFlow / state Compose)  ──►  Repository  ──►  DAO  ──►  Room
                         │
                         └─► logic/ (Kotlin murni: ringkasan, rekap, validasi, filter)
```

- `MaternaTrackApplication` membuat `AppContainer` sekali (database dan repository).
- `PenyediaViewModel.Factory` membuat ViewModel tiap layar; argumen rute dibaca lewat `SavedStateHandle.toRoute()`.
- Daftar dan ringkasan memakai `Flow` dari Room, sehingga otomatis diperbarui setelah tambah, ubah, atau hapus.
- Logika perhitungan tetap fungsi Kotlin murni di `logic/` agar mudah diuji dan dijelaskan.
