# Modernization Mapping — Legacy Java 8 → Modern Java 21 + Spring Boot 3.x

> Reference artifact for **Phase 3 (Comparison / Translation)** of the demo. These
> tables are the concrete construct-by-construct mapping the architect reviews and
> approves at **Checkpoint 3** before any code is written. Each row points at a real
> occurrence in `legacy-app/` so the audience can see the "before" in source.

## 1. Platform & namespace

| Legacy (before) | Modern (after) | Where in `legacy-app/` | Source |
|---|---|---|---|
| `javax.persistence.*` | `jakarta.persistence.*` | `model/Employee.java`, `model/Department.java`, etc. | Jakarta EE 9 namespace move — https://jakarta.ee/ |
| `javax.servlet.*` (WAR) | `jakarta.servlet.*` | `src/main/webapp/WEB-INF/web.xml` | https://jakarta.ee/specifications/servlet/ |
| `javax.validation.*` | `jakarta.validation.*` | `spring-boot-starter-validation` dependency | https://jakarta.ee/specifications/bean-validation/ |
| Spring Boot 2.7.18 (Spring 5) | Spring Boot 3.x (Spring 6) | `pom.xml` parent | https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide |
| Java 8 (`<java.version>1.8`) | Java 21 | `pom.xml` properties | https://www.oracle.com/java/technologies/java-se-support-roadmap.html |

## 2. Configuration & dependency injection

| Legacy (before) | Modern (after) | Where | Source |
|---|---|---|---|
| XML bean defs in `applicationContext.xml` + `@ImportResource` | `@Configuration` / `@Bean` Java config or `@ConfigurationProperties` | `config/AppConfig.java`, `applicationContext.xml`, `config/PayrollProperties.java` | https://docs.spring.io/spring-framework/reference/core/beans/java.html |
| Field injection `@Autowired` on private fields | Constructor injection (final fields) | `service/EmployeeService.java`, `service/LeaveAccrualService.java`, all controllers | https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html |
| Hard-coded constants (`Constants.java`) | Externalized `@ConfigurationProperties` bound to `application.yml` | `util/Constants.java` | https://docs.spring.io/spring-boot/reference/features/external-config.html |
| `.properties` config | `.yml` config | `src/main/resources/application.properties` | https://docs.spring.io/spring-boot/reference/features/external-config.html |
| WAR packaging + `SpringBootServletInitializer` + `web.xml` | Executable JAR (embedded server) | `WorkforceApplication.java`, `web.xml`, `pom.xml` `<packaging>` | https://docs.spring.io/spring-boot/docs/current/reference/html/deployment.html |

## 3. Language idioms

| Legacy (before) | Modern (after) | Where | Source |
|---|---|---|---|
| `java.util.Date` / `@Temporal` | `java.time.LocalDate` / `LocalDateTime` | `model/Employee.java` (`hireDate`), `model/PayrollRun.java`, `model/LeaveRequest.java` | JSR-310 — https://docs.oracle.com/javase/8/docs/api/java/time/package-summary.html |
| `Calendar` arithmetic | `Period` / `ChronoUnit` / `LocalDate` API | `util/DateUtils.java`, `service/LeaveAccrualService.java` | https://docs.oracle.com/javase/8/docs/api/java/time/Period.html |
| `SimpleDateFormat` (not thread-safe) | `DateTimeFormatter` (immutable) | `util/DateUtils.java` | https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html |
| Mutable POJO DTO + getters/setters | `record` | `dto/EmployeeDTO.java`, `dto/PayslipDTO.java` | JEP 395 — https://openjdk.org/jeps/395 |
| `if/else` chain over thresholds | `switch` expression | `service/PayrollCalculator.java` (`incomeTax`) | JEP 361 — https://openjdk.org/jeps/361 |
| Anonymous inner `Comparator` | Lambda / `Comparator.comparing(...)` | `service/EmployeeService.java` | https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html |
| Imperative filter/count loops | Streams API | `service/EmployeeService.java`, `controller/EmployeeController.java` | https://docs.oracle.com/javase/8/docs/api/java/util/stream/package-summary.html |
| Raw types (`Map`, `HashMap`) | Generics / `var` | `controller/DashboardController.java` | JEP 286 (`var`) — https://openjdk.org/jeps/286 |
| Plain enum status families | `sealed` interfaces where a closed hierarchy adds type safety | `model/EmploymentStatus.java`, `model/LeaveStatus.java` | JEP 409 — https://openjdk.org/jeps/409 |
| Concatenated multiline strings | Text blocks | (introduced during modernization for SQL/HTML literals) | JEP 378 — https://openjdk.org/jeps/378 |

## 4. Concurrency & runtime

| Legacy (before) | Modern (after) | Notes | Source |
|---|---|---|---|
| Platform-thread request handling | Virtual threads for I/O-bound endpoints (`spring.threads.virtual.enabled=true`) | Apply judiciously to blocking I/O paths, not CPU-bound work | JEP 444 — https://openjdk.org/jeps/444 |

## 5. Testing

| Legacy (before) | Modern (after) | Where | Source |
|---|---|---|---|
| JUnit 4 (`org.junit.Test`, `@Before`, `Assert.*`) | JUnit 5 (`org.junit.jupiter.api.Test`, `@BeforeEach`, `Assertions.*`) | `src/test/java/.../PayrollCalculatorTest.java` | https://junit.org/junit5/docs/current/user-guide/#migrating-from-junit4 |
| Sparse coverage (one calculator test) | Generated behavioral-equivalence tests across services + controllers | Phase 6 output | https://junit.org/junit5/docs/current/user-guide/ |

---

These mappings are intentionally **reference-only**. The `modern-app/` target is empty
in the initial state; Devin applies these mappings live during Phase 5 and the
architect approves them at Checkpoint 3 first.
