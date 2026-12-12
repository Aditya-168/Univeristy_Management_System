# University Management System

A Java Swing desktop client backed by a MySQL relational database. This independent, AI-assisted educational implementation covers student and faculty administration, enrollments, examination results, fee records and leave management. All seed records are fictional.

## Features

- Database-account login (local trusted administrator/client; not a separate role-based application authentication service).
- Dashboard with navigation tabs and editable tables for departments, students, faculty, courses, offerings, enrollments, results, invoices and leave requests.
- Add, search by first ID, update and delete records with confirmation and database constraints.
- Record partial fee payments through a stored procedure that rejects overpayments.
- Read-only examination reports and invoice balance views.
- JDBC prepared statements for variable inputs; fixed table and column identifiers from application metadata.
- Relational keys, constraints, indexes, reporting views, joins, aggregation, subqueries, CTEs, window functions and transactions.

## Architecture

```mermaid
flowchart LR
 A[Java Swing UI] --> B[JDBC prepared statements]
 B --> C[(MySQL database)]
 C --> D[Reporting views]
 B --> E[Payment stored procedure]
 E --> C
```

```mermaid
erDiagram
 DEPARTMENTS ||--o{ STUDENTS : contains
 DEPARTMENTS ||--o{ FACULTY : employs
 DEPARTMENTS ||--o{ COURSES : owns
 COURSES ||--o{ OFFERINGS : schedules
 FACULTY ||--o{ OFFERINGS : teaches
 STUDENTS ||--o{ ENROLLMENTS : registers
 OFFERINGS ||--o{ ENROLLMENTS : includes
 ENROLLMENTS ||--o| RESULTS : receives
 STUDENTS ||--o{ INVOICES : owes
 INVOICES ||--o{ PAYMENTS : receives
 STUDENTS ||--o{ LEAVE_REQUESTS : submits
```

## Repository contents

| File | Purpose |
|---|---|
| [01_schema.sql](database/01_schema.sql) | 10 tables, relational constraints, indexes and 2 views |
| [02_seed.sql](database/02_seed.sql) | Fictional sample data |
| [03_reports.sql](database/03_reports.sql) | SQL demonstrations, including transactional CRUD |
| [04_payment_procedure.sql](database/04_payment_procedure.sql) | Transaction-safe payment recording |
| [05_checks.sql](database/05_checks.sql) | 10 expected-result checks |
| [UniversityApp.java](src/main/java/university/UniversityApp.java) | Desktop UI and JDBC implementation |
| [DatabaseCheck.java](src/main/java/university/DatabaseCheck.java) | JDBC integration verification |
| [pom.xml](pom.xml) | Maven build and bundled MySQL driver |

## Local setup

Requirements: JDK 17+, Maven 3.9+, MySQL 8.0.16+ (8.4 also supported), and a graphical desktop. Use a fresh local demonstration database; never use production records.

From the repository root, execute these commands using a local MySQL setup account:

```sh
mysql -u YOUR_LOCAL_USER -p < database/01_schema.sql
mysql -u YOUR_LOCAL_USER -p < database/02_seed.sql
mysql -u YOUR_LOCAL_USER -p < database/03_reports.sql
mysql -u YOUR_LOCAL_USER -p < database/04_payment_procedure.sql
mysql -u YOUR_LOCAL_USER -p < database/05_checks.sql
mvn clean package
java -jar target/university-management-1.0.0.jar
```

On Windows, execute the mysql redirections in Command Prompt, or open each script in MySQL Workbench and run in numerical order. The scripts are for a fresh database and are not intended for repeated imports.

The GUI opens a MySQL login dialog. Use a dedicated local demo user with privileges to read and edit the administration tables and execute the payment procedure. Avoid root outside an isolated demo. The URL defaults to `jdbc:mysql://localhost:3306/university_management`; set `UMS_DB_URL` if needed. No credentials are committed.

### Walkthrough

1. Log in with the local database account.
2. Open Students, click Refresh and select a record. Add or update a fictional student; use Search by first ID to find a student.
3. Create departments, courses and faculty before dependent offerings; create students and offerings before enrollments, then enter a result for an enrollment.
4. Open Exam report and refresh to view the student/course/mark join.
5. Open Payments, record a payment against an existing invoice, and refresh Fee balances. An overpayment is rejected by the stored procedure.
6. Manage student leave on the Leave tab. Related records may prevent deletion to preserve referential integrity.

### Integration verification

Run only on a disposable, freshly seeded database. The checks expect the original seed data and include temporary CRUD and payment changes that are cleaned up after the test. Set `UMS_DB_USER` and `UMS_DB_PASSWORD` privately in your environment, then run:

```sh
java -jar target/university-management-1.0.0.jar --verify
```

Expected seed values: 4 students, 6 enrollments, 5 results, 190000 billed, 105000 paid, 85000 outstanding. These values are derived from the seed data, not claimed execution results.

## Limitations

This is a local educational desktop project, not a production or multi-tenant system. The database user is the trusted operator; there is no separate role model, network payment gateway or web deployment. Restrict direct payment-table writes in deployment to preserve stored-procedure guarantees. The UI performs short local database operations synchronously and may be slow on remote connections. Real GUI and MySQL runtime testing must be performed before asserting end-to-end operation. AI assistance was used for implementation and documentation; review and understand the code before presenting it.
