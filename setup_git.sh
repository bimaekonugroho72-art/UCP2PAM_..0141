#!/usr/bin/env bash
# Membuat repository lokal dengan 2 branch:
#   backend -> source RESTful API   (folder ./backend)
#   main    -> source Kotlin Mobile (folder ./main), 19 commit
# Pemakaian:  bash setup_git.sh UCP2PAM_4NIMBELAKANG   (ganti dengan NIM kamu)
set -euo pipefail

NAME="${1:-UCP2PAM_4NIMBELAKANG}"
SRC="$(cd "$(dirname "$0")" && pwd)"
REPO="$SRC/$NAME"

[ -e "$REPO" ] && { echo "Folder $REPO sudah ada. Hapus dulu atau pakai nama lain."; exit 1; }
mkdir "$REPO" && cd "$REPO"
git init -q -b backend

# ---------------- BRANCH backend ----------------
cp -r "$SRC/backend/." "$REPO/"
git add -A -- . ':!README.md'
git commit -q -m "feat(backend): RESTful API TernakKU (Express, Sequelize, JWT, validasi, error handler)"
git add README.md
git commit -q -m "docs(backend): tambah README dokumentasi API"

# ---------------- BRANCH main ----------------
git checkout -q --orphan main
git rm -rq --cached . ; find . -mindepth 1 -maxdepth 1 ! -name .git -exec rm -rf {} +

M="$SRC/main"
P="app/src/main/java/com/example/ternakku"
step() {  # step "pesan commit" path1 path2 ...
  local msg="$1"; shift
  for p in "$@"; do (cd "$M" && cp --parents -r "$p" "$REPO/"); done
  git add -A
  git commit -q -m "$msg"
}

step "chore: inisialisasi proyek Gradle Android" settings.gradle.kts build.gradle.kts gradle.properties .gitignore
step "build: konfigurasi modul app, Compose, Navigation, Retrofit, DataStore" app/build.gradle.kts app/proguard-rules.pro
step "feat: AndroidManifest dan string resources" app/src/main/AndroidManifest.xml app/src/main/res
step "feat(data): model request/response API (Hewan, Login, Register)" $P/data/model
step "feat(data): ApiService Retrofit untuk auth dan CRUDS hewan" $P/data/remote/ApiService.kt
step "feat(data): Resource dan safeApiCall untuk penanganan error" $P/data/remote/Resource.kt
step "feat(data): RetrofitClient dengan AuthInterceptor JWT" $P/data/remote/RetrofitClient.kt
step "feat(data): TokenManager berbasis DataStore" $P/data/local
step "feat(data): AuthRepository dan HewanRepository" $P/data/repository
step "feat: TernakApp dan AppContainer (manual DI) + util formatter" $P/TernakApp.kt $P/util
step "feat(ui): tema Material 3" $P/ui/theme
step "feat(viewmodel): AuthViewModel (login, register, logout)" $P/ui/viewmodel/AuthViewModel.kt
step "feat(viewmodel): ViewModel hewan (list, detail, form) dan ViewModelFactory" $P/ui/viewmodel
step "feat(ui): komponen umum, Splash, Login, Register" $P/ui/screens/Components.kt $P/ui/screens/SplashScreen.kt $P/ui/screens/LoginScreen.kt $P/ui/screens/RegisterScreen.kt
step "feat(ui): HomeScreen dengan list, search, filter, hapus" $P/ui/screens/HomeScreen.kt
step "feat(ui): DetailScreen dan FormScreen (create/update)" $P/ui/screens/DetailScreen.kt $P/ui/screens/FormScreen.kt
step "feat(nav): Navigation Compose dan penjaga sesi" $P/navigation
step "feat: MainActivity" $P/MainActivity.kt
step "docs: README aplikasi mobile" README.md

echo
echo "Selesai. Jumlah commit main    : $(git rev-list --count main)"
echo "         Jumlah commit backend : $(git rev-list --count backend)"
echo "Langkah berikut:"
echo "  cd $REPO"
echo "  git remote add origin https://github.com/<username>/$NAME.git"
echo "  git push -u origin main backend"
