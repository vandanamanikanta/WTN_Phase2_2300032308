-- =====================================================================
-- Online Examination and Assessment System
-- Sample Seed Data (Idempotent — safe to run after schema.sql)
-- Demo Passwords (generated via BCrypt in auth-service DataSeeder):
--   Admin:   admin@examportal.com   / Admin@123
--   Faculty: faculty@examportal.com / Faculty@123
--   Student: student@examportal.com / Student@123
-- =====================================================================

USE exam_system_db;

-- Roles
INSERT IGNORE INTO roles (name, description) VALUES
('ROLE_ADMIN', 'Platform administrator with full system control'),
('ROLE_FACULTY', 'Faculty member who manages questions and exams'),
('ROLE_STUDENT', 'Student who attends exams and views results');

-- Sample Users (only inserted if email does not exist; password hashes replaced/created by auth-service DataSeeder if starting fresh)
SET @faculty_id = (SELECT id FROM users WHERE email = 'faculty@examportal.com' LIMIT 1);
SET @student_id = (SELECT id FROM users WHERE email = 'student@examportal.com' LIMIT 1);

-- Only seed questions/exams if faculty user exists and questions table is empty
INSERT INTO questions (question_text, subject, topic, difficulty, question_type, marks, correct_option_key, explanation, created_by, active)
SELECT * FROM (
    SELECT 'What is the time complexity of searching for an element in a balanced Binary Search Tree (BST)?' AS qt,
           'Data Structures' AS subj, 'Trees' AS top, 'EASY' AS diff, 'MCQ' AS qtype, 2.00 AS mk, 'B' AS ans,
           'In a balanced BST of n nodes, height is O(log n), so search takes O(log n) time.' AS exp,
           @faculty_id AS cb, TRUE AS act
    UNION ALL
    SELECT 'Which data structure is used internally to implement Breadth-First Search (BFS) on a graph?',
           'Data Structures', 'Graphs', 'EASY', 'MCQ', 2.00, 'C',
           'BFS explores vertices level by level using a FIFO Queue.', @faculty_id, TRUE
    UNION ALL
    SELECT 'Which sorting algorithm has the best average-case time complexity of O(n log n) and is stable?',
           'Data Structures', 'Sorting', 'MEDIUM', 'MCQ', 3.00, 'A',
           'Merge Sort guarantees O(n log n) in all cases and preserves relative order of equal elements.', @faculty_id, TRUE
    UNION ALL
    SELECT 'What is the worst-case time complexity of inserting an element into a hash table with chaining?',
           'Data Structures', 'Hashing', 'MEDIUM', 'MCQ', 2.00, 'D',
           'If all keys hash to the same bucket, chaining degrades to a linked list scan of O(n).', @faculty_id, TRUE
    UNION ALL
    SELECT 'In Java, which collection class implements a self-balancing Red-Black tree to maintain sorted key order?',
           'Core Java', 'Collections', 'MEDIUM', 'MCQ', 2.00, 'B',
           'TreeMap uses a Red-Black tree, providing O(log n) get, put, and remove operations.', @faculty_id, TRUE
    UNION ALL
    SELECT 'Which keyword in Java prevents a method from being overridden by subclasses?',
           'Core Java', 'OOP', 'EASY', 'MCQ', 2.00, 'C',
           'Marking a method as final prevents subclasses from overriding its implementation.', @faculty_id, TRUE
    UNION ALL
    SELECT 'What does the @Transactional annotation in Spring Boot primarily ensure?',
           'Spring Boot', 'Transactions', 'MEDIUM', 'MCQ', 3.00, 'A',
           'It wraps the method execution inside a database transaction providing ACID atomicity and automatic rollback on unchecked exceptions.', @faculty_id, TRUE
    UNION ALL
    SELECT 'Which HTTP status code should a REST API return when a resource conflict occurs (e.g., duplicate email registration)?',
           'Spring Boot', 'REST APIs', 'EASY', 'MCQ', 2.00, 'B',
           'HTTP 409 Conflict indicates the request could not be completed due to a conflict with the current state of the target resource.', @faculty_id, TRUE
    UNION ALL
    SELECT 'In SQL, which normal form eliminates transitive functional dependencies?',
           'DBMS', 'Normalization', 'MEDIUM', 'MCQ', 2.00, 'C',
           'Third Normal Form (3NF) removes transitive dependencies of non-prime attributes on candidate keys.', @faculty_id, TRUE
    UNION ALL
    SELECT 'Which ACID property guarantees that once a transaction commits, its changes survive system crashes?',
           'DBMS', 'Transactions', 'EASY', 'MCQ', 2.00, 'D',
           'Durability ensures committed data is persisted permanently even in the event of power loss or crash.', @faculty_id, TRUE
    UNION ALL
    SELECT 'Which SQL index structure is most commonly used by MySQL InnoDB for fast range queries?',
           'DBMS', 'Indexing', 'HARD', 'MCQ', 3.00, 'A',
           'InnoDB stores clustered and secondary indexes as B+ Trees, which excel at both point and range scans.', @faculty_id, TRUE
    UNION ALL
    SELECT 'What is the main purpose of Netflix Eureka in a Spring Boot microservices architecture?',
           'Microservices', 'Service Discovery', 'EASY', 'MCQ', 2.00, 'B',
           'Eureka acts as a service registry allowing microservices to dynamically discover each other without hardcoded hostnames.', @faculty_id, TRUE
) AS seed_q
WHERE @faculty_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM questions LIMIT 1);

