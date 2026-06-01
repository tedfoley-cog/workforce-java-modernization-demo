# Implementation Plan — Workforce Java Modernization Demo

> Committed as the first file of the repo per the Demo Scaffold playbook (Step 2b).
> This documents the research, layout, and runtime plan **before** the rest of the
> code was generated.

## 1. What the demo proves

A live Devin session can take a real-world **legacy Java 8 enterprise application**
(here: a Workforce / HR & Payroll monolith) and carry it through a disciplined,
**phased modernization** to **modern Java (Java 21 + Spring Boot 3.x)** — with an
explicit **human checkpoint between every phase**. The point of the demo is not
"Devin can edit Java"; it is that modernization is run as a governed,
seven-phase process (intake → assessment → mapping → architecture → implementation
→ validation → release) where a human architect reviews and approves the output of
each phase before the next begins. The customer sees the *process and the gates*,
not just a diff.

## 2. What Devin does live (one sentence)

Pointed at the legacy app, Devin executes the seven modernization phases in order —
pausing at each human-checkpoint gate for approval — and finishes by opening a PR
that upgrades the app to Java 21 + Spring Boot 3.x with generated tests and release
docs.

## 3. Stack and rationale (with sources)

| Area | Legacy "before" | Modern target | Source confirmed |
|---|---|---|---|
| Namespace | `javax.*` (persistence, servlet, validation, annotation) | `jakarta.*` | Jakarta EE 9 renamed the `javax.*` API packages to `jakarta.*`; Spring Boot 3 requires Jakarta EE 9+ — https://jakarta.ee/ and https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide |
| Framework | Spring Boot 2.7.18 (Spring 5) | Spring Boot 3.x (Spring 6) | https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide |
| JDK | Java 8 (`1.8`) | Java 21 (LTS) | https://www.oracle.com/java/technologies/java-se-support-roadmap.html |
| Bean config | XML (`applicationContext.xml`) + `@ImportResource` | `@Configuration` / Java config / component scan | https://docs.spring.io/spring-framework/reference/core/beans/java.html |
| Dependency injection | Field injection (`@Autowired` on fields) | Constructor injection | Spring recommends constructor injection for mandatory deps — https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html |
| Date/time | `java.util.Date`, `Calendar`, `SimpleDateFormat` | `java.time` (`LocalDate`, `Period`, `Duration`) | JSR-310 `java.time` package — https://docs.oracle.com/javase/8/docs/api/java/time/package-summary.html |
| DTOs / value types | Mutable POJOs with getters/setters | `record` | JEP 395 Records — https://openjdk.org/jeps/395 |
| Closed hierarchies | Plain enums / class hierarchies | `sealed` interfaces | JEP 409 Sealed Classes — https://openjdk.org/jeps/409 |
| Branching on type/value | `switch` statements, `if/else` chains | `switch` expressions + pattern matching | JEP 361 Switch Expressions — https://openjdk.org/jeps/361 ; JEP 441 Pattern Matching for switch — https://openjdk.org/jeps/441 |
| Local variables | Explicit types, raw types | `var` (local-variable type inference) | JEP 286 — https://openjdk.org/jeps/286 |
| Multiline strings | Concatenated `"\n"` strings | Text blocks | JEP 378 Text Blocks — https://openjdk.org/jeps/378 |
| Callbacks | Anonymous inner classes | Lambdas / method references | https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html |
| Concurrency | Platform-thread pools | Virtual threads (where I/O-bound) | JEP 444 Virtual Threads (final in Java 21) — https://openjdk.org/jeps/444 |
| Tests | JUnit 4 (`org.junit.Test`, `Assert.*`) | JUnit 5 (`org.junit.jupiter`, `Assertions.*`) | https://junit.org/junit5/docs/current/user-guide/#migrating-from-junit4 |
| Packaging | WAR (`SpringBootServletInitializer`, `web.xml`) | Executable JAR | https://docs.spring.io/spring-boot/docs/current/reference/html/deployment.html |

All vendor/standard syntax in the seeded legacy code uses the **real** legacy APIs
(`javax.persistence.*`, `java.util.Calendar`, Spring XML bean schema) so a Java
engineer in the room recognizes their own codebase.

## 4. Repo layout (planned)

