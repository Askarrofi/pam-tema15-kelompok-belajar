package com.app.kelompokbelajar.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.app.kelompokbelajar.db.KelompokBelajarDb

actual class DriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(KelompokBelajarDb.Schema, "kelompokbelajar.db")
}
