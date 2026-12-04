# Tugas 10 - Testing, Dependency Injection, dan Debugging

Tugas 10 untuk tema **Kelompok Belajar** merupakan lanjutan Tugas 9. Fitur
aplikasi tidak berubah: daftar kelompok, form dengan draf, detail kelompok,
saran AI Gemini, dan lokasi tetap berjalan seperti sebelumnya. Yang ditambahkan
mengikuti Modul 10 adalah **infrastruktur pengujian**, **dependency injection
dengan Koin**, dan **catatan debugging**.

Fokus tugas ini:

1. Unit test memakai fake, tanpa jaringan, database, maupun kunci API.
2. UI test dengan `runComposeUiTest`.
3. Modul Koin untuk data, UI, dan platform, plus modul uji yang menggantikan
   modul data.
4. README berisi perintah menjalankan test dan tangkapan layar hasil test.

Di proyek Kotlin Multiplatform ini task test desktop bernama
`:shared:jvmTest`. Istilah `desktopTest` pada modul merujuk pada pengujian JVM
yang sama.

## Hasil pengujian

Laporan Gradle mencatat **46 eksekusi test, 0 gagal, 0 dilewati**:

![Laporan test desktop yang lulus](docs/desktopTest-lulus.png)

Perintah untuk menghasilkan laporan yang sama:

```bash
./gradlew :shared:jvmTest
```

Di PowerShell Windows:

```powershell
.\gradlew.bat :shared:jvmTest
```

Laporan HTML tersedia di
`shared/build/reports/tests/jvmTest/index.html`.

Menjalankan satu kelas saja:

```bash
./gradlew :shared:jvmTest --tests "*FormKelompokViewModelTest*"
```

## Checklist Modul 10

- [x] Minimal 10 unit test untuk aturan `UiState` dan ViewModel, memakai fake
      tanpa jaringan dan tanpa kunci API (23 test).
- [x] Minimal 3 layar diuji dengan `runComposeUiTest` (4 test).
- [x] Dependency injection dengan Koin: modul data, modul UI, dan modul
      platform.
- [x] Layar memakai `koinViewModel()`; `DetailViewModel` menerima parameter id.
- [x] Modul uji menggantikan modul data pada `ModulAplikasiTest`, dengan
      `stopKoin()` di `@AfterTest`.
- [x] README memuat perintah menjalankan test dan tangkapan layar test desktop
      yang lulus.
- [x] `./gradlew :shared:jvmTest` lulus seluruhnya (46 eksekusi, 0 gagal).
- [x] Android `assembleDebug` dan desktop `compileKotlin` berhasil.

## Piramida test

| Lapis | Jumlah | Cakupan |
|---|---|---|
| Unit test aturan dan ViewModel | 23 test baru | `UiState`, `FormKelompokViewModel`, `AsistenViewModel`, `DaftarViewModel`, modul Koin |
| UI test Compose | 4 test baru | Form, daftar + navigasi detail, layar Asisten, layar detail |
| Test warisan Tugas 7-9 | 19 test | Prompt/skema AI, DTO, gedung terdekat, util, dan dua test scaffold |
| **Total laporan** | **46 eksekusi** | **0 gagal** |

Unit test baru:

| Kelas test | Yang diuji | Jumlah |
|---|---|---|
| `FormKelompokUiStateTest` | Aturan `bisaSimpan` dan keadaan awal form | 5 |
| `FormKelompokViewModelTest` | Memuat draf, memotong nama, menerapkan saran AI, kirim berhasil/gagal | 7 |
| `AsistenViewModelTest` | Deskripsi kosong, memuat, saran, gagal, abaikan | 5 |
| `DaftarViewModelTest` | Memuat daftar, gagal segarkan, pulih setelah segarkan ulang | 3 |
| `ModulAplikasiTest` | ViewModel dirakit Koin dan modul uji menggantikan sumber asli | 3 |

UI test baru di `LayarUiTest`:

| Test | Yang dibuktikan |
|---|---|
| `formTombolSimpanMengikutiValidasi` | Tombol Simpan aktif saat data lengkap dan nonaktif setelah nama dikosongkan |
| `daftarMenampilkanJumlahAktifDanMembukaDetail` | Jumlah kelompok aktif tampil dan klik kartu membuka detail |
| `asistenTombolAktifSetelahDeskripsiDiisi` | Tombol **Minta saran** baru aktif setelah deskripsi diisi |
| `detailMenampilkanDataKelompok` | Nama dan lokasi kelompok tampil di layar detail |

## Fake, bukan jaringan

Test tidak memakai SQLDelight, mock API, Gemini, atau GPS. Semua diganti objek
di `shared/src/commonTest/kotlin/com/app/kelompokbelajar/uji/Fake.kt`:

| Fake | Menggantikan | Perilaku |
|---|---|---|
| `SumberUji` | `SumberKelompok` | Menyimpan daftar di memori, bisa disetel gagal saat kirim/segarkan |
| `PenyimpanDrafUji` | `PenyimpanDraf` | Draf di memori, mencatat jumlah simpan/hapus |
| `AsistenLangsung` | `AsistenLaporan` | Langsung mengembalikan `SaranLaporan` tanpa jeda |
| `AsistenGagal` | `AsistenLaporan` | Selalu mengembalikan `Result.failure` untuk menguji jalur error |

