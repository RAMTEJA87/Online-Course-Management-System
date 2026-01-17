# College ERP Management System (Java 21 + MySQL 8 + JDBC)

A complete, menu-driven **Java 21 console application** for managing an engineering college, built with **JDBC**, **MySQL 8**, **Maven**, and **JUnit 5** using a clean layered architecture (`Menu → Controller → Service → DAO → MySQL`).

---

## 1. Project Overview & Tech Stack

- **Language:** Java 21 (JDK 21)
- **Database:** MySQL 8.0+ (InnoDB, `utf8mb4`)
- **Database Access:** JDBC (`mysql-connector-j` 8.4.0) with `PreparedStatement` & `try-with-resources`
- **Build Tool:** Apache Maven 3.9+
- **Testing:** JUnit 5 (`junit-jupiter` 5.10.2)
- **Export:** UTF-8 CSV with spreadsheet formula-injection protection
- **Roles:** `ADMIN`, `FACULTY`, `STUDENT`

---

## 2. Architecture & Request Flow

```text
MainMenu / RoleMenu (Console I/O)
        │
        ▼
   Controller (AdminController, FacultyController, StudentController)
        │
        ▼
    Service (Business Rules, Role Checks, Transactions, Calculations)
        │
        ▼
      DAO (Interfaces + Jdbc*DAO implementations, PreparedStatement)
        │
        ▼
  DBConnection (Fresh Connection per operation, try-with-resources)
        │
        ▼
    MySQL 8 (college_erp)
```

### Design Patterns Used
1. **DAO Pattern (`com.college.erp.dao`, `com.college.erp.dao.impl`):** Isolates all SQL and JDBC from business logic.
2. **Service Layer Pattern (`com.college.erp.service`):** Enforces role-based authorization, validation, calculations, and transaction boundaries (`setAutoCommit(false)`, `commit`, `rollback`).
3. **Manual Constructor Injection (`Main.java`):** Wires DAOs → Services → Controllers → Menus explicitly without Spring or global mutable state.
4. **Strategy Pattern (`com.college.erp.service.grading.GradingStrategy`):** `TenPointGradingStrategy` can be swapped without modifying `ResultService`.
5. **Non-Singleton `DBConnection`:** Every operation acquires a fresh `Connection` and closes it via `try-with-resources`.

---

## 3. Database Connection & Configuration

