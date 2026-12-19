package com.example.core.storage

/**
 * English-only demo content templates for websites, Wi-Fi Transfer, File Drop,
 * and Code Editor version history snapshots.
 */
object DemoSiteTemplates {

    data class DemoFile(val relativePath: String, val content: String)

    // ---- Portfolio HTML (:8081) ----
    val portfolioFiles: List<DemoFile> = listOf(
        DemoFile(
            "index.html",
            """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>Northstar Studio — Portfolio & Dashboard</title>
              <link rel="stylesheet" href="/styles.css" />
            </head>
            <body>
              <header class="topbar">
                <div class="brand">Northstar Studio</div>
                <nav>
                  <a href="/" class="active">Overview</a>
                  <a href="/projects.html">Projects</a>
                  <a href="/metrics.json">metrics.json</a>
                </nav>
              </header>
              <main class="container">
                <section class="hero">
                  <span class="pill">Static HTML / CSS / JS</span>
                  <h1>Independent Product Engineering</h1>
                  <p>Fast, resilient web interfaces and developer tools hosted locally on OpenHost.</p>
                </section>
                <section class="grid" id="kpi-grid">
                  <article class="card"><h3>Loading KPIs…</h3><p>Fetching /metrics.json</p></article>
                </section>
              </main>
              <script src="/app.js"></script>
            </body>
            </html>
            """.trimIndent()
        ),
        DemoFile(
            "projects.html",
            """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>Projects — Northstar Studio</title>
              <link rel="stylesheet" href="/styles.css" />
            </head>
            <body>
              <header class="topbar">
                <div class="brand">Northstar Studio</div>
                <nav>
                  <a href="/">Overview</a>
                  <a href="/projects.html" class="active">Projects</a>
                  <a href="/metrics.json">metrics.json</a>
                </nav>
              </header>
              <main class="container">
                <h1>Selected Projects</h1>
                <div class="grid">
                  <article class="card">
                    <span class="pill">Web App</span>
                    <h2>FieldLog Sync</h2>
                    <p>Offline-first inspection journal with instant local SQLite indexing.</p>
                  </article>
                  <article class="card">
                    <span class="pill">API</span>
                    <h2>Beacon Gateway</h2>
                    <p>Lightweight REST microservice handling webhooks and status checks.</p>
                  </article>
                  <article class="card">
                    <span class="pill">Design System</span>
                    <h2>Signal UI Kit</h2>
                    <p>Accessible component tokens crafted for low-power mobile screens.</p>
                  </article>
                </div>
              </main>
            </body>
            </html>
            """.trimIndent()
        ),
        DemoFile(
            "styles.css",
            """
            :root {
              --bg: #0b1220;
              --surface: #111c32;
              --border: #1e2f4f;
              --text: #e2e8f0;
              --muted: #94a3b8;
              --accent: #38bdf8;
            }
            * { box-sizing: border-box; }
            body {
              margin: 0; font-family: system-ui, -apple-system, sans-serif;
              background: var(--bg); color: var(--text);
            }
            .topbar {
              display: flex; justify-content: space-between; align-items: center;
              padding: 16px 24px; border-bottom: 1px solid var(--border);
              background: rgba(11,18,32,0.9); position: sticky; top: 0;
            }
            .brand { font-weight: 700; letter-spacing: 0.4px; }
            nav a {
              color: var(--muted); text-decoration: none; margin-left: 16px; font-size: 14px;
            }
            nav a.active, nav a:hover { color: var(--accent); }
            .container { max-width: 960px; margin: 0 auto; padding: 32px 24px 64px; }
            .hero { margin-bottom: 32px; }
            .hero h1 { font-size: 36px; margin: 12px 0 8px; }
            .hero p { color: var(--muted); font-size: 17px; max-width: 600px; }
            .pill {
              display: inline-block; padding: 4px 10px; border-radius: 999px;
              font-size: 12px; font-weight: 600;
              background: rgba(56,189,248,0.14); color: var(--accent);
            }
            .grid {
              display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
              gap: 16px; margin-top: 20px;
            }
            .card {
              background: var(--surface); border: 1px solid var(--border);
              border-radius: 16px; padding: 20px;
            }
            .kpi-value { font-size: 30px; font-weight: 700; margin: 8px 0 4px; }
            .kpi-delta { color: #34d399; font-size: 13px; }
            """.trimIndent()
        ),
        DemoFile(
            "app.js",
            """
            fetch('/metrics.json')
              .then(res => res.json())
              .then(data => {
                const grid = document.getElementById('kpi-grid');
                if (!grid) return;
                grid.innerHTML = data.metrics.map(item => `
                  <article class="card">
                    <div class="pill">${'$'}{item.category}</div>
                    <div class="kpi-value">${'$'}{item.value}</div>
                    <div>${'$'}{item.label}</div>
                    <div class="kpi-delta">${'$'}{item.delta}</div>
                  </article>
                `).join('');
              })
              .catch(() => {
                const grid = document.getElementById('kpi-grid');
                if (grid) grid.innerHTML = '<article class="card">Failed to load metrics.json</article>';
              });
            """.trimIndent()
        ),
        DemoFile(
            "metrics.json",
            """
            {
              "updatedAt": "2026-12-18T10:30:00Z",
              "metrics": [
                { "category": "Traffic", "label": "Monthly Visits", "value": "42.8K", "delta": "+18% vs last month" },
                { "category": "Speed", "label": "Median Latency", "value": "14 ms", "delta": "Served over LAN" },
                { "category": "Uptime", "label": "Availability", "value": "99.94%", "delta": "0 unplanned restarts" },
                { "category": "Releases", "label": "Deploys", "value": "27", "delta": "6 this week" }
              ]
            }
            """.trimIndent()
        )
    )

