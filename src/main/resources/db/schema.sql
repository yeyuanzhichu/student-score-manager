-- 班级学生成绩管理系统 - MySQL 8 数据库结构
-- 由 DatabaseInitializer 在应用启动时自动执行

CREATE TABLE IF NOT EXISTS users (
    id            INT          NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name  VARCHAR(50)  NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    CONSTRAINT ck_users_role CHECK (role IN ('TEACHER', 'ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS classes (
    id         INT         NOT NULL AUTO_INCREMENT,
    class_name VARCHAR(60) NOT NULL,
    grade_year INT         NOT NULL,
    major      VARCHAR(80) NOT NULL,
    advisor    VARCHAR(50),
    PRIMARY KEY (id),
    UNIQUE KEY uk_classes_name (class_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS students (
    id            INT          NOT NULL AUTO_INCREMENT,
    student_no    VARCHAR(20)  NOT NULL,
    name          VARCHAR(50)  NOT NULL,
    gender        VARCHAR(10)  NOT NULL DEFAULT '男',
    class_id      INT          NOT NULL,
    phone         VARCHAR(20),
    password_hash VARCHAR(100) NOT NULL,
    status        TINYINT      NOT NULL DEFAULT 1,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_students_no (student_no),
    KEY idx_students_class (class_id),
    CONSTRAINT fk_students_class FOREIGN KEY (class_id) REFERENCES classes (id),
    CONSTRAINT ck_students_gender CHECK (gender IN ('男', '女')),
    CONSTRAINT ck_students_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS courses (
    id           INT          NOT NULL AUTO_INCREMENT,
    course_code  VARCHAR(20)  NOT NULL,
    course_name  VARCHAR(80)  NOT NULL,
    credit       DECIMAL(3,1) NOT NULL,
    teacher_name VARCHAR(50)  NOT NULL,
    semester     VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_courses_code (course_code),
    CONSTRAINT ck_courses_credit CHECK (credit > 0 AND credit <= 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS scores (
    id         INT          NOT NULL AUTO_INCREMENT,
    student_id INT          NOT NULL,
    course_id  INT          NOT NULL,
    score      DECIMAL(4,1) NOT NULL,
    entered_by INT,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_scores_student_course (student_id, course_id),
    KEY idx_scores_course (course_id),
    KEY idx_scores_student (student_id),
    CONSTRAINT fk_scores_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_scores_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_scores_user FOREIGN KEY (entered_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT ck_scores_value CHECK (score >= 0 AND score <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