1. `DatabaseConfig` reads `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `CSV_OUTPUT_DIR` from environment variables or a local `.env` file.
2. `.env` is excluded in `.gitignore` so real credentials are never committed.
3. `DBConnection.getConnection()` opens a new JDBC connection using `DriverManager.getConnection(...)` and translates `SQLException` into `DatabaseException`.

---

## 4. Complete 24-Table MySQL 8 Schema

### Authentication & Administration
1. `users` (`user_id`, `username`, `password_hash`, `role`, `is_active`, `created_at`)
2. `activity_logs` (`log_id`, `user_id`, `action`, `module`, `action_time`, `details`)

### Academic Structure
3. `departments` (`department_id`, `department_code`, `department_name`)
4. `courses` (`course_id`, `department_id`, `course_code`, `course_name`, `duration_years`)
5. `academic_years` (`academic_year_id`, `year_name`, `start_date`, `end_date`, `is_current`, `current_flag`)
6. `semesters` (`semester_id`, `course_id`, `semester_number`, `academic_year_id`)
7. `sections` (`section_id`, `semester_id`, `section_name`, `capacity`)
8. `subjects` (`subject_id`, `subject_code`, `subject_name`, `credits`)
9. `semester_subjects` (`id`, `semester_id`, `subject_id`)

### Students & Faculty
10. `students` (`student_id`, `user_id`, `roll_number`, `full_name`, `course_id`, `admission_year`, `status`)
11. `faculty` (`faculty_id`, `user_id`, `employee_code`, `full_name`, `department_id`, `designation`, `status`)
12. `enrollments` (`enrollment_id`, `student_id`, `semester_id`, `section_id`, `enrollment_date`, `status`, `active_flag`)
13. `faculty_assignments` (`assignment_id`, `faculty_id`, `semester_id`, `semester_subject_id`, `section_id`)

### Attendance
14. `attendance_sessions` (`session_id`, `assignment_id`, `attendance_date`, `period_number`)
15. `attendance_records` (`record_id`, `session_id`, `student_id`, `status`, `marked_at`)

### Examinations & Results
16. `examinations` (`exam_id`, `exam_name`, `exam_type`, `semester_id`)
17. `exam_subjects` (`exam_subject_id`, `exam_id`, `subject_id`, `max_marks`, `pass_marks`)
18. `marks` (`mark_id`, `exam_subject_id`, `student_id`, `marks_obtained`)
19. `grading_scales` (`grade_id`, `grade`, `minimum_percentage`, `grade_points`)

### Fees
20. `fee_structures` (`fee_structure_id`, `course_id`, `semester_id`, `fee_type`, `amount`, `due_date`)
21. `student_fee_invoices` (`invoice_id`, `student_id`, `fee_structure_id`, `total_amount`, `paid_amount`, `status`)
22. `payments` (`payment_id`, `invoice_id`, `transaction_reference`, `amount`, `payment_date`, `payment_method`)

### Timetable
23. `classrooms` (`classroom_id`, `room_number`, `building`, `capacity`)
24. `timetable_slots` (`slot_id`, `assignment_id`, `classroom_id`, `day_of_week`, `start_time`, `end_time`)

---

## 5. ER Diagram

```mermaid
erDiagram
    users ||--o{ activity_logs : logs
    users ||--o| students : has
    users ||--o| faculty : has
    departments ||--o{ courses : offers
    departments ||--o{ faculty : employs
    courses ||--o{ semesters : has
    academic_years ||--o{ semesters : spans
    semesters ||--o{ sections : contains
    semesters ||--o{ semester_subjects : includes
    subjects ||--o{ semester_subjects : mapped_to
    students ||--o{ enrollments : enrolls
    sections ||--o{ enrollments : holds
    faculty ||--o{ faculty_assignments : assigned
    sections ||--o{ faculty_assignments : taught_in
    faculty_assignments ||--o{ attendance_sessions : conducts
    attendance_sessions ||--o{ attendance_records : records
    semesters ||--o{ examinations : schedules
    examinations ||--o{ exam_subjects : tests
    exam_subjects ||--o{ marks : scores
    students ||--o{ student_fee_invoices : billed
    student_fee_invoices ||--o{ payments : receives
    classrooms ||--o{ timetable_slots : hosts
    faculty_assignments ||--o{ timetable_slots : scheduled_at
```

---

## 6. Java Package Structure

- `com.college.erp.Main` — Application entry point and manual dependency wiring.
- `com.college.erp.config` — `DatabaseConfig`, `DBConnection`.
- `com.college.erp.model` & `model.enums` — 24 domain models + `Role`, `AttendanceStatus`, `EnrollmentStatus`, `InvoiceStatus`, `PaymentMethod`.
- `com.college.erp.dao` & `dao.impl` — 10 DAO interfaces + 10 `Jdbc*DAO` implementations.
- `com.college.erp.service` — `AuthService`, `AcademicService`, `StudentService`, `EnrollmentService`, `FacultyService`, `AttendanceService`, `ResultService`, `FeeService`, `TimetableService`, `ReportService`.
- `com.college.erp.service.grading` — `GradingStrategy`, `TenPointGradingStrategy`.
- `com.college.erp.controller` — `AdminController`, `FacultyController`, `StudentController`.
- `com.college.erp.menu` — `MainMenu`, `AdminMenu`, `FacultyMenu`, `StudentMenu`.
- `com.college.erp.util` — `PasswordUtil`, `InputValidator`, `DateUtil`, `ConsoleInput`, `CSVExporter`.
- `com.college.erp.exception` — `DatabaseException`, `ValidationException`, `AuthenticationException`, `AuthorizationException`, `ResourceNotFoundException`.

---

## 7. Key Business Rules

- **Authentication:** `PBKDF2WithHmacSHA256` (65,536 iterations, 16-byte random salt, constant-time `MessageDigest.isEqual`).
- **Enrollment & Transfers:** Virtual generated column enforces at most one `ACTIVE` enrollment per `(student_id, semester_id)` while preserving `TRANSFERRED` history. Section capacity is locked with `SELECT ... FOR UPDATE`.
- **Attendance:** `(PRESENT + LATE) / (PRESENT + ABSENT + LATE + ON_DUTY) × 100`. Zero sessions display `N/A (0 sessions)`.
- **Examinations & Grading:** Subject-specific `pass_marks` override percentage thresholds (below `pass_marks` → `F` / `0` points). SGPA is credit-weighted and is not computed from incomplete marks.
- **Fees:** Manual payment recording (`CASH`, `UPI`, `BANK_TRANSFER`, `CHEQUE`) updates `student_fee_invoices` and inserts `payments` atomically. Cash payments auto-generate unique `CASH-...` references.
- **Timetable:** Checks `end_time > start_time`, `classroom.capacity >= section.capacity`, and prevents classroom, faculty, and section interval overlaps.
- **CSV Export:** Exports UTF-8 CSVs with formula-injection protection (`=`, `+`, `-`, `@` prefixed with `'`) and unique non-overwriting filenames.

---

## 8. Setup, Build, Test & Run

### Database Setup
**Windows PowerShell:**
```powershell
mysql -u root -p -e "source e:/ERP/database/schema.sql; source e:/ERP/database/seed.sql;"
```
**macOS / Linux:**
```bash
mysql -u root -p -e "source database/schema.sql; source database/seed.sql;"
```

Copy `.env.example` to `.env` and fill in your local MySQL credentials.

### Run JUnit 5 Unit Tests
```powershell
mvn test
```

### Compile & Start the Console Application (Windows PowerShell)
```powershell
mvn clean compile
$mysqlJar = "$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar"
java -cp "target/classes;$mysqlJar" com.college.erp.Main
```

**Default Development Admin (bootstrapped on first run if no ADMIN exists):**
- **Username:** `admin`
- **Password:** `admin123` *(development-only)*