    // ---- PHP REST API (:8082) ----
    val phpApiFiles: List<DemoFile> = listOf(
        DemoFile(
            "index.php",
            """
            <?php
            declare(strict_types=1);

            require_once __DIR__ . '/config.php';
            require_once __DIR__ . '/routes.php';

            header('Content-Type: application/json; charset=utf-8');
            header('Access-Control-Allow-Origin: *');
            header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
            header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Api-Key');

            ${'$'}method = ${'$'}_SERVER['REQUEST_METHOD'] ?? 'GET';
            if (${'$'}method === 'OPTIONS') {
                http_response_code(204);
                exit;
            }

            ${'$'}path = parse_url(${'$'}_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH) ?: '/';
            ${'$'}payload = dispatch_route(${'$'}method, ${'$'}path);

            http_response_code(${'$'}payload['status']);
            echo json_encode(${'$'}payload['body'], JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES);
            """.trimIndent()
        ),
        DemoFile(
            "config.php",
            """
            <?php
            declare(strict_types=1);

            return [
                'app_name' => 'OpenHost Store REST API',
                'version' => '1.2.0',
                'environment' => 'local',
                'sqlite_path' => __DIR__ . '/../../databases/ecommerce_sample.sqlite',
            ];
            """.trimIndent()
        ),
        DemoFile(
            "routes.php",
            """
            <?php
            declare(strict_types=1);

            function dispatch_route(string ${'$'}method, string ${'$'}path): array
            {
                ${'$'}products = [
                    ['id' => 1, 'sku' => 'OH-101', 'name' => 'USB-C Hub Pro', 'price' => 49.00, 'stock' => 24],
                    ['id' => 2, 'sku' => 'OH-102', 'name' => 'Mechanical Keypad', 'price' => 79.50, 'stock' => 12],
                    ['id' => 3, 'sku' => 'OH-103', 'name' => 'NVMe Enclosure', 'price' => 34.99, 'stock' => 41],
                ];

                if (${'$'}path === '/' || ${'$'}path === '/api/health') {
                    return [
                        'status' => 200,
                        'body' => [
                            'ok' => true,
                            'php_version' => PHP_VERSION,
                            'timestamp' => gmdate('c'),
                            'endpoints' => ['/api/health', '/api/products', '/api/orders'],
                        ],
                    ];
                }

                if (${'$'}path === '/api/products' && ${'$'}method === 'GET') {
                    return ['status' => 200, 'body' => ['items' => ${'$'}products, 'count' => count(${'$'}products)]];
                }

                if (${'$'}path === '/api/orders' && ${'$'}method === 'POST') {
                    ${'$'}body = json_decode(file_get_contents('php://input') ?: '{}', true) ?? [];
                    return [
                        'status' => 201,
                        'body' => ['created' => true, 'orderId' => 'ORD-' . random_int(1000, 9999), 'payload' => ${'$'}body],
                    ];
                }

                return ['status' => 404, 'body' => ['error' => 'Route not found', 'path' => ${'$'}path]];
            }
            """.trimIndent()
        ),
        DemoFile(
            "openapi.yaml",
            """
            openapi: 3.1.0
            info:
              title: OpenHost Store REST API
              version: 1.2.0
            paths:
              /api/health:
                get:
                  summary: Check runtime status
              /api/products:
                get:
                  summary: List demo catalog items
              /api/orders:
                post:
                  summary: Submit a sample order payload
            """.trimIndent()
        ),
        DemoFile(
            "README.md",
            """
            # PHP REST API Demo

            Sample multi-file PHP 8.4 API with CORS preflight handling and modular routing.
            Requires native `libphp.so` / `libphp_cgi.so` to execute live requests on Android.
            """.trimIndent()
        )
    )

