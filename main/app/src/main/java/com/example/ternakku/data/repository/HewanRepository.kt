package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.remote.isUnauthorized
import com.example.ternakku.data.remote.safeApiCall

/**
 * Repository CRUDS Hewan. Jika backend menolak token (401/403), sesi dihapus sehingga
 * NavHost otomatis mengarahkan pengguna kembali ke halaman Login.
 */
class HewanRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private suspend fun <T> guarded(call: suspend () -> T): Resource<T> {
        val result = safeApiCall(call)
        if (result is Resource.Error && result.isUnauthorized) tokenManager.clear()
        return result
    }

    suspend fun getAll(query: String? = null, status: String? = null): Resource<List<Hewan>> =
        when (val r = guarded { api.getHewan(query?.ifBlank { null }, status) }) {
            is Resource.Success -> Resource.Success(r.data.data.orEmpty())
            is Resource.Error -> r
        }

    suspend fun getById(id: Int): Resource<Hewan> =
        when (val r = guarded { api.getHewanById(id) }) {
            is Resource.Success -> r.data.data?.let { Resource.Success(it) }
                ?: Resource.Error("Data hewan kosong")
            is Resource.Error -> r
        }

    suspend fun create(request: HewanRequest): Resource<String> =
        when (val r = guarded { api.createHewan(request) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Data berhasil ditambahkan")
            is Resource.Error -> r
        }

    suspend fun update(id: Int, request: HewanRequest): Resource<String> =
        when (val r = guarded { api.updateHewan(id, request) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Update berhasil")
            is Resource.Error -> r
        }

    suspend fun delete(id: Int): Resource<String> =
        when (val r = guarded { api.deleteHewan(id) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Data berhasil dihapus")
            is Resource.Error -> r
        }
}
