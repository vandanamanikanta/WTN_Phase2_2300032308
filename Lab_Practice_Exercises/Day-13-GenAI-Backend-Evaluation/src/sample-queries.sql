-- Day 13 Exercise 3: Sample SQL Queries Generated & Verified for studentdb
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

-- 1. Top 5 scoring students
SELECT student_id, student_name, department, marks
FROM students
ORDER BY marks DESC
LIMIT 5;

-- 2. Average marks and student count per department
SELECT department, COUNT(*) AS total_students, ROUND(AVG(marks), 2) AS avg_marks
FROM students
GROUP BY department
ORDER BY avg_marks DESC;

-- 3. Students scoring above overall average (subquery)
SELECT student_name, department, marks
FROM students
WHERE marks > (SELECT AVG(marks) FROM students);

-- 4. Duplicate email integrity check
SELECT email, COUNT(*) AS occurrences
FROM students
GROUP BY email
HAVING COUNT(*) > 1;
