# Tugas 8 - Fitur Khusus Platform

Implementasi Tugas 8 untuk tema **Kelompok Belajar** mengikuti Modul 8: fitur
perangkat dipisahkan dari kode bersama, izin diminta saat dibutuhkan, dan
aplikasi tetap berjalan ketika izin ditolak. Proyek ini merupakan kelanjutan
Tugas 7, jadi penyimpanan lokal SQLDelight, daftar offline-first, dan draf form
tetap dipakai.

## Fitur yang dipilih

Fitur platform yang dipilih adalah **lokasi: isi gedung terdekat otomatis**.

Field `Lokasi` sudah ada di form kelompok, sehingga lokasi adalah fitur yang
paling menyatu dengan alur aplikasi. Saat pengguna menekan tombol
**Gedung terdekat**, aplikasi meminta izin lokasi, mengambil koordinat, lalu
mengisi field `Lokasi` dengan nama gedung kampus terdekat. Kalau lokasi tidak
tersedia, pengguna tetap dapat memilih gedung dari daftar atau mengetik lokasi
secara manual.

| Aspek | Lokasi (fitur yang dipilih) |
|---|---|
| Diminta saat | Menekan tombol **Gedung terdekat** di form |
| Kalau ditolak | Field `Lokasi` tetap bisa diisi manual atau lewat daftar gedung; muncul pesan dan tombol **Buka Pengaturan** |
| Di desktop | Tidak ada GPS; pengguna memilih gedung dari daftar |
| Versi palsu untuk pengujian | `PenyediaLokasiPalsu` mengembalikan koordinat tetap tanpa GPS |
| Platform yang berjalan | Android memakai `LocationManager`; desktop memakai daftar gedung sebagai jalur cadangan |

## Yang diterapkan

- **Kebutuhan di commonMain**:
  - `platform/PenyediaLokasi.kt`: `data class Koordinat`, `interface PenyediaLokasi`, dan `PenyediaLokasiPalsu`.
  - `domain/GedungTerdekat.kt`: fungsi murni `gedungTerdekat()` yang memilih nama gedung dengan selisih kuadrat lintang/bujur terkecil.
  - `data/DataGedung.kt`: daftar koordinat contoh gedung kampus.
- **Dua implementasi platform**:
  - `androidMain/platform/PenyediaLokasi.android.kt`: memakai `LocationManager`, membaca lokasi terakhir, lalu meminta satu pembaruan lokasi dengan batas waktu 8 detik.
  - `jvmMain/platform/PenyediaLokasi.jvm.kt`: `PenyediaLokasiDesktop` mengembalikan `null`; pengguna memilih gedung dari daftar.
  - `iosMain/platform/PenyediaLokasi.ios.kt`: placeholder `null` karena kelompok belum memakai Mac. Struktur interface siap diganti `CLLocationManager` bila Mac tersedia.
- **Izin di dua tempat**:
  - `androidApp/src/main/AndroidManifest.xml`: `ACCESS_FINE_LOCATION` dan `ACCESS_COARSE_LOCATION`.
  - `iosApp/iosApp/Info.plist`: `NSLocationWhenInUseUsageDescription` dengan teks manfaat untuk pengguna.
- **Izin diminta saat dibutuhkan**:
  - `commonMain/platform/IzinLokasi.kt`: `@Composable expect fun rememberMintaIzinLokasi(...)`.
  - `androidMain`: memakai `rememberLauncherForActivityResult(RequestMultiplePermissions)` untuk izin fine dan coarse sekaligus.
  - `jvmMain` dan `iosMain`: langsung mengembalikan `true` karena tidak ada dialog izin runtime.
- **Jalur saat izin ditolak**:
  - `FormKelompokViewModel.tolakIzinLokasi()` mengisi pesan penolakan tanpa mengunci form.
  - `TombolBukaPengaturan` adalah expect composable; implementasi Android membuka `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`, sedangkan desktop dan iOS tidak menampilkan tombol.
  - Pengguna tetap dapat memilih gedung dari daftar atau mengisi `Lokasi` manual, lalu menyimpan kelompok.
- **Implementasi diberikan dari titik masuk**:
  - Android `MainActivity` membuat `PenyediaLokasiAndroid(applicationContext)`.
  - Desktop `main.kt` membuat `PenyediaLokasiDesktop()`.
  - iOS `MainViewController` membuat `PenyediaLokasiIos()`.
  - `App(...)` meneruskan `PenyediaLokasi` ke `FormKelompokViewModel`; layar dan ViewModel tetap di commonMain.

