# Phase 1 — Intake & Inventory

> **Phase output** for the governed modernization of `legacy-app/` (Globex Workforce monolith).
> Reviewed at **Checkpoint 1 — Approve Scope** (Engineering Lead).

## 1. Target & boundaries

| Item | Value |
|---|---|
| Application | Globex Workforce Platform — HR / payroll / leave monolith |
| Source root | `legacy-app/` |
| Target root | `modern-app/` (currently empty scaffold) |
| Source stack | Java 8 (`1.8`) · Spring Boot 2.7.18 (Spring 5) · `javax.*` · XML bean config · WAR |
| Target stack | Java 21 · Spring Boot 3.x (Spring 6) · `jakarta.*` · Java config · executable JAR |
| In scope | All `legacy-app/` Java source, resources, build & deployment descriptors |
| Out of scope | The process `dashboard/` and `docs/` (these track the migration, they are not the app) |

## 2. Module / build manifest

Single-module Maven project.

| Field | Value |
|---|---|
| GroupId : ArtifactId | `com.globex : workforce-monolith` |
| Version | `1.0.0-SNAPSHOT` |
| Packaging | `war` (`finalName=workforce-monolith`) |
| Parent | `spring-boot-starter-parent:2.7.18` |
| `java.version` | `1.8` |

### Declared dependencies

| Dependency | Notes / modernization relevance |
|---|---|
| `spring-boot-starter-web` | Spring MVC (Spring 5 → 6) |
| `spring-boot-starter-thymeleaf` | Server-rendered HR dashboard |
| `spring-boot-starter-data-jpa` | Hibernate via `javax.persistence` |
| `spring-boot-starter-validation` | `javax.validation` |
| `com.h2database:h2` (runtime) | Embedded DB |
| `org.springdoc:springdoc-openapi-ui:1.8.0` | Swagger UI v1 (javax) → springdoc v2 (jakarta) |
| `spring-boot-starter-tomcat` (provided) | WAR-on-shared-Tomcat → embedded server in JAR |
| `junit:junit:4.13.2` (test) | JUnit 4 → JUnit 5 |

## 3. Source inventory

`src/main/java/com/globex/workforce/` — **24 Java files, ~1,112 LOC** (+ 49 LOC JUnit 4 test).

| Package | Count | Files |
|---|---|---|
| (root) | 1 | `WorkforceApplication` (WAR entrypoint, `SpringBootServletInitializer`) |
| `config` | 2 | `AppConfig` (`@ImportResource`), `PayrollProperties` (XML-wired POJO) |
| `model` | 7 | `Employee`, `Department`, `PayrollRun`, `LeaveRequest`, `EmploymentStatus`, `LeaveType`, `LeaveStatus` |
| `repository` | 3 | `EmployeeRepository`, `DepartmentRepository`, `LeaveRequestRepository` |
| `service` | 3 | `PayrollCalculator`, `EmployeeService`, `LeaveAccrualService` |
| `controller` | 4 | `EmployeeController`, `PayrollController`, `LeaveController`, `DashboardController` |
| `dto` | 2 | `EmployeeDTO`, `PayslipDTO` |
| `util` | 2 | `DateUtils`, `Constants` |

### Resources & descriptors

| File | Role |
|---|---|
| `src/main/resources/application.properties` | Datasource / JPA / H2 console config (`.properties`, not `.yml`) |
| `src/main/resources/applicationContext.xml` | Legacy XML bean def for `payrollProperties` |
| `src/main/resources/data.sql` | Seed data: 3 departments, 6 employees, 2 payroll runs, 3 leave requests |
| `src/main/resources/templates/dashboard.html` | Thymeleaf HR dashboard view |
| `src/main/webapp/WEB-INF/web.xml` | Servlet 3.1 deployment descriptor (`javax`, WAR) |
| `src/test/java/.../PayrollCalculatorTest.java` | JUnit 4 test (4 cases) |

## 4. Legacy-footprint signal counts (for scope sizing)

| Signal | Where |
|---|---|
| Files importing `javax.*` | 4 (`Employee`, `Department`, `PayrollRun`, `LeaveRequest`) |
| Files using `java.util.Date` / `Calendar` / `SimpleDateFormat` | 5 (`Employee`, `PayrollRun`, `LeaveRequest`, `DateUtils`, `LeaveAccrualService`) |
| `@Autowired` field-injection sites | 6 classes, 11 fields total |
| XML bean config | 1 file (`applicationContext.xml`) + `@ImportResource` |
| WAR / servlet artifacts | `web.xml`, `SpringBootServletInitializer`, provided-scope Tomcat, `war` packaging |
| JUnit 4 | 1 test class |

## 5. Build verification ("before" state runs)

`mvn -B -ntp verify` in `legacy-app/`:

- Compiles on **JDK 8**.
- JUnit 4 suite: **Tests run: 4, Failures: 0, Errors: 0**.
- Packages `target/workforce-monolith.war`.

The legacy app is a clean, buildable baseline — a valid starting point for modernization.

## 6. Checkpoint 1 ask (Engineering Lead)

Confirm:
1. The **target app** is `legacy-app/` and output lands in `modern-app/`.
2. The **modernization boundary** is the whole monolith (stack + idioms), not a partial slice.
3. The **target stack** is Java 21 + Spring Boot 3.x.

On approval, Phase 2 (Assessment & Analysis) begins.
