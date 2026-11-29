# Employee Management System
**CSE 342 – Advanced Programming Lab | BUBT** — Java Swing + MySQL + JDBC

Desktop application to manage employees, departments and salaries (with overtime),
built to follow the approved project proposal.

## 1. Requirements
| Tool | Version |
|------|---------|
| JDK | 17 or newer |
| MySQL Server | 8.0 |
| MySQL Connector/J | 8.x (put the `.jar` in `lib/`) |
| IDE (optional) | NetBeans / IntelliJ IDEA / Eclipse |

## 2. Setup
1. **Create the database** (MySQL Workbench → open `database/schema.sql` → run, or):
   `mysql -u root -p < database/schema.sql`
2. **Download Connector/J** and copy the jar into `lib/` (see `lib/PUT_MYSQL_CONNECTOR_HERE.txt`).
3. **Set your MySQL password** in `db.properties` (`db.password=...`).
4. **Run**
   - Linux/macOS: `./run.sh`  — Windows: double-click `run.bat`
   - or from an IDE: create a project from the `src` folder, add the jar from `lib/` as a library,
     run the class `ems.Main`.

## 3. Default logins
| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Employee | `rahim` | `emp123` |

Admins can create more employee logins from **Employee Management → Create Login**.

## 4. Features (matches proposal)
| Proposal item | Where in the app |
|---|---|
| User Login & Authentication | Login screen (SHA-256 hashed passwords, roles Admin / Employee) |
| Module 1 – Employee info | **Employee Management**: add, update, delete, view |
| Module 2 – Departments | **Department Management**: add, update, delete; assign department in employee form |
| Module 3 – Salary | **Salary Management**: structure (basic, allowances, bonus, deductions), monthly calculation with overtime, history, salary slip (.txt) |
| Search & Report | **Search & Reports**: search by ID or name, per-employee salary report, department report |
| Employee role | **My Salary**: employee sees only their own history and slips |

## 5. OOP concepts → code
| Concept | Where |
|---|---|
| Classes & Objects | `Employee`, `AdministrativeStaff`, `FullTimeEmployee`, `PartTimeEmployee`, `Department`, `Salary`, `SalaryRecord`, `User` (`ems.model`) |
| Encapsulation | Private fields + getters/setters in every model class |
| Inheritance | `AdministrativeStaff`, `FullTimeEmployee`, `PartTimeEmployee` extend `Employee` |
| Abstraction | `abstract class Employee` with abstract `getEmployeeType()` and `getOvertimeMultiplier()`; `Refreshable` interface |
| Polymorphism | **Overriding:** each subclass sets its own overtime multiplier (1.5x / 1.25x / 2.0x). **Overloading:** `calculateNetSalary(s)` / `calculateNetSalary(s, ot)`, `display()` / `display(boolean)` |
| Exception handling | `InvalidInputException` + `Validator`; `SQLException` caught in every panel; duplicate-key errors handled |
| Collections | `ArrayList` for employee/department/record lists; `HashMap<Integer, Employee>` in `EmployeeDAO.getAllAsMap()` |
| Event handling | `ActionListener` / `ListSelectionListener` on all buttons and tables |

## 6. Salary formula
```
hourly rate   = basic salary / 160
overtime pay  = overtime hours x hourly rate x multiplier   (Full-Time 1.5, Part-Time 1.25, Administrative 2.0)
net salary    = basic + allowances + bonus + overtime pay - deductions
```

## 7. Database design (MySQL)
```
departments (department_id PK, name UNIQUE, description)
employees   (employee_id PK, name, email, phone, designation, joining_date,
             department_id FK -> departments, employee_type)
users       (user_id PK, username UNIQUE, password_hash, role, employee_id FK -> employees, NULL for admin)
salary      (salary_id PK, employee_id FK UNIQUE -> employees, basic_salary, allowances, bonus, deductions)
salary_records (record_id PK, employee_id FK -> employees, month_year, basic_salary, allowances, bonus,
                deductions, overtime_hours, overtime_pay, net_salary, payment_date,
                UNIQUE(employee_id, month_year))
```
Relationships: one department → many employees; one employee → one salary structure, many salary records,
at most a few logins. Deleting an employee cascades to salary, records and logins; a department that still
has employees cannot be deleted.

Operations used: INSERT, SELECT, UPDATE, DELETE, search/filter (`LIKE`), JOIN reports.

## 8. JDBC
`ems.db.DBConnection` opens connections with `DriverManager`. Every DAO (`UserDAO`, `EmployeeDAO`,
`DepartmentDAO`, `SalaryDAO`) uses **PreparedStatement** with `?` parameters (prevents SQL injection)
and try-with-resources (connections close automatically).

## 9. Project structure
```
src/ems/Main.java
src/ems/model/   Employee (abstract), FullTimeEmployee, PartTimeEmployee, AdministrativeStaff, Department, Salary, SalaryRecord, User
src/ems/dao/     UserDAO, EmployeeDAO, DepartmentDAO, SalaryDAO
src/ems/db/      DBConnection
src/ems/ui/      LoginFrame, DashboardFrame, EmployeePanel, DepartmentPanel, SalaryPanel, SearchPanel, MySalaryPanel, SlipDialog, UI
src/ems/util/    Validator, InvalidInputException, PasswordUtil, SlipGenerator
database/schema.sql
```

## 10. Team
| Member | Area |
|---|---|
| Nusrat Jahan Tonmoy | Database & Login (`schema.sql`, `db/`, `UserDAO`, `LoginFrame`) |
| Nadia Islam Maria | Employee Management (`EmployeePanel`, `EmployeeDAO`, `SearchPanel`, `DepartmentPanel`) |
| Sarah Karim | Salary Management (`SalaryPanel`, `SalaryDAO`, `SlipDialog`, `Salary*`) |
| Yeara Tabassum Anna | Documentation & Testing |
