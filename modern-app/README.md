# modern-app/ — Globex Workforce on Java 21 + Spring Boot 3

The legacy `legacy-app/` (Java 8, Spring Boot 2.7, WAR) rebuilt on **Java 21 + Spring Boot 3.3**,
with the same HTTP contract, the same dashboard, and the same payroll / leave math.

```bash
cd modern-app
JAVA_HOME=/path/to/jdk-21 mvn verify          # 9,011 tests: unit, golden-master, API contract, ArchUnit
java -jar target/workforce-platform.jar       # http://localhost:8081/dashboard  (PORT env overrides)
```

## What changed

| Legacy | Modern |
|---|---|
| `javax.persistence`, WAR + `SpringBootServletInitializer` | `jakarta.persistence`, executable JAR |
| `java.util.Date`, `@Temporal`, `Calendar`, `SimpleDateFormat` | `LocalDate` / `LocalDateTime`, `ChronoUnit.MONTHS`, injected `Clock` |
| `util/Constants.java` + `applicationContext.xml` | `application.yml` → validated `@ConfigurationProperties` records (`PayrollProperties`, `LeaveProperties`, `CompanyProperties`) |
| tax `if/else` ladder with literals | ordered `income-tax-brackets` list, validated ascending at startup |
| `@Autowired` fields | constructor injection (enforced by ArchUnit) |
| mutable DTO POJOs, raw entities returned from `/api/leave/pending` | Java `record` DTOs; controllers never see entities or repositories |
| anonymous `Comparator`, counting loops | `Comparator.comparing`, streams, `toList()` |
| `new Date()` inside accrual | `LocalDate.now(clock)` — deterministic in tests |
| no health endpoint, JUnit 4 | Actuator `/actuator/health`, JUnit 5 + ArchUnit, virtual threads on |

## How equivalence is proven

1. **Golden master** — `tools/parity/capture-golden.sh` runs the *legacy* `PayrollCalculator` and
   `DateUtils` on JDK 8 over 4,488 salaries (0–400k sweep, every bracket edge ±1¢, seeded random)
   and 4,476 hire/as-of date pairs (month ends, leap days, before-hire). The modern code must
   reproduce every value exactly (`PayrollGoldenMasterTest`, `TenureGoldenMasterTest`).
2. **API contract** — JSON captured from the running legacy app (`src/test/resources/golden/api`)
   is compared strictly by `LegacyApiContractTest`.
3. **Live side-by-side** — `tools/parity/run-parity.sh` boots both apps and replays 29 requests
   (APIs, dashboard before/after accrual, OpenAPI surface), writing `tools/parity/out/parity-report.html`.
4. **Guardrails** — `ModernizationGuardrailsTest` fails the build if `javax.*`, `Date`/`Calendar`,
   field injection, controller→repository/entity dependencies, or non-record DTOs/config come back.

## Intentional behaviour change

**WF-MOD-01** — `GET /api/leave/balance/{unknownId}` returned **HTTP 500** (NullPointerException in
the legacy controller). It now returns **HTTP 404**, consistent with `/api/employees/{id}` and
`/api/payroll/payslip/{id}`. Listed in `tools/parity/expected-divergences.json`; everything else is identical.
