# Tugas 7 - Penyimpanan Lokal dan Offline-first

Implementasi Tugas 7 untuk Kelompok Belajar mengikuti Modul 7: data kelompok disimpan lokal dengan SQLDelight, daftar dibaca dari database, refresh jaringan dipakai untuk menyegarkan database, dan draf form disimpan otomatis.

## Yang diterapkan

- **SQLDelight** ditambahkan di `gradle/libs.versions.toml`, `build.gradle.kts`, dan `shared/build.gradle.kts` (SQLDelight 2.0.2, driver Android/native/sqlite, coroutines extensions).
- **Skema `.sq`** di `shared/src/commonMain/sqldelight/com/app/kelompokbelajar/db/`:
  - `Kelompok.sq`: tabel `KelompokEntity` dengan query `semua`, `byId`, `simpan`, `hapusSemua`.
  - `Draf.sq`: tabel `DrafKelompok` untuk satu draf form (`simpanDraf`, `ambilDraf`, `hapusDraf`).
- **Driver per platform** lewat `expect/actual`:
  - `shared/src/commonMain/.../data/DriverFactory.kt`
  - `shared/src/androidMain/.../data/DriverFactory.android.kt`
  - `shared/src/iosMain/.../data/DriverFactory.ios.kt`
  - `shared/src/jvmMain/.../data/DriverFactory.jvm.kt`
- **Sumber offline**: `shared/src/commonMain/.../data/SumberKelompokOffline.kt`
  - `pantauSemua()` mengamati database via `asFlow().mapToList(...)`.
  - `segarkan()` mengambil data dari API dulu, lalu menulis ke database dalam `transaction`.
  - `kirim()` POST ke API lalu menyimpan hasilnya ke database lokal.
- **Daftar offline-first**: `DaftarViewModel` memantau database sebagai sumber utama; saat gagal refresh menampilkan pesan `Offline. Menampilkan data terakhir.` tanpa mengganti daftar lokal.
- **Draf form otomatis**: `FormKelompokViewModel` memuat draf saat init, menyimpan perubahan dengan `debounce(500)`, dan menghapus draf setelah kirim berhasil.
- **Entry point platform** meneruskan `DriverFactory` ke `App(...)`: Android `MainActivity`, Desktop `main.kt`, iOS `MainViewController`.

## Cara uji

1. Jalankan mock API dari folder `KelompokBelajar/Tugas 7`:
   ```bash
   node mock-api/server.js
   ```
2. Android emulator/perangkat:
   ```bash
   adb reverse tcp:8787 tcp:8787
   ./gradlew :androidApp:assembleDebug
   ```
3. Desktop:
   ```bash
   ./gradlew :desktopApp:run
   ```

## Skenario bukti Modul 7

- Buka daftar saat server aktif, lalu aktifkan mode pesawat/matikan server, tutup dan buka ulang aplikasi: daftar terakhir tetap tampil dengan pesan offline.
- Isi form, tutup aplikasi, buka form lagi: draf kembali terisi.
- Kirim form saat online: draf dihapus dan data baru masuk ke database/daftar.

## Verifikasi yang sudah dijalankan

- `./gradlew :shared:compileKotlinJvm :shared:compileAndroidMain` berhasil (BUILD SUCCESSFUL).

## Catatan

- Bukti screenshot mode pesawat dan draf belum saya ambil di lingkungan ini; perlu dijalankan di emulator/perangkat untuk menangkap screenshot sesuai checkpoint modul.
