# Section A: Black-Box Testing Report

## 1. Scope
**Framework:** Java, JUnit 5 (Selenium WebDriver for the GUI pages)

| Test class | What it tests |
| :--- | :--- |
| [`AccountBlackBoxTest.java`](../src/test/java/com/banking/blackbox/AccountBlackBoxTest.java) | Deposit and withdrawal (`Account`), transfer and daily limit (`ClientController`) |
| [`GuiBlackBoxTest.java`](../src/test/java/com/banking/blackbox/GuiBlackBoxTest.java) | `login.html`, `dashboard.html` and `admin.html` |

Expected results come only from the project description and the guidelines, not from the code. BB01-BB03 are the sample cases from the project description.

Techniques: **EP** = Equivalence Partitioning, **BVA** = Boundary Value Analysis, **DT** = decision / state table.

## 2. Equivalence Partitioning

| Input | Valid classes | Invalid classes |
| :--- | :--- | :--- |
| Deposit amount | > 0 | Zero, negative (GUI: also empty, letters, mixed) |
| Withdrawal amount | > 0 and up to the balance | Zero, negative, more than the balance |
| Transfer amount | > 0, up to the balance, up to $1,000 per transaction and per day | Zero, negative, over the balance, over a limit |
| Account status | Verified | Unverified, Suspended (withdraw, transfer), Closed |
| Client ID | `ACC-` + 4 digits | Blank, wrong or lowercase prefix, no dash, letter in the digits, wrong length |
| Password | 4-8 letters or digits | Too short, too long, special character, space |
| Role | Client, Administrator | None selected |

## 3. Boundary Value Analysis

| Boundary | Below | At | Above |
| :--- | :--- | :--- | :--- |
| Deposit > 0 | -0.01 (invalid) | 0 (invalid) | 0.01 (valid) |
| Withdrawal > 0 | -50 (invalid) | 0 (invalid) | 0.01 (valid) |
| Withdrawal <= balance (100) | 99.99 (valid) | 100 (valid) | 100.01 (invalid) |
| Transfer <= balance (500) | - | 500 (valid) | 500.01 (invalid) |
| Transfer <= $1,000 | 999.99 (valid) | 1000 (valid) | 1000.01 (invalid) |
| Daily transfer total <= $1,000 | - | 600 + 400 (valid) | 600 + 400.01 (invalid) |
| Client ID digits = 4 | 3 (invalid) | 4 (valid) | 5 (invalid) |
| Password length >= 4 | 3 (invalid) | 4 (valid) | 5 (valid) |
| Password length <= 8 | 7 (valid) | 8 (valid) | 9 (invalid) |

## 4. Results summary

| Area | Cases | Passed | Failed |
| :--- | :--- | :--- | :--- |
| Deposit, withdraw, transfer | 33 | 27 | 6 |
| Login page | 20 | 20 | 0 |
| Client Dashboard | 42 | 35 | 7 |
| Admin page | 18 | 15 | 3 |
| **Total** | 113 | 97 | 16 |

Failed tests are left failing on purpose: each one shows a difference between the system and the project documents.

## 5. Defects found

### Java code

| # | Defect | Rule | Tests |
| :--- | :--- | :--- | :--- |
| D1 | `Account.withdraw` accepts zero and negative amounts. `withdraw(-50)` **adds** 50 to the balance. (`AccountService.withdraw` checks for this, so only direct calls to `Account` are affected.) | Zero and negative amounts must be rejected | BB14, BB15 |
| D2 | An Unverified account can deposit and withdraw. | Unverified: "No deposits or withdrawals permitted" | BB09, BB18 |
| D3 | A transfer to a Closed account is reported as successful. The money leaves the source but never reaches the target. | Closed: all operations blocked | BB30 |
| D4 | The daily transfer limit is shared by all accounts, so one client's transfers block another client. | "Every account has" its own limit | BB33 |

### GUI pages

