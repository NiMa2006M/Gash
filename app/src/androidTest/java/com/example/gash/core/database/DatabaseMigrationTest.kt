package com.example.gash.core.database

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gash.core.database.migration.DatabaseMigrations
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )


    @Test
    fun migrateFromBaselineToLatest() {
        helper.createDatabase(TEST_DB, DATABASE_BASELINE_VERSION).close()

        Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            TEST_DB
        )
            .addMigrations(*DatabaseMigrations.ALL)
            .build()
            .apply { openHelper.writableDatabase.close() }
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}