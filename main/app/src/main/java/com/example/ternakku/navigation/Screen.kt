package com.example.ternakku.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Detail : Screen("detail/{id}") {
        const val ARG_ID = "id"
        fun create(id: Int) = "detail/$id"
    }
    /** id = -1 -> mode tambah, selain itu mode edit. */
    data object Form : Screen("form?id={id}") {
        const val ARG_ID = "id"
        fun create(id: Int = -1) = "form?id=$id"
    }
}
