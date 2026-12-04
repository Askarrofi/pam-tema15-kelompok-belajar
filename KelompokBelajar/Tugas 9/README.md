# Tugas 9 - Integrasi AI dengan Gemini

Tugas 9 untuk tema **Kelompok Belajar** merupakan lanjutan Tugas 8. Fitur yang
ditambahkan mengikuti Modul 9: dari deskripsi bebas, Gemini menyarankan
**nama kelompok**, **mata kuliah**, dan **lokasi** dalam bentuk JSON
terstruktur. Hasil AI hanya menjadi saran: pengguna dapat memakai, mengubah,
atau mengabaikannya. Data baru terkirim ketika pengguna sendiri menekan
**Simpan**.

Proyek tetap memakai fondasi Tugas 7 dan Tugas 8: SQLDelight offline-first,
daftar kelompok dari mock API, draf form, navigasi Compose Multiplatform, dan
fitur lokasi Android/desktop.

## Fitur AI

Tab **Asisten** berisi kolom deskripsi bebas. Contoh masukan:

> butuh teman belajar ASD untuk UTS minggu depan di perpustakaan

AI mengembalikan saran terstruktur:

| Field | Contoh isi |
|---|---|
| `nama` | Belajar ASD UTS |
| `matakuliah` | Algoritma dan Struktur Data |
| `lokasi` | Perpustakaan |
| `alasan` | Belajar bersama untuk persiapan UTS |

Alur pemakaian:

1. Pengguna membuka tab **Asisten** dan menulis kebutuhan belajar.
2. Pengguna menekan **Minta saran**.
3. Gemini dipanggil dengan `generateContent`, `responseMimeType`, dan
   `responseSchema`.
4. Jawaban tampil di **Kartu Saran AI** dengan tombol **Pakai** dan
   **Abaikan**.
5. **Pakai** menyalin saran ke form kelompok. Setiap kolom tetap bisa diubah.
6. **Abaikan** menutup kartu tanpa mengubah form.
7. Form baru terkirim setelah pengguna menekan **Simpan**.

Saat AI gagal (timeout, kuota habis, kunci salah, jawaban kosong, atau JSON
rusak), layar menampilkan pesan singkat, tombol **Coba lagi**, dan tombol
**Isi form manual**. Form tidak pernah dikunci oleh kegagalan AI.

## Prompt

Prompt disusun oleh kode, bukan oleh pengguna. Empat bagiannya ada di
`shared/src/commonMain/kotlin/com/app/kelompokbelajar/ai/Prompt.kt`:

```kotlin
fun susunPrompt(deskripsi: String) = buildString {
    // peran
    appendLine("Kamu membantu mahasiswa ITERA membuat kelompok belajar.")
    // konteks
    appendLine("Mata kuliah: " + MATAKULIAH.joinToString())
    appendLine("Lokasi: " + LOKASI.joinToString())
    appendLine("Nama kelompok harus singkat, 3 sampai 40 karakter, dan jelas.")
    appendLine("Pilih Tidak disebut bila lokasi tidak disebutkan.")
    // format
    appendLine("Jawab hanya dengan JSON sesuai skema.")
    // contoh
    appendLine("Contoh: butuh teman belajar ASD untuk UTS minggu depan di perpustakaan berarti")
    appendLine("nama Belajar ASD UTS, mata kuliah Algoritma dan Struktur Data, lokasi Perpustakaan.")
    append("Deskripsi pelapor: $deskripsi")
}
```

Deskripsi pengguna selalu diletakkan paling akhir, setelah semua aturan.
Daftar `MATAKULIAH` dan `LOKASI` di `Pilihan.kt` diambil dari data form
(`DataMatakuliah` dan `DataGedung`), sehingga form, prompt, dan skema memakai
pilihan yang sama.

## Skema dan data class

Skema keluaran ada di `Skema.kt`:

```kotlin
val SKEMA_SARAN = Skema(
    "OBJECT",
    properties = mapOf(
        "nama" to Skema("STRING"),
        "matakuliah" to Skema("STRING", enum = MATAKULIAH),
        "lokasi" to Skema("STRING", enum = LOKASI),
        "alasan" to Skema("STRING")
    ),
    required = listOf("nama", "matakuliah", "lokasi")
)
```

Jawaban Gemini dibaca menjadi `SaranLaporan`:

