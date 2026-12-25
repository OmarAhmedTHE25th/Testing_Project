# Integration Testing Report

**Scope:** End-to-end integration flow across `ClientController` -> `AccountService` -> `Account`.

| Test ID | Scenario | Precondition | Input | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| INT-01 | Valid Deposit | Verified, $1,000 | deposit($250) | "Deposit successful", Balance = $1,250 | PASS |
| INT-02 | Valid Withdraw | Verified, $1,000 | withdraw($300) | "Withdrawal successful", Balance = $700 | PASS |
| INT-03 | Overdraft Withdraw | Verified, $1,000 | withdraw($1,200) | "Withdrawal failed", Balance = $1,000 | PASS |
| INT-04 | Valid Transfer | Verified, Src=$1,000, Tgt=$500 | transfer($400) | "Transfer successful", Src=$600, Tgt=$900 | PASS |
| INT-05 | Single Transfer > $1,000 | Verified, $1,500 | transfer($1,000.01) | Exact limit error message, Balance unchanged | PASS |
| INT-06 | Cumulative Transfer > $1,000 | Verified, $1,500, Used=$600 | transfer($500) | Exact limit error message, Balance = $900 | PASS |
| INT-07 | Suspended Account | Suspended, $1,000 | withdraw/transfer($100) | Rejected, Balance = $1,000 | PASS |
| INT-08 | Closed Account | Closed, $1,000 | deposit/withdraw/transfer($100) | Rejected, Balance = $1,000 | PASS |
