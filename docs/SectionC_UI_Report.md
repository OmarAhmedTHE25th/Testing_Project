# Section C: UI / GUI Testing Report

## 1. Login Page (`ui/login.html`)
| Test ID | Scenario | Input | Expected Output | Status |
| :--- | :--- | :--- | :--- | :--- |
| UI-LG-01 | Valid Client Login | `ACC-1001`, `1234`, `Client` | Redirects to `dashboard.html` | PASS |
| UI-LG-02 | Valid Admin Login | `ACC-9999`, `Abcd1234`, `Administrator` | Redirects to `admin.html` | PASS |
| UI-LG-03 | Blank Client ID | `""` | `Client ID cannot be blank.` | PASS |
| UI-LG-04 | Invalid ID Format | `12345` | `Invalid format. Expected format: ACC-XXXX.` | PASS |
| UI-LG-05 | Password Too Short | `12` | `Password must be at least 4 characters long.` | PASS |
| UI-LG-06 | Password Too Long | `123456789` | `Password cannot exceed 8 characters.` | PASS |
| UI-LG-07 | Special Chars in Password | `12@34` | `Password must contain alphanumeric characters only.` | PASS |
| UI-LG-08 | No Role Selected | None | `Please select a user role.` | PASS |

## 2. Client Dashboard (`ui/dashboard.html`)
| Test ID | Scenario | Action | Expected Behavior | Status |
| :--- | :--- | :--- | :--- | :--- |
| UI-DB-01 | Verified State | Select `Verified` | Status label Green; all buttons enabled | PASS |
| UI-DB-02 | Suspended State | Select `Suspended` | Status label Orange; Withdraw & Transfer disabled | PASS |
| UI-DB-03 | Closed State | Select `Closed` | Status label Red; all buttons disabled | PASS |
| UI-DB-04 | Invalid Amount | `-50` / `0` / `abc` | Inline validation error shown | PASS |
| UI-DB-05 | Valid Deposit | `200` | Balance updates immediately; `Deposit successful` | PASS |

## 3. Admin Dashboard (`ui/admin.html`)
| Test ID | Scenario | Action | Expected Behavior | Status |
| :--- | :--- | :--- | :--- | :--- |
| UI-AD-01 | Valid Verify | `Unverified` -> `Verify` | Status updates to `Verified`; logged in Audit Log | PASS |
| UI-AD-02 | Valid Close | `Verified` -> `Close` | Status updates to `Closed`; logged in Audit Log | PASS |
| UI-AD-03 | Illegal Appeal on Closed | `Closed` -> `Appeal` | Blocked; `BLOCKED: Illegal transition` shown in log | PASS |

## 4. Selenium Automation
Automated end-to-end UI tests implemented in `src/test/java/com/banking/ui/test_gui.py`.
Run with: `python src/test/java/com/banking/ui/test_gui.py`