```kotlin
@Serializable
data class SaranLaporan(
    val nama: String,
    val matakuliah: String,
    val lokasi: String,
    val alasan: String = ""
)
```

Badan HTTP dibaca dua tahap, sama seperti Modul 9: `GeminiResponse` membuka
`candidates -> content -> parts -> text`, lalu teks JSON di dalamnya dibaca
menjadi `SaranLaporan`. Field `enum` mencegah AI mengarang nama mata kuliah
atau lokasi di luar daftar.

> Modul 9 memakai contoh LaporKampus dengan field kategori, gedung, dan
> urgensi. Pada tema Kelompok Belajar, entitas utama yang diisi pengguna
> adalah nama kelompok, mata kuliah, dan lokasi. Pola prompt, skema, data
> class, parsing dua tahap, `Result`, dan kartu saran tetap sama.

## Kunci API

Kunci **tidak boleh** masuk repository. Berkas `local.properties` sudah
diabaikan `.gitignore`.

Isi `KelompokBelajar/Tugas 9/local.properties`:

```properties
sdk.dir=...
GEMINI_API_KEY=isi-kunci-dari-ai-studio
```

Kunci dibaca dengan cara berikut:

| Platform | Cara membaca kunci |
|---|---|
| Android | `BuildConfig.GEMINI_API_KEY` dari `androidApp/build.gradle.kts` |
| Desktop | `System.getenv("GEMINI_API_KEY")` |
| iOS | Belum ada injeksi kunci; memakai `AsistenPalsu` |

Jika kunci kosong, aplikasi otomatis memakai `AsistenPalsu` supaya demo tetap
berjalan tanpa kuota. Jika kunci pernah terlanjur di-push, hapus kunci di
Google AI Studio, buat kunci baru, lalu periksa riwayat dengan
`git log -p` dan cari `GEMINI_API_KEY`.

## Berkas utama

| Berkas | Isi |
|---|---|
| `shared/src/commonMain/.../ai/Pilihan.kt` | Daftar mata kuliah dan lokasi yang dipakai form, prompt, dan skema |
| `shared/src/commonMain/.../ai/Prompt.kt` | Prompt empat bagian |
| `shared/src/commonMain/.../ai/Skema.kt` | `Skema`, `SKEMA_SARAN`, dan `enum` |
| `shared/src/commonMain/.../ai/SaranLaporan.kt` | Data class jawaban AI |
| `shared/src/commonMain/.../ai/GeminiDto.kt` | DTO Gemini dan `permintaan()` |
| `shared/src/commonMain/.../ai/AsistenLaporan.kt` | Interface `AsistenLaporan` dan `AsistenPalsu` |
| `shared/src/commonMain/.../ai/AsistenGemini.kt` | POST `generateContent`, parsing, `Result`, rethrow `CancellationException` |
| `shared/src/commonMain/.../ui/AsistenUiState.kt` | `Kosong`, `Memuat`, `Saran`, `Gagal` |
| `shared/src/commonMain/.../ui/AsistenViewModel.kt` | Meminta saran dan menangani kegagalan |
| `shared/src/commonMain/.../ui/LayarAsisten.kt` | Kolom deskripsi, tombol, pesan privasi, keadaan layar |
| `shared/src/commonMain/.../ui/KartuSaran.kt` | Kartu berlabel **Saran AI** dengan tombol Pakai/Abaikan |
| `shared/src/commonMain/.../ui/FormKelompokViewModel.kt` | `terapkanSaran()` tanpa menyimpan otomatis |
| `shared/src/commonTest/.../ai/SaranAiTest.kt` | Uji prompt, skema, parsing, dan 10 kasus akurasi |
| `shared/src/jvmTest/.../ai/AkurasiGeminiManualTest.kt` | Pengukuran akurasi ke Gemini bila kunci tersedia |

## Sepuluh kasus uji

Kunci jawaban di bawah ditulis manusia **sebelum** melihat jawaban AI. Kasus
dipilih beragam: mudah, ambigu, tidak menyebut lokasi, dan memakai lokasi
online.

