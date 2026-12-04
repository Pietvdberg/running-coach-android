package io.github.pietvdberg.runningcoach

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InMemorySQLiteTest {
    @Test fun completeReplacementKeepsOneSnapshotAndRollbackPreservesTheLastCommit() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        SQLiteStateStore(context, null).use { store ->
            assertNull(store.read())
            store.write("first complete state")
            store.write("second complete state")
            assertEquals("second complete state", store.read())
            val db = store.writableDatabase
            db.rawQuery("SELECT COUNT(*) FROM snapshot", null).use { it.moveToFirst(); assertEquals(1, it.getInt(0)) }
            // A real SQLite trigger rejects the replacement inside the adapter's transaction.
            db.execSQL("CREATE TRIGGER reject_update BEFORE INSERT ON snapshot BEGIN SELECT RAISE(ABORT, 'simulated disk failure'); END")
            assertThrows(RuntimeException::class.java) { store.write("must not be visible") }
            assertEquals("second complete state", store.read())
            db.execSQL("DROP TRIGGER reject_update")
            store.write("recovered complete state")
            assertEquals("recovered complete state", store.read())
        }
        SQLiteStateStore(context, null).use { assertNull(it.read()) }
    }
}
