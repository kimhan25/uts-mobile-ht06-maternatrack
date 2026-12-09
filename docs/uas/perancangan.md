# Perancangan UAS (Tahap 2)

Desain visual mengikuti file pen.dev [`docs/design/maternatrack.pen`](../design/maternatrack.pen): layar `Riwayat (UAS)` dan `Edukasi (UAS)` ([wireframe riwayat](../wireframe/uas-riwayat.png), [wireframe edukasi](../wireframe/uas-edukasi.png)). Layar Form dan Detail disusun dari komponen yang sama dengan Beranda UTS (kartu isi piring, strip tanggal, kartu waktu makan, cincin persentase).

## Struktur layar

| No | Layar | Rute | Komponen |
|---|---|---|---|
| 1 | Dashboard edukasi maternal | `Rute.Beranda` | Nama dan deskripsi aplikasi, sapaan, Piring hari ini, tombol "Catat …", Rekap Catatan (jumlah catatan, komponen tercatat, persentase checklist, komponen paling sering terlewat), kartu Tahukah Bunda, tautan ke Riwayat dan Edukasi |
| 2 | Daftar checklist harian | `Rute.Riwayat` | Kartu mingguan (navigasi minggu, grafik batang, 3 petak rekap, pesan mingguan), chip filter status, `LazyColumn` kartu per hari, empty state, akses ke Detail dan rincian hari |
| 3 | Form tambah/ubah | `Rute.Form(id)` | Tanggal, waktu makan, isi piring + porsi, suplemen, cerita; validasi dan pesan kesalahan; tombol Batal dan Simpan; memuat data lama saat ubah |
| 4 | Detail checklist | `Rute.Detail(id)` | Waktu makan, tanggal, 5 kelompok + porsi, status suplemen, cerita, kelengkapan hari itu, waktu dicatat/diubah; tombol Ubah dan Hapus (dialog konfirmasi) |
| 5 | Edukasi | `Rute.Edukasi` | Materi unggulan, filter kategori, daftar materi |
| 6 | Materi | `Rute.Materi(id)` | Isi satu materi dan batas keselamatan |

Lembar bawah (bukan rute): **Profil Bunda** (arahan suplemen, data simulasi, hapus semua) dan **Rincian hari** (total porsi per kelompok, kartu per waktu makan).

## Alur navigasi

```mermaid
flowchart LR
    subgraph Tab[Navbar]
        B[Dashboard]
        R[Riwayat]
        E[Edukasi]
    end
    B -- Catat ... --> F[Form tambah]
    B -- Lihat riwayat --> R
    B -- Paling sering terlewat --> M[Materi]
    B -- Lihat materi --> E
    R -- ketuk waktu makan --> D[Detail]
    R -- Lihat detail --> S((Rincian hari))
    S -- ketuk waktu makan --> D
    R -- empty state --> F
    D -- Ubah Catatan --> FU[Form ubah]
    D -- Hapus + konfirmasi --> R
    F -- Simpan --> B
    FU -- Simpan --> D
    E --> M
    B & R & E -- logo --> P((Profil Bunda))
```

- Tab berpindah dengan `popUpTo(startDestination) { saveState = true }`, `launchSingleTop`, dan `restoreState`, sehingga posisi gulir dan filter Riwayat tetap saat pindah tab, dan tombol back dari tab mana pun kembali ke Dashboard.
- Form, Detail, dan Materi masuk dengan animasi geser; navbar disembunyikan di layar-layar ini.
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
| `insert`, `insertAll` | Create | Simpan catatan baru, urungkan hapus, data simulasi |
| `observeAll(): Flow` | Read all | Dashboard, Edukasi, penanda form |
| `getById`, `observeById(): Flow` | Read by ID | Form ubah, Detail |
| `getByTanggal` | Read | Validasi waktu makan ganda, persentase setelah simpan |
| `observeByRentang(awal, akhir): Flow` | Read (filter tanggal) | Riwayat per minggu, rincian hari |
| `observeTanggalPertama`, `observeCount` | Read | Batas navigasi minggu, jumlah catatan di Profil |
| `update` | Update | Form ubah |
| `delete`, `deleteAll` | Delete | Hapus di Detail, hapus semua di Profil |

Pengaturan "arahan suplemen" hanya satu nilai, jadi disimpan di SharedPreferences (`PengaturanRepository`), bukan tabel.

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