`AsistenPalsu` milik aplikasi juga dipakai untuk membuktikan keadaan
`Memuat` sebelum saran muncul. Waktu tunggunya dikendalikan
`StandardTestDispatcher` dan `advanceUntilIdle()`, bukan waktu asli.

## Refactor agar mudah diuji

Dua antarmuka kecil ditambahkan supaya ViewModel tidak terikat implementasi
platform:

- `data/Sumber.kt` - `SumberKelompok` (turunan `Sumber<KelompokBelajar>`).
  `DaftarViewModel` sekarang bergantung pada antarmuka ini, bukan langsung pada
  `SumberKelompokOffline`.
- `data/PenyimpanDraf.kt` - `PenyimpanDraf` dan `DrafKelompok`.
  `FormKelompokViewModel` tidak lagi memanggil `DrafQueries` SQLDelight, tetapi
  antarmuka draf yang bisa diganti di test.

Perubahan ini tidak mengubah perilaku aplikasi. Implementasi asli tetap
didaftarkan di modul Koin.

## Dependency injection dengan Koin

Koin yang dipakai adalah **4.0.0** (`gradle/libs.versions.toml`). Modul dibagi
sesuai tanggung jawab:

| Modul | Lokasi | Isi |
|---|---|---|
| `dataModule` | `shared/src/commonMain/.../di/ModulAplikasi.kt` | HTTP client, `KelompokApi`, database, `PenyimpanDraf`, `SumberKelompok`, `AsistenLaporan` |
| `uiModule` | `shared/src/commonMain/.../di/ModulAplikasi.kt` | `DaftarViewModel`, `FormKelompokViewModel`, `AsistenViewModel`, `DetailViewModel(id)` |
| `modulPlatformAndroid` | `shared/src/androidMain/.../di/ModulPlatform.android.kt` | `DriverFactory(context)`, `PenyediaLokasiAndroid`, kunci dari `BuildConfig` |
| `modulPlatformDesktop` | `shared/src/jvmMain/.../di/ModulPlatform.jvm.kt` | `DriverFactory()`, `PenyediaLokasiDesktop`, kunci dari environment |
| `modulPlatformIos` | `shared/src/iosMain/.../di/ModulPlatform.ios.kt` | `DriverFactory()`, `PenyediaLokasiIos`, kunci dari titik masuk |

Di `App.kt`, Koin dipasang sekali:

```kotlin
@Composable
fun App(modulPlatform: Module) {
    KoinApplication(application = {
        modules(dataModule, uiModule, modulPlatform)
    }) {
        // navigasi dan layar
    }
}
```

Layar mengambil ViewModel dengan `koinViewModel()`. `DetailViewModel`
menerima parameter id:

```kotlin
val vm: DetailViewModel = koinViewModel { parametersOf(id) }
```

Titik masuk platform hanya menyusun modulnya sendiri:

```kotlin
// Android
App(modulPlatformAndroid(applicationContext, BuildConfig.GEMINI_API_KEY))

// Desktop
App(modulPlatformDesktop(System.getenv("GEMINI_API_KEY") ?: ""))
```

## Modul uji Koin

`ModulAplikasiTest` memakai `KoinTest`, `startKoin`, dan `stopKoin`. Modul data
asli diganti modul uji:

```kotlin
private fun modulUji(): Module = module {
    single<SumberKelompok> { SumberUji() }
    single<Sumber<KelompokBelajar>> { get<SumberKelompok>() }
    single<PenyimpanDraf> { PenyimpanDrafUji() }
    single<PenyediaLokasi> { PenyediaLokasiPalsu() }
    single<AsistenLaporan> { AsistenPalsu() }
}

@BeforeTest
fun sebelum() {
    Dispatchers.setMain(StandardTestDispatcher())
    startKoin { modules(uiModule, modulUji()) }
}

@AfterTest
fun sesudah() {
    stopKoin()
    Dispatchers.resetMain()
}
```

`stopKoin()` wajib dipanggil di `@AfterTest`. Tanpa itu, test berikutnya gagal
dengan `KoinAppAlreadyStartedException`. Unit test ViewModel biasa tetap
memakai konstruktor langsung, misalnya
`FormKelompokViewModel(SumberUji(), PenyimpanDrafUji(), PenyediaLokasiPalsu())`.
Koin hanya dipakai untuk membuktikan perakitan dependensi.

## Debugging

Saat test gagal, urutan membaca stack trace:

1. Baris teratas: jenis error, misalnya `AssertionError` atau
   `NoDefinitionFoundException`.
2. `Caused by`: penyebab asli, misalnya parameter yang tidak terdaftar.
3. Baris pertama yang menunjuk kode sendiri: tempat memperbaiki.

Untuk aplikasi Android, Logcat disaring dengan `package:mine` saat mencari
crash milik aplikasi, dan `is:crash` untuk crash saja. Pesan error Gemini tidak
pernah mencetak URL lengkap atau kunci API; yang dicetak hanya nama kelas
error.

