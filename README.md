# QuickCart: Phase 1

## Architecture
Browser (HTML, Bootstrap, JS) -> REST / WebSocket -> Spring Security
-> Controller -> Service -> Repository (JPA/Hibernate) -> MySQL

- controller: HTTP only. service: business rules and transactions.
- repository: database access. entity: tables. dto: API input/output.
- security, exception, enums, util, config: shared support.
- The frontend will live in backend/src/main/resources/static (one server, no CORS).

## 3D product view (new requirement, built in Phase 6)
- Each product stores an optional GLB model file and a fallback shape (box, can, bottle, bag).
- The page shows it with Google's <model-viewer> component (rotate and zoom).
- With no GLB file, a generic shape carrying the product photo is shown.

## Setup (Windows, VS Code)
1. Install JDK 17 or later, Maven, MySQL 8.4 and the "Extension Pack for Java".
2. In MySQL Workbench, run database/schema.sql.
3. In the VS Code PowerShell terminal:

       cd backend
       $env:DB_PASSWORD="your-mysql-password"
       mvn clean package
       mvn spring-boot:run

## Test in Postman
GET http://localhost:8080/api/health returns 200 with status "UP".
Any other path returns 403 for now.
A "generated security password" line in the log is expected until Phase 4.
