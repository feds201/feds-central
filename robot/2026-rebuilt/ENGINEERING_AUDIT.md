# 2026 FRC Robot Code — Engineering Audit

**Scope:** holistic architecture and engineering-practice review of the 2026-rebuilt robot project, including Java robot code, build configuration, deployed PathPlanner assets, and the sibling `sim-core` simulation module. This is not a line-by-line correctness review. Findings describe the checked-in implementation and should be considered with the team's tuning and match experience.

## I. Executive Summary

This is a capable, feature-rich FRC codebase with a clear command-based foundation, a serious logging/replay intent, real/sim IO implementations for several mechanisms, a custom 2026 game simulation, and a practical autonomous workflow built around PathPlanner. The strongest architectural decision is to make most mechanism subsystems depend on IO interfaces and to log their inputs through AdvantageKit. That creates useful seams for hardware substitution and post-match diagnosis.

The architecture is best described as **functional and ambitious, but inconsistently enforced**. Hardware abstractions exist, yet some robot functions bypass them (notably Limelight and Phoenix swerve), replay is not selectable through the mode function, and some IO implementations silently discard commands. Command-based resource ownership is inconsistently applied, including state-setting commands on the intake with no subsystem requirement. This is the most immediate systemic reliability concern because button commands can overlap while mutating shared mechanism state.

State is distributed between subsystem enums, timed transitions in `periodic()`, persistent button bindings, autonomous named commands, and helper-level conditionals. This can work, but commands often issue one-shot state changes and then finish; the subsystem retains that state. The pattern makes end conditions and interruption behavior implicit, and parallel mechanism actions are repeated in bindings and autonomous registration rather than modeled as named high-level actions.

Simulation is a notable investment: MapleSim models swerve, Phoenix-backed motor simulations model mechanisms, and ODE4J/sim-core with game-specific code models fuel and scoring. Its usefulness is constrained by documented placeholder geometry/physics values and by uneven IO model fidelity. The robot project has no `src/test` tree, while `sim-core` includes focused JUnit tests for physics, geometry, chassis, pieces, scoring, and pipeline behavior. This audit did not run builds or tests.

**Overall maturity:** solid mid-to-upper level FRC implementation with several advanced capabilities, but below the consistency expected of a highly mature software architecture. The best next step is targeted standardization and validation, not a rewrite.

## II. Category-by-Category Evaluation

### A. State Transitions and Robot Logic — **5/10**

Subsystem state is represented with enums, which keeps common operating modes understandable. `Intake`, `FeederSubsystem`, and `SpindexerSubsystem` also centralize timed cycling in subsystem `periodic()` methods. `Robot.autonomousExit()` calls `idleSubsystems()`, which is a useful explicit boundary for autonomous outputs.

The recurring issue is that the state model is split across persistent subsystem state and short-lived commands. Many button and named commands set a state once and finish, leaving the subsystem responsible for maintaining behavior indefinitely. Some transitions are timer-driven in `periodic()`, others are triggered by button release, other transitions come from drivetrain conditions (the trench trigger), and some actions have separate manual IO calls. This makes the valid transition graph and stop behavior difficult to see in one place. Intake's enum includes many agitation sub-states; feeder/spindexer timed loops duplicate similar concepts with different timing/state details.

Hood and flywheel targets are split between immediate commands in `setState()` and periodic recalculation for selected modes. For example, `Flywheel` applies fixed `LAYUP`/`HALFCOURT` enum setpoints on transition, while `SHOOTING`/`PASSING` recalculate from distance tables each cycle. That distinction can be intentional, but the enum currently mixes fixed shot presets, dynamic modes, manual/test behavior, and idle states without making those categories explicit.

**Direction:** define the mechanism's actual operating modes and their targets in one place; make transitions and safe exits explicit. Prefer commands that represent an operation's lifetime (spin up, feed while ready, stop on interruption) over unrelated one-shot setters where operator intent is held. Add a small number of subsystem/command tests around transition, timeout, disable, and interruption behavior.

### B. Methods, Classes, and Architecture — **6/10**

The major directory split (`commands`, `subsystems`, `utils`, `sim`) is recognizable, and mechanism IO classes are separate from control logic. `RobotContainer` is the composition root: it creates hardware implementations, binds controls, registers named commands, and builds autos.

