package com.app.kelompokbelajar.data

/*
 * Emulator/perangkat Android memakai adb reverse supaya alamat 127.0.0.1 di
 * perangkat diteruskan ke mock API di komputer:
 *
 *   adb reverse tcp:8787 tcp:8787
 */
actual val BASE_URL: String = "http://127.0.0.1:8787"
