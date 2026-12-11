# Section E: Test-Driven Development (TDD) — Client Credit Score Check

**Course:** Software Testing, Validation, and Verification (CSE341 / CSE338 / CSE225)  
**Feature:** Client Credit Score Check (Official Specification — Sections 4 & 7)  
**Tech Stack:** Java 21, JUnit 5 (Jupiter 5.10.2)

---

## 1. Test Plan

### 1.1 Objective
Simulate adding the **"Client Credit Score Check"** feature using strict **Test-Driven Development (Red → Green → Refactor)** against the official functional requirements in Sections 4 and 7. All JUnit 5 test cases are written and executed against a stub implementation *before* implementing the business logic.

### 1.2 Scope
- **In Scope:**
  - Automated credit score verification for high-value withdrawals, high-value transfers, and loan requests via `checkCreditScore(int creditScore, double amount, String accountStatus)` and `evaluateTransaction(int creditScore, double amount, String accountStatus)` (plus `Account` overloads).
  - Rule 1: Account state guard conditions (`Closed`, `Suspended`, `Unverified`, `null`).
  - Rule 2: Credit score range validation (`300 <= creditScore <= 850`) and exact `IllegalArgumentException` message.
  - Rule 3: `$500.00` transaction threshold, `600` credit score threshold for high-value transactions, and exact denial message.
- **Out of Scope:**
  - GUI pages (`login.html`, `dashboard.html`, `admin.html`), daily `$1,000.00` transfer limit enforcement in `ClientController`, and external credit bureau integrations (covered by other sections).

### 1.3 Testing Techniques Applied
- **Test-First (TDD):** Write failing JUnit 5 tests against the stub first (**RED**), implement minimal clean logic to pass all tests (**GREEN**), and keep constants/helpers cleanly structured (**REFACTOR**).
- **Boundary Value Analysis (BVA):**
  - Credit score range boundaries: `299`, `300`, `850`, `851`
  - High-value score threshold boundaries: `599`, `600`
  - High-value amount threshold boundaries: `0.00`, `500.00`, `500.01`
- **Equivalence Partitioning & State-Based Guard Checks:**
  - Account statuses: `Verified`, `Suspended`, `Closed`, `Unverified`, `null`
  - Amounts: non-positive (`<= 0`), low-to-medium (`0 < amount <= 500.00`), high-value (`amount > 500.00`)

### 1.4 Entry & Exit Criteria
- **RED Phase Exit:** All 29 JUnit 5 test executions compile cleanly and fail against the stub (`0 passed, 29 failed`).
- **GREEN / Final Exit:** All 29 JUnit 5 test executions pass (`29 passed, 0 failed, 0 aborted`).

---

## 2. Expected Behavior Specification (Sections 4 & 7)

### Input Parameters
| Parameter | Type | Description |
| :--- | :--- | :--- |
| `creditScore` | `int` | Client's credit bureau score (valid range: `300` to `850` inclusive) |
| `amount` | `double` | Monetary value of the requested transaction |
| `accountStatus` | `String` | Current account status (`"Verified"`, `"Suspended"`, `"Closed"`, `"Unverified"`) |

### Business Rules & Guard Conditions
1. **Account State Check:**
   - If `accountStatus` is `"Closed"` or `"Suspended"` (or `"Unverified"` / `null`), the transaction is rejected immediately (`return false`), regardless of `creditScore`.
2. **Credit Score Range Validation:**
   - Valid range: `300 <= creditScore <= 850`.
   - If `creditScore < 300` or `creditScore > 850`, throws `IllegalArgumentException` with the exact message:
     > `"Invalid credit score. Score must be between 300 and 850."`
3. **Threshold & Score Evaluation (for `"Verified"` accounts with `amount > 0`):**
   - **Low-to-Medium Value (`amount <= $500.00`):** Permitted for any valid credit score (`return true`).
   - **High-Value (`amount > $500.00`):**
     - `creditScore >= 600` → Approved (`return true`).
     - `creditScore < 600` → Rejected (`return false`) with the exact message:
       > `"Transaction denied: Credit score below 600 threshold for high-value requests."`

---

## 3. Structured Test Case Table

