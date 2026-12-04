package com.app.kelompokbelajar.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.app.kelompokbelajar.db.KelompokBelajarDb

actual class DriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(KelompokBelajarDb.Schema, context, "kelompokbelajar.db")
}
