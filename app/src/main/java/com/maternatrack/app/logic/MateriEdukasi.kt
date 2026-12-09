package com.maternatrack.app.logic

import com.maternatrack.app.model.KomponenGizi

enum class KategoriMateri(val label: String) {
    ISI_PIRING("Isi piring"),
    PROTEIN("Protein"),
    SUPLEMEN("Suplemen")
}

/** Satu bagian bacaan: subjudul opsional, paragraf, lalu poin-poin opsional. */
data class BagianMateri(val subjudul: String? = null, val paragraf: String, val poin: List<String> = emptyList())

/**
 * Materi edukasi umum. [komponen] menentukan ilustrasi dan warna, null = ilustrasi maskot.
 * Isi sengaja tidak memuat angka kebutuhan gizi, dosis, atau diagnosis (batas keselamatan aplikasi).
 */
data class Materi(
    val id: String,
    val kategori: KategoriMateri,
    val komponen: KomponenGizi?,
    val judul: String,
    val ringkasan: String,
    val menitBaca: Int,
    val bagian: List<BagianMateri>
)

const val ID_MATERI_ISI_PIRING = "isi-piringku"

val DAFTAR_MATERI: List<Materi> = listOf(
    Materi(
        id = ID_MATERI_ISI_PIRING,
        kategori = KategoriMateri.ISI_PIRING,
        komponen = null,
        judul = "Apa itu Isi Piringku?",
        ringkasan = "Cara mudah membagi isi piring agar menu Bunda beragam.",
        menitBaca = 3,
        bagian = listOf(
            BagianMateri(
                paragraf = "Isi Piringku adalah panduan gizi seimbang dari Kementerian Kesehatan. " +
                    "Idenya sederhana: dalam sekali makan, piring diisi beberapa kelompok makanan " +
                    "sekaligus, bukan hanya satu jenis."
            ),
            BagianMateri(
                subjudul = "Kelompok yang dicatat di MaternaTrack",
                paragraf = "Aplikasi ini memakai lima kelompok makanan sebagai checklist harian:",
                poin = listOf(
                    "Makanan pokok: nasi, jagung, ubi, kentang, roti",
                    "Lauk hewani: ikan, telur, ayam, daging",
                    "Lauk nabati: tahu, tempe, kacang-kacangan",
                    "Sayur: aneka sayur berwarna",
                    "Buah: aneka buah segar"
                )
            ),
            BagianMateri(
                subjudul = "Gabungan sehari, bukan sekali makan",
                paragraf = "Tidak semua kelompok harus ada di satu piring. MaternaTrack menggabungkan " +
                    "semua waktu makan dalam satu hari, jadi buah saat camilan sore tetap terhitung."
            ),
            BagianMateri(
                subjudul = "Porsi menyesuaikan kondisi",
                paragraf = "Jumlah porsi yang tepat berbeda untuk setiap ibu hamil. Diskusikan kebutuhan " +
                    "Bunda dengan bidan, dokter, atau ahli gizi saat pemeriksaan kehamilan."
            )
        )
    ),
    Materi(
        id = "sayur-beragam-warna",
        kategori = KategoriMateri.ISI_PIRING,
        komponen = KomponenGizi.SAYUR,
        judul = "Kenapa sayur perlu beragam warna?",
        ringkasan = "Tiap warna sayur membawa kandungan yang berbeda.",
        menitBaca = 2,
        bagian = listOf(
            BagianMateri(
                paragraf = "Warna sayur berasal dari zat alami yang berbeda-beda. Makin beragam warnanya " +
                    "dalam seminggu, makin beragam pula vitamin dan mineral yang Bunda dapat."
            ),
            BagianMateri(
                subjudul = "Contoh mudah",
                paragraf = "Coba gilir warna sayur dari hari ke hari:",
                poin = listOf(
                    "Hijau: bayam, kangkung, brokoli, daun katuk",
                    "Oranye: wortel, labu kuning",
                    "Merah dan ungu: tomat, terong, kol ungu"
                )
            ),
            BagianMateri(
                subjudul = "Tips",
                paragraf = "Cuci sayur di air mengalir dan masak hingga matang. Sayur bening atau tumis " +
                    "sebentar membantu rasa tetap segar."
            )
        )
    ),
    Materi(
        id = "protein-hewani-nabati",
        kategori = KategoriMateri.PROTEIN,
        komponen = KomponenGizi.HEWANI,
        judul = "Protein hewani dan nabati, sama baiknya",
        ringkasan = "Ikan, telur, tahu, dan tempe bisa saling melengkapi.",
        menitBaca = 3,
        bagian = listOf(
            BagianMateri(
                paragraf = "Protein membantu membangun jaringan tubuh. Sumbernya bisa dari hewan maupun " +
                    "tumbuhan, dan keduanya bisa dipadukan dalam menu sehari."
            ),
            BagianMateri(
                subjudul = "Lauk hewani",
                paragraf = "Ikan, telur, ayam, dan daging adalah pilihan umum. Pastikan semuanya dimasak " +
                    "sampai matang, termasuk telur."
            ),
            BagianMateri(
                subjudul = "Lauk nabati",
                paragraf = "Tahu, tempe, dan kacang-kacangan mudah ditemukan dan bisa menjadi variasi " +
                    "lauk setiap hari."
            ),
            BagianMateri(
                subjudul = "Ada pantangan atau alergi?",
                paragraf = "Jika Bunda punya alergi atau pantangan makanan tertentu, tanyakan pilihan " +
                    "penggantinya kepada tenaga kesehatan."
            )
        )
    ),
    Materi(
        id = "lauk-nabati",
        kategori = KategoriMateri.PROTEIN,
        komponen = KomponenGizi.NABATI,
        judul = "Tahu, tempe, dan kacang di piring Bunda",
        ringkasan = "Lauk nabati yang murah, mudah, dan bisa diolah macam-macam.",
        menitBaca = 2,
        bagian = listOf(
            BagianMateri(
                paragraf = "Lauk nabati sering dianggap pelengkap, padahal bisa menjadi sumber protein " +
                    "yang mengenyangkan dan cocok untuk menu harian."
            ),
            BagianMateri(
                subjudul = "Ide olahan",
                paragraf = "Supaya tidak bosan, coba variasikan cara memasaknya:",
                poin = listOf(
                    "Tempe bacem atau tempe kukus",
                    "Tahu isi sayur",
                    "Sayur lodeh dengan kacang panjang dan tempe",
                    "Kacang hijau sebagai camilan"
                )
            )
        )
    ),
    Materi(
        id = "buah-camilan",
        kategori = KategoriMateri.ISI_PIRING,
        komponen = KomponenGizi.BUAH,
        judul = "Buah sebagai camilan segar",
        ringkasan = "Ide camilan buah yang praktis di sela waktu makan.",
        menitBaca = 2,
        bagian = listOf(
            BagianMateri(
                paragraf = "Buah mudah dibawa dan tidak perlu dimasak, sehingga cocok sebagai camilan di " +
                    "antara waktu makan utama."
            ),
            BagianMateri(
                subjudul = "Ide praktis",
                paragraf = "Beberapa pilihan yang mudah disiapkan:",
                poin = listOf(
                    "Potongan pepaya atau melon di wadah kecil",
                    "Pisang untuk bekal",
                    "Jeruk yang dikupas langsung",
                    "Buah potong tanpa tambahan gula"
                )
            ),
            BagianMateri(
                subjudul = "Kebersihan",
                paragraf = "Cuci buah sebelum dipotong dan simpan potongan buah di tempat tertutup."
            )
        )
    ),
    Materi(
        id = "makanan-pokok",
        kategori = KategoriMateri.ISI_PIRING,
        komponen = KomponenGizi.POKOK,
        judul = "Makanan pokok tidak harus nasi",
        ringkasan = "Jagung, ubi, dan kentang juga sumber energi.",
        menitBaca = 2,
        bagian = listOf(
            BagianMateri(
                paragraf = "Makanan pokok memberi energi untuk aktivitas sehari-hari. Selain nasi, banyak " +
                    "pilihan lokal yang bisa digilir."
            ),
            BagianMateri(
                subjudul = "Pilihan lain",
                paragraf = "Coba sesekali ganti nasi dengan:",
                poin = listOf("Jagung rebus", "Ubi atau singkong kukus", "Kentang", "Roti atau mi")
            ),
            BagianMateri(
                subjudul = "Padukan dengan kelompok lain",
                paragraf = "Makanan pokok paling baik dimakan bersama lauk dan sayur agar isi piring " +
                    "lebih beragam."
            )
        )
    ),
    Materi(
        id = "suplemen-arahan-nakes",
        kategori = KategoriMateri.SUPLEMEN,
        komponen = KomponenGizi.SUPLEMEN,
        judul = "Suplemen: ikuti arahan nakes",
        ringkasan = "Jenis dan dosis suplemen ditentukan tenaga kesehatan.",
        menitBaca = 1,
        bagian = listOf(
            BagianMateri(
                paragraf = "Selama hamil, tenaga kesehatan bisa memberikan suplemen sesuai kondisi Bunda. " +
                    "Jenis, dosis, dan lamanya ditentukan saat pemeriksaan, bukan oleh aplikasi ini."
            ),
            BagianMateri(
                subjudul = "Cara MaternaTrack mencatatnya",
                paragraf = "Aplikasi hanya mencatat apakah suplemen dari nakes sudah diminum hari itu. " +
                    "Jika tidak ada arahan suplemen, matikan pengaturannya di Profil agar suplemen " +
                    "tidak ikut dihitung."
            ),
            BagianMateri(
                subjudul = "Ada keluhan?",
                paragraf = "Jika muncul keluhan setelah minum suplemen, sampaikan kepada tenaga kesehatan. " +
                    "Jangan mengganti atau menambah suplemen sendiri."
            )
        )
    )
)

fun materiDenganId(id: String): Materi? = DAFTAR_MATERI.firstOrNull { it.id == id }

/** Materi yang paling cocok untuk komponen yang sering terlewat; jika tidak ada, materi Isi Piringku. */
fun materiUntuk(komponen: KomponenGizi?): Materi =
    DAFTAR_MATERI.firstOrNull { komponen != null && it.komponen == komponen }
        ?: DAFTAR_MATERI.first { it.id == ID_MATERI_ISI_PIRING }
