# TernakKU — Mobile App (Kotlin, Jetpack Compose)

Aplikasi manajemen katalog peternakan yang terhubung ke RESTful API (Node.js/Express + MySQL) dengan autentikasi **JWT**.

## Arsitektur
- **MVVM**: `ui/screens` (View) → `ui/viewmodel` (ViewModel + `StateFlow`) → `data/repository` → `data/remote` (Retrofit).
- **Navigation Compose**: `navigation/AppNavHost.kt` (Splash → Login/Register → Home → Detail / Form).
- **Keamanan**: token JWT disimpan di DataStore, disisipkan otomatis oleh `AuthInterceptor`
  (`Authorization: Bearer <token>`). Jika backend menjawab 401/403, sesi dihapus dan pengguna diarahkan ke Login.
- **Error handling**: `safeApiCall` menerjemahkan HTTP error, timeout, dan tanpa koneksi menjadi pesan yang jelas.

## Fitur
| Fitur | Keterangan |
|---|---|
| Login & Register | Validasi sisi klien + pesan error dari server |
| Create | Tambah hewan (nama, jenis, tanggal lahir via DatePicker, harga, status) |
| Read | Daftar katalog + halaman detail |
| Update | Edit data (form yang sama dengan Create) |
| Delete | Hapus dengan dialog konfirmasi |
| Search | Cari nama/jenis + filter status (Semua/Tersedia/Terjual) |
| Logout | Menghapus token & kembali ke Login |

## Menjalankan
1. Jalankan backend (lihat branch `backend`) di `http://localhost:3000`.
2. Buka folder ini di **Android Studio** (Koala/Ladybug atau lebih baru), tunggu Gradle sync.
3. Emulator: tidak perlu ubah apa pun (`10.0.2.2` = localhost laptop).
   HP fisik: ubah `BASE_URL` di `app/build.gradle.kts` menjadi `http://<IP-LAN-laptop>:3000/api/v1/`.
4. Run ▶. Register akun terlebih dahulu, lalu login.
