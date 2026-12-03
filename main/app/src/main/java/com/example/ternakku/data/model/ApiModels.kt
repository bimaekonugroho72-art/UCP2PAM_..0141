package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/** Entitas tabel Katalog (Hewan) dari backend. */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
) {
    val isTersedia: Boolean get() = status.equals("tersedia", ignoreCase = true)
}

/** Body untuk POST /hewan dan PUT /hewan/:id */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val username: String, val email: String, val password: String)

data class UserDto(val id: String?, val username: String?, val email: String? = null)

data class LoginResponse(
    val message: String?,
    val token: String,
    val user: UserDto?
)

/** Format umum response backend: { success, message, data } */
data class BaseResponse<T>(
    val success: Boolean?,
    val message: String?,
    val data: T?
)

/** Format error backend: { message } atau { success:false, message, errors:[{msg}] } */
data class ErrorResponse(
    val message: String?,
    val errors: List<FieldError>?
)

data class FieldError(val msg: String?, val path: String? = null)
