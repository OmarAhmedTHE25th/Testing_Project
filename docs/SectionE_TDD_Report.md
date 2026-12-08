# Section E: Test-Driven Development (TDD) — Client Credit Score Check

**Course:** Software Testing, Validation, and Verification (CSE341 / CSE338 / CSE225)  
**Feature:** Client Credit Score Check  
**Tech Stack:** Java 21, JUnit 5 (Jupiter 5.10.2)

---

## 1. Test Plan

### 1.1 Objective
Simulate adding a new banking feature — **Client Credit Score Check** — using strict **Test-Driven Development (Red → Green → Refactor)**. All unit tests are designed and executed against a stub implementation *before* any production business logic is written.

### 1.2 Scope
- **In Scope:**
  - Credit score calculation (`calculateCreditScore`) incorporating balance, payment history, existing debt ratio, and `Account` lifecycle state (`Unverified`, `Verified`, `Suspended`, `Closed`).
  - Score tier classification (`classifyScore`) across standard credit boundaries (`300–850`).
  - End-to-end client evaluation (`evaluateClient`) producing a `CreditScoreResult` with eligibility and human-readable decision messaging.
  - Tiered loan eligibility checks (`isEligibleForLoan`) enforcing account status and maximum borrowing limits.
  - Defensive input validation (`IllegalArgumentException` on null accounts, negative payments/debt, out-of-range scores, or non-positive loan amounts).
- **Out of Scope:**
  - External credit bureau API integration, persistent database storage, and UI screens (covered by other project sections).

### 1.3 Testing Strategy & Techniques Applied
- **Test-First (TDD):** Write failing JUnit 5 tests against `CreditScoreService` stub first (RED), implement production logic to pass all tests (GREEN), then keep the code modular with named constants and helper methods (REFACTOR).
- **Boundary Value Analysis (BVA):** Exact score clamping (`300`, `850`), rating cutoffs (`299`, `300`, `649`, `650`, `699`, `700`, `749`, `750`, `850`, `851`), and loan tier ceilings (`$10,000`, `$25,000`, `$50,000`).
- **Equivalence Partitioning (EP):** Debt-to-balance tiers (`0`, `<= 25%`, `25%–50%`, `> 50%`), balance brackets, and valid vs. invalid inputs.
- **State-Dependent Verification:** Enforcing that `Unverified`, `Suspended`, and `Closed` accounts are denied loans even when their numeric credit score is high.

### 1.4 Entry & Exit Criteria
- **RED Phase Exit:** All 33 JUnit 5 test executions compile cleanly and fail against the stub (`0 passed, 33 failed`).
- **GREEN / Final Exit:** All 33 JUnit 5 test executions pass (`33 passed, 0 failed, 0 aborted`).

---

## 2. Expected Behavior Specification

### 2.1 Score Calculation (`calculateCreditScore`)
- **Base Score:** `600`
- **Balance Bonus:**
  - `balance >= 10,000` → `+100`
  - `balance >= 5,000` → `+60`
  - `balance >= 1,000` → `+30`
  - `balance < 1,000` → `+0`
- **Payment History:**
  - `+10` per on-time payment (capped at `+150`)
  - `-50` per missed payment
- **Existing Debt Penalty (when `existingDebt > 0`):**
  - `balance <= 0` or `existingDebt / balance > 0.50` → `-80`
  - `existingDebt / balance > 0.25` → `-40`
  - `existingDebt / balance <= 0.25` → `-10`
- **Account Status Adjustment:**
  - `"Verified"` → `0`
  - `"Unverified"` → `-20`
  - `"Suspended"` → `-100`
  - `"Closed"` → `-150`
- **Clamping:** Final score is clamped to `[300, 850]`.

### 2.2 Score Classification (`classifyScore`)
| Score Range | `CreditRating` | Max Loan Limit (Verified Accounts) |
| :--- | :--- | :--- |
| `750 – 850` | `EXCELLENT` | `$50,000.00` |
| `700 – 749` | `GOOD` | `$25,000.00` |
| `650 – 699` | `FAIR` | `$10,000.00` |
| `300 – 649` | `POOR` | `$0.00` (Not eligible) |
| `< 300` or `> 850` | Throws `IllegalArgumentException` | N/A |