| # | Defect | Rule | Tests |
| :--- | :--- | :--- | :--- |
| D5 | The dashboard does not enforce the daily limit: 600 + 400.01 is accepted. | Maximum $1,000.00 per transaction and per day | BB-DB-30 |
| D6 | There is no Target Account Number input. | Required element of the Transaction Panel | BB-DB-31 |
| D7 | Locked accounts are protected only by the `disabled` attribute. If the button is re-enabled in the browser, the transaction succeeds. | Suspended: "automated invocation must fail". Closed: all operations blocked | BB-DB-38 to 42 |
| D8 | `Close` works on an Unverified account. | AdminClose is only allowed from Verified or Suspended | BB-AD-04 |
| D9 | Suspending or closing an account in the admin page does not change the client dashboard. | Suspend must "immediately lock out that client's dashboard features" | BB-AD-17, BB-AD-18 |

## 6. Notes and assumptions
- **D8** can be argued: the guidelines allow Unverified -> Closed through `AdminReject`, but the page has no Reject button. `Close` is treated as `AdminClose`, the same as in the Section D report.
- **Deposit while Suspended** is not tested here. The documents say "view only" but list only Withdraw and Transfer as illegal, so the expected result is unclear.
- **View Statement** appears in the project description's sample screen, but not in the guidelines' required elements, and `dashboard.html` does not have it. It is not counted as a defect.
- **Transfer to an invalid target account** cannot be tested in the GUI until D6 is fixed.

## 7. Test cases

### 7.1 Deposit
| Test ID | Technique | Scenario | Input | Expected | Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BB01 | EP | Negative amount | Verified, balance 1000, `deposit(-100)` | false, balance 1000.00 | As expected | PASS |
| BB04 | BVA | Just below zero | Verified, balance 1000, `deposit(-0.01)` | false, balance 1000.00 | As expected | PASS |
| BB05 | BVA | Zero | Verified, balance 1000, `deposit(0)` | false, balance 1000.00 | As expected | PASS |
| BB06 | BVA | Just above zero | Verified, balance 1000, `deposit(0.01)` | true, balance 1000.01 | As expected | PASS |
| BB07 | EP | Normal amount | Verified, balance 1000, `deposit(500)` | true, balance 1500.00 | As expected | PASS |
| BB08 | EP | Closed account | Closed, balance 1000, `deposit(100)` | false, balance 1000.00 | As expected | PASS |
| BB09 | EP | Unverified account | Unverified, balance 1000, `deposit(100)` | false, balance 1000.00 | true, balance 1100.00 | **FAIL** |

### 7.2 Withdrawal
| Test ID | Technique | Scenario | Input | Expected | Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BB02 | EP | Normal amount | Verified, balance 100, `withdraw(50)` | true, balance 50.00 | As expected | PASS |
| BB03 | EP | More than the balance | Verified, balance 100, `withdraw(500)` | false, balance 100.00 | As expected | PASS |
| BB10 | BVA | Just below balance | Verified, balance 100, `withdraw(99.99)` | true, balance 0.01 | As expected | PASS |
| BB11 | BVA | Equal to balance | Verified, balance 100, `withdraw(100)` | true, balance 0.00 | As expected | PASS |
| BB12 | BVA | Just above balance | Verified, balance 100, `withdraw(100.01)` | false, balance 100.00 | As expected | PASS |
| BB13 | BVA | Just above zero | Verified, balance 100, `withdraw(0.01)` | true, balance 99.99 | As expected | PASS |
| BB14 | BVA | Zero | Verified, balance 100, `withdraw(0)` | false, balance 100.00 | true, balance 100.00 | **FAIL** |
| BB15 | EP | Negative amount | Verified, balance 100, `withdraw(-50)` | false, balance 100.00 | true, balance 150.00 | **FAIL** |
| BB16 | EP | Suspended account | Suspended, balance 100, `withdraw(50)` | false, balance 100.00 | As expected | PASS |
| BB17 | EP | Closed account | Closed, balance 100, `withdraw(50)` | false, balance 100.00 | As expected | PASS |
| BB18 | EP | Unverified account | Unverified, balance 100, `withdraw(50)` | false, balance 100.00 | true, balance 50.00 | **FAIL** |

