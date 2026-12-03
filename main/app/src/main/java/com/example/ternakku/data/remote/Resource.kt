package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/** Pembungkus hasil pemanggilan API agar ViewModel tidak berurusan dengan exception. */
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

/** True bila token ditolak backend (401 = tidak ada token, 403 = token invalid/kadaluarsa). */
val Resource.Error.isUnauthorized: Boolean get() = code == 401 || code == 403

/**
 * Menjalankan pemanggilan API dan menerjemahkan semua kemungkinan error
 * (HTTP error, tidak ada koneksi, timeout, dll.) menjadi pesan yang ramah pengguna.
 */
suspend fun <T> safeApiCall(call: suspend () -> T): Resource<T> {
    return try {
        Resource.Success(call())
    } catch (e: HttpException) {
        val raw = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
        Resource.Error(parseErrorMessage(raw, e.code()), e.code())
    } catch (e: java.net.SocketTimeoutException) {
        Resource.Error("Koneksi ke server timeout. Coba lagi.")
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi dan alamat API.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tak terduga")
    }
}

private fun parseErrorMessage(raw: String?, code: Int): String {
    if (!raw.isNullOrBlank()) {
        try {
            val err = Gson().fromJson(raw, ErrorResponse::class.java)
            val first = err?.errors?.firstOrNull()?.msg
            if (!first.isNullOrBlank()) return first
            if (!err?.message.isNullOrBlank()) return err!!.message!!
        } catch (_: Exception) { /* body bukan JSON */ }
    }
    return when (code) {
        401 -> "Akses ditolak, silakan login terlebih dahulu"
        403 -> "Sesi berakhir, silakan login kembali"
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan (kode $code)"
    }
}
