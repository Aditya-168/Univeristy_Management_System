-- Execute on untouched seed data. Every row should return passed=1.
USE university_management;
SELECT 'students' AS test,COUNT(*)=4 AS passed FROM students
UNION ALL SELECT 'enrollments',COUNT(*)=6 FROM enrollments
UNION ALL SELECT 'results',COUNT(*)=5 FROM results
UNION ALL SELECT 'missing result',COUNT(*)=1 FROM enrollments e LEFT JOIN results r USING(student_id,offering_id) WHERE r.student_id IS NULL
UNION ALL SELECT 'total billed',SUM(billed)=190000 FROM v_fee_balance
UNION ALL SELECT 'total paid',SUM(paid)=105000 FROM v_fee_balance
UNION ALL SELECT 'total outstanding',SUM(balance)=85000 FROM v_fee_balance
UNION ALL SELECT 'fully paid invoices',COUNT(*)=2 FROM v_fee_balance WHERE balance=0
UNION ALL SELECT 'student 101 mean',AVG(mark)=90 FROM results WHERE student_id=101
UNION ALL SELECT 'pending leaves',COUNT(*)=1 FROM leave_requests WHERE status='PENDING';
