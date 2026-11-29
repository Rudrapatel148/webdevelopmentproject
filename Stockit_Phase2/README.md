# Stockit — CPAN-228 Phase 2
Extends Phase 1 with database-backed authentication and role-based authorization. Java 17, Spring Boot 3.3.5, Maven, H2, Thymeleaf and Bootstrap.

## Run on Windows
Open the folder containing pom.xml. Run `mvn clean spring-boot:run` or use your full Maven executable path:
```powershell
& "C:\Users\rnp42\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd" clean spring-boot:run
```
Open http://localhost:8080. Use `mvn clean test` to execute the included integration tests. Internet is needed for first dependency download and Bootstrap CDN.

## Local demo accounts
| Username | Password | Permissions |
|---|---|---|
| admin | admin12345! | Browse, add, edit, delete, admin dashboard |
| staff | staff12345! | Browse and add |
| viewer | viewer12345! | Browse only |
New registration always creates VIEWER. Passwords are BCrypt hashes in app_users. Demo passwords are for local coursework only; set STOCKIT_ADMIN_PASSWORD, STOCKIT_STAFF_PASSWORD and STOCKIT_VIEWER_PASSWORD before first startup to override. Existing accounts are not reset. Do not deploy publicly with defaults.

## Database and security
H2 file database at ./data/inventorydb. Hibernate updates tables; data.sql seeds once using a marker and generated IDs. No empty schema.sql. H2 console disabled. CSRF protection remains enabled; logout and deletion use POST. Public home/about/guide/login/register; inventory requires login; admin routes require ADMIN. Keep a backup of any existing data folder before migrating. A fresh folder creates a fresh database.

## Demonstration
1. Open home, about and guide while logged out; open /products and confirm login redirect.
2. Register a new account; try duplicate username and invalid password; sign in as the new Viewer.
3. Try /products/new and /admin as Viewer; expect 403. Logout.
4. Sign in as Staff; add a valid product with a unique SKU; try invalid inputs; filter/sort/paginate. Try /admin; expect 403.
5. Sign in as Admin; open /admin; edit the test product and delete it. Restart and confirm changes persist.
6. Try an incorrect password and verify the error message. Verify logout.

## Submission
Submit repository link and short demo video (no voiceover required). Record actual individual contributions here before submission: Rudra — [fill in actual work]; Karan — [fill in actual work]. Commit incrementally using individual accounts. Phase 3 microservice is not included.

## Verification status
Source reviewed; runtime tests must be executed locally because Maven/dependency downloads were unavailable in the generation environment.