Over time `RobotContainer` has accumulated several responsibilities: mode-specific wiring, camera selection/localization, dashboard health, storage reporting, PathPlanner registration, simulation orchestration, and mechanism accessors. `ControllerBindings` is a separate class but inherits no useful common behavior and obtains subsystems through the global `RobotContainer` singleton. This creates hidden coupling and makes bindings harder to instantiate/test independently. `RobotMap` similarly contains wiring IDs, control gains, field geometry, shooting maps, pit storage details, and a mutable drivetrain reference; it is a broad constants namespace rather than a narrow hardware map.

There are strengths in composition: distinct rack/roller IOs, subsystem constructor injection, reusable `ShootOnTheMove`, and separate field/game-piece simulation classes. The exception is the swerve drivetrain, which directly subclasses the Phoenix generated drivetrain and owns vendor integration, path following, SysId, simulation, and logging. This is a reasonable use of CTRE's integrated swerve API, but it is a deliberate boundary exception and should be treated as such in testing/replay expectations.

**Direction:** keep the current subsystem/IO design. Reduce global access and separate RobotContainer setup into focused composition helpers (bindings, autonomous registration, telemetry/health, sim assembly) where that improves comprehension. Split constants by responsibility. Avoid extracting abstractions solely for symmetry; the goal is less hidden coupling and a clearer source of truth.

### C. Code Efficiency and Performance — **7/10**

