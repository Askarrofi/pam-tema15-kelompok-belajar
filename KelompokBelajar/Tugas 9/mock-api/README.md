# Mock API Kelompok Belajar

Server REST kecil tanpa dependency tambahan untuk menguji networking di Tugas 6 sampai Tugas 9.

```bash
node mock-api/server.js
```

Server berjalan di `http://localhost:8787`.

## Alamat dari aplikasi

- Android (emulator/perangkat): `http://127.0.0.1:8787` dengan `adb reverse`
- Desktop JVM: `http://127.0.0.1:8787`
- iOS Simulator: `http://127.0.0.1:8787`

Untuk Android, jalankan sekali setiap emulator/perangkat terhubung:

```bash
adb reverse tcp:8787 tcp:8787
```

## Endpoint

| Method | Endpoint | Keterangan |
|---|---|---|
| GET | `/kelompok` | Daftar semua kelompok |
| GET | `/kelompok/:id` | Detail satu kelompok |
| POST | `/kelompok` | Tambah kelompok baru, server memberi `id` |

Field wajib saat `POST`: `nama`, `lokasi`, dan `kodeMatakuliah`.

## Melihat keadaan memuat

Jalankan server dengan jeda respons:

```powershell
$env:DELAY_MS=4000
node mock-api/server.js
```

## Data

Data disimpan di memori. Setiap server dijalankan ulang, daftar kembali ke isi
`data/kelompok.json`.
