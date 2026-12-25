# Section D — State-Based Testing

**Project:** Banking System Term Project
**Test target:** `BankingSystemCodePackage.java` supplied for the project
**Test framework:** JUnit 5

## 1. Objective and scope

This report specifies and tests account lifecycle transitions and state-dependent operations. Expected behavior is based on the guidelines' State Transition Matrix. The conflicting diagrams in the project PDF are not used as the expected-behavior source.

The supplied source is in package `banking`, and its classes are package-private. An unchanged, byte-for-byte copy is included in test scope at [`BankingSystemCodePackage.java`](../src/test/java/banking/BankingSystemCodePackage.java) so JUnit can compile and exercise the supplied implementation. The original source file was not modified. The test copy was verified against the supplied file using SHA-256:

```text
CB4A3F82C6C45437F2C5D6371CFAA48299369FA28342C81DB793FA18AC5DBF6A
```

Test classes:

- [`AccountOperationStateMatrixTest.java`](../src/test/java/banking/AccountOperationStateMatrixTest.java): 19 cases covering the 16 state-operation cells and three transfer-recipient cases.
- [`BankingSystemStateTransitionTest.java`](../src/test/java/banking/BankingSystemStateTransitionTest.java): 20 state/event cells and the required lifecycle sequence.

## 2. Specification interpretation and assumptions

- Specification event `AdminVerify` is implemented by code trigger `Verify`.
- Specification event `AdminClose` is implemented by code trigger `AdminAction`.
- The supplied `updateStatus` method has no `AdminReject` case. The tests pass `"AdminReject"` as the trigger and compare the result with the specification.
- `Suspended` is treated as view-only; therefore, deposits as well as withdrawals and transfers are denied. This is an explicit assumption because suspended-deposit behavior is ambiguous.
- The operation matrix describes the account initiating an operation. Recipient-state rules for transfers to Unverified and Suspended accounts are unspecified; those tests record implementation behavior but are not graded for conformance.
- An illegal transition must leave the account in its current state.

## 3. State transition matrix

“Illegal” indicates that the account remains in the current state.

| Current state | Verify (`AdminVerify`) | AdminReject | Violation | AdminClose (`AdminAction`) | Appeal |
|---|---|---|---|---|---|
| Unverified | Verified | Closed | Illegal (Unverified) | Illegal (Unverified) | Illegal (Unverified) |
| Verified | Illegal (Verified) | Illegal (Verified) | Suspended | Closed | Illegal (Verified) |
| Suspended | Illegal (Suspended) | Illegal (Suspended) | Illegal (Suspended) | Closed | Verified |
| Closed | Illegal (Closed) | Illegal (Closed) | Illegal (Closed) | Illegal (Closed) | Illegal (Closed) |

## 4. State-operation matrix

| Account state | Deposit | Withdraw | Transfer (outbound) | View |
|---|---|---|---|---|
| Unverified | Deny | Deny | Deny | Allow |
| Verified | Allow | Allow | Allow | Allow |
| Suspended | Deny* | Deny | Deny | Allow |
| Closed | Deny | Deny | Deny | Allow |

\* Assumption: a view-only Suspended account cannot deposit.

## 5. Test scenarios and results

### 5.1 Operation cases

Each operation test asserts the result, both account statuses, and both balances. View cases assert the values returned by `getStatus()` and `getBalance()`, as well as unchanged account statuses and balances. Amounts are in dollars; balances are shown as **source / target**.

