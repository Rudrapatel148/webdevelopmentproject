# Stockit | CPAN-228 • Deliverable 3

**Individual project by Rudra Patel**

Stockit helps a small team find inventory, maintain product records and decide what to reorder. The web application owns product and account data. A separate service computes the restock list.

## Start on Windows

1. Extract the ZIP completely. Open the Stockit folder in a writable location.
2. In PowerShell run `java -version`. Use Java 17 or 21. If Java is missing or older, install JDK 21 and reopen the terminal.
3. Double-click **Start-monitor.bat**. Wait for Started MonitorApplication. Check http://127.0.0.1:8081/api/restock for JSON.
4. Double-click **Start-web.bat**. Wait for Started InventoryApplication. Keep both windows open.
5. Visit http://127.0.0.1:8080/login and sign in. Select Restock to see low stock and suggested quantities.
6. Stop each app with Ctrl+C in its window. If prompted, type Y. Restart using the same folder to retain data.

Alternatively run these commands in two separate terminals from Stockit, in order. The ZIP includes both compiled JARs and Bootstrap assets. No Maven or external database is required for this option.

```
java -jar run/monitor.jar
java -jar run/web.jar
```

| Local user | Initial password | Access |
|---|---|---|
| viewer | viewer12345! | Inventory, product details and Restock |
| staff | staff12345! | Viewer access plus product creation |
| admin | admin12345! | Staff access plus Admin, edit, delete and manual sync |

New registrations get Viewer access. Demo passwords can be set via STOCKIT_ADMIN_PASSWORD, STOCKIT_STAFF_PASSWORD and STOCKIT_VIEWER_PASSWORD before first startup. Passwords are BCrypt hashes. Forms use CSRF protection. Both applications bind to loopback for classroom use. The monitor API has no authentication. Keep it local.

## Build from source

Use JDK 17 or 21, Maven 3.9.x and internet for the first build. From the Stockit folder run these commands. The last two commands each need a separate terminal. Stop any previously running instances first.

```
mvn -version
mvn clean package
java -jar monitor/target/stockit-monitor-1.0.0.jar
java -jar web/target/stockit-web-1.0.0.jar
```

Run `mvn test` for the isolated in-memory tests. The supplied launchers use run/*.jar. After source edits, use the target JARs above or copy them to run/monitor.jar and run/web.jar. Git ignores binaries, target folders and local databases. A fresh Git clone requires a build.

## Architecture and recovery

- Web (8080) uses Spring MVC, Thymeleaf, Bootstrap, Security and JPA with H2 at ./data/inventorydb. Search by name or SKU, filter by category and stock, sort and page through eight records at a time.
- Monitor (8081) uses Spring Web and JPA with a separate H2 at ./data/monitor. It seeds two examples when empty. Both paths are relative to the working directory.
- At startup and after each product create, update or delete, the web app sends the complete product snapshot using RestTemplate PUT /api/snapshot. This keeps renamed and deleted SKUs consistent for a small catalog. The monitor replaces its mirror in one transaction. Direct API edits are temporary and the next sync replaces them.
- GET /restock fetches GET /api/restock on each page load. At or below the threshold, suggested units equal max(1, 2 × reorder level) minus quantity. For example, 7 on hand with a level of 10 means order 13. The report sorts largest orders first and totals all units.
- RestClientException triggers a warning. Local changes remain saved. Restart the monitor and refresh Restock to retry pending changes. An admin can force a fresh snapshot with Sync inventory. If a port is occupied, stop the other instance. If H2 is locked, close earlier processes using the same folder. Do not delete data to resolve a lock.

## Monitor API

Base URL http://127.0.0.1:8081/api. Send JSON with Content-Type application/json. Example item for POST and PUT

```json
{"sku":"TEST-01","name":"Cable","quantity":2,"reorderLevel":5}
```

| Method and path | Result |
|---|---|
| GET /stocks | All stock records |
| GET /stocks/TEST-01 | One item or 404 |
| POST /stocks | Create, 201 or 409 for duplicate |
| PUT /stocks/TEST-01 | Replace existing item with matching SKU |
| DELETE /stocks/TEST-01 | Remove item, 204 |
| PUT /snapshot | Replace all records with an object containing an items array |
| GET /restock | DTO with tracked count, total units and alerts |

## Demo and submission

1. Show both running windows. Sign in as staff. Add TEST-01 using the example above, category Other, price 9.99 and supplier Local. Show the eight suggested units.
2. Sign in as admin. Edit the quantity to 6 and confirm the alert disappears. Search TEST-01 and show the detail page.
3. Stop the monitor. Show the warning on Restock and edit quantity to 0 in Admin. Restart the monitor, refresh Restock and show the updated ten-unit suggestion. Delete the demo product.
4. Show the viewer restrictions and both applications' code. Record the short feature walkthrough required with the repository link. The optional graded presentation is separate.

## Individual project scope

Rudra Patel is the sole project member. The project covers inventory management, role-based access, the stock monitoring service, dashboard integration, testing and documentation.
