# Greenfield Common — Smart Apartment Community Management System 2.0

This upgraded project replaces the prototype's in-memory storage with MySQL + Spring Data JPA and adds secure session authentication, five roles, a complaint workflow, visitor passes, household worker passes, maintenance receipts/late fees, notices, amenity approvals, database-driven Chart.js analytics, and a responsive UI.

## Implemented features

1. **MySQL + Spring Data JPA** — persistent entities/repositories; Hibernate creates/updates tables with `ddl-auto=update`.
2. **Spring Security** — session-based form login, BCrypt password hashing, CSRF protection, logout and protected routes.
3. **Five roles** — `RESIDENT`, `ADMIN`, `SECURITY_GUARD`, `MAINTENANCE_STAFF`, `SUPER_ADMIN`.
4. **Complaint lifecycle** — `OPEN → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED`, including staff assignment.
5. **Visitor Pass** — resident creates a pass; admin approves; security verifies the pass code and records check-in/check-out and gate logs. Visitor verification uses the generated pass code only.
6. **Direct Visitor Pass** — security guards can register walk-in visitors who arrive without a resident-generated pass by entering visitor details plus Block/House No. The system verifies the resident, creates a `DG-XXXXXXXX` gate pass, checks the visitor in immediately, and records a gate log. The guard creates and verifies a normal gate pass code.
7. **Maintenance** — monthly payment records, due date (10th), automatic late fee (2% per 30-day period), and downloadable PDF receipts.
8. **Notice board** — category + priority.
9. **Amenity booking** — pool/gym/clubhouse/party hall with admin approval.
10. **Analytics** — Chart.js charts generated from real DB complaint and payment data.
11. **Responsive UI** — mobile-friendly dashboards, cards, tables, forms and polished landing/auth screens.

## Demo accounts

- Resident: `resident / resident123`
- Resident: `leena / leena123`
- Admin: `admin / admin123`
- Security Guard: `guard / guard123`
- Maintenance Staff: `maintenance / maintenance123`
- Super Admin: `superadmin / superadmin123`

**Change these passwords before real deployment.**

## MySQL setup

Create the database once:

```sql
CREATE DATABASE greenfield_common;
```

Default connection:

- URL: `jdbc:mysql://localhost:3306/greenfield_common`
- Username: `root`
- Password: `root`

If your MySQL credentials differ, set environment variables before starting:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:DB_URL="jdbc:mysql://localhost:3306/greenfield_common?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
```

The application creates/updates its tables automatically through JPA.

## Run

Requirements: JDK 17+ and Maven 3.9+.

```powershell
mvn clean spring-boot:run
```

Open `http://localhost:8080`.

## Important implementation notes

- Passwords are never stored as plain text; BCrypt hashes are stored in MySQL.
- Authentication is session-based and protected with CSRF.
- Role-based route protection is configured in `SecurityConfig`.
- Visitor passes use a human-readable pass code for verification.
- Maintenance receipts are generated as PDFs.
- The maintenance payment action is a **recording/demo payment workflow**, not a real payment gateway. A production deployment should integrate Razorpay/Stripe/etc. after the core system is tested.
- For production, set `spring.jpa.hibernate.ddl-auto=validate` and use versioned migrations such as Flyway/Liquibase.

## Main structure

```text
src/main/java/com/greenfield/community/
  ApartmentCommunityApplication.java
  SecurityConfig.java
  AppUserDetailsService.java
  DataInitializer.java
  CommunityController.java
  User.java
  Complaint.java
  VisitorPass.java
  MaintenancePayment.java
  Notice.java
  AmenityBooking.java
  GateLog.java
  *Repository.java

src/main/resources/
  application.properties
  templates/
  static/style.css
```


### Household worker passes
Residents can register regular home workers such as maids, cooks, drivers, cleaners and nannies with mobile number, work type, optional agency, validity dates and Aadhaar. Aadhaar is stored only as the last four digits plus a SHA-256 hash. Security guards can approve/decline the pass and record check-in/check-out. Each pass has a unique HW-XXXXXXXX ID and a printable detail page.