| ID | Start state | Action | Expected result and end state | Actual result and end state | Verdict |
|---|---|---|---|---|---|
| D-01 | Unverified ($1,000); target Verified ($500) | Deposit $100 | Rejected; Unverified; $1,000 / $500 | Accepted; Unverified; $1,100 / $500 | FAIL |
| D-02 | Unverified ($1,000); target Verified ($500) | Withdraw $100 | Rejected; Unverified; $1,000 / $500 | Accepted; Unverified; $900 / $500 | FAIL |
| D-03 | Unverified ($1,000); target Verified ($500) | Transfer $100 | Rejected; Unverified / Verified; $1,000 / $500 | Accepted; Unverified / Verified; $900 / $600 | FAIL |
| D-04 | Unverified ($1,000); target Verified ($500) | View | Read succeeds; Unverified / Verified; unchanged balances | Read succeeds; Unverified / Verified; $1,000 / $500 | PASS |
| D-05 | Verified ($1,000); target Verified ($500) | Deposit $100 | Accepted; Verified; $1,100 / $500 | Accepted; Verified; $1,100 / $500 | PASS |
| D-06 | Verified ($1,000); target Verified ($500) | Withdraw $100 | Accepted; Verified; $900 / $500 | Accepted; Verified; $900 / $500 | PASS |
| D-07 | Verified ($1,000); target Verified ($500) | Transfer $100 | Accepted; Verified / Verified; $900 / $600 | Accepted; Verified / Verified; $900 / $600 | PASS |
| D-08 | Verified ($1,000); target Verified ($500) | View | Read succeeds; Verified / Verified; unchanged balances | Read succeeds; Verified / Verified; $1,000 / $500 | PASS |
| D-09 | Suspended ($1,000); target Verified ($500) | Deposit $100 | Rejected*; Suspended; $1,000 / $500 | Accepted; Suspended; $1,100 / $500 | FAIL |
| D-10 | Suspended ($1,000); target Verified ($500) | Withdraw $100 | Rejected; Suspended; $1,000 / $500 | Rejected; Suspended; $1,000 / $500 | PASS |
| D-11 | Suspended ($1,000); target Verified ($500) | Transfer $100 | Rejected; Suspended / Verified; $1,000 / $500 | Rejected; Suspended / Verified; $1,000 / $500 | PASS |
| D-12 | Suspended ($1,000); target Verified ($500) | View | Read succeeds; Suspended / Verified; unchanged balances | Read succeeds; Suspended / Verified; $1,000 / $500 | PASS |
| D-13 | Closed ($1,000); target Verified ($500) | Deposit $100 | Rejected; Closed; $1,000 / $500 | Rejected; Closed; $1,000 / $500 | PASS |
| D-14 | Closed ($1,000); target Verified ($500) | Withdraw $100 | Rejected; Closed; $1,000 / $500 | Rejected; Closed; $1,000 / $500 | PASS |
| D-15 | Closed ($1,000); target Verified ($500) | Transfer $100 | Rejected; Closed / Verified; $1,000 / $500 | Rejected; Closed / Verified; $1,000 / $500 | PASS |
| D-16 | Closed ($1,000); target Verified ($500) | View | Read succeeds; Closed / Verified; unchanged balances | Read succeeds; Closed / Verified; $1,000 / $500 | PASS |
| D-17 | Verified source ($1,000); Unverified target ($500) | Transfer $100 | Recipient policy unspecified | Accepted; Verified / Unverified; $900 / $600 | OPEN¹ |
| D-18 | Verified source ($1,000); Suspended target ($500) | Transfer $100 | Recipient policy unspecified | Accepted; Verified / Suspended; $900 / $600 | OPEN¹ |
| D-19 | Verified source ($1,000); Closed target ($500) | Transfer $100 | Rejected; Verified / Closed; $1,000 / $500 | Rejected; Verified / Closed; $1,000 / $500 | PASS |

¹ Observation only: the tests record current behavior; no recipient-state expectation was provided by the specification.

### 5.2 Transition cells and lifecycle sequence

Each transition test checks the resulting status and confirms that the balance remains $1,000. `AdminAction` is the code trigger mapped to specification event `AdminClose`.

