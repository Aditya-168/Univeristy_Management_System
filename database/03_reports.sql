USE university_management;
-- 1. INNER JOIN: student departments.
SELECT s.student_id,s.full_name,d.name AS department FROM students s JOIN departments d USING(department_id) ORDER BY s.student_id;
-- 2. GROUP BY, HAVING: departments with at least two students.
SELECT d.name,COUNT(*) AS student_count FROM departments d JOIN students s USING(department_id) GROUP BY d.department_id,d.name HAVING COUNT(*)>=2;
-- 3. LEFT JOIN: enrollments without results.
SELECT e.student_id,e.offering_id FROM enrollments e LEFT JOIN results r USING(student_id,offering_id) WHERE r.student_id IS NULL;
-- 4. Subquery: students above overall average.
SELECT DISTINCT student_id,full_name FROM v_student_results WHERE mark>(SELECT AVG(mark) FROM results);
-- 5. CTE and window function: semester ranking.
WITH averages AS (
 SELECT student_id,full_name,academic_year,semester,AVG(mark) AS avg_mark
 FROM v_student_results GROUP BY student_id,full_name,academic_year,semester
)
SELECT *,DENSE_RANK() OVER(PARTITION BY academic_year,semester ORDER BY avg_mark DESC) AS term_rank FROM averages;
-- 6. View: outstanding balances.
SELECT s.full_name,b.balance FROM v_fee_balance b JOIN students s USING(student_id) WHERE b.balance>0 ORDER BY b.balance DESC;
-- 7. CASE: performance classification.
SELECT student_id,code,mark,CASE WHEN mark>=90 THEN 'Excellent' WHEN mark>=75 THEN 'Good' WHEN mark>=50 THEN 'Pass' ELSE 'Fail' END AS grade_band FROM v_student_results;
-- 8. Leave reporting.
SELECT status,COUNT(*) AS requests FROM leave_requests GROUP BY status;
-- 9. Transactional CRUD demonstration (no persistent changes).
START TRANSACTION;
INSERT INTO students VALUES (999,'Temporary Demo','temp@example.invalid',1,2025);
SELECT * FROM students WHERE student_id=999;
UPDATE students SET department_id=2 WHERE student_id=999;
DELETE FROM students WHERE student_id=999;
ROLLBACK;
