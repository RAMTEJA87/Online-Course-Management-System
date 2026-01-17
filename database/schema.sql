-- ============================================================================
-- College ERP Management System - MySQL 8 Database Schema (24 Core Tables)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS college_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE college_erp;

-- ----------------------------------------------------------------------------
-- 1. Authentication & Administration
-- ----------------------------------------------------------------------------

CREATE TABLE users (
    user_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB;

CREATE TABLE activity_logs (
    log_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NULL,
    action      VARCHAR(100) NOT NULL,
    module      VARCHAR(50)  NOT NULL,
    action_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details     TEXT         NULL,
    CONSTRAINT fk_activity_logs_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE SET NULL,
    INDEX idx_activity_logs_user_time (user_id, action_time),
    INDEX idx_activity_logs_module (module)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Academic Structure
-- ----------------------------------------------------------------------------

CREATE TABLE departments (
    department_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_code VARCHAR(20)  NOT NULL,
    department_name VARCHAR(100) NOT NULL,
    UNIQUE KEY uk_departments_code (department_code),
    UNIQUE KEY uk_departments_name (department_name)
) ENGINE=InnoDB;

CREATE TABLE courses (
    course_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id  BIGINT       NOT NULL,
    course_code    VARCHAR(20)  NOT NULL,
    course_name    VARCHAR(100) NOT NULL,
    duration_years INT          NOT NULL,
    CONSTRAINT chk_courses_duration CHECK (duration_years > 0 AND duration_years <= 10),
    CONSTRAINT fk_courses_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_courses_code (course_code),
    INDEX idx_courses_department (department_id)
) ENGINE=InnoDB;

CREATE TABLE academic_years (
    academic_year_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    year_name        VARCHAR(20) NOT NULL,
    start_date       DATE        NOT NULL,
    end_date         DATE        NOT NULL,
    is_current       BOOLEAN     NOT NULL DEFAULT FALSE,
    -- Enforces at most one current academic year (NULLs are ignored by UNIQUE)
    current_flag     TINYINT GENERATED ALWAYS AS (IF(is_current = TRUE, 1, NULL)) VIRTUAL,
    CONSTRAINT chk_academic_years_dates CHECK (end_date > start_date),
    UNIQUE KEY uk_academic_years_name (year_name),
    UNIQUE KEY uk_single_current_year (current_flag)
) ENGINE=InnoDB;

CREATE TABLE semesters (
    semester_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id        BIGINT NOT NULL,
    semester_number  INT    NOT NULL,
    academic_year_id BIGINT NOT NULL,
    CONSTRAINT chk_semesters_number CHECK (semester_number > 0 AND semester_number <= 16),
    CONSTRAINT fk_semesters_course
        FOREIGN KEY (course_id) REFERENCES courses(course_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_semesters_academic_year
        FOREIGN KEY (academic_year_id) REFERENCES academic_years(academic_year_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_semesters_course_num_year (course_id, semester_number, academic_year_id),
    INDEX idx_semesters_year (academic_year_id)
) ENGINE=InnoDB;

CREATE TABLE sections (
    section_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    semester_id  BIGINT      NOT NULL,
    section_name VARCHAR(20) NOT NULL,
    capacity     INT         NOT NULL,
    CONSTRAINT chk_sections_capacity CHECK (capacity > 0),
    CONSTRAINT fk_sections_semester
        FOREIGN KEY (semester_id) REFERENCES semesters(semester_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_sections_semester_name (semester_id, section_name),
    -- Composite unique key for section-semester consistency in enrollments & faculty_assignments
    UNIQUE KEY uk_sections_id_semester (section_id, semester_id)
) ENGINE=InnoDB;

CREATE TABLE subjects (
    subject_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20)  NOT NULL,
    subject_name VARCHAR(120) NOT NULL,
    credits      INT          NOT NULL,
    CONSTRAINT chk_subjects_credits CHECK (credits > 0 AND credits <= 20),
    UNIQUE KEY uk_subjects_code (subject_code)
) ENGINE=InnoDB;

CREATE TABLE semester_subjects (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    semester_id BIGINT NOT NULL,
    subject_id  BIGINT NOT NULL,
    CONSTRAINT fk_sem_subj_semester
        FOREIGN KEY (semester_id) REFERENCES semesters(semester_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_sem_subj_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_sem_subj (semester_id, subject_id),
    -- Composite unique key for faculty_assignments consistency
    UNIQUE KEY uk_sem_subj_id_semester (id, semester_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Students & Faculty
-- ----------------------------------------------------------------------------

CREATE TABLE students (
    student_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT       NOT NULL,
    roll_number    VARCHAR(30)  NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    course_id      BIGINT       NOT NULL,
    admission_year INT          NOT NULL,
    status         ENUM('ACTIVE', 'GRADUATED', 'DROPPED', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_students_course
        FOREIGN KEY (course_id) REFERENCES courses(course_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_students_user (user_id),
    UNIQUE KEY uk_students_roll (roll_number),
    INDEX idx_students_course (course_id)
) ENGINE=InnoDB;

CREATE TABLE faculty (
    faculty_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT       NOT NULL,
    employee_code VARCHAR(30)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    department_id BIGINT       NOT NULL,
    designation   VARCHAR(60)  NOT NULL,
    status        ENUM('ACTIVE', 'INACTIVE', 'ON_LEAVE') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_faculty_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_faculty_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_faculty_user (user_id),
    UNIQUE KEY uk_faculty_emp_code (employee_code),
    INDEX idx_faculty_department (department_id)
) ENGINE=InnoDB;

-- semester_id is intentionally included here to enforce:
-- 1) section belongs to the same semester via composite FK
-- 2) at most one ACTIVE enrollment per student per semester while keeping transfer history
CREATE TABLE enrollments (
    enrollment_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT NOT NULL,
    semester_id     BIGINT NOT NULL,
    section_id      BIGINT NOT NULL,
    enrollment_date DATE   NOT NULL,
    status          ENUM('ACTIVE', 'TRANSFERRED', 'COMPLETED', 'WITHDRAWN') NOT NULL DEFAULT 'ACTIVE',
    active_flag     TINYINT GENERATED ALWAYS AS (IF(status = 'ACTIVE', 1, NULL)) VIRTUAL,
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_enrollments_section_semester
        FOREIGN KEY (section_id, semester_id) REFERENCES sections(section_id, semester_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_active_student_semester (student_id, semester_id, active_flag),
    INDEX idx_enrollments_section_status (section_id, status),
    INDEX idx_enrollments_student (student_id)
) ENGINE=InnoDB;

-- semester_id is included to guarantee semester_subject and section belong to the same semester
CREATE TABLE faculty_assignments (
    assignment_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    faculty_id          BIGINT NOT NULL,
    semester_id         BIGINT NOT NULL,
    semester_subject_id BIGINT NOT NULL,
    section_id          BIGINT NOT NULL,
    CONSTRAINT fk_fa_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_fa_sem_subject
        FOREIGN KEY (semester_subject_id, semester_id) REFERENCES semester_subjects(id, semester_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_fa_section
        FOREIGN KEY (section_id, semester_id) REFERENCES sections(section_id, semester_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_faculty_assignment (faculty_id, semester_subject_id, section_id),
    INDEX idx_fa_section (section_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Attendance
-- ----------------------------------------------------------------------------

CREATE TABLE attendance_sessions (
    session_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id   BIGINT NOT NULL,
    attendance_date DATE   NOT NULL,
    period_number   INT    NOT NULL,
    CONSTRAINT chk_att_period CHECK (period_number > 0 AND period_number <= 12),
    CONSTRAINT fk_att_session_assignment
        FOREIGN KEY (assignment_id) REFERENCES faculty_assignments(assignment_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_att_session (assignment_id, attendance_date, period_number),
    INDEX idx_att_session_date (attendance_date)
) ENGINE=InnoDB;

CREATE TABLE attendance_records (
    record_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT    NOT NULL,
    student_id BIGINT    NOT NULL,
    status     ENUM('PRESENT', 'ABSENT', 'LATE', 'ON_DUTY') NOT NULL,
    marked_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_att_rec_session
        FOREIGN KEY (session_id) REFERENCES attendance_sessions(session_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_att_rec_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_att_record_session_student (session_id, student_id),
    INDEX idx_att_rec_student (student_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Examinations & Results
-- ----------------------------------------------------------------------------

CREATE TABLE examinations (
    exam_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_name   VARCHAR(100) NOT NULL,
    exam_type   VARCHAR(40)  NOT NULL,
    semester_id BIGINT       NOT NULL,
    CONSTRAINT fk_exams_semester
        FOREIGN KEY (semester_id) REFERENCES semesters(semester_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_exams_name_semester (exam_name, semester_id)
) ENGINE=InnoDB;

CREATE TABLE exam_subjects (
    exam_subject_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id         BIGINT        NOT NULL,
    subject_id      BIGINT        NOT NULL,
    max_marks       DECIMAL(6, 2) NOT NULL,
    pass_marks      DECIMAL(6, 2) NOT NULL,
    CONSTRAINT chk_exam_subj_marks CHECK (max_marks > 0 AND pass_marks >= 0 AND pass_marks <= max_marks),
    CONSTRAINT fk_exam_subj_exam
        FOREIGN KEY (exam_id) REFERENCES examinations(exam_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_exam_subj_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_exam_subject (exam_id, subject_id)
) ENGINE=InnoDB;

CREATE TABLE marks (
    mark_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_subject_id BIGINT        NOT NULL,
    student_id      BIGINT        NOT NULL,
    marks_obtained  DECIMAL(6, 2) NOT NULL,
    CONSTRAINT chk_marks_non_negative CHECK (marks_obtained >= 0),
    CONSTRAINT fk_marks_exam_subject
        FOREIGN KEY (exam_subject_id) REFERENCES exam_subjects(exam_subject_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_marks_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_marks_exam_subj_student (exam_subject_id, student_id),
    INDEX idx_marks_student (student_id)
) ENGINE=InnoDB;

CREATE TABLE grading_scales (
    grade_id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade              VARCHAR(5)    NOT NULL,
    minimum_percentage DECIMAL(5, 2) NOT NULL,
    grade_points       DECIMAL(4, 2) NOT NULL,
    CONSTRAINT chk_grading_pct CHECK (minimum_percentage >= 0 AND minimum_percentage <= 100),
    CONSTRAINT chk_grading_pts CHECK (grade_points >= 0 AND grade_points <= 10),
    UNIQUE KEY uk_grading_grade (grade),
    UNIQUE KEY uk_grading_min_pct (minimum_percentage)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Fees
-- ----------------------------------------------------------------------------

CREATE TABLE fee_structures (
    fee_structure_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id        BIGINT         NOT NULL,
    semester_id      BIGINT         NOT NULL,
    fee_type         VARCHAR(60)    NOT NULL,
    amount           DECIMAL(12, 2) NOT NULL,
    due_date         DATE           NOT NULL,
    CONSTRAINT chk_fee_struct_amount CHECK (amount > 0),
    CONSTRAINT fk_fee_struct_course
        FOREIGN KEY (course_id) REFERENCES courses(course_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_fee_struct_semester
        FOREIGN KEY (semester_id) REFERENCES semesters(semester_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_fee_struct (course_id, semester_id, fee_type)
) ENGINE=InnoDB;

CREATE TABLE student_fee_invoices (
    invoice_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id       BIGINT         NOT NULL,
    fee_structure_id BIGINT         NOT NULL,
    total_amount     DECIMAL(12, 2) NOT NULL,
    paid_amount      DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status           ENUM('UNPAID', 'PARTIALLY_PAID', 'PAID') NOT NULL DEFAULT 'UNPAID',
    CONSTRAINT chk_invoice_amounts CHECK (total_amount > 0 AND paid_amount >= 0 AND paid_amount <= total_amount),
    CONSTRAINT fk_invoice_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_invoice_fee_struct
        FOREIGN KEY (fee_structure_id) REFERENCES fee_structures(fee_structure_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_invoice_student_fee (student_id, fee_structure_id),
    INDEX idx_invoice_status (status)
) ENGINE=InnoDB;

CREATE TABLE payments (
    payment_id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id            BIGINT         NOT NULL,
    transaction_reference VARCHAR(100)   NOT NULL,
    amount                DECIMAL(12, 2) NOT NULL,
    payment_date          DATE           NOT NULL,
    payment_method        ENUM('CASH', 'UPI', 'BANK_TRANSFER', 'CHEQUE') NOT NULL,
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    CONSTRAINT fk_payments_invoice
        FOREIGN KEY (invoice_id) REFERENCES student_fee_invoices(invoice_id)
        ON DELETE RESTRICT,
    UNIQUE KEY uk_payments_tx_ref (transaction_reference),
    INDEX idx_payments_invoice (invoice_id),
    INDEX idx_payments_date (payment_date)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. Timetable
-- ----------------------------------------------------------------------------

CREATE TABLE classrooms (
    classroom_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number  VARCHAR(30) NOT NULL,
    building     VARCHAR(60) NOT NULL,
    capacity     INT         NOT NULL,
    CONSTRAINT chk_classrooms_capacity CHECK (capacity > 0),
    UNIQUE KEY uk_classrooms_room (room_number)
) ENGINE=InnoDB;

CREATE TABLE timetable_slots (
    slot_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id BIGINT NOT NULL,
    classroom_id  BIGINT NOT NULL,
    day_of_week   ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY') NOT NULL,
    start_time    TIME   NOT NULL,
    end_time      TIME   NOT NULL,
    CONSTRAINT chk_slot_times CHECK (end_time > start_time),
    CONSTRAINT fk_slot_assignment
        FOREIGN KEY (assignment_id) REFERENCES faculty_assignments(assignment_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_slot_classroom
        FOREIGN KEY (classroom_id) REFERENCES classrooms(classroom_id)
        ON DELETE RESTRICT,
    INDEX idx_slot_day_room (day_of_week, classroom_id, start_time, end_time),
    INDEX idx_slot_day_assign (day_of_week, assignment_id, start_time, end_time)
) ENGINE=InnoDB;
