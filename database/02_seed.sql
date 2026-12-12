-- All records are fictional; execute once after schema creation.
USE university_management;
START TRANSACTION;
INSERT INTO departments VALUES (1,'Computer Science'),(2,'Electronics');
INSERT INTO students VALUES (101,'Sample Student A','a@example.invalid',1,2025),(102,'Sample Student B','b@example.invalid',1,2025),(103,'Sample Student C','c@example.invalid',2,2025),(104,'Sample Student D','d@example.invalid',2,2025);
INSERT INTO faculty VALUES (11,'Sample Faculty A',1),(12,'Sample Faculty B',2);
INSERT INTO courses VALUES (21,'CS201','Database Systems',4,1),(22,'CS202','Programming',3,1),(23,'EC201','Digital Systems',4,2);
INSERT INTO offerings VALUES (31,21,11,2025,1),(32,22,11,2025,1),(33,23,12,2025,1);
INSERT INTO enrollments VALUES (101,31,'2025-07-01'),(101,32,'2025-07-01'),(102,31,'2025-07-01'),(102,32,'2025-07-01'),(103,33,'2025-07-01'),(104,33,'2025-07-01');
INSERT INTO results VALUES (101,31,92),(101,32,88),(102,31,76),(102,32,84),(103,33,85);
INSERT INTO invoices VALUES (41,101,2025,1,50000),(42,102,2025,1,50000),(43,103,2025,1,45000),(44,104,2025,1,45000);
INSERT INTO payments(invoice_id,amount,paid_on) VALUES (41,30000,'2025-07-05'),(41,20000,'2025-08-01'),(42,10000,'2025-07-05'),(43,45000,'2025-07-05');
INSERT INTO leave_requests VALUES (51,101,'2025-08-01','2025-08-02','APPROVED'),(52,104,'2025-08-05','2025-08-05','PENDING');
COMMIT;
