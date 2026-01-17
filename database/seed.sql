-- ============================================================================
-- College ERP Management System - Sample Seed Data (Development Only)
-- ============================================================================

USE college_erp;

-- Sample 10-point grading scale (configurable)
INSERT INTO grading_scales (grade, minimum_percentage, grade_points) VALUES
('O',  90.00, 10.00),
('A+', 80.00,  9.00),
('A',  70.00,  8.00),
('B+', 60.00,  7.00),
('B',  50.00,  6.00),
('C',  40.00,  5.00),
('F',   0.00,  0.00);

-- Sample Departments
INSERT INTO departments (department_code, department_name) VALUES
('CSE', 'Computer Science and Engineering'),
('ECE', 'Electronics and Communication Engineering');

-- Sample Courses
INSERT INTO courses (department_id, course_code, course_name, duration_years) VALUES
(1, 'BTECH-CSE', 'B.Tech in Computer Science and Engineering', 4),
(2, 'BTECH-ECE', 'B.Tech in Electronics and Communication Engineering', 4);

-- Sample Academic Year
INSERT INTO academic_years (year_name, start_date, end_date, is_current) VALUES
('2026-2027', '2026-07-01', '2027-05-31', TRUE);

-- Sample Semesters
INSERT INTO semesters (course_id, semester_number, academic_year_id) VALUES
(1, 1, 1),
(1, 3, 1);

-- Sample Sections
INSERT INTO sections (semester_id, section_name, capacity) VALUES
(1, 'A', 60),
(1, 'B', 60),
(2, 'A', 60);

-- Sample Subjects
INSERT INTO subjects (subject_code, subject_name, credits) VALUES
('CS101', 'Programming in C and Data Structures', 4),
('MA101', 'Engineering Mathematics I', 4),
('CS301', 'Database Management Systems', 4),
('CS302', 'Object Oriented Programming in Java', 4);

-- Link Subjects to Semesters
INSERT INTO semester_subjects (semester_id, subject_id) VALUES
(1, 1),
(1, 2),
(2, 3),
(2, 4);

-- Sample Classrooms
INSERT INTO classrooms (room_number, building, capacity) VALUES
('AB1-101', 'Academic Block 1', 70),
('AB1-102', 'Academic Block 1', 70),
('AB2-201', 'Academic Block 2', 120);