## Alur saat tombol Gedung terdekat ditekan

1. Form memanggil `rememberMintaIzinLokasi`.
2. Android menampilkan dialog izin lokasi. Desktop langsung dianggap memberi izin karena tidak ada izin runtime.
3. Bila izin diberikan, `FormKelompokViewModel.cariLokasi()` memanggil `PenyediaLokasi.sekarang()`.
4. Koordinat dipetakan ke gedung terdekat memakai `gedungTerdekat()` di commonMain.
5. Nama gedung mengisi field `Lokasi` dan muncul pesan `Lokasi diisi otomatis: <nama gedung>`.
6. Bila izin ditolak atau lokasi tidak didapat, field tetap dapat diisi lewat daftar atau manual. Form tidak dikunci.

## Berkas utama

| Berkas | Isi |
|---|---|
| `shared/src/commonMain/.../platform/PenyediaLokasi.kt` | Interface lokasi, `Koordinat`, versi palsu |
| `shared/src/commonMain/.../domain/GedungTerdekat.kt` | Perhitungan gedung terdekat di commonMain |
| `shared/src/commonMain/.../data/DataGedung.kt` | Daftar nama dan koordinat gedung contoh |
| `shared/src/commonMain/.../platform/IzinLokasi.kt` | Expect permintaan izin lokasi |
| `shared/src/commonMain/.../platform/TombolBukaPengaturan.kt` | Expect tombol menuju Pengaturan |
| `shared/src/androidMain/.../platform/PenyediaLokasi.android.kt` | Implementasi `LocationManager` |
| `shared/src/jvmMain/.../platform/PenyediaLokasi.jvm.kt` | Implementasi desktop |
| `shared/src/iosMain/.../platform/PenyediaLokasi.ios.kt` | Placeholder iOS |
| `shared/src/commonMain/.../ui/FormKelompokScreen.kt` | Tombol Gedung terdekat, daftar gedung, pesan penolakan |
| `shared/src/commonMain/.../ui/FormKelompokViewModel.kt` | `cariLokasi()`, `tolakIzinLokasi()`, `pilihGedung()` |
| `shared/src/commonTest/.../domain/GedungTerdekatTest.kt` | Uji fungsi gedung terdekat dan data gedung |

## Cara uji

1. Jalankan mock API dari folder `KelompokBelajar/Tugas 8`:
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

### Skenario izin diberikan

1. Buka form tambah kelompok.
2. Tekan **Gedung terdekat**.
3. Izinkan lokasi.
4. Field `Lokasi` terisi nama gedung terdekat dan muncul pesan bahwa lokasi diisi otomatis.
5. Lengkapi form lalu simpan.

### Skenario izin ditolak

1. Buka form tambah kelompok.
2. Tekan **Gedung terdekat**, lalu pilih **Jangan izinkan**.
3. Form tetap bisa dipakai: pilih gedung dari daftar atau isi `Lokasi` manual.
4. Muncul pesan penolakan dan tombol **Buka Pengaturan** di Android.
5. Simpan kelompok tanpa bergantung pada izin lokasi.

### Skenario desktop

1. Jalankan aplikasi desktop.
2. Tekan **Gedung terdekat** atau langsung buka **Pilih Gedung**.
3. Karena desktop tidak punya GPS, pilih gedung dari daftar.
4. Field `Lokasi` terisi dan form dapat disimpan.

## Verifikasi yang sudah dijalankan

- `./gradlew :shared:compileKotlinJvm` - BUILD SUCCESSFUL.
- `./gradlew :shared:compileAndroidMain` - BUILD SUCCESSFUL.
- `./gradlew :shared:jvmTest` - BUILD SUCCESSFUL, termasuk uji `GedungTerdekatTest`.
- `./gradlew :androidApp:assembleDebug` - BUILD SUCCESSFUL.

## Catatan

- Koordinat di `DataGedung.kt` adalah contoh untuk latihan, bukan hasil survei. Ganti dengan koordinat gedung kampus yang sebenarnya bila diperlukan.
- Kelompok belum memakai Mac. Implementasi iOS disiapkan sebagai placeholder yang mengembalikan `null`; fitur lokasi berjalan di Android dan desktop sesuai batasan Modul 8.
- Bukti screenshot/video izin diberikan dan ditolak belum diambil di lingkungan ini; perlu dijalankan di emulator atau perangkat untuk menangkap bukti sesuai checkpoint modul.
