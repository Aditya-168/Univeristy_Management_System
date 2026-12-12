# University Management System

An independent, AI-assisted MySQL database project modeling university administration. It demonstrates relational database design and practical SQL for student enrollment, academic performance, fees and leave management. All sample records are fictional.

## Database design

Ten relational tables with primary keys, foreign keys, unique constraints and validation checks. Course offerings separate courses from semester-specific teaching assignments; enrollments link students to offerings. Results cannot exist without an enrollment. Invoices and payments are separate to support partial payments.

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

| File | Description |
|---|---|
| [01_schema.sql](database/01_schema.sql) | Tables, constraints, indexes and two reporting views |
| [02_seed.sql](database/02_seed.sql) | Fictional demonstration records |
| [03_reports.sql](database/03_reports.sql) | Joins, grouping, subqueries, CTEs, window functions and CRUD |
| [04_payment_procedure.sql](database/04_payment_procedure.sql) | Transactional payment procedure with overpayment validation |
| [05_checks.sql](database/05_checks.sql) | Ten expected-result checks |

## Run locally

Requires MySQL 8.0.16+ (MySQL 8.4 is also suitable). Open MySQL Workbench or the mysql command-line client, connect to a local database server and execute scripts 01 through 05 in order on a fresh database. Use a local account with the necessary database creation privileges. Never use production data or commit credentials. Seed and setup scripts are intended for a fresh database, not repeated imports.

Example command-line usage from the repository root:

```sh
mysql -u YOUR_LOCAL_USER -p < database/01_schema.sql
mysql -u YOUR_LOCAL_USER -p < database/02_seed.sql
mysql -u YOUR_LOCAL_USER -p < database/03_reports.sql
mysql -u YOUR_LOCAL_USER -p < database/04_payment_procedure.sql
mysql -u YOUR_LOCAL_USER -p < database/05_checks.sql
```

## Expected sample results

| Metric | Expected value |
|---|---:|
| Students | 4 |
| Enrollments | 6 |
| Recorded results | 5 |
| Missing result | 1 |
| Fees billed | 190000 |
| Fees paid | 105000 |
| Outstanding balance | 85000 |
| Fully paid invoices | 2 |

These values are calculated from the sample data. They are not screenshots or evidence of execution. Run the checks to reproduce them.

## Scope and limitations

This is a database-focused educational project, not the earlier Java desktop application. No web or desktop UI, real payment integration, authentication service or live deployment is claimed. The stored procedure protects payments that use it; deployment must restrict direct writes. The scripts require MySQL integration testing. AI assistance was used to generate the implementation and documentation; review, run and understand the queries before presenting the project.