### 7.3 Transfer
| Test ID | Technique | Scenario | Input | Expected | Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BB19 | BVA | Just above zero | Verified (balance 5000) to Verified, `0.01` | Transfer successful | As expected | PASS |
| BB20 | BVA | Just below limit | Verified (balance 5000) to Verified, `999.99` | Transfer successful | As expected | PASS |
| BB21 | BVA | Equal to limit | Verified (balance 5000) to Verified, `1000` | Transfer successful | As expected | PASS |
| BB22 | BVA | Just above limit | Verified (balance 5000) to Verified, `1000.01` | Transfer failed message, balances unchanged | As expected | PASS |
| BB23 | BVA | Zero | Verified (balance 5000) to Verified, `0` | Transfer failed message, balances unchanged | As expected | PASS |
| BB24 | EP | Negative amount | Verified (balance 5000) to Verified, `-50` | Transfer failed message, balances unchanged | As expected | PASS |
| BB25 | BVA | Equal to balance | Verified (balance 500) to Verified, `500` | Transfer successful | As expected | PASS |
| BB26 | BVA | Just above balance | Verified (balance 500) to Verified, `500.01` | Transfer failed message, balances unchanged | As expected | PASS |
| BB27 | EP | From Suspended | Suspended (balance 5000) to Verified, `100` | Transfer failed message, balances unchanged | As expected | PASS |
| BB28 | EP | From Closed | Closed (balance 5000) to Verified, `100` | Transfer failed message, balances unchanged | As expected | PASS |
| BB29 | EP | From Unverified | Unverified (balance 5000) to Verified, `100` | Transfer failed message, balances unchanged | As expected | PASS |
| BB30 | EP | To Closed | Verified (balance 5000) to Closed, `100` | Transfer failed message, balances unchanged | Transfer successful, source 4900.00, target 0.00 | **FAIL** |
| BB31 | BVA | Daily total equal to limit | Balance 5000, `600` then `400` | Transfer successful, balance 4000.00 | As expected | PASS |
| BB32 | BVA | Daily total just above limit | Balance 5000, `600` then `400.01` | Transfer failed message, balance 4400.00 | As expected | PASS |
| BB33 | EP | Daily limit is per account | `600` from each of two accounts | Both transfers successful | Second transfer rejected | **FAIL** |

### 7.4 Login page
| Test ID | Technique | Scenario | Input | Expected | Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BB-LG-01 | EP | Valid client login | ID `ACC-1001`, password `1234`, role Client | dashboard.html | As expected | PASS |
| BB-LG-02 | EP | Valid administrator login | ID `ACC-1001`, password `Abc123`, role Administrator | admin.html | As expected | PASS |
| BB-LG-03 | BVA | Lowest ID ACC-0000 | ID `ACC-0000`, password `1234`, role Client | dashboard.html | As expected | PASS |
| BB-LG-04 | BVA | Highest ID ACC-9999 | ID `ACC-9999`, password `1234`, role Client | dashboard.html | As expected | PASS |
| BB-LG-05 | EP | Blank ID | ID `(empty)`, password `1234`, role Client | Client ID cannot be blank. | As expected | PASS |
| BB-LG-06 | BVA | ID with 3 digits | ID `ACC-100`, password `1234`, role Client | Invalid format. Expected format: ACC-XXXX. | As expected | PASS |
| BB-LG-07 | BVA | ID with 5 digits | ID `ACC-10011`, password `1234`, role Client | Invalid format. Expected format: ACC-XXXX. | As expected | PASS |
| BB-LG-08 | EP | Wrong prefix | ID `ABC-1001`, password `1234`, role Client | Invalid format. Expected format: ACC-XXXX. | As expected | PASS |
| BB-LG-09 | EP | Lowercase prefix | ID `acc-1001`, password `1234`, role Client | Invalid format. Expected format: ACC-XXXX. | As expected | PASS |
| BB-LG-10 | EP | Missing dash | ID `ACC1001`, password `1234`, role Client | Invalid format. Expected format: ACC-XXXX. | As expected | PASS |
| BB-LG-11 | EP | Letter among the digits | ID `ACC-10A1`, password `1234`, role Client | Invalid format. Expected format: ACC-XXXX. | As expected | PASS |
| BB-LG-12 | BVA | Password 0 chars | ID `ACC-1001`, password `(empty)`, role Client | Password must be at least 4 characters long. | As expected | PASS |
| BB-LG-13 | BVA | Password 3 chars | ID `ACC-1001`, password `123`, role Client | Password must be at least 4 characters long. | As expected | PASS |
| BB-LG-14 | BVA | Password 5 chars | ID `ACC-1001`, password `12345`, role Client | dashboard.html | As expected | PASS |
| BB-LG-15 | BVA | Password 7 chars | ID `ACC-1001`, password `Abcd123`, role Client | dashboard.html | As expected | PASS |
| BB-LG-16 | BVA | Password 8 chars | ID `ACC-1001`, password `Abcd1234`, role Client | dashboard.html | As expected | PASS |
| BB-LG-17 | BVA | Password 9 chars | ID `ACC-1001`, password `Abcd12345`, role Client | Password cannot exceed 8 characters. | As expected | PASS |
| BB-LG-18 | EP | Password with special char | ID `ACC-1001`, password `12@34`, role Client | Password must contain alphanumeric characters only. | As expected | PASS |
| BB-LG-19 | EP | Password with a space | ID `ACC-1001`, password `12 34`, role Client | Password must contain alphanumeric characters only. | As expected | PASS |
| BB-LG-20 | EP | No role selected | ID `ACC-1001`, password `1234`, role (none) | Please select a user role. | As expected | PASS |

