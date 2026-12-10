package com.maternatrack.app.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.maternatrack.app.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/** Akun Google yang sedang masuk (data seperlunya untuk sapaan dan Profil). */
data class Akun(val uid: String, val namaLengkap: String?, val email: String?)

/** Hasil satu percobaan masuk dengan Google. */
sealed interface HasilMasuk {
    data object Berhasil : HasilMasuk

    /** Bunda menutup pemilih akun; tidak perlu pesan kesalahan. */
    data object Dibatalkan : HasilMasuk

    data class Gagal(val pesan: String) : HasilMasuk
}

/**
 * Login dengan akun Google lewat Firebase Authentication.
 *
 * Alurnya dua langkah: Credential Manager menampilkan pemilih akun Google dan memberi ID token,
 * lalu token itu ditukar menjadi sesi Firebase. Sesi disimpan Firebase di perangkat, jadi Bunda
 * cukup masuk sekali; [akun] langsung berisi akun tersebut saat aplikasi dibuka lagi.
 * Catatan makan tetap disimpan di Room (lokal), login hanya menandai siapa pemilik aplikasi.
 */
class AkunRepository(
    context: Context,
    /** Dipanggil sebelum [akun] berubah, agar data milik akun baru sudah siap saat layar membacanya. */
    private val saatAkunBerganti: (uid: String?) -> Unit = {}
) {

    private val aplikasi = context.applicationContext
    private val auth = FirebaseAuth.getInstance()

    private val _akun = MutableStateFlow(auth.currentUser?.keAkun().also { saatAkunBerganti(it?.uid) })

    /** Akun yang sedang masuk; null berarti layar Masuk yang tampil. */
    val akun: StateFlow<Akun?> = _akun.asStateFlow()

    init {
        // Ikut berubah bila sesi berakhir dari sisi Firebase (misalnya akun dinonaktifkan)
        auth.addAuthStateListener { setel(it.currentUser?.keAkun()) }
    }

    /**
     * Menampilkan pemilih akun Google lalu masuk ke Firebase. [konteksActivity] harus konteks
     * Activity karena Credential Manager menampilkan lembar pilihan akun di atasnya.
     */
    suspend fun masukDenganGoogle(konteksActivity: Context): HasilMasuk {
        return try {
            val permintaan = GetCredentialRequest.Builder()
                .addCredentialOption(
                    // Client ID "web" dari google-services.json, dibangkitkan plugin google-services
                    GetSignInWithGoogleOption.Builder(aplikasi.getString(R.string.default_web_client_id)).build()
                )
                .build()
            val kredensial = CredentialManager.create(konteksActivity)
                .getCredential(konteksActivity, permintaan)
                .credential
            if (kredensial !is CustomCredential ||
                kredensial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                return HasilMasuk.Gagal("Akun Google tidak bisa dipakai. Coba akun lain.")
            }
            val idToken = GoogleIdTokenCredential.createFrom(kredensial.data).idToken
            val hasil = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
            setel(hasil.user?.keAkun())
            HasilMasuk.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            HasilMasuk.Dibatalkan
        } catch (_: NoCredentialException) {
            HasilMasuk.Gagal("Belum ada akun Google di ponsel ini. Tambahkan dulu lewat Setelan.")
        } catch (_: GetCredentialException) {
            HasilMasuk.Gagal("Pemilih akun Google tidak bisa dibuka. Coba lagi sebentar lagi.")
        } catch (_: FirebaseNetworkException) {
            HasilMasuk.Gagal("Tidak ada koneksi internet. Sambungkan dulu, lalu coba lagi.")
        } catch (_: Exception) {
            HasilMasuk.Gagal("Gagal masuk. Coba lagi sebentar lagi.")
        }
    }

    private fun setel(baru: Akun?) {
        if (baru?.uid != _akun.value?.uid) saatAkunBerganti(baru?.uid)
        _akun.value = baru
    }

    /** Keluar dari Firebase dan melupakan pilihan akun, agar pemilih akun muncul lagi saat masuk. */
    suspend fun keluar() {
        auth.signOut()
        setel(null)
        try {
            CredentialManager.create(aplikasi).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Sesi Firebase sudah berakhir; gagal membersihkan pilihan akun tidak menghalangi keluar
        }
    }
}

private fun FirebaseUser.keAkun() = Akun(uid = uid, namaLengkap = displayName, email = email)
