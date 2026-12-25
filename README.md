# Banking System — Software Testing, Validation & Verification

Term project for **Software Testing, Validation, and Verification (CSE341 / CSE338 / CSE225)** — *Designing and Executing Tests for a Banking System* (Java 21 + JUnit 5).

## About the Project

This repository contains the test suites, supporting Java modules, and testing documentation for a simplified banking system covering:

- Client onboarding and profile management
- Account transactions (deposit, withdrawal, transfer)
- Account lifecycle states (`Unverified` → `Verified` → `Suspended` → `Closed`, plus `Appeal` from `Suspended` → `Verified`)
- End-to-end testing methodologies:
  - **Section A:** Black-Box Testing (Equivalence Partitioning & Boundary Value Analysis)
  - **Section B:** White-Box Testing (Control Flow Graphs, basis paths, decision/branch coverage) *(implemented)*
  - **Section C:** UI Testing (input validation, state-dependent controls, Selenium/manual checklists) *(implemented)*
  - **Section D:** State-Based Testing (state transition matrix & illegal transition checks)
  - **Mutation Testing:** Manual mutants (M1–M6), mutant killing, and mutation score calculation
  - **Integration Testing:** GUI → Controller → Service/Account flows *(implemented)*
  - **Section E:** Test-Driven Development (TDD) for the *Client Credit Score Check* feature *(implemented)*

---

## Repository Structure

```text
Testing_Project/
├── pom.xml                                  # Maven build config (Java 21, JUnit 5.10.2)
├── run-tests.ps1                            # PowerShell JUnit 5 test runner (no Maven needed)
├── README.md                                # Project overview, structure & contribution guide
├── docs/                                    # Reports, test case tables, CFGs, matrices & summaries
│   ├── SectionA_BlackBox_Report.md          # (Done) EP & BVA tables, GUI test cases & defects
│   ├── SectionC_UI_Report.md                # (Done) GUI test cases and Selenium automation
│   ├── SectionD_StateBased_Report.md        # (Done) Matrices, scenarios, bugs & execution results
│   ├── Mutation_Testing_Report.md           # (Planned) Mutants M1–M6 & mutation score
│   ├── Integration_Testing_Report.md        # (Done) Controller -> Service -> Account flows
│   └── SectionE_TDD_Report.md               # (Done) Test plan, expected behavior, cases & summary
├── results/
│   └── whitebox/                            # Section B CFG, analysis, and JaCoCo coverage artifacts
│       ├── README.md                         # CFG, basis paths, test results & coverage summary
│       ├── cfg.png / cfg.svg / cfg.dot / cfg.mmd # Control Flow Graph exports
│       ├── TransactionProcessorWhiteBoxTest.java # Copy of the Section B test suite
│       └── coverage/                         # JaCoCo HTML, CSV & XML reports
├── ui/                                      # Banking GUI mockup pages
│   ├── login.html                           # Login and role selection
│   ├── dashboard.html                       # Client transactions and account states
│   └── admin.html                           # Account transitions and audit log
└── src/
    ├── main/java/com/banking/
    │   ├── model/
    │   │   └── Account.java                 # Core Account class from the specification
    │   ├── credit/                          # Section E: Client Credit Score Check (TDD)
    │   │   ├── CreditCheckResult.java
    │   │   ├── CreditScoreChecker.java
    │   │   ├── CreditScoreServiceStub.java
    │   │   └── CreditScoreService.java
    │   ├── processor/                       # (Planned) Production transaction processor
    │   ├── controller/                      # (Done) ClientController / AccountService (Integration)
    │   └── mutants/                         # (Planned) Manual mutants M1–M6 (Mutation Testing)
    └── test/java/
        ├── banking/                         # Section B and D tests for the supplied code package
        │   ├── BankingSystemCodePackage.java 
        │   ├── AccountOperationStateMatrixTest.java
        │   ├── BankingSystemStateTransitionTest.java
        │   └── TransactionProcessorWhiteBoxTest.java # Section B CFG, basis-path & boundary tests
        └── com/banking/
            ├── TestRunner.java              # Lightweight JUnit 5 Platform console runner
            ├── blackbox/                    # (Done) Section A JUnit tests (AccountBlackBoxTest, GuiBlackBoxTest)
            ├── ui/                          # (Done) Section C Selenium GUI tests
            │   └── test_gui.py
            ├── mutation/                    # (Planned) Mutation testing JUnit suite
            ├── integration/                 # (Done) Controller -> Service integration tests
            │   └── BankingIntegrationTest.java
            └── credit/
                └── CreditScoreServiceTest.java # (Done) Section E TDD JUnit 5 suite (29 tests)
```

---

## How to Run the Project