    // ---- SQLite Guestbook PHP (:8083) ----
    val guestbookFiles: List<DemoFile> = listOf(
        DemoFile(
            "index.php",
            """
            <?php
            declare(strict_types=1);

            ${'$'}db = new PDO('sqlite:' . __DIR__ . '/guestbook.sqlite');
            ${'$'}db->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
            ${'$'}db->exec('CREATE TABLE IF NOT EXISTS entries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                author TEXT NOT NULL,
                message TEXT NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )');

            if ((${'$'}_SERVER['REQUEST_METHOD'] ?? 'GET') === 'POST') {
                ${'$'}author = trim((string)(${'$'}_POST['author'] ?? ''));
                ${'$'}message = trim((string)(${'$'}_POST['message'] ?? ''));
                if (${'$'}author !== '' && ${'$'}message !== '') {
                    ${'$'}stmt = ${'$'}db->prepare('INSERT INTO entries (author, message) VALUES (:a, :m)');
                    ${'$'}stmt->execute([':a' => ${'$'}author, ':m' => ${'$'}message]);
                }
            }

            ${'$'}rows = ${'$'}db->query('SELECT id, author, message, created_at FROM entries ORDER BY id DESC')->fetchAll(PDO::FETCH_ASSOC);
            ?>
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <title>SQLite Guestbook — OpenHost</title>
              <link rel="stylesheet" href="/style.css" />
            </head>
            <body>
              <main class="wrap">
                <h1>SQLite Guestbook</h1>
                <p class="subtitle">Connected to local PDO database: <code>guestbook.sqlite</code></p>
                <form method="post" class="card">
                  <input name="author" placeholder="Your name" required />
                  <textarea name="message" placeholder="Leave a message..." required rows="3"></textarea>
                  <button type="submit">Post Entry</button>
                </form>
                <section class="entries">
                  <?php foreach (${'$'}rows as ${'$'}r): ?>
                    <article class="card entry">
                      <header>
                        <strong><?= htmlspecialchars(${'$'}r['author'], ENT_QUOTES, 'UTF-8') ?></strong>
                        <time><?= htmlspecialchars(${'$'}r['created_at'], ENT_QUOTES, 'UTF-8') ?></time>
                      </header>
                      <p><?= nl2br(htmlspecialchars(${'$'}r['message'], ENT_QUOTES, 'UTF-8')) ?></p>
                    </article>
                  <?php endforeach; ?>
                </section>
              </main>
            </body>
            </html>
            """.trimIndent()
        ),
        DemoFile(
            "style.css",
            """
            body { margin: 0; font-family: system-ui, sans-serif; background: #0f172a; color: #f8fafc; }
            .wrap { max-width: 680px; margin: 0 auto; padding: 32px 20px; }
            .subtitle { color: #94a3b8; }
            code { color: #2dd4bf; }
            .card { background: #1e293b; border: 1px solid #334155; border-radius: 14px; padding: 16px; margin: 14px 0; }
            input, textarea { width: 100%; box-sizing: border-box; margin-bottom: 10px; padding: 10px; border-radius: 8px; border: 1px solid #475569; background: #0f172a; color: #f8fafc; }
            button { background: #2dd4bf; color: #0f172a; border: 0; padding: 10px 18px; border-radius: 8px; font-weight: 600; cursor: pointer; }
            .entry header { display: flex; justify-content: space-between; margin-bottom: 6px; font-size: 14px; }
            .entry time { color: #94a3b8; font-size: 12px; }
            """.trimIndent()
        ),
        DemoFile(
            "README.md",
            """
            # SQLite Guestbook (PHP + PDO)

            Demo guestbook site with a pre-populated `guestbook.sqlite` database in this folder.
            You can inspect the PHP source in the Code tab or open `openhost_demo.sqlite` in the Data tab.
            """.trimIndent()
        )
    )

