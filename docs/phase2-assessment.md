# Phase 2 — Assessment & Analysis

> **Phase output** for the governed modernization of `legacy-app/`.
> Reviewed at **Checkpoint 2 — Approve Assessment** (Engineering Lead).

This phase comprehends the codebase, inventories deprecated / namespace-moved APIs,
catalogs the public API surface that must be preserved, and scores each unit by
modernization complexity. No code is changed in this phase.

## 1. Deprecation & namespace-move report

| Legacy construct | Occurrences | Files | Blocks Boot 3? | Action in Phase 5 |
|---|---|---|---|---|
| `javax.persistence.*` imports | 40 import lines (4 entities) | `Employee`, `Department`, `PayrollRun`, `LeaveRequest` | **Yes** — Boot 3 / Hibernate 6 require `jakarta.persistence` | Rewrite to `jakarta.persistence.*` |
| `javax.servlet` WAR descriptor | `web.xml` (Servlet 3.1) | `src/main/webapp/WEB-INF/web.xml` | **Yes** — `jakarta.servlet` in Boot 3 | Delete `web.xml`; ship executable JAR |
| `SpringBootServletInitializer` WAR bootstrap | 1 | `WorkforceApplication` | No, but obsolete | Drop WAR bootstrap; plain `@SpringBootApplication` + `main` |
| `java.util.Date` / `@Temporal` | 6 fields | `Employee.hireDate`, `PayrollRun.{periodStart,periodEnd,runDate}`, `LeaveRequest.{startDate,endDate}` | No (compiles) but legacy | `LocalDate` / `LocalDateTime`; drop `@Temporal` |
| `java.util.Calendar` arithmetic | 2 methods | `DateUtils.daysBetweenInclusive`, `DateUtils.monthsOfService` | No | `java.time` (`ChronoUnit`, `Period`) |
| `SimpleDateFormat` (not thread-safe) | 2 methods | `DateUtils.parseIsoDate/formatIsoDate` | No | `DateTimeFormatter` (immutable) |
| Field injection `@Autowired` | 11 fields / 6 classes | all 4 controllers + `EmployeeService` + `LeaveAccrualService` | No | Constructor injection (final fields) |
| XML bean config + `@ImportResource` | 1 file + 1 annotation | `applicationContext.xml`, `AppConfig` | No | `@ConfigurationProperties(prefix="payroll")` |
| Hard-coded constants | 6 constants | `util/Constants.java` | No | Externalize payroll config to `application.yml` |
| `.properties` config | 1 file | `application.properties` | No | `application.yml` |
| Raw types (`Map`, `HashMap`) | 1 site (`@SuppressWarnings`) | `DashboardController.dashboard` | No | Generics + `var` |
| Anonymous `Comparator` | 1 | `EmployeeService.findAllSortedByLastName` | No | `Comparator.comparing(...)` lambda |
| Imperative filter/count loop | 1 | `EmployeeService.countActiveInDepartment` | No | Streams API |
| Mutable POJO DTOs | 2 | `EmployeeDTO`, `PayslipDTO` | No | `record` |
| `if/else` tax-bracket chain | 1 | `PayrollCalculator.incomeTax` | No | `switch` expression |
| springdoc-openapi-ui **v1** (`1.8.0`) | 1 dep | `pom.xml` | **Yes** — v1 is javax | springdoc-openapi **v2** (jakarta) starter |
| Spring Boot 2.7.18 parent | parent POM | `pom.xml` | n/a (this is the move) | Boot 3.x parent |
| Java 8 (`1.8`) | properties | `pom.xml` | **Yes** — Boot 3 needs JDK 17+ | `<java.version>21</java.version>` |
| JUnit 4 (`junit:junit`) | 1 test class | `PayrollCalculatorTest` | No | JUnit 5 (Jupiter) |

**Hard blockers for Spring Boot 3** (must change to even compile/run): `javax.persistence`,
`javax.servlet`/`web.xml`, springdoc v1, JDK 8. Everything else is an idiom upgrade that
improves the code but does not block the framework move.

> Note: `spring-boot-starter-validation` is declared but no `javax.validation`
> annotations are currently used in source — the starter still moves to its Boot 3
> (`jakarta.validation`) version transitively.

## 2. Public API surface to preserve (behavioral contract)

These endpoints define the externally observable behavior that the modernized app
must reproduce. Phase 6 equivalence tests assert against this surface.

