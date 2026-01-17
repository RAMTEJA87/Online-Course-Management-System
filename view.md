# College ERP Management System — Complete End-to-End Project Flow

This guide traces the **exact execution flow** of the application from the moment you run `Main.java` to every action in the **Admin**, **Faculty**, and **Student** menus, down to MySQL and back.

---

## 1. Application Startup Flow (`Main.java`)

```mermaid
flowchart TD
    Start(["java -cp ... com.college.erp.Main"]) --> Config["1. new DatabaseConfig()<br/>Reads .env / env vars (DB_URL, DB_USER, DB_PASSWORD)"]
    Config --> DBConn["2. new DBConnection(config)<br/>Holds DB credentials (no open connection yet)"]
    DBConn --> DAOs["3. Create 10 Jdbc*DAO objects<br/>(each receives dbConnection)"]
    DAOs --> Services["4. Create 10 Service objects<br/>(each receives required DAOs + AuthService)"]
    Services --> Bootstrap["5. authService.bootstrapAdminIfEmpty('admin', 'admin123')<br/>Inserts default ADMIN if users table has 0 admins"]
    Bootstrap --> Input["6. new ConsoleInput(new Scanner(System.in))"]
    Input --> Ctrls["7. Create AdminController, FacultyController, StudentController"]
    Ctrls --> Menus["8. Create AdminMenu, FacultyMenu, StudentMenu, MainMenu"]
    Menus --> Run["9. mainMenu.start()<br/>Enters console loop"]
```

---

## 2. Login & Role Routing Flow (`MainMenu.java`)

```mermaid
flowchart TD
    MainMenu["MainMenu.start()"] --> Choice{"User choice?"}
    Choice -->|"0"| Exit(["Print 'Goodbye!' & Exit"])
    Choice -->|"1"| Prompt["Read username &amp; password via ConsoleInput"]
    Prompt --> Auth["authService.login(username, password)"]
    Auth --> FindUser["JdbcUserDAO.findByUsername(username)"]
    FindUser -->|"Not found / inactive / wrong PBKDF2 hash"| Fail["Throw AuthenticationException<br/>Print 'Login failed: ...'"] --> MainMenu
    FindUser -->|"Valid"| Log["JdbcUserDAO.logActivity('LOGIN', 'AUTH')"]
    Log --> Role{"user.getRole()?"}
    Role -->|"ADMIN"| AdminMenu["adminMenu.show(user)"]
    Role -->|"FACULTY"| FacultyMenu["facultyMenu.show(user)"]
    Role -->|"STUDENT"| StudentMenu["studentMenu.show(user)"]
    AdminMenu -->|"0. Logout"| MainMenu
    FacultyMenu -->|"0. Logout"| MainMenu
    StudentMenu -->|"0. Logout"| MainMenu
```

---

## 3. Admin Flows (`AdminMenu` → `AdminController` → `Services` → `DAOs` → `MySQL`)

### A. Academic Setup (Department → Course → Section)
1. **Create Department:** `AdminMenu (1)` → `AdminController.createDepartment` → `AcademicService.createDepartment` (checks `ADMIN`, validates non-blank) → `JdbcAcademicDAO.createDepartment` → `INSERT INTO departments`.
2. **Create Course:** `AdminMenu (3)` → `AdminController.createCourse` → `AcademicService.createCourse` (checks `ADMIN`, duration 1–10) → `JdbcAcademicDAO.createCourse` → `INSERT INTO courses`.
3. **Create Section:** `AdminMenu (4)` → `AdminController.createSection` → `AcademicService.createSection` (checks `ADMIN`, capacity 1–500) → `JdbcAcademicDAO.createSection` → `INSERT INTO sections`.

### B. Student Registration, Enrollment & Section Transfer
```mermaid
flowchart LR
    A["AdminMenu (5)<br/>Register Student"] --> B["StudentService.registerStudent<br/>setAutoCommit(false)"]
    B --> C["JdbcUserDAO.createUser(conn)<br/>Role=STUDENT, PBKDF2 hash"]
    C --> D["JdbcStudentDAO.createStudent(conn)<br/>roll_number, course_id"]
    D --> E["conn.commit() + logActivity"]

    F["AdminMenu (6)<br/>Enroll Student"] --> G["EnrollmentService.enrollStudent<br/>setAutoCommit(false)"]
    G --> H["Verify section belongs to semester"]
    H --> I["Lock section capacity (FOR UPDATE)<br/>Check count < capacity"]
    I --> J["JdbcEnrollmentDAO.createEnrollment(conn)<br/>status=ACTIVE"]
    J --> K["conn.commit()"]

    L["AdminMenu (7)<br/>Transfer Section"] --> M["EnrollmentService.transferSection<br/>setAutoCommit(false)"]
    M --> N["Lock target section (FOR UPDATE)"]
    N --> O["Mark old ACTIVE -> TRANSFERRED"]
    O --> P["Insert new ACTIVE enrollment"]
    P --> Q["conn.commit()"]
```

