package com.example.ternakku

import android.app.Application
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

/** Container dependency sederhana (manual DI) agar ViewModel mudah dibuat dan diuji. */
class AppContainer(application: Application) {
    val tokenManager = TokenManager(application)
    private val api = RetrofitClient.create(tokenManager)
    val authRepository = AuthRepository(api, tokenManager)
    val hewanRepository = HewanRepository(api, tokenManager)
}

class TernakApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