### 2.3 Client Evaluation & Loan Eligibility (`evaluateClient`, `isEligibleForLoan`)
- Only accounts with status `"Verified"` can be approved for a loan.
- `"Verified"` accounts require a score `>= 650` (`FAIR` or better) and `requestedAmount <= maxLoanForTier`.
- Invalid arguments (`account == null`, negative payment counts, negative debt, out-of-range credit score, or `requestedAmount <= 0`) must throw `IllegalArgumentException`.

---

## 3. Structured Test Case Table

| Test ID | Category | Inputs & Preconditions | Expected Output | RED Result | GREEN Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TDD-01** | Score Calculation | `Verified`, balance `12000`, `15` on-time, `0` missed, debt `0` | `850` | FAIL (`UnsupportedOperationException`) | PASS (`850`) |
| **TDD-02** | Score Clamping (Upper) | `Verified`, balance `50000`, `30` on-time, `0` missed, debt `0` | `850` (clamped) | FAIL (`UnsupportedOperationException`) | PASS (`850`) |
| **TDD-03** | Score Clamping (Lower) | `Closed`, balance `0`, `0` on-time, `10` missed, debt `5000` | `300` (clamped) | FAIL (`UnsupportedOperationException`) | PASS (`300`) |
| **TDD-04** | Moderate Debt Ratio | `Verified`, balance `5000`, `5` on-time, `0` missed, debt `1500` (30%) | `670` | FAIL (`UnsupportedOperationException`) | PASS (`670`) |
| **TDD-05** | Low Debt Ratio | `Verified`, balance `4000`, `4` on-time, `0` missed, debt `800` (20%) | `660` | FAIL (`UnsupportedOperationException`) | PASS (`660`) |
| **TDD-06** | High Debt Ratio | `Verified`, balance `2000`, `2` on-time, `0` missed, debt `1500` (75%) | `570` | FAIL (`UnsupportedOperationException`) | PASS (`570`) |
| **TDD-07** | Status Penalty | `Suspended`, balance `5000`, `5` on-time, `0` missed, debt `0` | `610` (`-100` penalty) | FAIL (`UnsupportedOperationException`) | PASS (`610`) |
| **TDD-08** | Status Penalty | `Unverified`, balance `1000`, `0` on-time, `0` missed, debt `0` | `610` (`-20` penalty) | FAIL (`UnsupportedOperationException`) | PASS (`610`) |
| **TDD-09** | Status Penalty | `Closed`, balance `10000`, `5` on-time, `0` missed, debt `0` | `600` (`-150` penalty) | FAIL (`UnsupportedOperationException`) | PASS (`600`) |
| **TDD-10** | BVA Classification (8 cases) | Scores: `850, 750, 749, 700, 699, 650, 649, 300` | `EXCELLENT, EXCELLENT, GOOD, GOOD, FAIR, FAIR, POOR, POOR` | FAIL (8/8 failed) | PASS (8/8 passed) |
| **TDD-11** | Invalid Score (Low) | `classifyScore(299)` | `IllegalArgumentException` | FAIL (wrong exception) | PASS |
| **TDD-12** | Invalid Score (High) | `classifyScore(851)` | `IllegalArgumentException` | FAIL (wrong exception) | PASS |
| **TDD-13** | Evaluation (Approved) | `Verified`, balance `6000`, `6` on-time, `0` missed, debt `0` | Score `720`, `GOOD`, `eligible=true`, msg contains `"Approved"` | FAIL | PASS |
| **TDD-14** | Evaluation (Low Score) | `Verified`, balance `500`, `0` on-time, `1` missed, debt `0` | Score `550`, `POOR`, `eligible=false`, msg contains `"Denied"` | FAIL | PASS |
| **TDD-15** | State Enforcement | `Suspended`, balance `15000`, `15` on-time, `0` missed, debt `0` | Score `750`, `EXCELLENT`, `eligible=false`, msg contains `"Suspended"` | FAIL | PASS |
| **TDD-16** | State Enforcement | `Closed`, balance `15000`, `15` on-time, `0` missed, debt `0` | Score `700`, `eligible=false`, msg contains `"Closed"` | FAIL | PASS |
| **TDD-17** | State Enforcement | `Unverified`, balance `10000`, `10` on-time, `0` missed, debt `0` | Score `780`, `eligible=false`, msg contains `"Unverified"` | FAIL | PASS |
| **TDD-18** | Loan Limit (EXCELLENT) | `Verified`, score `750`, amounts `50000.0` and `50000.01` | `true`, then `false` | FAIL | PASS |
| **TDD-19** | Loan Limit (GOOD) | `Verified`, score `720`, amounts `25000.0` and `25001.0` | `true`, then `false` | FAIL | PASS |
| **TDD-20** | Loan Limit (FAIR) | `Verified`, score `650`, amounts `10000.0` and `10000.01` | `true`, then `false` | FAIL | PASS |
| **TDD-21** | Loan Limit (POOR) | `Verified`, score `649`, amount `100.0` | `false` | FAIL | PASS |
| **TDD-22** | Loan State Check | `Suspended`, `Closed`, `Unverified` with score `850`, amount `1000.0` | `false` for all three | FAIL | PASS |
| **TDD-23** | Validation (Null) | `account = null` in `calculateCreditScore` & `isEligibleForLoan` | `IllegalArgumentException` | FAIL (wrong exception) | PASS |
| **TDD-24** | Validation (Payments) | `onTime = -1` or `missed = -1` | `IllegalArgumentException` | FAIL (wrong exception) | PASS |
| **TDD-25** | Validation (Debt) | `existingDebt = -100.0` | `IllegalArgumentException` | FAIL (wrong exception) | PASS |
| **TDD-26** | Validation (Loan Amt) | `requestedAmount = 0.0` or `-500.0` | `IllegalArgumentException` | FAIL (wrong exception) | PASS |