| Test ID | Rule / Category | Inputs (`creditScore`, `amount`, `accountStatus`) | Expected Output | RED Result | GREEN Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TDD-01** | Rule 1: Closed State | `(850, 100.00, "Closed")` and `(850, 750.00, "Closed")` | `false` | FAIL (`UnsupportedOperationException`) | PASS (`false`) |
| **TDD-02** | Rule 1: Suspended State | `(800, 100.00, "Suspended")` and `(800, 750.00, "Suspended")` | `false` | FAIL (`UnsupportedOperationException`) | PASS (`false`) |
| **TDD-03** | Rule 1: Immediate Reject | `(200, 100.00, "Closed")` and `(900, 100.00, "Suspended")` | `false` (no exception; state checked first) | FAIL (`UnsupportedOperationException`) | PASS (`false`) |
| **TDD-04** | Rule 1: Unverified / Null | `(750, 200.00, "Unverified")` and `(750, 200.00, null)` | `false` | FAIL (`UnsupportedOperationException`) | PASS (`false`) |
| **TDD-05** | Rule 2: Score `< 300` (3 cases) | `(-100 / 0 / 299, 200.00, "Verified")` | `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")` | FAIL (3/3 wrong exception) | PASS (3/3) |
| **TDD-06** | Rule 2: Score `> 850` (3 cases) | `(851 / 900 / 1000, 600.00, "Verified")` | `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")` | FAIL (3/3 wrong exception) | PASS (3/3) |
| **TDD-07** | Rule 2: Valid Boundaries | `(300, 100.00, "Verified")` and `(850, 800.00, "Verified")` | Does not throw | FAIL (`UnsupportedOperationException`) | PASS |
| **TDD-08** | Rule 3A: `<= $500.00` (5 cases) | `(300, 1.00)`, `(300, 500.00)`, `(599, 500.00)`, `(600, 250.00)`, `(850, 500.00)` on `"Verified"` | `true` (approved) | FAIL (5/5) | PASS (5/5) |
| **TDD-09** | Rule 3A: Non-Positive Amount (3 cases) | `(750, 0.0 / -0.01 / -250.0, "Verified")` | `false` | FAIL (3/3) | PASS (3/3) |
| **TDD-10** | Rule 3B: `> $500.00`, `score >= 600` (4 cases) | `(600, 500.01)`, `(600, 1000.00)`, `(750, 5000.00)`, `(850, 10000.00)` on `"Verified"` | `true` (approved) | FAIL (4/4) | PASS (4/4) |
| **TDD-11** | Rule 3B: `> $500.00`, `score < 600` (4 cases) | `(300, 500.01)`, `(500, 750.00)`, `(599, 500.01)`, `(599, 1000.00)` on `"Verified"` | `false` + `"Transaction denied: Credit score below 600 threshold for high-value requests."` | FAIL (4/4) | PASS (4/4) |
| **TDD-12** | `Account` Integration | `Account("Verified")`, `Account("Suspended")`, `Account("Closed")` | Delegates using `account.getStatus()` | FAIL | PASS |
| **TDD-13** | Null `Account` Guard | `(750, 200.00, (Account) null)` | `false` | FAIL | PASS |

---

## 4. Stub Code vs. Full Implementation

Both the **stub** and the **full implementation** implement `CreditScoreChecker` so both can be inspected side-by-side in the repository, while Git history records the true RED → GREEN transition:

- **Contract & Result:**
  - `src/main/java/com/banking/credit/CreditScoreChecker.java`
  - `src/main/java/com/banking/credit/CreditCheckResult.java`
- **Stub Code (RED Phase):**
  - `src/main/java/com/banking/credit/CreditScoreServiceStub.java` (preserved copy of the RED-phase stub; every method throws `UnsupportedOperationException`)
- **Full Implementation (GREEN Phase):**
  - `src/main/java/com/banking/credit/CreditScoreService.java`
- **JUnit 5 Test Suite:**
  - `src/test/java/com/banking/credit/CreditScoreServiceTest.java`

---

## 5. Observed TDD Execution Results

### RED Phase (Against Stub)
```text
Tests run: 29 | Passed: 0 | Failed: 29 | Aborted: 0
```
All 29 tests compiled cleanly and failed with `UnsupportedOperationException: Not yet implemented` (or `AssertionFailedError` where `IllegalArgumentException` was expected).

### GREEN Phase (Against Full Implementation)
```text
Tests run: 29 | Passed: 29 | Failed: 0 | Aborted: 0
```
All 29 JUnit 5 tests passed with zero failures or errors.

---

## 6. TDD Summary (Narrative Report)

### Thought Process
Following the exact specification in Sections 4 and 7 made the TDD cycle crisp and objective. Writing the JUnit 5 tests first forced us to encode every guard condition and boundary verbatim before writing production code:
- Checking **Rule 1 (Account State)** before **Rule 2 (Score Range)** ensures that `Closed` and `Suspended` accounts are rejected immediately regardless of credit score, as explicitly specified.
- Testing exact exception and denial strings (`"Invalid credit score. Score must be between 300 and 850."` and `"Transaction denied: Credit score below 600 threshold for high-value requests."`) prevents subtle wording mismatches.
- Boundary tests at `299 / 300`, `599 / 600`, `850 / 851`, and `$500.00 / $500.01` eliminate off-by-one defects (`<` vs `<=`).

### Key Learning Points
1. **Specification-Driven Tests Prevent Drift:** Translating exact business rules and error strings into `@ParameterizedTest` cases guarantees 100% alignment with requirements.
2. **Guard Condition Ordering Matters:** Explicitly testing a `Closed`/`Suspended` account with an out-of-range score verifies that Rule 1 short-circuits before Rule 2.
3. **Clean Separation of Concerns:** Returning `CreditCheckResult` from `evaluateTransaction(...)` and delegating `checkCreditScore(...)` to it avoids duplicated logic while supporting both boolean callers and UI notification callers.
