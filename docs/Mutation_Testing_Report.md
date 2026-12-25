# Task 5 — Mutation Testing Report

**Production Targets (`src/main/java/com/banking/`):**
- [`Account.java`](../src/main/java/com/banking/model/Account.java)
- [`AccountService.java`](../src/main/java/com/banking/controller/AccountService.java)
- [`ClientController.java`](../src/main/java/com/banking/controller/ClientController.java)
- [`CreditScoreService.java`](../src/main/java/com/banking/credit/CreditScoreService.java)

**Targeted New Test Suite:** [`src/test/java/com/banking/mutation/BankingMutationKillTest.java`](../src/test/java/com/banking/mutation/BankingMutationKillTest.java)  
**Harness & Raw Artifacts:** [`run_mutations.py`](../results/mutation/run_mutations.py), [`baseline_results.csv`](../results/mutation/baseline_results.csv), [`final_results.csv`](../results/mutation/final_results.csv), [`baseline_results.json`](../results/mutation/baseline_results.json), [`final_results.json`](../results/mutation/final_results.json), [`diffs/`](../results/mutation/diffs/)

---

## 1. Baseline Setup & Execution Methodology

- **Tooling Check:** `pom.xml` has JUnit Jupiter `5.10.2` and JaCoCo `0.8.12`, with no mutation plugin (such as PITest) preconfigured.
- **Baseline Verification:** All JUnit 5 tests exercising `com.banking` production classes (`CreditScoreServiceTest` [29 tests] + `BankingIntegrationTest` [8 tests] = `37/37` tests, plus `19/19` in `TransactionProcessorWhiteBoxTest`) pass cleanly before mutation injection. *(Note: Section D's `AccountOperationStateMatrixTest` and `BankingSystemStateTransitionTest` test the isolated `banking` test-scope copy and contain 6 pre-existing specification-mismatch failures; excluding them prevents false-positive kills.)*
- **Controlled Mutation Protocol ([`run_mutations.py`](../results/mutation/run_mutations.py)):**
  1. Snapshots SHA-256 checksums of all `src/main/java/**/*.java` files and verifies the unmutated suite passes (`0` failures).
  2. Injects exactly **one** mutant at a time, writes its unified diff to [`diffs/Mxx.diff`](../results/mutation/diffs/), recompiles, runs the JUnit 5 `com.banking` suite, and captures exact failing `TestClass#testMethod` identifiers.
  3. Restores the original source bytes inside a `finally` block and verifies byte-for-byte SHA-256 restoration before proceeding.

---

## 2. Mutation Score Calculation (Baseline vs. Final)

$$\text{Mutation Score} = \frac{\text{Killed Mutants}}{\text{Total Mutants} - \text{Equivalent Mutants}} \times 100\%$$

| Metric | Baseline Suite (`37` tests) | Final Suite (`44` tests, `+7` targeted) |
| :--- | :---: | :---: |
| **Total Mutants Injected** | `21` (`M01`–`M21`) | `21` (`M01`–`M21`) |
| **Equivalent Mutants Excluded** | `1` (`M21`) | `1` (`M21`) |
| **Total Non-Equivalent Mutants** | `20` (`M01`–`M20`) | `20` (`M01`–`M20`) |
| **Killed Mutants** | `13` | **`20`** |
| **Surviving Non-Equivalent Mutants** | `7` (`M01, M05, M07, M09, M10, M11, M14`) | **`0`** |
| **Mutation Score** | **65.0%** (`13 / 20`) | **100.0%** (`20 / 20`) |

---

## 3. Mutant Catalog & Results Table

| Mutant ID | `file:line` | Mutation Type | `original -> mutated` | Baseline Status | Final Status | Killing Test Method(s) *(Primary)* |
| :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **M01** | `Account.java:16` | ROR (`<=` to `<`) | `amount <= 0` $\to$ `amount < 0` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#zeroAndNegativeDepositRejectedWithoutChangingBalance` |
| **M02** | `Account.java:16` | COR (Guard Removal) | `status.equals("Closed") \|\| amount <= 0` $\to$ `amount <= 0` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testClosedAccountBlocksAllOperations` |
| **M03** | `Account.java:19` | AOR (`+=` to `-=`) | `balance += amount;` $\to$ `balance -= amount;` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testValidDepositFlow` *(+6 others)* |
| **M04** | `Account.java:24` | COR (Guard Removal) | `... \|\| status.equals("Suspended")` $\to$ `status.equals("Closed")` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testSuspendedAccountBlocksOperations` |
| **M05** | `Account.java:27` | ROR (`>` to `>=`) | `amount > balance` $\to$ `amount >= balance` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#exactBalanceWithdrawalSucceedsAndZeroesBalance` *(+1)* |
| **M06** | `Account.java:30` | AOR (`-=` to `+=`) | `balance -= amount;` $\to$ `balance += amount;` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testValidWithdrawFlow` *(+6 others)* |
| **M07** | `AccountService.java:15` | ROR (`<=` to `<`) | `amount <= 0` $\to$ `amount < 0` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#zeroAmountServiceWithdrawalRejected` |
| **M08** | `AccountService.java:21` | CNG (Negation) | `!"Verified".equals(...)` $\to$ `"Verified".equals(...)` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testValidTransferFlow` *(+5 others)* |
| **M09** | `AccountService.java:22` | ROR (`>` to `>=`) | `amount > source.getBalance()` $\to$ `amount >= source.getBalance()` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#exactFullBalanceTransferWithinDailyLimitSucceeds` |
| **M10** | `AccountService.java:23` | ROR (`$1,000` Limit) | `amount > DAILY_TRANSFER_LIMIT` $\to$ `amount >= DAILY_TRANSFER_LIMIT` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#singleTransferAtExact1000DailyLimitSucceeds` |
| **M11** | `AccountService.java:23` | ROR (`$1,000` Cumul.) | `(dailyTransferred + amount) > DAILY_TRANSFER_LIMIT` $\to$ `>=` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#cumulativeTransfersAtExact1000DailyLimitSucceed` *(+1)* |
| **M12** | `AccountService.java:23` | AOR (`+` to `-`) | `(dailyTransferred + amount)` $\to$ `(dailyTransferred - amount)` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testCumulativeDailyTransferLimit` *(+1)* |
| **M13** | `AccountService.java:29` | AOR (`+=` to `-=`) | `dailyTransferred += amount;` $\to$ `dailyTransferred -= amount;` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testCumulativeDailyTransferLimit` *(+2)* |
| **M14** | `AccountService.java:34` | RVR (Return Value) | `return dailyTransferred;` $\to$ `return 0.0;` | `SURVIVED` | **`KILLED`** | `BankingMutationKillTest#getDailyTransferredTracksAccumulatedTransferTotal` |
| **M15** | `ClientController.java:17` | CNG (Negation) | `success ? ...` $\to$ `!success ? ...` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testValidDepositFlow` *(+1)* |
| **M16** | `ClientController.java:27` | CNG (Negation) | `success ? ...` $\to$ `!success ? ...` | `KILLED` | **`KILLED`** | `BankingIntegrationTest#testValidTransferFlow` *(+6 others)* |
| **M17** | `CreditScoreService.java:41` | CNG (Negation) | `!"Verified".equals(accountStatus)` $\to$ `"Verified".equals(...)` | `KILLED` | **`KILLED`** | `CreditScoreServiceTest#closedAccountRejectedRegardlessOfScore` *(+9)* |
| **M18** | `CreditScoreService.java:60` | ROR (`<=` to `<`) | `amount <= HIGH_VALUE_THRESHOLD` $\to$ `amount < HIGH_VALUE_THRESHOLD` | `KILLED` | **`KILLED`** | `CreditScoreServiceTest#lowToMediumTransactionsApprovedForAnyValidScore` |
| **M19** | `CreditScoreService.java:64` | ROR (`>=` to `>`) | `creditScore >= HIGH_VALUE_MIN_SCORE` $\to$ `creditScore > ...` | `KILLED` | **`KILLED`** | `CreditScoreServiceTest#highValueApprovedWhenScoreAtLeast600` |
| **M20** | `CreditScoreService.java:85` | ROR (`<` to `<=`) | `creditScore < MIN_CREDIT_SCORE` $\to$ `creditScore <= ...` | `KILLED` | **`KILLED`** | `CreditScoreServiceTest#boundaryValidScoresDoNotThrow` *(+2)* |
| **M21** | `AccountService.java:22` | COR *(Equivalent)* | `amount <= 0 \|\| amount > source.getBalance()` $\to$ `amount <= 0` | `EQUIVALENT` | `EQUIVALENT` | *None — provably equivalent (see §4.2)* |

*(Full semicolon-delimited lists of every killing method per mutant are recorded in [`baseline_results.csv`](../results/mutation/baseline_results.csv) and [`final_results.csv`](../results/mutation/final_results.csv).)*

---

## 4. Surviving Mutant & Weak-Spot Analysis

### 4.1 Non-Equivalent Baseline Survivors (`7` Weak Spots Identified & Closed)
Unlike `CreditScoreService`—whose TDD suite included explicit boundary value tests (`300`, `500.00`, `600`, `850`) and killed **100%** of its baseline mutants (`M17`–`M20`)—`Account` and `AccountService` were previously covered only by interior-point integration scenarios in `BankingIntegrationTest`, leaving three systematic boundary/observability gaps:

1. **Zero-Amount Transaction Boundaries (`M01`, `M07`):**
   - `BankingIntegrationTest` never tested `$0.00` (or negative) deposits/withdrawals. Mutating `amount <= 0` to `amount < 0` in `Account.deposit` (`M01`) and `AccountService.withdraw` (`M07`, where `Account.withdraw` itself lacks a `<= 0` guard) allowed `$0.00` operations to return `true`.
   - **Fix:** `MUT-01` and `MUT-03` assert rejection of `$0.00` deposit and withdrawal.
2. **Exact Full-Balance Withdrawal & Transfer Boundaries (`M05`, `M09`):**
   - Existing tests withdrew `$300` from `$1,000` (`<`) or `$1,200` from `$1,000` (`>`), never `amount == balance`. Mutating `>` to `>=` in `Account.withdraw` (`M05`) and `AccountService.transfer` (`M09`) silently blocked clients from withdrawing or transferring their full balance.
   - **Fix:** `MUT-02` and `MUT-04` verify exact full-balance (`$500.00` of `$500.00`) withdrawal and transfer.
3. **Exact `$1,000.00` Daily Transfer Limit & Accumulator Observability (`M10`, `M11`, `M14`):**
   - `INT-05` tested `$1,000.01` (`> limit`) and `INT-06` tested `$600 + $500 = $1,100` (`> limit`), never exact `$1,000.00` single or cumulative transfers, and never asserted `getDailyTransferred()`.
   - **Fix:** `MUT-05` tests a single `$1,000.00` transfer, `MUT-06` tests cumulative `$600.00 + $400.00 = $1,000.00` transfers, and `MUT-07` directly asserts `getDailyTransferred()`.

### 4.2 Justification of Equivalent Mutant (`M21`)
In `AccountService.transfer` (lines 20–27):
- Line 20 rejects `null` accounts; Line 21 ensures `"Verified".equals(source.getStatus())`; Line 23 checks `DAILY_TRANSFER_LIMIT` with zero state mutation.
- Removing `|| amount > source.getBalance()` from Line 22 delegates directly to `source.withdraw(amount)` on Line 26. Because `source` is guaranteed `"Verified"`, `Account.withdraw` immediately evaluates `if (amount > balance) return false;` (Line 27 of `Account.java`) with no prior side effects, causing `AccountService.transfer` Line 27 (`if (!withdrawn) return false;`) to return `false` identically for all possible inputs.

---

## 5. How to Reproduce

```bash
# Re-run controlled mutation testing pass across all 21 mutants (verifies SHA-256 restoration)
python3 results/mutation/run_mutations.py --tag final

# Run Maven JUnit 5 suite including new mutation-killing tests
mvn test -Dtest="com.banking.**.*Test,TransactionProcessorWhiteBoxTest"
```
