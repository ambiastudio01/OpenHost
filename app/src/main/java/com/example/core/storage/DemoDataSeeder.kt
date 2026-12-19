package com.example.core.storage

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.core.security.SecurityUtils
import com.example.database.AppSettingEntity
import com.example.database.EditorSnapshotEntity
import com.example.database.FileDropItemEntity
import com.example.database.MysqlProfileEntity
import com.example.database.OpenHostDatabase
import com.example.database.RequestLogEntity
import com.example.database.SiteEntity
import com.example.database.SqliteManager
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * Populates a complete English-only demo dataset across OpenHost so users can
 * manually test websites, SQLite/MySQL clients, Transfer, File Drop, Request Inspector,
 * and Code Editor history without manual setup.
 *
 * Security notes:
 * - Never auto-starts any server ports.
 * - Basic Auth demo password is PBKDF2-HMAC-SHA256 hashed via [SecurityUtils.hashSecret].
 * - MySQL/MariaDB saved profiles never store passwords (session-only by design).
 */
class DemoDataSeeder(
    private val storage: WorkspaceStorage,
    private val database: OpenHostDatabase,
    private val sqliteManager: SqliteManager
) {
    private val mutex = Mutex()

    data class SeedSummary(
        val sitesAdded: Int,
        val databasesPrepared: Int,
        val mysqlProfilesAdded: Int,
        val logsAdded: Int,
        val dropItemsAdded: Int,
        val snapshotsAdded: Int
    ) {
        val totalAdded: Int
            get() = sitesAdded + databasesPrepared + mysqlProfilesAdded + logsAdded + dropItemsAdded + snapshotsAdded
    }

    suspend fun seedIfFirstLaunch(): Boolean = mutex.withLock {
        val alreadySeeded = database.appSettingsDao().get(KEY_DEMO_SEEDED) == "true"
        if (alreadySeeded) return@withLock false
        loadOrRestoreLocked()
        true
    }

    suspend fun loadOrRestoreDemoData(): SeedSummary = mutex.withLock {
        loadOrRestoreLocked()
    }

    suspend fun resetDemoData(): SeedSummary = mutex.withLock {
        // Clean demo site folders (preserve any custom non-demo folders)
        DEMO_SITE_FOLDERS.forEach { folderName ->
            File(storage.sitesDir, folderName).deleteRecursively()
        }
        // Clean demo SQLite databases
        DEMO_DB_FILES.forEach { dbName ->
            val file = File(storage.databasesDir, dbName)
            sqliteManager.deleteDatabase(file)
        }
        // Clean demo File Drop & Transfer files
        DemoSiteTemplates.dropFiles.forEach { drop ->
            File(storage.fileDropDir, drop.name).takeIf { it.exists() }?.delete()
        }
        DemoSiteTemplates.transferFiles.forEach { tf ->
            File(storage.transferDir, tf.relativePath).takeIf { it.exists() }?.delete()
        }
        // Clear Room tables populated by demo pack
        database.siteDao().clearAll()
        database.requestLogDao().clearAll()
        database.fileDropDao().clearAll()
        database.editorSnapshotDao().clearAll()
        database.mysqlProfileDao().clearAll()
        database.appSettingsDao().put(AppSettingEntity(KEY_DEMO_SEEDED, "false"))

        loadOrRestoreLocked()
    }

    private suspend fun loadOrRestoreLocked(): SeedSummary {
        storage.ensureDefaultContent()

        val sitesAdded = seedDemoSites()
        val dbsPrepared = seedDemoDatabases()
        val mysqlAdded = seedMysqlProfiles()
        seedTransferFiles()
        val dropAdded = seedFileDropItems()
        val logsAdded = seedRequestLogs()
        val snapshotsAdded = seedEditorSnapshots()
        database.appSettingsDao().put(AppSettingEntity(KEY_DEMO_SEEDED, "true"))

        return SeedSummary(
            sitesAdded = sitesAdded,
            databasesPrepared = dbsPrepared,
            mysqlProfilesAdded = mysqlAdded,
            logsAdded = logsAdded,
            dropItemsAdded = dropAdded,
            snapshotsAdded = snapshotsAdded
        )
    }

    private suspend fun seedDemoSites(): Int {
        var added = 0
        val existingSites = database.siteDao().getAllSites()
        val existingNames = existingSites.map { it.name.lowercase() }.toSet()

        // Ensure Default Site files and row exist
        if ("default site" !in existingNames) {
            database.siteDao().insertSite(
                SiteEntity(
                    name = "Default Site",
                    port = 8080,
                    rootPath = storage.defaultSiteDir.canonicalPath,
                    bindLan = false,
                    spaFallback = false,
                    custom404Path = "404.html",
                    directoryListing = true,
                    corsEnabled = true,
                    gzipEnabled = true,
                    liveReload = true,
                    isActive = true
                )
            )
            added++
        }

        // 1. HTML/CSS Portfolio & Dashboard (:8081)
        val portfolioDir = writeSiteFiles("portfolio-html", DemoSiteTemplates.portfolioFiles)
        if ("portfolio html" !in existingNames) {
            database.siteDao().insertSite(
                SiteEntity(
                    name = "Portfolio HTML",
                    port = 8081,
                    rootPath = portfolioDir.canonicalPath,
                    directoryListing = false,
                    corsEnabled = true,
                    gzipEnabled = true,
                    liveReload = true,
                    isActive = true
                )
            )
            added++
        }

        // 2. PHP REST API (:8082)
        val phpApiDir = writeSiteFiles("php-rest-api", DemoSiteTemplates.phpApiFiles)
        if ("php rest api" !in existingNames) {
            database.siteDao().insertSite(
                SiteEntity(
                    name = "PHP REST API",
                    port = 8082,
                    rootPath = phpApiDir.canonicalPath,
                    directoryListing = false,
                    corsEnabled = true,
                    gzipEnabled = true,
                    liveReload = false,
                    isActive = true
                )
            )
            added++
        }

        // 3. SQLite Guestbook PHP (:8083)
        val guestbookDir = writeSiteFiles("sqlite-guestbook", DemoSiteTemplates.guestbookFiles)
        seedSiteGuestbookSqlite(File(guestbookDir, "guestbook.sqlite"))
        if ("sqlite guestbook" !in existingNames) {
            database.siteDao().insertSite(
                SiteEntity(
                    name = "SQLite Guestbook",
                    port = 8083,
                    rootPath = guestbookDir.canonicalPath,
                    directoryListing = false,
                    corsEnabled = false,
                    gzipEnabled = true,
                    liveReload = false,
                    isActive = true
                )
            )
            added++
        }

        // 4. React-style SPA & Custom 404 (:8084)
        val spaDir = writeSiteFiles("spa-notes-app", DemoSiteTemplates.spaFiles)
        if ("spa notes app" !in existingNames) {
            database.siteDao().insertSite(
                SiteEntity(
                    name = "SPA Notes App",
                    port = 8084,
                    rootPath = spaDir.canonicalPath,
                    spaFallback = true,
                    custom404Path = "404.html",
                    directoryListing = false,
                    corsEnabled = true,
                    gzipEnabled = true,
                    liveReload = true,
                    isActive = true
                )
            )
            added++
        }

        // 5. Password-protected Basic Auth & Directory Listing (:8090)
        val vaultDir = writeSiteFiles("secure-files-vault", DemoSiteTemplates.vaultFiles)
        if ("secure files vault" !in existingNames) {
            val hashed = SecurityUtils.hashSecret(DEMO_AUTH_PASSWORD)
            database.siteDao().insertSite(
                SiteEntity(
                    name = "Secure Files Vault",
                    port = 8090,
                    rootPath = vaultDir.canonicalPath,
                    directoryListing = true,
                    corsEnabled = false,
                    gzipEnabled = true,
                    liveReload = false,
                    authEnabled = true,
                    authUsername = DEMO_AUTH_USERNAME,
                    authPasswordHash = hashed.hashBase64,
                    authSalt = hashed.saltBase64,
                    isActive = true
                )
            )
            added++
        }

        return added
    }

    private fun writeSiteFiles(folderName: String, files: List<DemoSiteTemplates.DemoFile>): File {
        val dir = File(storage.sitesDir, folderName).apply { mkdirs() }
        files.forEach { fileDef ->
            val target = File(dir, fileDef.relativePath)
            target.parentFile?.mkdirs()
            if (!target.exists()) {
                target.writeText(fileDef.content)
            }
        }
        return dir
    }

    private fun seedDemoDatabases(): Int {
        var prepared = 0

        // 1. openhost_demo.sqlite (expanded with guestbook, notes, site_settings)
        val demoDb = File(storage.databasesDir, "openhost_demo.sqlite")
        if (!demoDb.exists()) {
            sqliteManager.createDatabase(demoDb.name)
            prepared++
        }
        seedOpenHostDemoDb(demoDb)

        // 2. ecommerce_sample.sqlite (categories, products, customers, orders)
        val ecommerceDb = File(storage.databasesDir, "ecommerce_sample.sqlite")
        if (!ecommerceDb.exists()) {
            sqliteManager.createDatabase(ecommerceDb.name)
            prepared++
        }
        seedEcommerceDb(ecommerceDb)

        // 3. analytics_sample.sqlite (daily_traffic, endpoints, events)
        val analyticsDb = File(storage.databasesDir, "analytics_sample.sqlite")
        if (!analyticsDb.exists()) {
            sqliteManager.createDatabase(analyticsDb.name)
            prepared++
        }
        seedAnalyticsDb(analyticsDb)

        return prepared
    }

    private fun seedSiteGuestbookSqlite(dbFile: File) {
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    author TEXT NOT NULL,
                    message TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                );
                """.trimIndent()
            )
            if (tableCount(db, "entries") == 0) {
                listOf(
                    "Maya Lin" to "Tested local hosting over Wi-Fi and it loaded instantly.",
                    "Daniel Brooks" to "Clean SQLite schema viewer with export support.",
                    "Aisha Rahman" to "Great tool for offline API prototyping on Android."
                ).forEach { (author, msg) ->
                    db.insert("entries", null, ContentValues().apply {
                        put("author", author)
                        put("message", msg)
                    })
                }
            }
        }
    }

    private fun seedOpenHostDemoDb(dbFile: File) {
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS guestbook (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    author TEXT NOT NULL,
                    message TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                );
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    category TEXT NOT NULL,
                    body TEXT NOT NULL,
                    updated_at TEXT DEFAULT CURRENT_TIMESTAMP
                );
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS site_settings (
                    setting_key TEXT PRIMARY KEY,
                    setting_value TEXT NOT NULL,
                    description TEXT
                );
                """.trimIndent()
            )

            if (tableCount(db, "guestbook") < 2) {
                listOf(
                    "OpenHost" to "Welcome to your on-device SQLite database!",
                    "Hannah Carter" to "Loaded the portfolio demo on port 8081 without issues.",
                    "Omar Farooq" to "Live Reload works nicely after saving changes in Code tab.",
                    "Lucas Meyer" to "Used Request Inspector to verify Authorization redaction.",
                    "Sofia Alvarez" to "File Drop received my CSV report in under a second.",
                    "Noah Patel" to "Basic Auth challenge verified with PBKDF2 hashing."
                ).forEach { (author, msg) ->
                    db.insert("guestbook", null, ContentValues().apply {
                        put("author", author)
                        put("message", msg)
                    })
                }
            }
            if (tableCount(db, "notes") == 0) {
                listOf(
                    Triple("Launch Sequence", "Ops", "Keep localhost mode default for safe offline testing."),
                    Triple("SPA Fallback Check", "Frontend", "Toggle SPA Fallback off to verify custom 404.html rendering."),
                    Triple("SQL Export Routine", "Database", "Run Export SQL before resetting demo data if you edited rows."),
                    Triple("LAN Transfer Security", "Security", "Set a temporary session PIN and 1-hour expiry on shared Wi-Fi."),
                    Triple("PHP Build Notes", "Runtime", "Compile native libphp.so with NDK r27+ to enable live PHP execution.")
                ).forEach { (title, cat, body) ->
                    db.insert("notes", null, ContentValues().apply {
                        put("title", title)
                        put("category", cat)
                        put("body", body)
                    })
                }
            }
            if (tableCount(db, "site_settings") == 0) {
                listOf(
                    Triple("default_port", "8080", "Primary HTTP listening port"),
                    Triple("bind_mode", "localhost", "Default network interface binding"),
                    Triple("gzip_enabled", "true", "Compress eligible text responses"),
                    Triple("cors_origin", "*", "Cross-origin policy for local dev"),
                    Triple("cache_max_age", "60", "Default Cache-Control max-age seconds"),
                    Triple("max_upload_mb", "32", "Maximum File Drop upload size")
                ).forEach { (k, v, d) ->
                    db.insertWithOnConflict("site_settings", null, ContentValues().apply {
                        put("setting_key", k)
                        put("setting_value", v)
                        put("description", d)
                    }, SQLiteDatabase.CONFLICT_IGNORE)
                }
            }
        }
    }

    private fun seedEcommerceDb(dbFile: File) {
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
            db.execSQL("CREATE TABLE IF NOT EXISTS categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, slug TEXT UNIQUE NOT NULL);")
            db.execSQL("CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT, sku TEXT UNIQUE NOT NULL, name TEXT NOT NULL, category_id INTEGER, price REAL NOT NULL, stock INTEGER NOT NULL);")
            db.execSQL("CREATE TABLE IF NOT EXISTS customers (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, email TEXT UNIQUE NOT NULL, city TEXT NOT NULL);")
            db.execSQL("CREATE TABLE IF NOT EXISTS orders (id INTEGER PRIMARY KEY AUTOINCREMENT, order_no TEXT UNIQUE NOT NULL, customer_id INTEGER, product_id INTEGER, quantity INTEGER NOT NULL, total REAL NOT NULL, status TEXT NOT NULL);")

            if (tableCount(db, "categories") == 0) {
                listOf("Accessories" to "accessories", "Storage" to "storage", "Input Devices" to "input-devices", "Networking" to "networking")
                    .forEach { (name, slug) ->
                        db.insert("categories", null, ContentValues().apply { put("name", name); put("slug", slug) })
                    }
            }
            if (tableCount(db, "products") == 0) {
                data class ProductSeed(val sku: String, val name: String, val categoryId: Int, val price: Double, val stock: Int)
                listOf(
                    ProductSeed("OH-101", "USB-C Hub Pro", 1, 49.00, 24),
                    ProductSeed("OH-102", "Braided Thunderbolt Cable", 1, 24.50, 58),
                    ProductSeed("OH-103", "Laptop Cooling Stand", 1, 39.00, 17),
                    ProductSeed("OH-201", "NVMe M.2 Enclosure", 2, 34.99, 41),
                    ProductSeed("OH-202", "1TB Portable SSD", 2, 89.00, 15),
                    ProductSeed("OH-203", "MicroSD UHS-II Reader", 2, 18.00, 64),
                    ProductSeed("OH-301", "Mechanical Macro Keypad", 3, 79.50, 12),
                    ProductSeed("OH-302", "Low-Profile Wireless Mouse", 3, 54.00, 29),
                    ProductSeed("OH-401", "Travel Wi-Fi 6 Router", 4, 95.00, 9),
                    ProductSeed("OH-402", "2.5G Ethernet Adapter", 4, 32.00, 33)
                ).forEach { row ->
                    db.insert("products", null, ContentValues().apply {
                        put("sku", row.sku)
                        put("name", row.name)
                        put("category_id", row.categoryId)
                        put("price", row.price)
                        put("stock", row.stock)
                    })
                }
            }
            if (tableCount(db, "customers") == 0) {
                listOf(
                    Triple("Elena Rostova", "elena@example.test", "Austin"),
                    Triple("Marcus Vance", "marcus@example.test", "Seattle"),
                    Triple("Priya Nair", "priya@example.test", "Toronto"),
                    Triple("Kenji Sato", "kenji@example.test", "Tokyo"),
                    Triple("Liam O'Connor", "liam@example.test", "Dublin")
                ).forEach { (name, email, city) ->
                    db.insert("customers", null, ContentValues().apply {
                        put("full_name", name)
                        put("email", email)
                        put("city", city)
                    })
                }
            }
            if (tableCount(db, "orders") == 0) {
                data class OrderSeed(val orderNo: String, val customerId: Int, val productId: Int, val quantity: Int, val total: Double, val status: String)
                listOf(
                    OrderSeed("ORD-2401", 1, 1, 2, 98.00, "paid"),
                    OrderSeed("ORD-2402", 2, 5, 1, 89.00, "shipped"),
                    OrderSeed("ORD-2403", 3, 7, 1, 79.50, "delivered"),
                    OrderSeed("ORD-2404", 4, 9, 1, 95.00, "pending"),
                    OrderSeed("ORD-2405", 5, 4, 3, 104.97, "paid"),
                    OrderSeed("ORD-2406", 1, 10, 2, 64.00, "delivered")
                ).forEach { row ->
                    db.insert("orders", null, ContentValues().apply {
                        put("order_no", row.orderNo)
                        put("customer_id", row.customerId)
                        put("product_id", row.productId)
                        put("quantity", row.quantity)
                        put("total", row.total)
                        put("status", row.status)
                    })
                }
            }
        }
    }

    private fun seedAnalyticsDb(dbFile: File) {
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
            db.execSQL("CREATE TABLE IF NOT EXISTS daily_traffic (day TEXT PRIMARY KEY, requests INTEGER NOT NULL, unique_clients INTEGER NOT NULL, errors INTEGER NOT NULL, avg_latency_ms REAL NOT NULL);")
            db.execSQL("CREATE TABLE IF NOT EXISTS endpoints (path TEXT PRIMARY KEY, method TEXT NOT NULL, hits INTEGER NOT NULL, p95_ms INTEGER NOT NULL);")
            db.execSQL("CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, event_name TEXT NOT NULL, site_name TEXT NOT NULL, payload_json TEXT NOT NULL, created_at TEXT DEFAULT CURRENT_TIMESTAMP);")

            if (tableCount(db, "daily_traffic") == 0) {
                for (d in 5..18) {
                    val day = "2026-12-%02d".format(d)
                    val reqs = 420 + (d * 37) % 280
                    db.insert("daily_traffic", null, ContentValues().apply {
                        put("day", day)
                        put("requests", reqs)
                        put("unique_clients", 6 + (d % 9))
                        put("errors", d % 4)
                        put("avg_latency_ms", 11.5 + (d % 7) * 1.4)
                    })
                }
            }
            if (tableCount(db, "endpoints") == 0) {
                data class EndpointSeed(val path: String, val method: String, val hits: Int, val p95Ms: Int)
                listOf(
                    EndpointSeed("/", "GET", 1240, 12),
                    EndpointSeed("/status.json", "GET", 890, 6),
                    EndpointSeed("/api/products", "GET", 540, 18),
                    EndpointSeed("/api/orders", "POST", 118, 42),
                    EndpointSeed("/data/notes.json", "GET", 305, 9),
                    EndpointSeed("/reports/q4-summary.csv", "GET", 64, 21)
                ).forEach { row ->
                    db.insert("endpoints", null, ContentValues().apply {
                        put("path", row.path)
                        put("method", row.method)
                        put("hits", row.hits)
                        put("p95_ms", row.p95Ms)
                    })
                }
            }
            if (tableCount(db, "events") == 0) {
                listOf(
                    Triple("site.started", "Default Site", """{"port":8080,"mode":"localhost"}"""),
                    Triple("file.saved", "Portfolio HTML", """{"file":"styles.css","bytes":1642}"""),
                    Triple("auth.challenge", "Secure Files Vault", """{"status":401,"ip":"192.168.1.38"}"""),
                    Triple("auth.success", "Secure Files Vault", """{"user":"demo","method":"Basic"}"""),
                    Triple("drop.received", "File Drop", """{"file":"field-notes.txt","bytes":128}"""),
                    Triple("transfer.download", "Wi-Fi Transfer", """{"file":"inventory-sample.csv"}"""),
                    Triple("sql.query", "openhost_demo.sqlite", """{"rows":6,"elapsed_ms":3}"""),
                    Triple("spa.fallback", "SPA Notes App", """{"route":"/notes/1","served":"index.html"}"""),
                    Triple("api.request", "PHP REST API", """{"path":"/api/products","status":200}"""),
                    Triple("snapshot.created", "Default Site", """{"file":"index.html","note":"Dark theme"}""")
                ).forEach { (name, site, payload) ->
                    db.insert("events", null, ContentValues().apply {
                        put("event_name", name)
                        put("site_name", site)
                        put("payload_json", payload)
                    })
                }
            }
        }
    }

    private suspend fun seedMysqlProfiles(): Int {
        if (database.mysqlProfileDao().count() > 0) return 0
        val profiles = listOf(
            MysqlProfileEntity(
                label = "Localhost MariaDB",
                host = "127.0.0.1",
                port = 3306,
                databaseName = "openhost_app",
                username = "root",
                useTls = false
            ),
            MysqlProfileEntity(
                label = "LAN Dev MySQL 8",
                host = "192.168.1.50",
                port = 3306,
                databaseName = "shop_dev",
                username = "developer",
                useTls = false
            ),
            MysqlProfileEntity(
                label = "Staging Cloud DB (TLS)",
                host = "db.staging.example.internal",
                port = 3306,
                databaseName = "analytics_stage",
                username = "readonly_user",
                useTls = true
            )
        )
        profiles.forEach { database.mysqlProfileDao().upsert(it) }
        return profiles.size
    }

    private fun seedTransferFiles(): Int {
        var written = 0
        DemoSiteTemplates.transferFiles.forEach { tf ->
            val target = File(storage.transferDir, tf.relativePath)
            if (!target.exists()) {
                target.writeText(tf.content)
                written++
            }
        }
        return written
    }

    private suspend fun seedFileDropItems(): Int {
        if (database.fileDropDao().count() > 0) return 0
        val now = System.currentTimeMillis()
        var added = 0
        DemoSiteTemplates.dropFiles.forEach { drop ->
            val file = File(storage.fileDropDir, drop.name)
            file.writeText(drop.content)
            database.fileDropDao().insert(
                FileDropItemEntity(
                    originalName = drop.name,
                    storedPath = file.canonicalPath,
                    mimeType = drop.mimeType,
                    sizeBytes = file.length(),
                    senderIp = drop.senderIp,
                    receivedAt = now - drop.minutesAgo * 60_000L
                )
            )
            added++
        }
        return added
    }

    private suspend fun seedRequestLogs(): Int {
        if (database.requestLogDao().count() > 0) return 0
        val now = System.currentTimeMillis()
        val logs = listOf(
            RequestLogEntity(
                siteName = "Default Site", method = "GET", path = "/",
                headersJson = """{"Host":"127.0.0.1:8080","Accept":"text/html","User-Agent":"Mozilla/5.0"}""",
                statusCode = 200, latencyMs = 6, clientIp = "127.0.0.1", contentType = "text/html",
                timestamp = now - 60_000L
            ),
            RequestLogEntity(
                siteName = "Default Site", method = "GET", path = "/status.json",
                headersJson = """{"Host":"127.0.0.1:8080","Accept":"application/json"}""",
                statusCode = 200, latencyMs = 4, clientIp = "127.0.0.1", contentType = "application/json",
                timestamp = now - 120_000L
            ),
            RequestLogEntity(
                siteName = "Portfolio HTML", method = "GET", path = "/metrics.json",
                headersJson = """{"Host":"192.168.1.12:8081","Accept":"application/json"}""",
                statusCode = 200, latencyMs = 9, clientIp = "192.168.1.24", contentType = "application/json",
                timestamp = now - 180_000L
            ),
            RequestLogEntity(
                siteName = "PHP REST API", method = "OPTIONS", path = "/api/orders",
                headersJson = """{"Host":"192.168.1.12:8082","Origin":"http://localhost:5173","Access-Control-Request-Method":"POST"}""",
                statusCode = 204, latencyMs = 5, clientIp = "192.168.1.38",
                timestamp = now - 240_000L
            ),
            RequestLogEntity(
                siteName = "PHP REST API", method = "POST", path = "/api/orders",
                queryString = "api_key=[REDACTED]",
                headersJson = """{"Host":"192.168.1.12:8082","Content-Type":"application/json","Authorization":"[REDACTED]","X-Api-Key":"[REDACTED]"}""",
                bodyPreview = """{"sku":"OH-101","quantity":2,"note":"Express delivery"}""",
                statusCode = 201, latencyMs = 46, clientIp = "192.168.1.38", contentType = "application/json",
                timestamp = now - 310_000L
            ),
            RequestLogEntity(
                siteName = "PHP REST API", method = "POST", path = "/api/login",
                headersJson = """{"Host":"127.0.0.1:8082","Content-Type":"application/json","Cookie":"[REDACTED]"}""",
                bodyPreview = """{"username":"demo","password":"[REDACTED]"}""",
                statusCode = 200, latencyMs = 31, clientIp = "127.0.0.1", contentType = "application/json",
                timestamp = now - 420_000L
            ),
            RequestLogEntity(
                siteName = "PHP REST API", method = "PUT", path = "/api/products/1",
                headersJson = """{"Host":"127.0.0.1:8082","Content-Type":"application/json","Authorization":"[REDACTED]"}""",
                bodyPreview = """{"price":45.00,"stock":30}""",
                statusCode = 200, latencyMs = 28, clientIp = "127.0.0.1", contentType = "application/json",
                timestamp = now - 540_000L
            ),
            RequestLogEntity(
                siteName = "PHP REST API", method = "DELETE", path = "/api/orders/2404",
                headersJson = """{"Host":"127.0.0.1:8082","Authorization":"[REDACTED]"}""",
                statusCode = 204, latencyMs = 19, clientIp = "127.0.0.1",
                timestamp = now - 690_000L
            ),
            RequestLogEntity(
                siteName = "SPA Notes App", method = "GET", path = "/notes/1",
                headersJson = """{"Host":"127.0.0.1:8084","Accept":"text/html"}""",
                statusCode = 200, latencyMs = 7, clientIp = "127.0.0.1", contentType = "text/html",
                timestamp = now - 820_000L
            ),
            RequestLogEntity(
                siteName = "Secure Files Vault", method = "GET", path = "/docs/",
                headersJson = """{"Host":"192.168.1.12:8090","Accept":"text/html"}""",
                statusCode = 401, latencyMs = 12, clientIp = "192.168.1.38",
                timestamp = now - 960_000L
            ),
            RequestLogEntity(
                siteName = "Default Site", method = "GET", path = "/missing-page.html",
                headersJson = """{"Host":"127.0.0.1:8080","Accept":"text/html"}""",
                statusCode = 404, latencyMs = 5, clientIp = "127.0.0.1", contentType = "text/html",
                timestamp = now - 1_140_000L
            ),
            RequestLogEntity(
                siteName = "SQLite Guestbook", method = "POST", path = "/index.php",
                headersJson = """{"Host":"127.0.0.1:8083","Content-Type":"application/x-www-form-urlencoded"}""",
                bodyPreview = "author=Maya&message=Testing+OpenHost+inspector+logs",
                statusCode = 500, latencyMs = 182, clientIp = "127.0.0.1",
                timestamp = now - 1_400_000L
            )
        )
        logs.forEach { database.requestLogDao().insert(it) }
        return logs.size
    }

    private suspend fun seedEditorSnapshots(): Int {
        if (database.editorSnapshotDao().count() > 0) return 0
        val now = System.currentTimeMillis()
        val defaultIndex = File(storage.defaultSiteDir, "index.html")
        val defaultApi = File(storage.defaultSiteDir, "api.php")
        val phpApiIndex = File(storage.sitesDir, "php-rest-api/index.php")

        val snaps = buildList {
            if (defaultIndex.exists()) {
                add(
                    EditorSnapshotEntity(
                        filePath = defaultIndex.canonicalPath,
                        content = DemoSiteTemplates.defaultIndexV1,
                        savedAt = now - 7_200_000L,
                        note = "Initial HTML scaffold"
                    )
                )
                add(
                    EditorSnapshotEntity(
                        filePath = defaultIndex.canonicalPath,
                        content = DemoSiteTemplates.defaultIndexV2,
                        savedAt = now - 3_600_000L,
                        note = "Added dark theme styling"
                    )
                )
                add(
                    EditorSnapshotEntity(
                        filePath = defaultIndex.canonicalPath,
                        content = defaultIndex.readText(),
                        savedAt = now - 900_000L,
                        note = "Added api.php link and GPL badge"
                    )
                )
            }
            if (defaultApi.exists()) {
                add(
                    EditorSnapshotEntity(
                        filePath = defaultApi.canonicalPath,
                        content = DemoSiteTemplates.defaultApiV1,
                        savedAt = now - 5_400_000L,
                        note = "Minimal JSON health endpoint"
                    )
                )
                add(
                    EditorSnapshotEntity(
                        filePath = defaultApi.canonicalPath,
                        content = DemoSiteTemplates.defaultApiV2,
                        savedAt = now - 1_800_000L,
                        note = "Added ISO timestamp & pretty output"
                    )
                )
            }
            if (phpApiIndex.exists()) {
                add(
                    EditorSnapshotEntity(
                        filePath = phpApiIndex.canonicalPath,
                        content = DemoSiteTemplates.phpApiIndexV1,
                        savedAt = now - 2_700_000L,
                        note = "Initial single-file API draft"
                    )
                )
            }
        }
        snaps.forEach { database.editorSnapshotDao().insert(it) }
        return snaps.size
    }

    private fun tableCount(db: SQLiteDatabase, table: String): Int = runCatching {
        db.rawQuery("SELECT COUNT(*) FROM \"$table\"", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
    }.getOrDefault(0)

    companion object {
        const val KEY_DEMO_SEEDED = "demo_data_seeded_v1"
        const val DEMO_AUTH_USERNAME = "demo"
        const val DEMO_AUTH_PASSWORD = "openhost123"

        private val DEMO_SITE_FOLDERS = listOf(
            "portfolio-html",
            "php-rest-api",
            "sqlite-guestbook",
            "spa-notes-app",
            "secure-files-vault"
        )

        private val DEMO_DB_FILES = listOf(
            "openhost_demo.sqlite",
            "ecommerce_sample.sqlite",
            "analytics_sample.sqlite"
        )
    }
}