Masalah yang muncul saat mengerjakan tugas ini dan solusinya:

| Gejala | Penyebab | Solusi |
|---|---|---|
| `KoinAppAlreadyStartedException` | `startKoin` dipanggil dua kali | Panggil `stopKoin()` di `@AfterTest` |
| `NoDefinitionFoundException` | Definisi belum terdaftar di modul | Tambahkan modul yang benar di `modules()` |
| Test kadang lulus, kadang gagal | Bergantung waktu asli | Pakai `StandardTestDispatcher`, `runTest`, `advanceUntilIdle()` |
| `Unresolved reference` ke API Android di `commonTest` | Test common memanggil kode platform | Pindahkan test ke `androidUnitTest` |
| Tombol tidak ditemukan UI test | Belum ada `Modifier.testTag` | Tambahkan tag stabil pada komponen |

## Cakupan (coverage)

Modul menyarankan **Run with Coverage** di Android Studio dan indikator RPS
minimal 60%. Repositori ini belum memasang plugin Kover, jadi angka coverage
belum dihasilkan otomatis. Yang sudah dipastikan: seluruh aturan `UiState`,
empat ViewModel, modul Koin, dan empat layar utama dijalankan oleh test JVM
yang lulus. Angka coverage dapat diambil di Android Studio dengan membuka
`shared/src/jvmTest`, memilih **Run with Coverage**, lalu membaca persentase
baris pada kelas `ui/`, `di/`, dan `data/`.

## Berkas utama

| Berkas | Isi |
|---|---|
| `shared/src/commonMain/.../di/ModulAplikasi.kt` | `KonfigurasiAplikasi`, `dataModule`, `uiModule` |
| `shared/src/androidMain/.../di/ModulPlatform.android.kt` | Modul platform Android |
| `shared/src/jvmMain/.../di/ModulPlatform.jvm.kt` | Modul platform desktop |
| `shared/src/iosMain/.../di/ModulPlatform.ios.kt` | Modul platform iOS |
| `shared/src/commonMain/.../App.kt` | `KoinApplication`, navigasi, `koinViewModel()` |
| `shared/src/commonMain/.../data/Sumber.kt` | `Sumber<T>` dan `SumberKelompok` |
| `shared/src/commonMain/.../data/PenyimpanDraf.kt` | `DrafKelompok`, `PenyimpanDraf`, implementasi SQLDelight |
| `shared/src/commonTest/.../uji/Fake.kt` | `SumberUji`, `PenyimpanDrafUji`, `AsistenLangsung`, `AsistenGagal`, data contoh |
| `shared/src/commonTest/.../ui/FormKelompokUiStateTest.kt` | 5 unit test aturan form |
| `shared/src/commonTest/.../ui/FormKelompokViewModelTest.kt` | 7 unit test ViewModel form |
| `shared/src/commonTest/.../ui/AsistenViewModelTest.kt` | 5 unit test ViewModel asisten |
| `shared/src/commonTest/.../ui/DaftarViewModelTest.kt` | 3 unit test ViewModel daftar |
| `shared/src/commonTest/.../di/ModulAplikasiTest.kt` | 3 test perakitan Koin |
| `shared/src/jvmTest/.../ui/LayarUiTest.kt` | 4 UI test Compose |
| `docs/desktopTest-lulus.png` | Tangkapan layar laporan test yang lulus |

## Cara menjalankan aplikasi

1. Isi `local.properties` (tidak ikut repository):
   ```properties
   sdk.dir=...
   GEMINI_API_KEY=isi-kunci-dari-ai-studio
   ```
2. Jalankan mock API dari folder Tugas 10:
   ```bash
   node mock-api/server.js
   ```
3. Android:
   ```bash
   adb reverse tcp:8787 tcp:8787
   ./gradlew :androidApp:assembleDebug
   ```
4. Desktop:
   ```bash
   set GEMINI_API_KEY=...   # Windows
   ./gradlew :desktopApp:run
   ```

Jika kunci kosong, aplikasi otomatis memakai `AsistenPalsu` sehingga demo
tetap berjalan tanpa kuota.

## Verifikasi yang sudah dijalankan

Semua perintah dijalankan dari `KelompokBelajar/Tugas 10`:

- `./gradlew :shared:jvmTest` - BUILD SUCCESSFUL, 46 test, 0 gagal.
- `./gradlew :androidApp:assembleDebug` - BUILD SUCCESSFUL.
- `./gradlew :desktopApp:compileKotlin` - BUILD SUCCESSFUL.

## Batasan

- UI test berjalan di JVM desktop. Emulator Android tidak tersedia di
  lingkungan build ini, jadi tangkapan layar yang dilampirkan adalah laporan
  test desktop, bukan tangkapan layar perangkat.
- Angka coverage belum diukur otomatis karena plugin Kover belum dipasang.
- Test `AkurasiGeminiManualTest` tetap dilewati tanpa `GEMINI_API_KEY` dan
  tidak memakai kuota.
- Logika khusus Android seperti izin lokasi dan `DriverFactory(context)`
  diuji lewat kompilasi `assembleDebug`, bukan unit test JVM.