    // ---- SPA Notes App (:8084) ----
    val spaFiles: List<DemoFile> = listOf(
        DemoFile(
            "index.html",
            """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>SPA Notes App — OpenHost</title>
              <link rel="stylesheet" href="/styles.css" />
            </head>
            <body>
              <div class="shell">
                <aside class="sidebar">
                  <h2>Notes SPA</h2>
                  <nav id="route-nav">
                    <a href="/" data-route="/">All Notes</a>
                    <a href="/notes/1" data-route="/notes/1">Server Checklist</a>
                    <a href="/notes/2" data-route="/notes/2">API Tips</a>
                    <a href="/about" data-route="/about">About SPA Mode</a>
                  </nav>
                </aside>
                <main class="content" id="app">Loading SPA…</main>
              </div>
              <script src="/app.js"></script>
            </body>
            </html>
            """.trimIndent()
        ),
        DemoFile(
            "app.js",
            """
            const state = { notes: [] };

            function navigate(path) {
              history.pushState({}, '', path);
              render(path);
            }

            function render(path) {
              const app = document.getElementById('app');
              if (!app) return;
              if (path === '/about') {
                app.innerHTML = '<h1>SPA Fallback Enabled</h1><p>Refreshing any route such as <code>/notes/1</code> serves <code>index.html</code> instead of a 404. Disable SPA Fallback in Sites to test the custom <code>404.html</code> page.</p>';
                return;
              }
              const match = path.match(/^\/notes\/(\d+)${'$'}/);
              if (match) {
                const note = state.notes.find(n => String(n.id) === match[1]);
                app.innerHTML = note
                  ? `<span class="tag">${'$'}{note.tag}</span><h1>${'$'}{note.title}</h1><p>${'$'}{note.body}</p><a href="/" data-route="/">← Back to all notes</a>`
                  : '<h1>Note not found</h1><a href="/" data-route="/">Return home</a>';
                return;
              }
              app.innerHTML = '<h1>Workspace Notes</h1>' + state.notes.map(n => `
                <article class="card">
                  <span class="tag">${'$'}{n.tag}</span>
                  <h3><a href="/notes/${'$'}{n.id}" data-route="/notes/${'$'}{n.id}">${'$'}{n.title}</a></h3>
                  <p>${'$'}{n.summary}</p>
                </article>
              `).join('');
            }

            document.addEventListener('click', (e) => {
              const link = e.target.closest('a[data-route]');
              if (!link) return;
              e.preventDefault();
              navigate(link.getAttribute('data-route'));
            });

            window.addEventListener('popstate', () => render(location.pathname));

            fetch('/data/notes.json')
              .then(r => r.json())
              .then(json => { state.notes = json.notes || []; render(location.pathname); })
              .catch(() => render(location.pathname));
            """.trimIndent()
        ),
        DemoFile(
            "styles.css",
            """
            body { margin: 0; font-family: system-ui, sans-serif; background: #f8fafc; color: #0f172a; }
            .shell { display: flex; min-height: 100vh; }
            .sidebar { width: 210px; background: #0f172a; color: #f8fafc; padding: 20px; }
            .sidebar a { display: block; color: #94a3b8; text-decoration: none; padding: 8px 0; }
            .sidebar a:hover { color: #38bdf8; }
            .content { flex: 1; padding: 32px; max-width: 720px; }
            .card { background: #fff; border: 1px solid #e2e8f0; border-radius: 12px; padding: 16px; margin: 12px 0; }
            .tag { font-size: 11px; font-weight: 700; color: #0284c7; text-transform: uppercase; }
            code { background: #e2e8f0; padding: 2px 6px; border-radius: 4px; }
            """.trimIndent()
        ),
        DemoFile(
            "404.html",
            """
            <!DOCTYPE html>
            <html lang="en">
            <head><meta charset="UTF-8" /><title>Custom 404 — SPA Notes App</title></head>
            <body style="font-family:system-ui;display:grid;place-items:center;min-height:100vh;background:#1e1b4b;color:#eef2ff;margin:0;">
              <div style="text-align:center;padding:24px;">
                <h1 style="font-size:64px;margin:0;color:#a5b4fc;">404</h1>
                <p>Custom error page from <strong>SPA Notes App</strong>.</p>
                <a href="/" style="color:#38bdf8;">Go back to /</a>
              </div>
            </body>
            </html>
            """.trimIndent()
        ),
        DemoFile(
            "data/notes.json",
            """
            {
              "notes": [
                {
                  "id": 1,
                  "tag": "Ops",
                  "title": "Server Launch Checklist",
                  "summary": "Verify port binding, localhost mode, and live reload before sharing on LAN.",
                  "body": "Keep Localhost Only enabled when testing sensitive routes. Switch to LAN mode only on trusted Wi-Fi networks."
                },
                {
                  "id": 2,
                  "tag": "API",
                  "title": "Debugging with Request Inspector",
                  "summary": "Capture headers, query strings, and copy ready-to-run cURL snippets.",
                  "body": "OpenHost automatically redacts Authorization, Cookie, X-Api-Key, and JSON password fields in stored logs."
                },
                {
                  "id": 3,
                  "tag": "SQLite",
                  "title": "Exporting Clean SQL Dumps",
                  "summary": "Use the Data tab to inspect schemas, edit rows, and export .sql backups.",
                  "body": "Try running a JOIN between orders and products in ecommerce_sample.sqlite to verify query execution speed."
                }
              ]
            }
            """.trimIndent()
        )
    )

