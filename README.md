# Gomindz HR System

A Java 21 / Spring Boot 3.5.7 HR management application built with Spring MVC, Thymeleaf, Spring Data JPA, Hibernate and an H2 file database.

## Implemented modules

- Dashboard with live employee, attendance, leave and activity counts
- Employee directory with search, add, edit and soft archive / restore
- Attendance register with Present, Absent, Half-day and On Leave statuses, check-in / check-out and duplicate-per-employee/date prevention
- Leave requests with date validation and approve / reject workflow
- Payroll records with net-pay arithmetic (basic + allowances - deductions)
- Performance reviews with 1–5 ratings, feedback and goals
- Bulk employee CSV import and employee CSV export
- Activity log and live record-count reports
- H2 persistence; sample employee data is inserted only when the employee table is empty

> Portfolio/demo scope: payroll tax, PF/ESI, payslip generation, statutory compliance, authentication/roles, approval chains, and production security are not included. Payroll values are entered by an administrator and net pay is calculated from those inputs. Configure security and review local employment laws before any real deployment.

## Requirements

- JDK 21
- Apache Maven 3.6.3+
- Git (for GitHub upload)

Check:
```powershell
java -version
mvn -version
git --version
```

## Run on Windows

Extract the ZIP, open PowerShell in the `Gomindz-HR-System` folder (the folder containing `pom.xml`) and run:

```powershell
mvn clean test
mvn spring-boot:run
```

Open http://localhost:8080/

To build an executable JAR:
```powershell
mvn clean package
java -jar target/gomindz-hr-system-1.0.0.jar
```

## Main routes

| URL | Module |
|---|---|
| `/` | Dashboard |
| `/employees` | Employee directory |
| `/employees/new` | Add employee |
| `/employees/archived` | Archived employees |
| `/attendance` | Attendance |
| `/leaves` | Leave management |
| `/payroll` | Payroll |
| `/performance` | Performance reviews |
| `/bulk` | CSV import |
| `/activities` | Activity log |
| `/reports` | Reports |
| `/h2-console` | H2 database console |

H2 console settings: JDBC URL `jdbc:h2:file:./data/gomindz_hr`, user `sa`, blank password, driver `org.h2.Driver`.

The H2 database is stored in `data/`. It is intentionally excluded from Git via `.gitignore`; do not delete it if you want to retain local records.

## Bulk CSV import format

Header and column order:
```csv
firstName,lastName,email,phone,department,designation,city,salary,status,employmentType,joinDate
```
Use `yyyy-MM-dd` for `joinDate`. Duplicate email addresses are skipped. The importer expects simple comma-separated fields; quote/escape support for commas inside fields is not implemented.

## GitHub upload (PowerShell)

Create an empty GitHub repository, then from this project folder:

```powershell
git init
git add .
git commit -m "Build Gomindz HR management system"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

If `origin` already exists:
```powershell
git remote set-url origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

Do not commit database files, passwords, API keys or personal employee data.

## Notes

- Sample employees are fictional demo records.
- The app uses `spring.jpa.hibernate.ddl-auto=update`; keep a backup before changing entity definitions on a database with important data.
- Attendance does not automatically mark a person absent when no record exists.
- Each employee can have one attendance row per date. The unique database constraint protects against duplicates.
