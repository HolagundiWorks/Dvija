package com.hcworks.madhvadvija.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Spec section 17, acceptance test 12 (part): the Room schema matches the exported version 1 schema. This fails if an
 * entity changes without a version bump and a migration. Migration tests for later versions go next to this one.
 */
@RunWith(AndroidJUnit4::class)
class SchemaBaselineTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        PracticeDatabase::class.java,
    )

    @Test
    fun versionOneSchemaMatchesTheExportedSchema() {
        helper.createDatabase(DB_NAME, 1).close()
        helper.runMigrationsAndValidate(DB_NAME, 1, true).close()
    }

    private companion object {
        const val DB_NAME = "schema-baseline-test"
    }
}