| Method | Path | Returns | Source |
|---|---|---|---|
| GET | `/api/employees` | `List<EmployeeDTO>` sorted by last name | `EmployeeController.list` |
| GET | `/api/employees/{id}` | `EmployeeDTO` or 404 | `EmployeeController.get` |
| GET | `/api/payroll/payslip/{employeeId}` | `PayslipDTO` (gross/social/tax/net) or 404 | `PayrollController.payslip` |
| GET | `/api/leave/pending` | `List<LeaveRequest>` with status PENDING | `LeaveController.pending` |
| GET | `/api/leave/balance/{employeeId}` | `int` accrued leave days (recomputed) | `LeaveController.balance` |
| GET | `/dashboard` | Thymeleaf HR dashboard view | `DashboardController.dashboard` |
| GET | `/` | redirect → `/dashboard` | `DashboardController.home` |

**Core business logic** whose outputs must stay identical:
- `PayrollCalculator`: `grossForPeriod` (÷24), `socialContribution` (×0.0765), `incomeTax` (5 brackets), `netForPeriod`.
- `LeaveAccrualService.accruedVacationDays`: 0 before 3-month wait, else `floor(20/12 × months)`.
- `DateUtils.monthsOfService` / `daysBetweenInclusive`: calendar math semantics.

## 3. Complexity scores

Heuristic per unit: **Low** = mechanical rewrite, **Medium** = logic touched but mappable
1:1, **High** = cross-cutting or behavior-sensitive. (LOC from Phase 1.)

| Unit | LOC | Drivers | Complexity |
|---|---|---|---|
| `model/Employee` | 145 | `javax→jakarta`, `Date→LocalDate`, `@Temporal` removal | **Medium** |
| `model/LeaveRequest` | 99 | `javax→jakarta`, 2 `Date→LocalDate` | **Medium** |
| `model/PayrollRun` | 88 | `javax→jakarta`, `Date→LocalDate/LocalDateTime` | **Medium** |
| `model/Department` | 70 | `javax→jakarta` only | Low |
| `dto/EmployeeDTO` | 76 | POJO → `record` + `from()` mapping | Low |
| `dto/PayslipDTO` | 64 | POJO → `record` | Low |
| `util/DateUtils` | 60 | Calendar/SimpleDateFormat → `java.time` (**behavior-sensitive**) | **High** |
| `service/PayrollCalculator` | 62 | `if/else`→`switch`; arithmetic must match to the cent | **High** |
| `service/EmployeeService` | 56 | field→ctor inject, anon class→lambda, loop→stream | Medium |
| `service/LeaveAccrualService` | 48 | field→ctor inject, `Date`→`LocalDate`, accrual math parity | **High** |
| `controller/DashboardController` | 54 | field→ctor inject, raw `Map`→generics/`var`, props bean | Medium |
| `controller/PayrollController` | 45 | field→ctor inject | Low |
| `controller/EmployeeController` | 40 | field→ctor inject, loop→stream | Low |
| `controller/LeaveController` | 34 | field→ctor inject | Low |
| `config/AppConfig` + `PayrollProperties` | 58 | XML→`@ConfigurationProperties` | Medium |
| `WorkforceApplication` | 26 | drop `SpringBootServletInitializer` | Low |
| `repository/*` (3) | 37 | none (Spring Data unchanged) | Low |
| enums (3) | 22 | none | Low |
| `PayrollCalculatorTest` | 49 | JUnit4→5 | Low |

**Risk hotspots (High):** `DateUtils`, `PayrollCalculator`, `LeaveAccrualService` — all
carry **behavioral math** that must remain bit-for-bit equivalent. These get the most
attention in Phase 6 equivalence testing.

## 4. Overall assessment

- **Size:** small, cohesive monolith (~1,112 LOC) — low blast radius.
- **Effort profile:** mostly Low/Medium mechanical rewrites; 3 High-risk units carry the
  behavioral math.
- **Hard blockers** are well-contained (4 entities, 1 web.xml, 1 dep, JDK level).
- **No seeded bugs** — the goal is stack + idiom modernization with behavioral equivalence,
  not bug-fixing.

## 5. Checkpoint 2 ask (Engineering Lead)

Accept the deprecation findings, the preserved API surface, and the complexity/risk
ranking. On approval, Phase 3 (Comparison & Translation Mapping) begins.
