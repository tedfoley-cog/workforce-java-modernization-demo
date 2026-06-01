# modern-app/ — Modernization Target (intentionally empty)

This directory is the **target** for the modernized application: **Java 21 + Spring
Boot 3.x**. It is deliberately empty in the repo's initial "before" state.

**Devin populates this directory live during the demo (Phase 5: Implementation),**
after the architect has approved the assessment, the construct mapping
(`docs/modernization-mapping.md`), and the architecture proposal at their respective
human checkpoints.

What lands here during the live session:

- A Boot 3.x `pom.xml` (Java 21, `jakarta.*`, JUnit 5, executable JAR packaging).
- Modernized source under `src/main/java/com/globex/workforce/` mirroring the legacy
  package layout, with:
  - `jakarta.persistence` entities using `java.time.LocalDate`,
  - `record`-based DTOs,
  - constructor injection,
  - Java config / `@ConfigurationProperties` replacing `applicationContext.xml`,
  - `switch` expressions, streams, lambdas, `var`, and `sealed` types where apt.
- A JUnit 5 test suite (Phase 6) including behavioral-equivalence tests against the
  legacy outputs.

> Do not pre-fill this directory. The empty state is the point — the audience watches
> Devin build it, gated by human approval between phases.
