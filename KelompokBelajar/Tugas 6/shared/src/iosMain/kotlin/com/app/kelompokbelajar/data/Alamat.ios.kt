package com.app.kelompokbelajar.data

/*
 * iOS Simulator berbagi jaringan dengan komputer, jadi localhost langsung
 * menuju mock API. Info.plist memberi pengecualian ATS untuk localhost supaya
 * permintaan HTTP lokal tidak diblokir.
 */
actual val BASE_URL: String = "http://localhost:8787"