    // ---- Secure Files Vault (:8090) ----
    val vaultFiles: List<DemoFile> = listOf(
        DemoFile(
            "index.html",
            """
            <!DOCTYPE html>
            <html lang="en">
            <head><meta charset="UTF-8" /><title>Secure Files Vault</title></head>
            <body style="font-family:system-ui;background:#0f172a;color:#e2e8f0;padding:40px;max-width:680px;margin:0 auto;">
              <h1>Secure Files Vault</h1>
              <p>Access granted via HTTP Basic Authentication (PBKDF2-HMAC-SHA256 verified).</p>
              <ul>
                <li><a href="/docs/" style="color:#2dd4bf;">/docs/ (Directory Listing)</a></li>
                <li><a href="/assets/palette.json" style="color:#2dd4bf;">/assets/palette.json</a></li>
                <li><a href="/reports/q4-summary.csv" style="color:#2dd4bf;">/reports/q4-summary.csv</a></li>
              </ul>
            </body>
            </html>
            """.trimIndent()
        ),
        DemoFile(
            "docs/guide.md",
            """
            # Vault Security Guide

            This site tests two OpenHost features together:
            1. **HTTP Basic Authentication** using PBKDF2-HMAC-SHA256 salted hashes.
            2. **Directory Listing** for browsing `/docs/`, `/assets/`, and `/reports/`.
            """.trimIndent()
        ),
        DemoFile(
            "docs/changelog.txt",
            """
            2026-12-18  Added demo Basic Auth site on port 8090
            2026-12-15  Enabled canonical path traversal guard
            2026-12-10  Published Q4 sample CSV report
            """.trimIndent()
        ),
        DemoFile(
            "assets/palette.json",
            """
            {
              "theme": "OpenHost Dark",
              "primary": "#2DD4BF",
              "secondary": "#38BDF8",
              "background": "#0D1117",
              "surface": "#161B22"
            }
            """.trimIndent()
        ),
        DemoFile(
            "reports/q4-summary.csv",
            """
            month,requests,errors,avg_latency_ms
            October,14210,18,16.4
            November,19840,22,14.9
            December,26310,15,13.2
            """.trimIndent()
        )
    )

