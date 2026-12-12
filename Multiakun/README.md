# MultiAccount Workspace (Dropdown Switcher + Edit & Close Session)

Proyek Android (Kotlin + Jetpack Compose) dengan konsep **Multi-Session Workspace**:
- **Dropdown Switcher** di header untuk berpindah antar-akun secara instan tanpa logout.
- **Ikon Pensil (Edit):** Ubah nama dan ikon profil akun langsung dari dropdown.
- **Ikon Silang [X] (Close Session):** Hentikan sesi latar belakang akun yang tidak terpakai untuk menghemat RAM & baterai.
- **GitHub Actions Cloud Build:** Otomatis mengompilasi proyek menjadi file `.apk` tanpa memerlukan PC.

## Cara Build Menjadi `.apk` Lewat HP (GitHub Actions)
1. Buat repositori baru di **GitHub** (lewat browser HP).
2. Ekstrak file ZIP ini, lalu unggah seluruh isi folder beserta folder `.github/workflows/build-apk.yml` ke repositori tersebut.
3. Buka tab **Actions** pada repositori GitHub Anda.
4. Pilih workflow **Build Android APK** lalu klik **Run workflow** (atau tunggu proses otomatis setelah upload selesai).
5. Setelah centang hijau muncul, gulir ke bagian **Artifacts** di bagian bawah halaman run tersebut dan unduh **MultiAccountApp-debug-apk** (di dalamnya berisi file `app-debug.apk` siap instal).
