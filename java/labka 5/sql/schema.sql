-- ============================================================
--  Лабораторна робота №5  |  Предметна область: Університет
-- ============================================================

-- 1. Створення БД
CREATE DATABASE IF NOT EXISTS university_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE university_db;

-- 2. Створення користувача (не адміністратора)
--    Виконай ці команди від імені root:
-- CREATE USER 'uni_user'@'localhost' IDENTIFIED BY 'uni_pass123';
-- GRANT ALL PRIVILEGES ON university_db.* TO 'uni_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ============================================================
--  Таблиці
-- ============================================================

-- Користувачі системи (авторизація)
CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,   -- SHA-256 hex (32 bytes -> 64 chars)
    role     ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Викладачі
CREATE TABLE IF NOT EXISTS teachers (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50)  NOT NULL,
    last_name  VARCHAR(50)  NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    department VARCHAR(100) NOT NULL
);

-- Курси
CREATE TABLE IF NOT EXISTS courses (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    description TEXT,
    credits     INT          NOT NULL DEFAULT 3,
    teacher_id  INT,
    CONSTRAINT fk_course_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id)
        ON DELETE SET NULL
);

-- Студенти
CREATE TABLE IF NOT EXISTS students (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50)  NOT NULL,
    last_name  VARCHAR(50)  NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    year       INT          NOT NULL DEFAULT 1
);

-- Записи на курси (зв'язок M:N між student та course)
CREATE TABLE IF NOT EXISTS enrollments (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id  INT NOT NULL,
    grade      DECIMAL(4,2),
    enrolled_at DATE DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_enroll_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_enroll_course
        FOREIGN KEY (course_id)  REFERENCES courses(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_enrollment UNIQUE (student_id, course_id)
);

-- ============================================================
--  Початкові дані
-- ============================================================

-- Адмін (пароль: admin123  -> SHA-256)
INSERT INTO users (username, password, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN');

INSERT INTO teachers (first_name, last_name, email, department) VALUES
('Іван',    'Петренко', 'petrenko@uni.edu',  'Кафедра інформатики'),
('Олена',   'Коваль',   'koval@uni.edu',     'Кафедра математики'),
('Михайло', 'Сидоренко','sydorenko@uni.edu', 'Кафедра фізики');

INSERT INTO courses (title, description, credits, teacher_id) VALUES
('Бази даних',    'Реляційні БД, SQL, JDBC',         4, 1),
('Алгебра',       'Лінійна алгебра та аналіз',        3, 2),
('Фізика',        'Механіка та термодинаміка',         3, 3),
('Програмування', 'Java SE, OOP, Design Patterns',    5, 1);

INSERT INTO students (first_name, last_name, email, year) VALUES
('Анна',    'Іваненко', 'ivanka@student.edu',  2),
('Богдан',  'Мельник',  'bogdan@student.edu',  1),
('Дарина',  'Шевченко', 'daryna@student.edu',  3);

INSERT INTO enrollments (student_id, course_id, grade) VALUES
(1, 1, 90.5),
(1, 4, 85.0),
(2, 1, NULL),
(2, 2, 78.0),
(3, 3, 92.0),
(3, 4, 88.5);
