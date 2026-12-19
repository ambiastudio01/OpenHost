package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.security.SecurityUtils
import com.example.core.storage.DemoDataSeeder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DemoDataSeederTest {

    @Test
    fun resetAndLoadSeedsAllDemoSitesDatabasesLogsAndFiles() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val app = context as OpenHostApp
        val c = app.container

        val summary = c.demoDataSeeder.resetDemoData()
        assertEquals(6, summary.sitesAdded)
        assertEquals(3, summary.databasesPrepared)
        assertEquals(3, summary.mysqlProfilesAdded)
        assertEquals(12, summary.logsAdded)
        assertEquals(4, summary.dropItemsAdded)
        assertEquals(6, summary.snapshotsAdded)

        val sites = c.database.siteDao().getAllSites()
        assertEquals(6, sites.size)
        val vault = sites.firstOrNull { it.name == "Secure Files Vault" }
        assertNotNull(vault)
        assertTrue(vault!!.authEnabled)
        assertTrue(SecurityUtils.verifySecret(DemoDataSeeder.DEMO_AUTH_PASSWORD, vault.authPasswordHash, vault.authSalt))

        val dbs = c.sqliteManager.listDatabases().map { it.name }.toSet()
        assertTrue(dbs.contains("openhost_demo.sqlite"))
        assertTrue(dbs.contains("ecommerce_sample.sqlite"))
        assertTrue(dbs.contains("analytics_sample.sqlite"))

        val ecommerce = File(c.storage.databasesDir, "ecommerce_sample.sqlite")
        assertEquals(10L, c.sqliteManager.countTableRows(ecommerce, "products"))
        assertEquals(6L, c.sqliteManager.countTableRows(ecommerce, "orders"))

        val analytics = File(c.storage.databasesDir, "analytics_sample.sqlite")
        assertEquals(14L, c.sqliteManager.countTableRows(analytics, "daily_traffic"))

        assertEquals(5, c.fileTransferHandler.listSharedFiles().size)
        assertEquals(4, c.database.fileDropDao().count())
        assertEquals(12, c.database.requestLogDao().count())
        assertEquals(6, c.database.editorSnapshotDao().count())
        assertEquals(3, c.database.mysqlProfileDao().count())

        // Second call to seedIfFirstLaunch must be a no-op
        assertFalse(c.demoDataSeeder.seedIfFirstLaunch())
        // Idempotent restore adds nothing when everything is already present
        val restore = c.demoDataSeeder.loadOrRestoreDemoData()
        assertEquals(0, restore.totalAdded)
    }
}
