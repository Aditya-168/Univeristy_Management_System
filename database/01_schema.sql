-- MySQL 8.0.16+; use a fresh demonstration database.
CREATE DATABASE IF NOT EXISTS university_management CHARACTER SET utf8mb4;
USE university_management;
CREATE TABLE departments (
 department_id INT PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE
);
CREATE TABLE students (
 student_id INT PRIMARY KEY, full_name VARCHAR(100) NOT NULL,
 email VARCHAR(150) NOT NULL UNIQUE, department_id INT NOT NULL,
 admission_year SMALLINT NOT NULL CHECK(admission_year BETWEEN 2000 AND 2100),
 FOREIGN KEY(department_id) REFERENCES departments(department_id)
);
CREATE TABLE faculty (
 faculty_id INT PRIMARY KEY, full_name VARCHAR(100) NOT NULL,
 department_id INT NOT NULL, FOREIGN KEY(department_id) REFERENCES departments(department_id)
);
CREATE TABLE courses (
 course_id INT PRIMARY KEY, code VARCHAR(20) NOT NULL UNIQUE,
 title VARCHAR(100) NOT NULL, credits INT NOT NULL CHECK(credits BETWEEN 1 AND 6),
 department_id INT NOT NULL, FOREIGN KEY(department_id) REFERENCES departments(department_id)
);
CREATE TABLE offerings (
 offering_id INT PRIMARY KEY, course_id INT NOT NULL, faculty_id INT NOT NULL,
 academic_year SMALLINT NOT NULL, semester TINYINT NOT NULL CHECK(semester BETWEEN 1 AND 8),
 UNIQUE(course_id,faculty_id,academic_year,semester),
 FOREIGN KEY(course_id) REFERENCES courses(course_id),
 FOREIGN KEY(faculty_id) REFERENCES faculty(faculty_id)
);
CREATE TABLE enrollments (
 student_id INT NOT NULL, offering_id INT NOT NULL,
 enrolled_on DATE NOT NULL, PRIMARY KEY(student_id,offering_id),
 FOREIGN KEY(student_id) REFERENCES students(student_id),
 FOREIGN KEY(offering_id) REFERENCES offerings(offering_id)
);
CREATE TABLE results (
 student_id INT NOT NULL, offering_id INT NOT NULL,
 mark DECIMAL(5,2) NOT NULL CHECK(mark BETWEEN 0 AND 100),
 PRIMARY KEY(student_id,offering_id),
 FOREIGN KEY(student_id,offering_id) REFERENCES enrollments(student_id,offering_id)
);
CREATE TABLE invoices (
 invoice_id INT PRIMARY KEY, student_id INT NOT NULL, academic_year SMALLINT NOT NULL,
 semester TINYINT NOT NULL CHECK(semester BETWEEN 1 AND 8),
 amount DECIMAL(10,2) NOT NULL CHECK(amount > 0),
 UNIQUE(student_id,academic_year,semester),
 FOREIGN KEY(student_id) REFERENCES students(student_id)
);
CREATE TABLE payments (
 payment_id INT AUTO_INCREMENT PRIMARY KEY, invoice_id INT NOT NULL,
 amount DECIMAL(10,2) NOT NULL CHECK(amount > 0), paid_on DATE NOT NULL,
 FOREIGN KEY(invoice_id) REFERENCES invoices(invoice_id)
);
CREATE TABLE leave_requests (
 leave_id INT PRIMARY KEY, student_id INT NOT NULL, start_date DATE NOT NULL,
 end_date DATE NOT NULL, status VARCHAR(12) NOT NULL DEFAULT 'PENDING',
 CHECK(end_date >= start_date), CHECK(status IN ('PENDING','APPROVED','REJECTED')),
 FOREIGN KEY(student_id) REFERENCES students(student_id)
);
CREATE INDEX idx_offering_term ON offerings(academic_year,semester);
CREATE INDEX idx_leave_status ON leave_requests(status);
CREATE VIEW v_student_results AS
 SELECT s.student_id,s.full_name,c.code,c.title,o.academic_year,o.semester,r.mark
 FROM results r JOIN students s ON s.student_id=r.student_id
 JOIN offerings o ON o.offering_id=r.offering_id JOIN courses c ON c.course_id=o.course_id;
CREATE VIEW v_fee_balance AS
 SELECT i.invoice_id,i.student_id,i.academic_year,i.semester,i.amount AS billed,
 COALESCE(SUM(p.amount),0) AS paid,i.amount-COALESCE(SUM(p.amount),0) AS balance
 FROM invoices i LEFT JOIN payments p ON p.invoice_id=i.invoice_id
 GROUP BY i.invoice_id,i.student_id,i.academic_year,i.semester,i.amount;
