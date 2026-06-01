# Demo Cheat Sheet — Workforce Java Modernization

## Setup (do this before joining the call)
- [ ] Open the repo tab and the flowchart (`docs/flowchart.html`) — the phased flow with human checkpoints is the centerpiece.
- [ ] Start the modernization dashboard so it is ready to show: `cd dashboard && python3 -m http.server 3000` → open `http://localhost:3000`.
- [ ] (Optional) Start the legacy app to show the "before" state runs: `cd legacy-app && mvn spring-boot:run` → `http://localhost:8080`.

## Demo Flow
1. **Frame the story**: modernization is a *governed seven-phase process*, not a one-shot "migrate" button — point at the flowchart and call out the amber human-checkpoint gates between every phase.
2. **Trigger Devin** in a fresh session: "Modernize `legacy-app/` to Java 21 + Spring Boot 3.x; run the seven phases and stop at each human checkpoint for my approval." (Devin is the runtime — you prompt, it executes.)
3. **Walk the gates**: as Devin finishes each phase it flips that checkpoint to `awaiting approval` on the dashboard — approve it out loud to show the human-in-the-loop control (Eng Lead → Architect → Reviewer → QA → Release Manager).
4. **Show the payoff at Phase 5**: Devin performs the upgrade into `modern-app/` (javax→jakarta, Date→`java.time`, XML→Java config, records, switch expressions, constructor injection, JUnit 5) and opens the modernization PR.
5. **Close on validation + release**: Phase 6 generates/runs the JUnit 5 suite and behavioral-equivalence checks; Phase 7 produces release docs — emphasize the modernized app ships through a normal, human-approved PR/release process.
