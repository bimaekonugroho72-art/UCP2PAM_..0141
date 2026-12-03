package com.example.ternakku.data.remote

import com.example.ternakku.data.model.BaseResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.UserDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ---------- AUTH ----------
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): BaseResponse<UserDto>

    // ---------- CRUDS HEWAN (wajib JWT, header ditambahkan oleh AuthInterceptor) ----------
    @GET("hewan")
    suspend fun getHewan(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null
    ): BaseResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): BaseResponse<Hewan>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): BaseResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body request: HewanRequest): BaseResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): BaseResponse<Unit>
}