-- Programming Question Record
INSERT INTO questions (question_text, subject, topic, difficulty, question_type, marks, starter_code, expected_output, programming_language, explanation, created_by, active)
SELECT 'Write a Java method to check whether a given string is a palindrome ignoring case and whitespace.',
       'Core Java', 'Strings', 'MEDIUM', 'PROGRAMMING', 5.00,
       'public boolean isPalindrome(String input) {\n    // Write your solution here\n    return false;\n}',
       'isPalindrome("Race Car") -> true; isPalindrome("Java") -> false',
       'Java',
       'Use two pointers after normalizing the string (lowercase, strip whitespace).',
       @faculty_id, TRUE
WHERE @faculty_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM questions WHERE question_type = 'PROGRAMMING');

-- Insert Options for the 12 MCQ Questions (matched by exact question text so IDs stay accurate)
INSERT IGNORE INTO question_options (question_id, option_key, option_text)
SELECT q.id, opts.k, opts.v
FROM questions q
JOIN (
    SELECT 'What is the time complexity of searching for an element in a balanced Binary Search Tree (BST)?' AS qt, 'A' AS k, 'O(1)' AS v UNION ALL
    SELECT 'What is the time complexity of searching for an element in a balanced Binary Search Tree (BST)?', 'B', 'O(log n)' UNION ALL
    SELECT 'What is the time complexity of searching for an element in a balanced Binary Search Tree (BST)?', 'C', 'O(n)' UNION ALL
    SELECT 'What is the time complexity of searching for an element in a balanced Binary Search Tree (BST)?', 'D', 'O(n log n)' UNION ALL

    SELECT 'Which data structure is used internally to implement Breadth-First Search (BFS) on a graph?', 'A', 'Stack' UNION ALL
    SELECT 'Which data structure is used internally to implement Breadth-First Search (BFS) on a graph?', 'B', 'Priority Queue' UNION ALL
    SELECT 'Which data structure is used internally to implement Breadth-First Search (BFS) on a graph?', 'C', 'Queue' UNION ALL
    SELECT 'Which data structure is used internally to implement Breadth-First Search (BFS) on a graph?', 'D', 'Linked Hash Map' UNION ALL

    SELECT 'Which sorting algorithm has the best average-case time complexity of O(n log n) and is stable?', 'A', 'Merge Sort' UNION ALL
    SELECT 'Which sorting algorithm has the best average-case time complexity of O(n log n) and is stable?', 'B', 'Quick Sort' UNION ALL
    SELECT 'Which sorting algorithm has the best average-case time complexity of O(n log n) and is stable?', 'C', 'Heap Sort' UNION ALL
    SELECT 'Which sorting algorithm has the best average-case time complexity of O(n log n) and is stable?', 'D', 'Selection Sort' UNION ALL

    SELECT 'What is the worst-case time complexity of inserting an element into a hash table with chaining?', 'A', 'O(1)' UNION ALL
    SELECT 'What is the worst-case time complexity of inserting an element into a hash table with chaining?', 'B', 'O(log n)' UNION ALL
    SELECT 'What is the worst-case time complexity of inserting an element into a hash table with chaining?', 'C', 'O(n log n)' UNION ALL
    SELECT 'What is the worst-case time complexity of inserting an element into a hash table with chaining?', 'D', 'O(n)' UNION ALL

    SELECT 'In Java, which collection class implements a self-balancing Red-Black tree to maintain sorted key order?', 'A', 'HashMap' UNION ALL
    SELECT 'In Java, which collection class implements a self-balancing Red-Black tree to maintain sorted key order?', 'B', 'TreeMap' UNION ALL
    SELECT 'In Java, which collection class implements a self-balancing Red-Black tree to maintain sorted key order?', 'C', 'LinkedHashMap' UNION ALL
    SELECT 'In Java, which collection class implements a self-balancing Red-Black tree to maintain sorted key order?', 'D', 'ConcurrentHashMap' UNION ALL

    SELECT 'Which keyword in Java prevents a method from being overridden by subclasses?', 'A', 'static' UNION ALL
    SELECT 'Which keyword in Java prevents a method from being overridden by subclasses?', 'B', 'abstract' UNION ALL
    SELECT 'Which keyword in Java prevents a method from being overridden by subclasses?', 'C', 'final' UNION ALL
    SELECT 'Which keyword in Java prevents a method from being overridden by subclasses?', 'D', 'private' UNION ALL

    SELECT 'What does the @Transactional annotation in Spring Boot primarily ensure?', 'A', 'Atomic database execution with automatic rollback on failure' UNION ALL
    SELECT 'What does the @Transactional annotation in Spring Boot primarily ensure?', 'B', 'In-memory HTTP response caching' UNION ALL
    SELECT 'What does the @Transactional annotation in Spring Boot primarily ensure?', 'C', 'Automatic JWT token validation' UNION ALL
    SELECT 'What does the @Transactional annotation in Spring Boot primarily ensure?', 'D', 'Asynchronous Kafka message broadcasting' UNION ALL

    SELECT 'Which HTTP status code should a REST API return when a resource conflict occurs (e.g., duplicate email registration)?', 'A', '400 Bad Request' UNION ALL
    SELECT 'Which HTTP status code should a REST API return when a resource conflict occurs (e.g., duplicate email registration)?', 'B', '409 Conflict' UNION ALL
    SELECT 'Which HTTP status code should a REST API return when a resource conflict occurs (e.g., duplicate email registration)?', 'C', '404 Not Found' UNION ALL
    SELECT 'Which HTTP status code should a REST API return when a resource conflict occurs (e.g., duplicate email registration)?', 'D', '503 Service Unavailable' UNION ALL

    SELECT 'In SQL, which normal form eliminates transitive functional dependencies?', 'A', '1NF' UNION ALL
    SELECT 'In SQL, which normal form eliminates transitive functional dependencies?', 'B', '2NF' UNION ALL
    SELECT 'In SQL, which normal form eliminates transitive functional dependencies?', 'C', '3NF' UNION ALL
    SELECT 'In SQL, which normal form eliminates transitive functional dependencies?', 'D', 'BCNF only' UNION ALL

    SELECT 'Which ACID property guarantees that once a transaction commits, its changes survive system crashes?', 'A', 'Atomicity' UNION ALL
    SELECT 'Which ACID property guarantees that once a transaction commits, its changes survive system crashes?', 'B', 'Consistency' UNION ALL
    SELECT 'Which ACID property guarantees that once a transaction commits, its changes survive system crashes?', 'C', 'Isolation' UNION ALL
    SELECT 'Which ACID property guarantees that once a transaction commits, its changes survive system crashes?', 'D', 'Durability' UNION ALL

    SELECT 'Which SQL index structure is most commonly used by MySQL InnoDB for fast range queries?', 'A', 'B+ Tree' UNION ALL
    SELECT 'Which SQL index structure is most commonly used by MySQL InnoDB for fast range queries?', 'B', 'Hash Index only' UNION ALL
    SELECT 'Which SQL index structure is most commonly used by MySQL InnoDB for fast range queries?', 'C', 'Trie' UNION ALL
    SELECT 'Which SQL index structure is most commonly used by MySQL InnoDB for fast range queries?', 'D', 'Adjacency List' UNION ALL

    SELECT 'What is the main purpose of Netflix Eureka in a Spring Boot microservices architecture?', 'A', 'Database schema migration' UNION ALL
    SELECT 'What is the main purpose of Netflix Eureka in a Spring Boot microservices architecture?', 'B', 'Dynamic service registration and discovery' UNION ALL
    SELECT 'What is the main purpose of Netflix Eureka in a Spring Boot microservices architecture?', 'C', 'Symmetric password encryption' UNION ALL
    SELECT 'What is the main purpose of Netflix Eureka in a Spring Boot microservices architecture?', 'D', 'Frontend static asset bundling'
) AS opts ON q.question_text = opts.qt;