### 7.5 Client Dashboard
Each test starts from a fresh page (Verified, balance 1000.00).

| Test ID | Technique | Scenario | Input | Expected | Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BB-DB-01 | EP | Deposit empty amount | `deposit` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-02 | EP | Deposit letters | `deposit abc` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-03 | EP | Deposit negative | `deposit -50` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-04 | BVA | Deposit zero | `deposit 0` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-05 | BVA | Deposit just below zero | `deposit -0.01` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-06 | EP | Deposit digits then letters | `deposit 10abc` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-07 | EP | Withdraw empty amount | `withdraw` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-08 | EP | Withdraw letters | `withdraw abc` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-09 | EP | Withdraw negative | `withdraw -50` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-10 | BVA | Withdraw zero | `withdraw 0` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-11 | BVA | Withdraw just below zero | `withdraw -0.01` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-12 | EP | Withdraw digits then letters | `withdraw 10abc` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-13 | EP | Transfer empty amount | `transfer` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-14 | EP | Transfer letters | `transfer abc` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-15 | EP | Transfer negative | `transfer -50` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-16 | BVA | Transfer zero | `transfer 0` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-17 | BVA | Transfer just below zero | `transfer -0.01` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-18 | EP | Transfer digits then letters | `transfer 10abc` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-19 | BVA | Deposit 0.01 | `deposit 0.01` | accepted, balance 1000.01 | As expected | PASS |
| BB-DB-20 | EP | Deposit 200 | `deposit 200` | accepted, balance 1200.00 | As expected | PASS |
| BB-DB-21 | BVA | Withdraw 0.01 | `withdraw 0.01` | accepted, balance 999.99 | As expected | PASS |
| BB-DB-22 | BVA | Withdraw exactly the balance | `withdraw 1000` | accepted, balance 0.00 | As expected | PASS |
| BB-DB-23 | BVA | Withdraw balance + 0.01 | `withdraw 1000.01` | rejected, balance 1000.00 | As expected | PASS |
| BB-DB-24 | BVA | Transfer 0.01 | `transfer 0.01` | accepted, balance 999.99 | As expected | PASS |
| BB-DB-25 | BVA | Transfer 999.99 (below limit) | `deposit 1000`, `transfer 999.99` | accepted, balance 1000.01 | As expected | PASS |
| BB-DB-26 | BVA | Transfer 1000 (at limit) | `deposit 1000`, `transfer 1000` | accepted, balance 1000.00 | As expected | PASS |
| BB-DB-27 | BVA | Transfer 1000.01 (above limit) | `deposit 1000`, `transfer 1000.01` | rejected, balance 2000.00 | As expected | PASS |
| BB-DB-28 | BVA | Transfer more than the balance | `withdraw 500`, `transfer 500.01` | rejected, balance 500.00 | As expected | PASS |
| BB-DB-29 | BVA | Transfer 600 + 400 in one day | `deposit 1000`, `transfer 600`, `transfer 400` | accepted, balance 1000.00 | As expected | PASS |
| BB-DB-30 | BVA | Transfer 600 + 400.01 in one day | `deposit 1000`, `transfer 600`, `transfer 400.01` | rejected, balance 1400.00 | accepted, balance 999.99 | **FAIL** |
| BB-DB-31 | EP | Target Account Number input exists | Open page | Amount and target account inputs | Only the amount input | **FAIL** |
| BB-DB-32 | DT | Status label | Verified | Verified, Green | As expected | PASS |
| BB-DB-33 | DT | Status label | Suspended | Suspended, Orange | As expected | PASS |
| BB-DB-34 | DT | Status label | Closed | Closed, Red | As expected | PASS |
| BB-DB-35 | DT | Buttons follow the state | Verified | deposit, withdraw, transfer: enabled | As expected | PASS |
| BB-DB-36 | DT | Buttons follow the state | Suspended | withdraw, transfer: disabled | As expected | PASS |
| BB-DB-37 | DT | Buttons follow the state | Closed | deposit, withdraw, transfer: disabled | As expected | PASS |
| BB-DB-38 | DT | Locked button re-enabled in the browser | Suspended, `withdraw 100` | Refused, balance 1000.00 | balance 900.00 | **FAIL** |
| BB-DB-39 | DT | Locked button re-enabled in the browser | Suspended, `transfer 100` | Refused, balance 1000.00 | balance 900.00 | **FAIL** |
| BB-DB-40 | DT | Locked button re-enabled in the browser | Closed, `deposit 100` | Refused, balance 1000.00 | balance 1100.00 | **FAIL** |
| BB-DB-41 | DT | Locked button re-enabled in the browser | Closed, `withdraw 100` | Refused, balance 1000.00 | balance 900.00 | **FAIL** |
| BB-DB-42 | DT | Locked button re-enabled in the browser | Closed, `transfer 100` | Refused, balance 1000.00 | balance 900.00 | **FAIL** |