| No | Deskripsi | Mata kuliah benar | Lokasi benar |
|---|---|---|---|
| 1 | butuh teman belajar ASD untuk UTS minggu depan di perpustakaan | Algoritma dan Struktur Data | Perpustakaan |
| 2 | mau belajar bareng PAM besok sore di GKU 1 | Pengembangan Aplikasi Mobile | GKU 1 |
| 3 | kelompok untuk tugas besar basis data, ketemu di Labtek 1 | Basis Data | Labtek 1 |
| 4 | belajar PBO untuk kuis, belum tahu di mana | Pemrograman Berorientasi Objek | Tidak disebut |
| 5 | persiapan ujian jarkom di GKU 2 | Jaringan Komputer | GKU 2 |
| 6 | teman belajar matematika diskrit untuk remedi, online saja | Matematika Diskrit | Online |
| 7 | butuh kelompok belajar alpro buat latihan di Gedung A | Algoritma dan Pemrograman | Gedung A |
| 8 | belajar bareng buat praktikum PAM di Labtek 1 | Pengembangan Aplikasi Mobile | Labtek 1 |
| 9 | kelompok belajar struktur data, lokasi di GKU 2 | Algoritma dan Struktur Data | GKU 2 |
| 10 | belajar bersama, mata kuliahnya PBO, tempatnya di perpustakaan | Pemrograman Berorientasi Objek | Perpustakaan |

Cara menghitung akurasi:

```bash
# Android/desktop memakai kunci yang sama
GEMINI_API_KEY=... ./gradlew :shared:jvmTest --tests "*AkurasiGeminiManualTest*"
```

Tes akan mencetak pasangan jawaban benar/AI dan ringkasan
`Akurasi: x dari 10 = y%`. Jika `GEMINI_API_KEY` kosong, tes dilewati tanpa
memakai kuota.

### Hasil pengukuran di lingkungan ini

Kunci Gemini tidak tersedia di lingkungan pengembangan ini, jadi akurasi
**belum diukur terhadap model Gemini asli**. Tabel kunci jawaban dan harness
pengukuran sudah disiapkan; setelah kunci diisi, jalankan perintah di atas dan
perbarui angka akurasi di README ini. Jangan mengisi kolom hasil AI dengan
tebakan: modul meminta hasil pengukuran yang jujur.

## Tangkapan layar

Tangkapan layar **Kartu Saran AI** perlu diambil saat aplikasi dijalankan
dengan kunci API di Android/desktop. Simpan berkas di
`docs/kartu-saran-ai.png` dan tampilkan di bagian ini sebelum checkpoint
dikumpulkan. Lingkungan build ini tidak memiliki emulator/perangkat Android
yang aktif, sehingga gambar belum bisa diambil otomatis.

## Cara menjalankan

1. Isi `local.properties` seperti bagian **Kunci API**.
2. Jalankan mock API dari folder Tugas 9:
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
5. Buka tab **Asisten**, tulis deskripsi, tekan **Minta saran**, lalu coba
   **Pakai** dan **Abaikan**.

## Verifikasi yang sudah dijalankan

Semua perintah dijalankan dari `KelompokBelajar/Tugas 9`:

- `./gradlew :shared:compileKotlinJvm` - BUILD SUCCESSFUL.
- `./gradlew :shared:jvmTest` - BUILD SUCCESSFUL, termasuk `SaranAiTest`.
- `./gradlew :shared:compileAndroidMain` - BUILD SUCCESSFUL.
- `./gradlew :androidApp:assembleDebug` - BUILD SUCCESSFUL.
- `./gradlew :desktopApp:compileKotlin` - BUILD SUCCESSFUL.

## Batasan

- Nama model `gemini-3.5-flash-lite` dicocokkan dengan dokumentasi Gemini
  (model stabil, mendukung structured output). Jika model dihentikan, ganti
  `GEMINI_MODEL` di `AsistenGemini.kt`.
- Kuota gratis Gemini terbatas. Saat kuota habis, gunakan `AsistenPalsu`
  untuk demo.
- Jangan mengirim NIM, nomor HP, nama orang, atau foto wajah ke AI. Kirim
  deskripsi kebutuhan belajar saja; layar Asisten sudah mengingatkan hal ini.
- iOS belum menerima kunci API, sehingga memakai `AsistenPalsu`. Implementasi
  Android dan desktop menjadi bukti utama Tugas 9.
- Kalau kunci API tertulis di kode dan masuk repository, nilai checkpoint
  paling tinggi hanya **Cukup** sesuai rubrik Modul 9.
