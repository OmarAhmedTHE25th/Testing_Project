# Banking System - Software Testing and Validation

Java 21 / JUnit 5 implementation of the Software Testing, Validation, and Verification term project. The repository combines a small banking application with black-box, white-box, UI, state-based, integration, mutation, and TDD test activities.

## Test Coverage

| Section | Deliverable | Status |
| --- | --- | --- |
| Section A - Black-box testing | Equivalence partitioning, boundary value analysis, and GUI tests | [Report](docs/SectionA_BlackBox_Report.md) |
| Section B - White-box testing | Basis paths and JaCoCo coverage for `validateTransactionMetrics` | [Report](docs/SectionB_WhiteBox_Report.md) |
| Section C - UI testing | Static GUI test cases and Selenium automation | [Report](docs/SectionC_UI_Report.md) |
| Section D - State-based testing | Operation and account lifecycle state matrices | [Report](docs/SectionD_StateBased_Report.md) |
| Section E - TDD | Client credit score verification | [Report](docs/SectionE_TDD_Report.md) |
| Integration testing | `ClientController` -> `AccountService` -> `Account` | [Report](docs/Integration_Testing_Report.md) |
| Mutation testing | 21 controlled mutants and mutation-kill tests | [Report](docs/Mutation_Testing_Report.md) |

## Key Results

- **Black-box:** 113 test cases; 97 pass and 16 intentionally expose 9 documented defects.
- **White-box:** 19 tests pass; `validateTransactionMetrics` reaches 100% instruction, branch, line, and complexity coverage.
- **State-based:** 40 focused tests; 6 known specification mismatches remain failing.
- **TDD:** 29/29 credit score tests pass.
- **Integration:** 8/8 controller-service-account scenarios pass.
- **Mutation:** 21 mutants injected; 20 non-equivalent mutants killed and 1 equivalent mutant excluded, for a 100% mutation score.

## Repository Layout

```text
Testing_Project/
├── pom.xml
├── run-tests.ps1
├── README.md
├── BankingSystemCodePackage.java
├── docs/
│   ├── SectionA_BlackBox_Report.md
│   ├── SectionC_UI_Report.md
│   ├── SectionD_StateBased_Report.md
│   ├── SectionE_TDD_Report.md
│   └── Integration_Testing_Report.md
├── src/
│   ├── main/java/com/banking/
│   │   ├── controller/
│   │   ├── credit/
│   │   └── model/
│   └── test/java/
│       ├── banking/
│       └── com/banking/
├── ui/
│   ├── login.html
│   ├── dashboard.html
│   └── admin.html
└── results/
    ├── whitebox/
    └── mutation/
```

## Prerequisites

- JDK 21
- Maven 3.9+ for the complete Maven test suite
- Google Chrome for Selenium GUI tests

The repository also provides a PowerShell runner that uses locally cached JUnit 5 jars and does not require Maven.

## Run the Tests

Run the complete Maven suite:

```powershell
mvn test
```

Run one test class:

```powershell
mvn test -Dtest=CreditScoreServiceTest
mvn test -Dtest=TransactionProcessorWhiteBoxTest
mvn test -Dtest=BankingIntegrationTest
```

Run the white-box suite and generate JaCoCo artifacts:

```powershell
mvn clean test -Dtest=TransactionProcessorWhiteBoxTest
```

Run the JUnit suites from Windows PowerShell without Maven:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\run-tests.ps1
```

The PowerShell runner excludes `GuiBlackBoxTest`, which requires Selenium dependencies resolved by Maven.

## Reproduce Mutation Testing

The mutation harness injects one mutant at a time, runs the suite, records the killing tests, restores the source file, and verifies the original SHA-256 checksum.

```powershell
python results/mutation/run_mutations.py --tag final
```

To rerun the JUnit suite including the targeted mutation-kill tests:

```powershell
mvn test -Dtest="com.banking.**.*Test,TransactionProcessorWhiteBoxTest"
```

## Main Components

- `src/main/java/com/banking/model/Account.java` - balance, account status, and direct account operations.
- `src/main/java/com/banking/controller/AccountService.java` - transfer validation and daily transfer tracking.
- `src/main/java/com/banking/controller/ClientController.java` - deposit, withdrawal, and transfer result messages.
- `src/main/java/com/banking/credit/CreditScoreService.java` - credit-score approval rules.
- `src/test/java/com/banking/blackbox/` - Section A black-box and Selenium tests.
- `src/test/java/banking/` - white-box and state-based test suites.
- `src/test/java/com/banking/integration/` - controller-service-account integration tests.
- `src/test/java/com/banking/mutation/` - mutation-killing test cases.

## IDE Setup

Open the repository as a Maven project in IntelliJ IDEA, VS Code, or Eclipse. Import `pom.xml`, wait for Maven dependencies to resolve, and run individual `*Test.java` classes or the `src/test/java` source root.
