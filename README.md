# Banking System — Section E: Test-Driven Development (TDD)

Java 21 + JUnit 5 implementation of **Section E: Test-Driven Development (TDD) for New Feature ("Client Credit Score Check")** from the Software Testing, Validation, and Verification term project.

## Project Structure

```text
Testing_Project/
├── pom.xml                                                     # Maven configuration (Java 21, JUnit 5.10.2)
├── run-tests.ps1                                               # One-command JUnit 5 runner (JDK 21)
├── docs/
│   └── SectionE_TDD_Report.md                                  # Test Plan, Expected Behavior, Test Cases & TDD Summary
└── src/
    ├── main/java/com/banking/
    │   ├── model/
    │   │   └── Account.java                                    # Core Account model from specification
    │   └── credit/
    │       ├── CreditRating.java                               # EXCELLENT, GOOD, FAIR, POOR
    │       ├── CreditScoreResult.java                          # Immutable evaluation result
    │       ├── CreditScoreChecker.java                         # Service contract interface
    │       ├── CreditScoreServiceStub.java                     # Preserved RED-phase stub code
    │       └── CreditScoreService.java                         # Full GREEN/REFACTOR implementation
    └── test/java/com/banking/
        ├── TestRunner.java                                     # JUnit 5 Platform console runner
        └── credit/
            └── CreditScoreServiceTest.java                     # 33 JUnit 5 TDD test executions
```

## Running the Tests

### Option 1: PowerShell Script (No Maven Required)
```powershell
powershell -ExecutionPolicy Bypass -File .\run-tests.ps1
```

### Option 2: Maven
```bash
mvn test
```

## TDD Commit History
Run `git log --oneline` to view the authentic Red → Green → Refactor progression:
1. Initial Java 21 + JUnit 5 setup & base `Account` model
2. **RED:** Stub implementation + failing JUnit 5 test suite (`0/33` passed)
3. **GREEN:** Full `CreditScoreService` implementation (`33/33` passed)
4. **DOCS:** Section E TDD Report (Test Plan, Expected Behavior, Test Case Table, TDD Summary)