### Prerequisites
- **JDK 21** (installed at `C:\Program Files\Java\jdk-21` or on `PATH`)
- **JUnit 5.10.2** (resolved automatically via Maven, or loaded from `~/.m2/repository` by `run-tests.ps1`)
- **Google Chrome** for `GuiBlackBoxTest` (Selenium is resolved by Maven; `run-tests.ps1` skips this class)

### Option 1: Maven (Recommended when Maven is installed)
```bash
mvn test
```
Run only the Section B white-box suite:
```bash
mvn test -Dtest=TransactionProcessorWhiteBoxTest
```
Its CFG, test analysis, and JaCoCo coverage artifacts are documented in [results/whitebox/README.md](results/whitebox/README.md).

### Option 2: PowerShell Script (No Maven Required)
```powershell
powershell -ExecutionPolicy Bypass -File .\run-tests.ps1
```

### Option 3: IDE (IntelliJ IDEA / VS Code / Eclipse)
1. Open the `Testing_Project` folder as a **Maven project** (`pom.xml`).
2. Wait for dependencies to sync (Java 21, `junit-jupiter:5.10.2`).
3. Right-click `src/test/java` (or any individual `*Test.java` class) and select **Run Tests**.

---

## Contribution Guide (For Remaining Sections)

To keep the repository clean and avoid merge conflicts while working in parallel across sections, please follow these conventions:

### 1. Branching Workflow
- Pull the latest changes before starting:
  ```bash
  git pull origin main
  ```
- Create a dedicated branch for your section:
  ```bash
  git checkout -b section-a-blackbox
  # Examples: section-c-ui, section-d-state, mutation-testing, integration-testing
  ```
- Open a Pull Request into `main` once your tests pass and documentation is complete.

### 2. Where to Place Your Work
| Section | Source Package (`src/main/java/com/banking/...`) | Test Package (`src/test/java/com/banking/...`) | Documentation (`docs/`) |
| :--- | :--- | :--- | :--- |
| **Section A: Black-Box** | `model/` (uses `Account`) | `blackbox/` | `SectionA_BlackBox_Report.md` |
| **Section B: White-Box** *(Done)* | Supplied test-scope code (`banking/BankingSystemCodePackage.java`) | `banking/TransactionProcessorWhiteBoxTest.java` | `results/whitebox/README.md` |
| **Section C: UI/GUI Testing** *(Done)* | `ui/` (`login.html`, `dashboard.html`, `admin.html`) | `ui/test_gui.py` | `SectionC_UI_Report.md` |
| **Section D: State-Based** | Supplied package (test-scope copy only) | `src/test/java/banking/` | `SectionD_StateBased_Report.md` |
| **Mutation Testing** | `mutants/` (mutants `M1`–`M6`) | `mutation/` | `Mutation_Testing_Report.md` |
| **Integration Testing** *(Done)* | `controller/` (`ClientController`, `AccountService`) | `integration/` | `Integration_Testing_Report.md` |
| **Section E: TDD** *(Done)* | `credit/` | `credit/` | `SectionE_TDD_Report.md` |

### 3. Coding & Testing Guidelines
- **Do not break shared models:** Keep existing public method signatures in `com.banking.model.Account` intact so other sections' tests continue to pass.
- **Test naming:** Name test classes `*Test.java` (e.g., `AccountBlackBoxTest.java`) and use `@DisplayName` with clear test case IDs (`BB01`, `WB01`, `ST01`, `M1`, etc.) matching your report tables.
- **Commit messages:** Use clear, descriptive messages (e.g., `test(section-a): add deposit and withdraw BVA tests`, `docs(section-d): add state transition matrix`).
- **Verify before pushing:** Make sure all existing and new JUnit 5 tests compile and pass locally before opening a PR.

---

## Completed Sections
- [x] **Section E — TDD (Client Credit Score Check):** [docs/SectionE_TDD_Report.md](docs/SectionE_TDD_Report.md) (`29/29` JUnit 5 tests passing)
- [x] **Section A — Black-Box Testing:** [docs/SectionA_BlackBox_Report.md](docs/SectionA_BlackBox_Report.md) (113 JUnit 5 cases; 16 fail because of 9 documented defects)
- [x] **Section B — White-Box Testing:** [results/whitebox/README.md](results/whitebox/README.md) (19 tests; basis paths and boundary cases; 100% instruction, branch, line, and complexity coverage for `validateTransactionMetrics`)
- [x] **Section C — UI/GUI Testing:** [docs/SectionC_UI_Report.md](docs/SectionC_UI_Report.md)
- [x] **Section D — State-Based Testing:** [docs/SectionD_StateBased_Report.md](docs/SectionD_StateBased_Report.md) (40 focused tests; six specification mismatches remain failing)
- [ ] **Mutation Testing**
- [x] **Integration Testing:** [docs/Integration_Testing_Report.md](docs/Integration_Testing_Report.md)