---

## 4. Stub Code vs. Full Implementation

Both the **stub** and the **full implementation** implement the common `CreditScoreChecker` interface so they coexist cleanly in the repository, and the authentic TDD transition is also recorded in the Git commit history:

- **Interface:** `src/main/java/com/banking/credit/CreditScoreChecker.java`
- **Stub Code (RED Phase):** `src/main/java/com/banking/credit/CreditScoreServiceStub.java` (and initial commit of `CreditScoreService.java`)
  - Every method throws `UnsupportedOperationException("Not yet implemented")` so tests compile against the API contract and deterministically fail.
- **Full Implementation (GREEN / REFACTOR Phase):** `src/main/java/com/banking/credit/CreditScoreService.java`
  - Implements all scoring, clamping, tier classification, state-based eligibility, loan ceilings, and input validation using clean private helpers (`computeBalanceBonus`, `computePaymentHistoryDelta`, `computeDebtPenalty`, `computeStatusAdjustment`, `clampScore`, `maxLoanAmountFor`).
- **JUnit 5 Test Suite:** `src/test/java/com/banking/credit/CreditScoreServiceTest.java`

---

## 5. Observed TDD Execution Results

### RED Phase (Against Stub)
```text
Tests run: 33 | Passed: 0 | Failed: 33 | Aborted: 0
```
Every test failed with `UnsupportedOperationException: Not yet implemented` (or `AssertionFailedError` where `IllegalArgumentException` was expected instead of `UnsupportedOperationException`).

### GREEN Phase (Against Full Implementation)
```text
Tests run: 33 | Passed: 33 | Failed: 0 | Aborted: 0
```
All 33 JUnit 5 tests passed with zero failures or errors.

---

## 6. TDD Summary (Narrative Report)

### Thought Process
Developing the **Client Credit Score Check** feature with TDD shifted design decisions to the very beginning of the workflow. Before writing a single line of calculation code, we defined the public contract (`CreditScoreChecker`, `CreditRating`, `CreditScoreResult`) and translated business requirements into concrete, executable JUnit 5 specifications. Writing the tests first forced us to resolve ambiguities up front — for instance, deciding what happens when a `Suspended` or `Closed` client still has a high numeric score (`750` or `700`), how debt ratios behave when an account balance is `$0.00` (preventing division-by-zero), and exact boundary cutoffs (`649` vs `650`, `$50,000.00` vs `$50,000.01`).

### Key Learning Points
1. **Tests as Executable Specifications:** Writing tests before code made the expected behavior unambiguous and prevented over-engineering.
2. **Immediate Feedback on Edge Cases:** Parameterized boundary tests (`@CsvSource`) and defensive validation tests ensured every boundary and invalid input path was explicitly handled before implementation was declared complete.
3. **Safe Refactoring:** Once the test suite turned green (`33/33`), decomposing the scoring logic into small, cohesive private helper methods with named constants was low-risk because any regression would be caught immediately by re-running the JUnit suite.
4. **State Integration:** Integrating the new feature with the existing `Account` model ensured that banking lifecycle rules (`Unverified`, `Verified`, `Suspended`, `Closed`) remained consistent across the system.