-- Sample Examinations (1 Available Now, 1 Upcoming, 1 Draft)
INSERT INTO exams (title, description, subject, duration_minutes, total_marks, passing_percentage, start_time, end_time, status, instructions, created_by)
SELECT 'Full-Stack Java & DSA Assessment',
       'Core assessment covering Data Structures, Java Collections, Spring Boot REST APIs, and DBMS fundamentals.',
       'Computer Science', 20, 14.00, 40.00,
       DATE_SUB(NOW(), INTERVAL 1 DAY),
       DATE_ADD(NOW(), INTERVAL 14 DAY),
       'PUBLISHED',
       '1. Read each question carefully before selecting an answer.\n2. You can navigate freely between questions and mark items for review.\n3. The examination auto-submits when the countdown timer reaches 00:00.\n4. Do not refresh or close the browser tab during the assessment.\n5. Once submitted, answers cannot be modified.',
       @faculty_id
WHERE @faculty_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM exams WHERE title = 'Full-Stack Java & DSA Assessment');

INSERT INTO exams (title, description, subject, duration_minutes, total_marks, passing_percentage, start_time, end_time, status, instructions, created_by)
SELECT 'DBMS & Indexing Midterm',
       'Focused midterm evaluation covering Normalization, ACID transactions, and MySQL B+ Tree indexing.',
       'DBMS', 15, 7.00, 50.00,
       DATE_ADD(NOW(), INTERVAL 2 DAY),
       DATE_ADD(NOW(), INTERVAL 10 DAY),
       'PUBLISHED',
       'Ensure a stable internet connection before beginning. All MCQ questions are auto-evaluated upon submission.',
       @faculty_id
