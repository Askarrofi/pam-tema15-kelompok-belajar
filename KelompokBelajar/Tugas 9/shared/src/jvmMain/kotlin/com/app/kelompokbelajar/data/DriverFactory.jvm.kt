package com.app.kelompokbelajar.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.app.kelompokbelajar.db.KelompokBelajarDb
import java.util.Properties

actual class DriverFactory {
    actual fun createDriver(): SqlDriver =
        JdbcSqliteDriver("jdbc:sqlite:kelompokbelajar.db", Properties(), KelompokBelajarDb.Schema)
}