    // ---- Wi-Fi Transfer files ----
    val transferFiles: List<DemoFile> = listOf(
        DemoFile("welcome.txt", "OpenHost Wi-Fi File Transfer folder.\nUpload or download files from any device on the same LAN.\n"),
        DemoFile("project-checklist.md", "# Release Checklist\n\n- [x] Verify localhost server binding\n- [x] Inspect SQLite sample tables\n- [ ] Test LAN download over QR link\n"),
        DemoFile("sample-config.json", """{"environment":"staging","cors":true,"gzip":true,"maxUploadMb":32}"""),
        DemoFile("inventory-sample.csv", "sku,item,qty,unit_price\nOH-101,USB-C Hub Pro,24,49.00\nOH-102,Mechanical Keypad,12,79.50\nOH-103,NVMe Enclosure,41,34.99\n"),
        DemoFile(
            "release-notes.html",
            """<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><title>Release Notes</title></head><body style="font-family:system-ui;padding:24px;"><h1>OpenHost 1.0.0</h1><p>Demo release notes shared via Wi-Fi File Transfer.</p></body></html>"""
        )
    )

    // ---- File Drop inbox files ----
    data class DemoDropFile(val name: String, val mimeType: String, val senderIp: String, val content: String, val minutesAgo: Long)

    val dropFiles: List<DemoDropFile> = listOf(
        DemoDropFile(
            name = "field-notes.txt",
            mimeType = "text/plain",
            senderIp = "192.168.1.24",
            content = "Captured QA notes from laptop browser:\n- Portfolio HTML loads smoothly on :8081\n- Directory listing renders clean links\n",
            minutesAgo = 12
        ),
        DemoDropFile(
            name = "api-payload.json",
            mimeType = "application/json",
            senderIp = "192.168.1.38",
            content = """{"event":"webhook.test","source":"laptop-cli","ok":true,"items":[1,2,3]}""",
            minutesAgo = 47
        ),
        DemoDropFile(
            name = "monthly-report.csv",
            mimeType = "text/csv",
            senderIp = "192.168.1.19",
            content = "service,uptime_pct,incidents\nweb_server,99.95,0\nfile_transfer,99.88,1\nfile_drop,100.00,0\n",
            minutesAgo = 125
        ),
        DemoDropFile(
            name = "meeting-summary.md",
            mimeType = "text/markdown",
            senderIp = "192.168.1.41",
            content = "# Sprint Sync\n\n- Keep localhost default enabled for safety.\n- Validate SQL export before device migration.\n",
            minutesAgo = 310
        )
    )

    // ---- Historical Code Snapshots ----
    val defaultIndexV1 = """
        <!DOCTYPE html>
        <html lang="en">
        <head><meta charset="UTF-8"><title>OpenHost</title></head>
        <body><h1>Hello OpenHost</h1><p>Initial scaffold version.</p></body>
        </html>
    """.trimIndent()

    val defaultIndexV2 = """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8" />
          <title>OpenHost — Local Server</title>
          <link rel="stylesheet" href="/style.css" />
        </head>
        <body>
          <main class="card">
            <h1>OpenHost Server Online</h1>
            <p>Added dark theme styling and status link.</p>
            <a href="/status.json">status.json</a>
          </main>
        </body>
        </html>
    """.trimIndent()

    val defaultApiV1 = """
        <?php
        header('Content-Type: application/json');
        echo json_encode(['status' => 'ok']);
    """.trimIndent()

    val defaultApiV2 = """
        <?php
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode([
            'server' => 'OpenHost',
            'status' => 'ok',
            'timestamp' => date('c')
        ], JSON_PRETTY_PRINT);
    """.trimIndent()

    val phpApiIndexV1 = """
        <?php
        header('Content-Type: application/json');
        echo json_encode(['app' => 'Store API', 'version' => '0.1.0']);
    """.trimIndent()
}
