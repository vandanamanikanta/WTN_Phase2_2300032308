-- =====================================================================
-- Online Examination and Assessment System
-- MySQL 8.0 Relational Database Schema
-- Database: exam_system_db
-- =====================================================================

CREATE DATABASE IF NOT EXISTS exam_system_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE exam_system_db;

-- 1. Roles
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(150),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL,
    department VARCHAR(100),
    roll_number VARCHAR(50) UNIQUE,
    phone VARCHAR(25),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    INDEX idx_users_role (role_id),
    INDEX idx_users_active (active)
) ENGINE=InnoDB;

-- 3. Questions
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text TEXT NOT NULL,
    subject VARCHAR(100) NOT NULL,
    topic VARCHAR(120) NOT NULL,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') NOT NULL DEFAULT 'MEDIUM',
    question_type ENUM('MCQ', 'PROGRAMMING') NOT NULL DEFAULT 'MCQ',
    marks DECIMAL(6,2) NOT NULL DEFAULT 1.00,
    correct_option_key VARCHAR(10) NULL,
    starter_code TEXT NULL,
    expected_output TEXT NULL,
    programming_language VARCHAR(40) NULL,
    explanation TEXT NULL,
    created_by BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_creator FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_questions_subject (subject),
    INDEX idx_questions_difficulty (difficulty),
    INDEX idx_questions_type (question_type),
    INDEX idx_questions_creator (created_by)
) ENGINE=InnoDB;

-- 4. Question Options (MCQ options A, B, C, D)
CREATE TABLE IF NOT EXISTS question_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    option_key VARCHAR(10) NOT NULL,
    option_text TEXT NOT NULL,
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    CONSTRAINT uq_question_option UNIQUE (question_id, option_key)
) ENGINE=InnoDB;

-- 5. Exams
CREATE TABLE IF NOT EXISTS exams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    subject VARCHAR(100) NOT NULL,
    duration_minutes INT NOT NULL,
    total_marks DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    passing_percentage DECIMAL(5,2) NOT NULL DEFAULT 40.00,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') NOT NULL DEFAULT 'DRAFT',
    instructions TEXT,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exams_creator FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_exam_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_exam_window CHECK (end_time > start_time),
    INDEX idx_exams_status (status),
    INDEX idx_exams_subject (subject),
    INDEX idx_exams_creator (created_by),
    INDEX idx_exams_times (start_time, end_time)
) ENGINE=InnoDB;

-- 6. Exam Questions (Join Table)
CREATE TABLE IF NOT EXISTS exam_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    display_order INT NOT NULL DEFAULT 1,
    marks_override DECIMAL(6,2) NULL,
    CONSTRAINT fk_eq_exam FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE,
    CONSTRAINT fk_eq_question FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT uq_exam_question UNIQUE (exam_id, question_id),
    INDEX idx_eq_exam (exam_id)
) ENGINE=InnoDB;

-- 7. Exam Attempts
CREATE TABLE IF NOT EXISTS exam_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    started_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL,
    submitted_at DATETIME NULL,
    status ENUM('IN_PROGRESS', 'SUBMITTED', 'AUTO_SUBMITTED') NOT NULL DEFAULT 'IN_PROGRESS',
    auto_submitted BOOLEAN NOT NULL DEFAULT FALSE,
    current_question_index INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_attempts_exam FOREIGN KEY (exam_id) REFERENCES exams(id),
    CONSTRAINT fk_attempts_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT uq_student_exam_attempt UNIQUE (exam_id, student_id),
    INDEX idx_attempts_student (student_id),
    INDEX idx_attempts_exam (exam_id),
    INDEX idx_attempts_status (status)
) ENGINE=InnoDB;

-- 8. Student Answers
CREATE TABLE IF NOT EXISTS student_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_key VARCHAR(10) NULL,
    programming_answer TEXT NULL,
    marked_for_review BOOLEAN NOT NULL DEFAULT FALSE,
    is_correct BOOLEAN NULL,
    marks_awarded DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts(id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT uq_attempt_question UNIQUE (attempt_id, question_id)
) ENGINE=InnoDB;

-- 9. Results
CREATE TABLE IF NOT EXISTS results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL UNIQUE,
    exam_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    total_questions INT NOT NULL DEFAULT 0,
    attempted_questions INT NOT NULL DEFAULT 0,
    correct_answers INT NOT NULL DEFAULT 0,
    wrong_answers INT NOT NULL DEFAULT 0,
    total_marks DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    obtained_marks DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    percentage DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    passing_percentage DECIMAL(5,2) NOT NULL DEFAULT 40.00,
    status ENUM('PASS', 'FAIL') NOT NULL,
    evaluated_at DATETIME NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_results_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts(id),
    CONSTRAINT fk_results_exam FOREIGN KEY (exam_id) REFERENCES exams(id),
    CONSTRAINT fk_results_student FOREIGN KEY (student_id) REFERENCES users(id),
    INDEX idx_results_student (student_id),
    INDEX idx_results_exam (exam_id),
    INDEX idx_results_status (status)
) ENGINE=InnoDB;

-- 10. Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('EXAM_PUBLISHED', 'EXAM_REMINDER', 'EXAM_SUBMITTED', 'RESULT_GENERATED', 'SYSTEM') NOT NULL DEFAULT 'SYSTEM',
    reference_id BIGINT NULL,
    reference_type VARCHAR(50) NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read),
    INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB;

-- 11. Audit Logs (Platform Activity Monitoring)
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    user_email VARCHAR(150) NULL,
    user_role VARCHAR(30) NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(60) NULL,
    entity_id BIGINT NULL,
    details VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_audit_created (created_at),
    INDEX idx_audit_action (action)
) ENGINE=InnoDB;