### 7.6 Admin page
| Test ID | Technique | Scenario | Input | Expected | Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| BB-AD-01 | DT | Legal transition | Unverified + Verify | Verified | As expected | PASS |
| BB-AD-02 | DT | Illegal transition | Unverified + Suspend | Blocked, stays Unverified | As expected | PASS |
| BB-AD-03 | DT | Illegal transition | Unverified + Appeal | Blocked, stays Unverified | As expected | PASS |
| BB-AD-04 | DT | Illegal transition | Unverified + Close | Blocked, stays Unverified | Closed | **FAIL** |
| BB-AD-05 | DT | Illegal transition | Verified + Verify | Blocked, stays Verified | As expected | PASS |
| BB-AD-06 | DT | Legal transition | Verified + Suspend | Suspended | As expected | PASS |
| BB-AD-07 | DT | Illegal transition | Verified + Appeal | Blocked, stays Verified | As expected | PASS |
| BB-AD-08 | DT | Legal transition | Verified + Close | Closed | As expected | PASS |
| BB-AD-09 | DT | Illegal transition | Suspended + Verify | Blocked, stays Suspended | As expected | PASS |
| BB-AD-10 | DT | Illegal transition | Suspended + Suspend | Blocked, stays Suspended | As expected | PASS |
| BB-AD-11 | DT | Legal transition | Suspended + Appeal | Verified | As expected | PASS |
| BB-AD-12 | DT | Legal transition | Suspended + Close | Closed | As expected | PASS |
| BB-AD-13 | DT | Illegal transition | Closed + Verify | Blocked, stays Closed | As expected | PASS |
| BB-AD-14 | DT | Illegal transition | Closed + Suspend | Blocked, stays Closed | As expected | PASS |
| BB-AD-15 | DT | Illegal transition | Closed + Appeal | Blocked, stays Closed | As expected | PASS |
| BB-AD-16 | DT | Illegal transition | Closed + Close | Blocked, stays Closed | As expected | PASS |
| BB-AD-17 | DT | Admin action locks the client dashboard | Suspended | Dashboard Suspended, withdraw and transfer disabled | Dashboard Verified, buttons enabled | **FAIL** |
| BB-AD-18 | DT | Admin action locks the client dashboard | Closed | Dashboard Closed, withdraw and transfer disabled | Dashboard Verified, buttons enabled | **FAIL** |

## 8. How to run
In IntelliJ, right-click the `blackbox` test package and choose **Run Tests**, or use Maven:

```bash
mvn test -Dtest="*BlackBoxTest"
```

`GuiBlackBoxTest` needs Google Chrome and the Selenium dependency from `pom.xml`, so `run-tests.ps1` (which has no Maven) skips it.
