# Pengembangan Aplikasi Mobile
## Tema 15 : Kelompok Belajar

<div align="center">
  <h2>Nama Anggota :</h2>
  <h2>R. Askarrofi Prabularizda Anggoro (124140070)</h2>
  <h2>Jalaludin Mufadhol Al Faruq (124140154)</h2>
  <h2>Mahawira Athaya Fikri (124140050)</h2>
</div>

## Tugas Praktikum 5 : Navigasi Antar Layar

Aplikasi Kelompok Belajar sekarang memakai navigasi Compose Multiplatform dengan
lima rute bertipe, layar detail yang memuat datanya sendiri berdasarkan `id`, dan
menu bawah tiga tab tanpa menumpuk back stack.

### Yang diterapkan

- `NavHost` dan `rememberNavController()` di `App.kt`.
- Rute bertipe `@Serializable`: `RuteBeranda`, `RuteDetail(id)`, `RuteForm`,
  `RuteAsisten`, dan `RuteProfil`.
- Layar hanya menerima event berupa lambda (`bukaDetail`, `bukaForm`, `selesai`,
  `kembali`), bukan `NavController`.
- `DetailViewModel` mengambil `KelompokBelajar` dari `PenyimpananKelompok`
  berdasarkan `id`, lalu menampilkan tiga keadaan: `Memuat`, `Ada`, dan
  `TidakDitemukan`.
- Menu bawah Beranda, Asisten, dan Profil memakai `NavigationBar` beserta
  `pindahTab` dengan `popUpTo`, `saveState`, `launchSingleTop`, dan `restoreState`.
- Setelah form tersimpan, `LaunchedEffect` memanggil `selesai()` sehingga pengguna
  kembali ke Beranda.

### Peta navigasi

```mermaid
flowchart LR
    B["RuteBeranda<br/>Daftar kelompok"]
    D["RuteDetail(id)<br/>Detail kelompok"]
    F["RuteForm<br/>Tambah kelompok"]
    A["RuteAsisten<br/>Asisten AI"]
    P["RuteProfil<br/>Profil"]

    B -- "ketuk kartu, membawa id: Int" --> D
    B -- "tombol +" --> F
    F -- "data tersimpan, popBackStack()" --> B
    D -- "tombol Kembali, popBackStack()" --> B
    B -- "tab Beranda" --> A
    A -- "tab Asisten" --> B
    B -- "tab Beranda" --> P
    P -- "tab Profil" --> B
```

| Rute | Layar | Dibuka dari | Data yang dibawa |
|---|---|---|---|
| `RuteBeranda` | Daftar kelompok | Tab Beranda, layar pertama | - |
| `RuteDetail(id)` | Detail satu kelompok | Ketuk kartu di daftar | `id: Int` |
| `RuteForm` | Form tambah kelompok | Tombol `+` di daftar | - |
| `RuteAsisten` | Asisten AI (sementara) | Tab Asisten | - |
| `RuteProfil` | Profil dan pengaturan (sementara) | Tab Profil | - |

### Bukti screenshot

<div align="center">
  <p><b>1. Beranda - daftar kelompok</b></p>
  <img src="./Bukti1.png" alt="Bukti Beranda" width="300">

  <p><b>2. Detail kelompok - dimuat dari id</b></p>
  <img src="./Bukti2.png" alt="Bukti Detail" width="300">

  <p><b>3. Form tambah kelompok</b></p>
  <img src="./Bukti3.png" alt="Bukti Form" width="300">

  <p><b>4. Tab Asisten</b></p>
  <img src="./Bukti4.png" alt="Bukti Asisten" width="300">

  <p><b>5. Tab Profil</b></p>
  <img src="./Bukti5.png" alt="Bukti Profil" width="300">
</div>

### Menjalankan

```bash
# Android
./gradlew :androidApp:assembleDebug

# Desktop
./gradlew :desktopApp:run
```

Tombol Kembali sistem hanya tersedia di emulator atau perangkat Android.