There is no broad evidence that ordinary periodic computation is too expensive for a roboRIO. Most subsystem periodic work is a few input refreshes, state checks, and logs. Phoenix cached status signals are refreshed together and configured at 50 Hz in multiple IO implementations, then unused signals are optimized. CTRE documents `refreshAll`, explicit signal frequencies, and bus optimization as standard tools for this purpose ([Phoenix 6 status signals](https://v6.docs.ctr-electronics.com/en/stable/docs/api-reference/api-usage/status-signals.html)). The design is directionally sound.

The meaningful performance risks are operational rather than micro-optimization: a large number of signals on a shared CAN bus, repeated NetworkTables/Shuffleboard writes every 20 ms, camera configuration writes during localization selection, and the multi-engine desktop simulation. These should be measured using CAN utilization, loop-overrun metrics, and roboRIO CPU/memory rather than optimized speculatively. The simulation's hundreds of game pieces are an intentional use case, not an embedded-robot burden.

**Direction:** keep periodic code simple; profile on the actual RIO and full sim before changing small allocations or map lookups. Make dashboard publishing rates intentional and configure camera settings only when a selection changes. Retain explicit Phoenix bus optimization and confirm logged signals remain available at useful rates.

### D. Syntax, Readability, and Maintainability — **5/10**

Formatting is supported by Spotless and a shared Eclipse formatter, and Java naming is generally recognizable. However, consistency has slipped: enum types/constants use mixed capitalization (`robotState`, `indexingConstants`, `spindexer_state`, `ShooterRightTop`), comments often preserve stale alternatives or TODOs, and some comments describe old architecture or contain tuning notes mixed with API documentation. Several names are historical or misspelled (`operaterController`, `registBallTrackingAuto`). `Robot.java` and `RobotContainer.java` include commented blocks and narrative notes that no longer serve as concise operational documentation.

The main maintainability burden is not syntax; it is duplicated policy. Mechanism transitions, shooter composite actions, sensor selection, and state telemetry have parallel implementations or repeated command compositions. `RobotMap`'s size and mixed concerns make tuning values and wiring assignments harder to audit. The robot project has no test source tree; the sibling `sim-core` module has an established JUnit suite, a strong practice worth extending.

**Direction:** retain automatic formatting and introduce lightweight conventions for names, constants, and log keys. Replace stale comments with short documentation about intent and calibration ownership. Group tuning values by mechanism and record units/physical source for each. Add tests for control logic where they provide clear assurance.

### E. Programming Habits and Engineering Practices — **5/10**

Good habits include constructor-injected IO, typed WPILib units in many subsystem APIs, per-mechanism current/position/velocity telemetry, explicit Phoenix configuration, autonomous actions represented through PathPlanner named commands, and central logging setup. The project demonstrates awareness of pit diagnostics, storage limits, and match-specific hub shift timing.

The inconsistent habits are more significant: default interface methods make absent hardware operations silently no-op; IO output methods and simulation implementations do not consistently honor their contracts; command requirements vary; unexpected configuration errors are often printed and execution continues; and critical tuning values are distributed across constants, IO implementations, and sim. `PhoenixUtil.tryUntilOk` stops retrying on success but does not report a final failure, so failed device configuration can be silent. Several SysId adapters pass zero voltage or no-op despite accepting a requested voltage, so their command surfaces imply capability that the implementation does not provide.

**Direction:** make unsupported IO operations explicit (or remove them from implementations that do not support them), surface final configuration failures to logs/health, and define a consistent command ownership rule. Treat tuning/calibration as versioned data with clear validation and record which values are estimates versus robot-measured.

### F. IO Infrastructure — **6/10**

For intake rack/roller, feeder, spindexer, hood, and flywheel, IO interfaces define `@AutoLog` input containers and mechanism code calls `updateInputs()` followed by `Logger.processInputs()`. Real and simulation implementations are selected centrally in `RobotContainer`. This closely matches AdvantageKit's recommended seam: inputs are collected and processed once per cycle so that replay can replace them, and the subsystem consumes that cached data ([AdvantageKit IO interfaces](https://docs.advantagekit.org/data-flow/recording-inputs/io-interfaces/)). CTRE status refresh/bus setup is also generally consistent in the real TalonFX IOs.

The modularity is partial. The drivetrain is vendor-coupled by inheritance; vision reads NetworkTables through `LimelightWrapper` directly; dashboard values and filesystem/storage checks are read directly in robot logic; some IO interfaces import vendor hardware types they do not expose. Inputs capture common motor telemetry, but do not consistently include signal validity/status, sensor connection health, or explicit freshness. The `REPLAY` branch builds anonymous no-op IOs, but `RobotMap.getRobotMode()` only returns REAL or SIM, so `Robot`'s replay setup is unreachable without changing code. Intake commands are an additional boundary problem: `Commands.runOnce` factories do not declare the owning subsystem requirement in their current form, unlike `SubsystemBase.runOnce` patterns used elsewhere.

**Direction:** make replay mode a deliberate, testable configuration path; bring vision and dashboard inputs into logged/replayable inputs where they influence decisions; standardize IO contracts and signal-health reporting; remove unused CTRE imports from interface definitions. Keep the Phoenix swerve integration as a consciously accepted special case unless replay requirements justify wrapping it.

### G. Simulation and Replay Infrastructure — **6/10**

Simulation is a standout investment. `RebuiltSimManager` connects MapleSim drivetrain physics, Phoenix-backed motor models, and sim-core/ODE4J field and game-piece behavior, then logs robot pose, components, fuel count, and score. Separate real and simulation IOs preserve subsystem APIs in most mechanism logic. `sim-core` has focused tests for physics, chassis, game-piece, scoring, and integration behavior; this is useful evidence of sound module-level engineering. The design description is candid that mass, inertia, dimensions, intake zone, shooter exit height, and other robot-specific simulation values are placeholders.

The limitation is fidelity and completeness, not lack of ambition. Several models use estimated MOI/gear ratios, simplify game-piece intake/feed behavior, and use counter-based hopper capacity and thresholds/cooldowns. That is useful for software flow and autonomous iteration, but should not be treated as validated prediction of mechanism timing or match scoring until values are measured. Feeder/spindexer simulation are simple motor models and do not model the ball transport interaction. There are no visible tests to protect sim-real behavioral parity. In replay, direct vision/dashboard/file inputs and direct Phoenix swerve integration can cause divergence; further, the replay branch is not reachable in normal mode selection. AdvantageKit recommends replaying logs regularly to find non-deterministic inputs, including NetworkTables and filesystem reads ([non-deterministic data sources](https://docs.advantagekit.org/getting-started/common-issues/non-deterministic-data-sources/)).

**Direction:** explicitly label simulation uses as software-flow, tuning, or physics validation; progressively replace placeholders with measured CAD/robot values; extend testing from the good `sim-core` suite to robot-level invariants (intake only collects when active, shot consumes one/fires correct count, score zones are bounded); and run replay against representative logs as part of development. Do not overstate the current sim as a fully hardware-equivalent digital twin.

## III. Systemic Issues and Recurring Patterns

1. **Command ownership and state lifetime are implicit (High).** Intake state commands built with `Commands.runOnce(...)` omit the `Intake` requirement, while other subsystem command factories use inherited `runOnce` and acquire their subsystem. Controller bindings and PathPlanner named commands use these state changes extensively. WPILib's scheduler uses requirements to prevent conflicting commands from controlling the same subsystem ([command-based overview](https://docs.wpilib.org/en/latest/docs/software/commandbased/what-is-command-based.html)). As written, intake state mutations can execute alongside other intake commands without scheduler conflict arbitration. More broadly, one-shot commands leave state running after the command has ended, so interruption does not necessarily stop an actuator. Standardize command factories, declare requirements for all output-affecting operations, and define explicit end/stop behavior for held actions.

2. **The IO/replay architecture is present but not end-to-end (High).** Mechanism IO is logged well, but `REPLAY` cannot be selected from `getRobotMode()`, vision and some operator/dashboard inputs bypass logged inputs, and the swerve path remains Phoenix-owned. That weakens the project's central debugging promise. AdvantageKit's replay model depends on all decision inputs being captured and replayed ([dashboard inputs](https://docs.advantagekit.org/data-flow/recording-inputs/dashboard-inputs/), [traditional replay](https://docs.advantagekit.org/getting-started/traditional-replay/)). Establish an explicit runtime mode and classify every external value as logged input or output.

3. **IO contracts and capability parity vary (High).** Interfaces use default no-op methods, making a missing implementation look successful. Across real/sim variants, some SysId methods ignore requested voltage, and subsystem states do not always produce a corresponding periodic output. This makes simulation and pit diagnostics less trustworthy and can hide unsupported paths. Use explicit implementations and capability-focused contracts; report unsupported behavior rather than silently absorbing it.

4. **Policy and tuning lack a single home (Medium).** RobotMap combines IDs, gains, field geometry, shot maps, and operational values; other estimates live in IO/sim classes. Similar timed material handling is separately encoded in the feeder, spindexer, and intake. Centralize shared tuning/configuration with units and source status, and name common actions once.

5. **Robot-level validation is mostly manual and operational (Medium).** The robot module has no `src/test` tree, although `sim-core` does contain a meaningful JUnit suite. Several device/auto configuration errors are printed and execution continues, and robot-specific simulation values remain placeholders. Extend the module's good testing habit to pure state/geometry calculations and command transitions; validate device configuration and critical sensor health in pit diagnostics.

## IV. Strengths Worth Preserving

- **Mechanism IO interfaces with AdvantageKit inputs:** this is a strong foundation for logging, alternate hardware, and replay. Extend it to vision and decision-driving dashboard input rather than replacing it.
- **Command-based subsystem boundaries and named autonomous actions:** PathPlanner autos and named commands provide a practical division between path choreography and robot capabilities.
- **Typed units and cached signal reads:** using WPILib unit measures in mechanism interfaces improves clarity; grouped refreshes and bus optimization show good attention to CTRE signal practices.
- **Logging as a first-class concern:** build metadata, command lifecycle logging, WPILOG, CTRE signal logs, and sim telemetry create useful post-match evidence.
- **Simulation investment and candid uncertainty documentation:** the dual-engine setup is valuable for software iteration, and the design description correctly labels placeholder values. Preserve that honesty and keep refining from measurements.
- **Composition through RobotContainer:** real/sim implementation selection is currently understandable and centralized; split its responsibilities only where doing so clarifies ownership.

## V. Prioritized Improvement Roadmap

### High Priority

1. **Standardize command requirements and held-action cleanup.** Audit subsystem command factories and button bindings; every command that mutates a mechanism must declare its requirements. Use held commands with explicit stop/end behavior for continuous outputs. **Benefit:** predictable arbitration, interruption, and operator release behavior. **Scope:** targeted changes to command factories and bindings; no subsystem rewrite required.
2. **Make replay selectable and close critical input gaps.** Replace the current REAL/SIM-only mode selection with a deliberate replay configuration. Route vision selection/pose estimates and any dashboard values that affect control through logged input structures or AdvantageKit logged inputs. **Benefit:** trustworthy reproduction and debugging. **Scope:** mode setup, vision boundary, dashboard chooser/inputs, and one representative log replay workflow.
3. **Align IO capabilities with actual implementations.** Remove misleading no-op APIs or expose unsupported capability explicitly; ensure SysId routines apply the requested voltage in real and sim implementations, or remove those routines. Add status/failure reporting for final Phoenix configuration failures. **Benefit:** pit tests and simulation stop giving false confidence. **Scope:** IO interfaces/implementations and Phoenix utility diagnostics.
4. **Add focused automated checks for high-risk logic.** Start with state transition behavior, shooter setpoint interpolation bounds, and simulation intake/scoring invariants. **Benefit:** regression protection for changes made between events. **Scope:** a small JUnit suite around pure logic and command-level behavior; keep hardware integration tests separate.

### Medium Priority

1. **Reduce RobotContainer and ControllerBindings coupling.** Pass required subsystem references into a bindings object instead of reaching through a singleton. Move auto registration, telemetry/health, and sim assembly into focused setup helpers if that makes each concern independently understandable. **Benefit:** easier review, testing, and onboarding. **Scope:** gradual extraction preserving current runtime wiring.
2. **Organize configuration by mechanism and provenance.** Separate CAN/DIO mapping, control gains, field geometry, shot tables, and simulation assumptions. Use WPILib units where practical and mark each value measured, derived, or provisional. **Benefit:** fewer accidental mismatches between real robot and simulation. **Scope:** constants/config migration, no behavior changes intended.
3. **Model high-level actions once.** Consolidate repeated shooter spin/feed/stop compositions and duplicated feeder/spindexer cycle timing into named command factories or a shared superstructure coordinator only where the mechanisms truly act as one operation. **Benefit:** fewer inconsistent bindings and clearer interruption policy. **Scope:** preserve mechanism ownership while defining shared workflows.
4. **Improve signal and sensor health visibility.** Include validity/freshness and connection state in logged inputs and pit dashboard; make camera switching edge-triggered rather than issuing config writes every localization loop. **Benefit:** faster diagnosis of stale vision and CAN faults. **Scope:** inputs and health telemetry.

### Low Priority

1. **Normalize Java naming and trim stale comments.** Use standard Java type/constant casing, remove commented-out old implementation blocks, and move long tuning explanations into focused docs. **Benefit:** lower reading friction. **Scope:** formatting/refactoring pass.
2. **Measure before optimizing telemetry/performance.** Profile RIO loop time, CPU, CAN load, and storage during a full match-like run. Rate-limit dashboard-only updates if evidence warrants it. **Benefit:** protects margin with data rather than speculation. **Scope:** instrumentation and tuning.
3. **Refine simulation realism iteratively.** Replace the highest-impact placeholders with measured geometry/inertia, then validate motor response and game-piece flow against observed behavior. **Benefit:** more useful autonomous and mechanism iteration. **Scope:** ongoing tuning; maintain clear boundaries on what the sim can validate.

## VI. Final Assessment

**Overall project score: 5.5/10.** It has a strong feature set and several advanced engineering foundations, but its system-level consistency is only moderate. The main penalty is not code volume or simulation complexity; it is that resource ownership, replayability, IO capability contracts, and subsystem state lifetime are applied unevenly.

**Three improvements to prioritize:**

1. Make command requirements and output cleanup consistent, especially for intake operations.
2. Make replay actually selectable and capture vision/dashboard decision inputs so logs reproduce behavior.
3. Make real/sim IO capabilities honest and consistent, including SysId and error reporting.

**Three practices to carry forward:**

1. Keep mechanism logic behind injected IO interfaces and log inputs at the subsystem boundary.
2. Treat telemetry and post-match logs as core engineering tools.
3. Build simulation in layers and label assumptions instead of presenting estimates as measured truth.

Compared with strong FRC software teams, this project is ahead of a basic command-based robot in its logging, typed mechanism IO, autonomous tooling, and game-specific simulation. It falls short of the strongest practices in end-to-end deterministic replay, explicit command/resource semantics, consistent IO contracts, and automated validation. Targeted improvements to those foundations should yield substantial reliability and maintainability gains without replacing the architecture.
