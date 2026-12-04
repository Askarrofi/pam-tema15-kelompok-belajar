# Pengembangan Aplikasi Mobile
## Tema 15 : Kelompok Belajar

<div align="center">
  <h2>Nama Anggota :</h2>
  <h2>R. Askarrofi Prabularizda Anggoro (124140070)</h2>
  <h2>Jalaludin Mufadhol Al Faruq (124140154)</h2>
  <h2>Mahawira Athaya Fikri (124140050)</h2>
</div>

## Tugas Praktikum 6 : Networking REST API dengan Ktor

Aplikasi Kelompok Belajar sekarang mengambil data kelompok dari REST API memakai
Ktor Client. Daftar dan detail kelompok dimuat dari server, form mengirim data
baru lewat `POST`, dan layar menampilkan tiga keadaan: **Memuat**, **Berhasil**,
dan **Gagal** dengan tombol **Coba lagi**.

### Alamat API

Mock API disertakan di folder [`mock-api`](./mock-api) dan berjalan di:

| Platform | Alamat |
|---|---|
| Android (emulator/perangkat lewat adb) | `http://127.0.0.1:8787` |
| Desktop JVM | `http://127.0.0.1:8787` |
| iOS Simulator | `http://localhost:8787` |

Android memakai `adb reverse` supaya `127.0.0.1:8787` di perangkat diteruskan ke
komputer yang menjalankan mock API:

```bash
adb reverse tcp:8787 tcp:8787
```

Alamat tersimpan di `shared/src/*/kotlin/com/app/kelompokbelajar/data/Alamat.*.kt`
lewat `expect/actual`, sehingga tiap platform bisa memakai alamat berbeda.

### Endpoint

| Method | Endpoint | Keterangan |
|---|---|---|
| GET | `/kelompok` | Daftar semua kelompok |
| GET | `/kelompok/:id` | Detail satu kelompok |
| POST | `/kelompok` | Menambah kelompok baru, server memberi `id` |

Contoh respons `GET /kelompok`:

```json
[
  {
    "id": 1,
    "nama": "Pejuang Mobile",
    "kodeMatakuliah": "IF25-22017",
    "namaMatakuliah": "Pengembangan Aplikasi Mobile",
    "sks": 3,
    "lokasi": "GKU1 201",
    "tautanGrup": null,
    "status": "Dibuka"
  }
]
```

Contoh body `POST /kelompok`:

```json
{
  "nama": "Kelompok Tugas Enam",
  "kodeMatakuliah": "IF25-22017",
  "namaMatakuliah": "Pengembangan Aplikasi Mobile",
  "sks": 3,
  "lokasi": "Lab PAM",
  "tautanGrup": "https://t.me/tugas6",
  "status": "Dibuka"
}
```

### Yang diterapkan

- `HttpClient` tunggal dibuat sekali di `App.kt` dan ditutup lewat
  `DisposableEffect`.
- `ContentNegotiation` dengan `Json { ignoreUnknownKeys = true }`,
  `HttpTimeout` 10 detik, dan `expectSuccess = true` di `Jaringan.kt`.
- DTO `@Serializable` (`KelompokDto`, `KelompokBaruDto`) yang dipetakan ke model
  `KelompokBelajar`. Model aplikasi tidak bergantung pada bentuk JSON server.
- Repository `Sumber<T>` dengan operasi `semua()`, `ambil(id)`, `pantau(id)`, dan
  `kirim(baru)`. Implementasi jaringan ada di `SumberKelompokJaringan`, sedangkan
  `SumberKelompokPalsu` dipakai untuk pengujian tanpa server.
- `DaftarViewModel` memakai `sealed interface DaftarUiState` (`Memuat`,
  `Berhasil`, `Gagal`) dan memanggil ulang `muat()` saat tombol **Coba lagi**
  ditekan.
- `DetailViewModel` mengambil satu kelompok berdasarkan `id` dan membedakan
  `TidakDitemukan` (HTTP 404) dari kegagalan jaringan lain.
- Form mengirim `POST` lewat repository. Navigasi kembali ke Beranda hanya
  terjadi saat `terkirim == true`; kalau gagal, isian tetap ada dan pesan error
  ditampilkan.
- Pesan kegagalan diterjemahkan per jenis error: timeout, 4xx/5xx, dan tidak ada
  koneksi (`Pesan.kt`).
- `DaftarScreen` memuat ulang daftar saat kembali dari form, sehingga data hasil
  `POST` langsung terlihat.

### Alur data

```mermaid
flowchart LR
    UI["Compose Screen"] --> VM["ViewModel"]
    VM --> S["Sumber KelompokBelajar"]
    S --> N["SumberKelompokJaringan"]
    N --> API["KelompokApi"]
    API --> K["HttpClient Ktor"]
    K --> M["Mock REST API"]
```

### Bukti screenshot

<div align="center">
  <p><b>1. Beranda - daftar kelompok berhasil dimuat dari API</b></p>
  <img src="./Bukti-Daftar.png" alt="Bukti Daftar Berhasil" width="300">

  <p><b>2. Keadaan memuat (loading) saat menunggu respons server</b></p>
  <img src="./Bukti-Memuat.png" alt="Bukti Keadaan Memuat" width="300">

  <p><b>3. Keadaan gagal dengan tombol Coba lagi</b></p>
  <img src="./Bukti-Gagal.png" alt="Bukti Keadaan Gagal" width="300">

  <p><b>4. Detail kelompok - diambil dari GET /kelompok/:id</b></p>
  <img src="./Bukti-Detail.png" alt="Bukti Detail" width="300">

  <p><b>5. Form tambah kelompok</b></p>
  <img src="./Bukti-Form.png" alt="Bukti Form" width="300">

  <p><b>6. Daftar setelah POST berhasil</b></p>
  <img src="./Bukti-Post.png" alt="Bukti Setelah POST" width="300">
</div>

### Menjalankan

1. Jalankan mock API dari folder `KelompokBelajar/Tugas 6`:

   ```bash
   node mock-api/server.js
   ```

2. Untuk Android, teruskan port mock API ke emulator/perangkat:

   ```bash
   adb reverse tcp:8787 tcp:8787
   ```

3. Jalankan aplikasi:

   ```bash
   # Android
   ./gradlew :androidApp:assembleDebug

   # Desktop
   ./gradlew :desktopApp:run
   ```

Untuk memperlama keadaan **Memuat** saat pengambilan screenshot, jalankan server
dengan jeda respons:

```powershell
$env:DELAY_MS=4000
node mock-api/server.js
```

Data mock API disimpan di memori. Setiap server dijalankan ulang, daftar kembali
ke isi `mock-api/data/kelompok.json`.

### Pengujian yang dilakukan

- Daftar berhasil dimuat dari `GET /kelompok`.
- Detail berhasil dimuat dari `GET /kelompok/:id`.
- Form berhasil mengirim `POST /kelompok`, kembali ke Beranda, dan daftar
  langsung menampilkan kelompok baru.
- Saat server dimatikan, layar menampilkan pesan gagal dan tombol **Coba lagi**.
  Setelah server dinyalakan lagi, tombol tersebut memuat ulang daftar dengan
  berhasil.
- Saat `POST` gagal, aplikasi tetap di form, isian tidak hilang, dan pesan error
  ditampilkan.
