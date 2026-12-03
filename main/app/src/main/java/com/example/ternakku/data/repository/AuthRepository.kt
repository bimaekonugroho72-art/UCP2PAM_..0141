package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.remote.safeApiCall

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Resource<Unit> {
        return when (val result = safeApiCall { api.login(LoginRequest(email, password)) }) {
            is Resource.Success -> {
                tokenManager.save(result.data.token, result.data.user?.username)
                Resource.Success(Unit)
            }
            is Resource.Error -> result
        }
    }

    suspend fun register(username: String, email: String, password: String): Resource<String> {
        return when (val result = safeApiCall { api.register(RegisterRequest(username, email, password)) }) {
            is Resource.Success -> Resource.Success(result.data.message ?: "Registrasi berhasil")
            is Resource.Error -> result
        }
    }

    suspend fun logout() = tokenManager.clear()
}