| ID | Start state | Specification event / code trigger | Expected next state | Actual next state | Verdict |
|---|---|---|---|---|---|
| ST-01 | Unverified | Verify / `Verify` | Verified | Verified | PASS |
| ST-02 | Unverified | AdminReject / `AdminReject` | Closed | Unverified | FAIL |
| ST-03 | Unverified | Violation / `Violation` | Unverified (illegal) | Unverified | PASS |
| ST-04 | Unverified | AdminClose / `AdminAction` | Unverified (illegal) | Closed | FAIL |
| ST-05 | Unverified | Appeal / `Appeal` | Unverified (illegal) | Unverified | PASS |
| ST-06 | Verified | Verify / `Verify` | Verified (illegal) | Verified | PASS |
| ST-07 | Verified | AdminReject / `AdminReject` | Verified (illegal) | Verified | PASS |
| ST-08 | Verified | Violation / `Violation` | Suspended | Suspended | PASS |
| ST-09 | Verified | AdminClose / `AdminAction` | Closed | Closed | PASS |
| ST-10 | Verified | Appeal / `Appeal` | Verified (illegal) | Verified | PASS |
| ST-11 | Suspended | Verify / `Verify` | Suspended (illegal) | Suspended | PASS |
| ST-12 | Suspended | AdminReject / `AdminReject` | Suspended (illegal) | Suspended | PASS |
| ST-13 | Suspended | Violation / `Violation` | Suspended (illegal) | Suspended | PASS |
| ST-14 | Suspended | AdminClose / `AdminAction` | Closed | Closed | PASS |
| ST-15 | Suspended | Appeal / `Appeal` | Verified | Verified | PASS |
| ST-16 | Closed | Verify / `Verify` | Closed (illegal) | Closed | PASS |
| ST-17 | Closed | AdminReject / `AdminReject` | Closed (illegal) | Closed | PASS |
| ST-18 | Closed | Violation / `Violation` | Closed (illegal) | Closed | PASS |
| ST-19 | Closed | AdminClose / `AdminAction` | Closed (illegal) | Closed | PASS |
| ST-20 | Closed | Appeal / `Appeal` | Closed (illegal) | Closed | PASS |
| ST-21 | Unverified | `Verify` → `Violation` → `Appeal` → `AdminAction` | Verified → Suspended → Verified → Closed | Verified → Suspended → Verified → Closed | PASS |

## 6. Test execution summary

The tests for the supplied `banking` package were compiled with `javac --release 21` and run with JUnit 5.10.2. Results below include only tests against the supplied code package.

| Test group | Run | Passed | Failed | Aborted |
|---|---:|---:|---:|---:|
| Supplied-package Section D tests (`banking`) | 40 | 34 | 6 | 0 |

The six failures (D-01, D-02, D-03, D-09, ST-02, and ST-04) are retained because they expose mismatches between the supplied implementation and the expected behavior; they are not masked or changed to passing expectations.

The two open recipient-policy observations (D-17 and D-18) satisfy their assertions against current behavior and are included in the JUnit pass count, but they are not treated as specification-conformance results.

## 7. Defects identified

| ID | Case | Specification | Observed behavior in supplied code |
|---|---|---|---|
| BUG-01 | D-01 | Unverified deposit must be rejected. | `Account.deposit` accepts the deposit and increases the balance. |
| BUG-02 | D-02 | Unverified withdrawal must be rejected. | `Account.withdraw` accepts the withdrawal and decreases the balance. |
| BUG-03 | D-03 | Unverified source must not transfer funds. | `Account.transfer` accepts the transfer and changes both balances. |
| BUG-04 | D-09 | Suspended deposit must be rejected under the documented view-only assumption. | `Account.deposit` accepts the deposit and increases the balance. |
| BUG-05 | ST-02 | Unverified + AdminReject must transition to Closed. | `updateStatus` has no `AdminReject` case; the status remains Unverified. |
| BUG-06 | ST-04 | Unverified + AdminClose is illegal; status must remain Unverified. | `AdminAction` sets status to Closed without checking the current state. |

## 8. Conclusion

The supplied implementation conforms to the expected behavior in the remaining tested transition and operation cases, subject to the stated assumptions and open recipient-policy questions. The six failures identify the mismatches listed above. The source remains unchanged; the failing tests and their results are preserved for review.