WHERE @faculty_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM exams WHERE title = 'DBMS & Indexing Midterm');

INSERT INTO exams (title, description, subject, duration_minutes, total_marks, passing_percentage, start_time, end_time, status, instructions, created_by)
SELECT 'Microservices Architecture Quiz (Draft)',
       'Upcoming quiz on Eureka, API Gateway, OpenFeign, and Kafka event-driven architecture.',
       'Microservices', 15, 2.00, 40.00,
       DATE_ADD(NOW(), INTERVAL 5 DAY),
       DATE_ADD(NOW(), INTERVAL 15 DAY),
       'DRAFT',
       'Draft examination awaiting faculty review before publishing.',
       @faculty_id
WHERE @faculty_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM exams WHERE title = 'Microservices Architecture Quiz (Draft)');

-- Link questions to Exam 1 (Full-Stack Java & DSA Assessment — 6 MCQs = 14 marks)
SET @exam1_id = (SELECT id FROM exams WHERE title = 'Full-Stack Java & DSA Assessment' LIMIT 1);
INSERT IGNORE INTO exam_questions (exam_id, question_id, display_order)
SELECT @exam1_id, q.id, row_num FROM (
    SELECT id, ROW_NUMBER() OVER (ORDER BY id ASC) AS row_num
    FROM questions
    WHERE question_type = 'MCQ'
      AND subject IN ('Data Structures', 'Core Java', 'Spring Boot')
    LIMIT 6
) q WHERE @exam1_id IS NOT NULL;

UPDATE exams e
SET e.total_marks = COALESCE((
    SELECT SUM(COALESCE(eq.marks_override, q.marks))
    FROM exam_questions eq JOIN questions q ON q.id = eq.question_id
    WHERE eq.exam_id = e.id
), 0)
WHERE e.id = @exam1_id;

-- Link DBMS questions to Exam 2
SET @exam2_id = (SELECT id FROM exams WHERE title = 'DBMS & Indexing Midterm' LIMIT 1);
INSERT IGNORE INTO exam_questions (exam_id, question_id, display_order)
SELECT @exam2_id, q.id, row_num FROM (
    SELECT id, ROW_NUMBER() OVER (ORDER BY id ASC) AS row_num
    FROM questions
    WHERE subject = 'DBMS'
) q WHERE @exam2_id IS NOT NULL;

UPDATE exams e
SET e.total_marks = COALESCE((
    SELECT SUM(COALESCE(eq.marks_override, q.marks))
    FROM exam_questions eq JOIN questions q ON q.id = eq.question_id
    WHERE eq.exam_id = e.id
), 0)
WHERE e.id = @exam2_id;

-- Link Microservices question to Exam 3
SET @exam3_id = (SELECT id FROM exams WHERE title = 'Microservices Architecture Quiz (Draft)' LIMIT 1);
INSERT IGNORE INTO exam_questions (exam_id, question_id, display_order)
SELECT @exam3_id, q.id, 1 FROM questions q WHERE q.subject = 'Microservices' LIMIT 1;

-- Welcome Notification for Student
INSERT INTO notifications (user_id, title, message, type, reference_id, reference_type, is_read)
SELECT @student_id,
       'Welcome to ExamSphere',
       'The Full-Stack Java & DSA Assessment is now open! Check your Available Examinations tab to begin.',
       'EXAM_PUBLISHED',
       @exam1_id,
       'EXAM',
       FALSE
WHERE @student_id IS NOT NULL AND @exam1_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM notifications WHERE user_id = @student_id);