### C. Faculty Registration & Assignment
1. **Register Faculty:** `AdminMenu (8)` → `FacultyService.registerFaculty` (`setAutoCommit(false)`) → `JdbcUserDAO.createUser` (`Role.FACULTY`) + `JdbcFacultyDAO.createFaculty` → `conn.commit()`.
2. **Assign Faculty:** `AdminMenu (9)` → `FacultyService.assignFaculty` → verifies `semester_subject.semester_id == section.semester_id` → `JdbcFacultyDAO.createAssignment` → `INSERT INTO faculty_assignments`.

### D. Fee Structure, Invoice & Payment Recording
```mermaid
flowchart LR
    A["AdminMenu (10)<br/>Fee Structure &amp; Invoice"] --> B["FeeService.createFeeStructure<br/>INSERT INTO fee_structures"]
    B --> C["FeeService.generateInvoice<br/>INSERT INTO student_fee_invoices (UNPAID)"]
    D["AdminMenu (11)<br/>Record Payment"] --> E["FeeService.recordPayment<br/>setAutoCommit(false)"]
    E --> F["Lock invoice (FOR UPDATE)"]
    F --> G["Check paid + amount <= total<br/>Auto-gen CASH-YYYYMMDD-XXXX if CASH"]
    G --> H["JdbcFeeDAO.createPayment(conn)<br/>INSERT INTO payments"]
    H --> I["JdbcFeeDAO.updateInvoicePayment(conn)<br/>PARTIALLY_PAID or PAID"]
    I --> J["conn.commit()"]
```

### E. Timetable Scheduling & Conflict Detection
1. `AdminMenu (12)` → `AdminController.scheduleTimetableSlot` → `TimetableService.scheduleSlot` (`setAutoCommit(false)`):
   - Validates `endTime > startTime` and `classroom.capacity >= section.capacity`.
   - Checks **Classroom conflict**, **Faculty conflict**, and **Section conflict** (`existing.start < requested.end AND existing.end > requested.start`).
   - Inserts into `timetable_slots` → `conn.commit()`.

### F. Reports, CSV Export & Activity Logs
1. `AdminMenu (13)` → `ReportService.getStudentListReport` → `JdbcReportDAO.getStudentListReport` → prints to console → `CSVExporter.export` writes UTF-8 CSV to `./exports/student_list_<timestamp>.csv`.
2. `AdminMenu (14)` → `ReportService.getRecentActivityLogs` → `JdbcUserDAO.findRecentLogs(20)` → prints recent audit trail.

---

## 4. Faculty Flow (`FacultyMenu` → `FacultyController` → `Services` → `DAOs`)

```mermaid
flowchart TD
    FM["FacultyMenu"] --> M1["1. View My Assignments<br/>FacultyService.getMyAssignments"]
    FM --> M2["2. Create Attendance Session<br/>AttendanceService.createSession<br/>(verifies assignment ownership)"]
    FM --> M3["3. Mark / Update Attendance<br/>AttendanceService.markAttendance<br/>(verifies student is ACTIVE in section)"]
    FM --> M4["4. Enter / Update Exam Marks<br/>ResultService.enterMark<br/>(validates 0 <= marks <= max_marks)"]
```

---

## 5. Student Flow (`StudentMenu` → `StudentController` → `Services` → `DAOs`)

Every student action enforces **self-only access** (`student.getUserId().equals(actor.getUserId())`):

```mermaid
flowchart TD
    SM["StudentMenu"] --> S1["1. View Profile<br/>StudentService.getStudentByUserId"]
    SM --> S2["2. View Enrollments<br/>EnrollmentService.getStudentEnrollments"]
    SM --> S3["3. View Attendance %<br/>AttendanceService.calculateAttendancePercentage<br/>(PRESENT + LATE) / total * 100"]
    SM --> S4["4. View Exam Result (SGPA)<br/>ResultService.calculateSGPA<br/>(TenPointGradingStrategy + pass_marks check)"]
    SM --> S5["5. View Fee Invoices<br/>FeeService.getStudentInvoices<br/>(shows Total, Paid, Pending, Status)"]
    SM --> S6["6. View Section Timetable<br/>TimetableService.getSectionTimetable"]
```

---

## 6. How Every Layer Communicates (Summary)

1. **Menu** only reads numbers/choices and catches `RuntimeException` to print friendly `Error: ...` messages.
2. **Controller** gathers specific inputs (`ConsoleInput`) and calls one **Service** method.
3. **Service** checks `AuthService.requireRole(...)`, validates inputs (`InputValidator`), manages transactions (`conn.setAutoCommit(false)` / `commit()` / `rollback()`), and calls **DAO** methods.
4. **DAO** runs `PreparedStatement` queries using `DBConnection.getConnection()` inside `try-with-resources` and returns **Model** objects (or IDs).