```
workforce-java-modernization-demo/
├── docs/
│   ├── IMPLEMENTATION_PLAN.md         # this file
│   ├── modernization-mapping.md       # Phase 3 reference: legacy→modern mapping tables
│   ├── flowchart.html                 # phased flow w/ human-checkpoint gates (Mermaid)
│   └── flowchart.png                  # rasterized full-page screenshot
├── dashboard/
│   ├── index.html                     # phase + checkpoint status board (static)
│   └── state.json                     # phase/checkpoint state Devin updates live
├── legacy-app/                        # the "before" state — Java 8 / Boot 2.7 monolith
│   ├── pom.xml
│   ├── src/main/java/com/globex/workforce/
│   │   ├── WorkforceApplication.java   # WAR-style entrypoint (SpringBootServletInitializer)
│   │   ├── config/AppConfig.java       # @ImportResource("applicationContext.xml")
│   │   ├── model/{Employee,Department,PayrollRun,LeaveRequest}.java
│   │   ├── model/{EmploymentStatus,LeaveType,LeaveStatus}.java
│   │   ├── repository/{Employee,Department,LeaveRequest}Repository.java
│   │   ├── service/{PayrollCalculator,LeaveAccrualService,EmployeeService}.java
│   │   ├── controller/{Employee,Payroll,Leave,Dashboard}Controller.java
│   │   ├── dto/{EmployeeDTO,PayslipDTO}.java
│   │   └── util/{DateUtils,Constants}.java
│   ├── src/main/resources/{application.properties,applicationContext.xml,data.sql,templates/dashboard.html}
│   ├── src/main/webapp/WEB-INF/web.xml
│   └── src/test/java/com/globex/workforce/PayrollCalculatorTest.java   # JUnit 4
├── modern-app/                        # TARGET — intentionally empty; Devin fills live
│   └── README.md
├── .github/workflows/ci.yml
├── README.md
└── DEMO_NOTES.md
```

Source-file count (legacy Java + resources + dashboard + docs) lands in the
10–25 range required by the playbook.

## 5. Flowchart outline (nodes + edges)

Linear phased flow with a distinctly-styled human-checkpoint diamond between phases:

```
TRIGGER (prompt Devin)
  → P1 Intake/Inventory
  → [CK1] Human reviews scope          (checkpoint)
  → P2 Assessment & Analysis
  → [CK2] Human reviews assessment     (checkpoint)
  → P3 Comparison / Translation Mapping
  → [CK3] Architect approves mapping   (checkpoint)
  → P4 Gap ID + Architecture Proposal
  → [CK4] Architect signs off on architecture  (checkpoint)
  → P5 Implementation ("push one button")
  → [CK5] Human reviews & approves PR  (checkpoint)
  → P6 Testing / Validation (generate, run, fix loop)
  → [CK6] Human reviews validation     (checkpoint)
  → P7 Output / Release
  → [CK7] Human approves release       (checkpoint)
  → DONE
```

Checkpoint nodes get a distinct shape (diamond) + distinct color (amber) and are
explained in the legend. Phases are blue; trigger green; release/done teal.
Mermaid is configured per Step 7a: `htmlLabels: false`, no custom `fontFamily`,
simple `[text]` labels, one short line per node.

## 6. Runtime plan

- **Dashboard** (`dashboard/index.html`) is a standalone static page that reads
  `dashboard/state.json` and renders the seven phases and their human-checkpoint
  gates with live status (pending / in_progress / awaiting_approval / approved /
  done). Runnable with one command: `cd dashboard && python3 -m http.server 3000`
  → open `http://localhost:3000`. Also opens directly as a file. During the live
  demo Devin updates `state.json` as it advances, and flips checkpoints to
  `awaiting_approval` so the presenter can approve the gate.
- **Legacy app** is genuinely buildable: `cd legacy-app && mvn -B verify` compiles
  the Java 8 monolith, runs the JUnit 4 test, and packages the WAR. `mvn
  spring-boot:run` serves a Thymeleaf dashboard + REST endpoints at
  `http://localhost:8080`. This proves the "before" state actually runs before
  Devin touches it.
- **modern-app/** is empty scaffolding; Devin generates the Java 21 / Boot 3 code
  there (or upgrades in place) during Phase 5.

## 7. CI plan

Single `.github/workflows/ci.yml`: checkout → set up JDK 8 (temurin) → `mvn -B
verify` in `legacy-app` → a lightweight `python -c json.load` validation that
`dashboard/state.json` is valid JSON. Under 50 lines. Produces one green check
proving the "before" state compiles and tests pass.

## 8. Risks and unknowns

- **Boot 3 requires Java 17+**: the modern target is Java 21, so the *live* upgrade
  must also bump the JDK. The CI here only builds the legacy (Java 8) state; once
  Devin upgrades live, CI would be updated to JDK 21 (called out in DEMO_NOTES).
- **Virtual threads** are only a win for I/O-bound paths; the demo proposes them in
  the architecture phase but applies them judiciously, not blanket-wrapped.
- **JUnit vintage**: Boot's `spring-boot-starter-test` pulls JUnit 5; the legacy
  test is written against JUnit 4 explicitly (added `junit:junit` dependency) so
  the JUnit4→5 mapping is demonstrable.
- The dashboard is a process board (about the modernization), not the legacy app's
  own UI — these are two distinct runnable artifacts; DEMO_NOTES clarifies which is
  which.
