# Task 2 (Section B) — White-Box Testing: `TransactionProcessor.validateTransactionMetrics`

**Target Method:** `banking.TransactionProcessor.validateTransactionMetrics(double amount, double balance, String status, int creditScore)`  
**Source File:** [`src/test/java/banking/BankingSystemCodePackage.java`](../src/test/java/banking/BankingSystemCodePackage.java) (lines 178–195, unmodified)  
**Test Suite:** [`src/test/java/banking/TransactionProcessorWhiteBoxTest.java`](../src/test/java/banking/TransactionProcessorWhiteBoxTest.java)

---

## 1. Source Code & Basic Block / Decision Node Mapping

```java
179: public static boolean validateTransactionMetrics(double amount, double balance, String status, int creditScore) {
181:     if (status.equals("Closed")) {                       // N2 (D1)
182:         return false;                                    // N3
183:     }
184:     if (amount <= 0) {                                   // N4 (D2)
185:         return false;                                    // N5
186:     }
187:     if (status.equals("Suspended") && amount > 100.0) {  // N6 (D3) && N7 (D4)
188:         return false;                                    // N8
189:     }
190:     if (creditScore < 600 && amount > 500.0) {           // N9 (D5) && N10 (D6)
191:         return false;                                    // N11
192:     }
193:     return true;                                         // N12
194: }
```

### CFG Nodes ($N = 13$)

| Node ID | Type | Source Line(s) | Statement / Atomic Predicate |
| :--- | :--- | :--- | :--- |
| **N1** | Entry | L179 | `ENTRY` (`validateTransactionMetrics`) |
| **N2** | Decision (`D1`) | L181 | `status.equals("Closed")` |
| **N3** | Return Block | L182 | `return false` |
| **N4** | Decision (`D2`) | L184 | `amount <= 0` |
| **N5** | Return Block | L185 | `return false` |
| **N6** | Decision (`D3`) | L187a | `status.equals("Suspended")` (LHS of `&&`) |
| **N7** | Decision (`D4`) | L187b | `amount > 100.0` (RHS of `&&`) |
| **N8** | Return Block | L188 | `return false` |
| **N9** | Decision (`D5`) | L190a | `creditScore < 600` (LHS of `&&`) |
| **N10** | Decision (`D6`) | L190b | `amount > 500.0` (RHS of `&&`) |
| **N11** | Return Block | L191 | `return false` |
| **N12** | Return Block | L193 | `return true` |
| **N13** | Exit | L194 | `EXIT` |

### CFG Directed Edges ($E = 18$) & Branches ($12$)

| Edge ID | Transition | Branch ID | Condition / Guard |
| :--- | :--- | :--- | :--- |
| `e1` | `N1 -> N2` | — | Unconditional entry |
| `e2` | `N2 -> N3` | `B1` (`D1=T`) | `status.equals("Closed") == true` |
| `e3` | `N2 -> N4` | `B2` (`D1=F`) | `status.equals("Closed") == false` |
| `e4` | `N3 -> N13` | — | Return `false` to exit |
| `e5` | `N4 -> N5` | `B3` (`D2=T`) | `amount <= 0` |
| `e6` | `N4 -> N6` | `B4` (`D2=F`) | `amount > 0` |
| `e7` | `N5 -> N13` | — | Return `false` to exit |
| `e8` | `N6 -> N7` | `B5` (`D3=T`) | `status.equals("Suspended") == true` |
| `e9` | `N6 -> N9` | `B6` (`D3=F`) | `status.equals("Suspended") == false` *(short-circuit)* |
| `e10` | `N7 -> N8` | `B7` (`D4=T`) | `amount > 100.0` |
| `e11` | `N7 -> N9` | `B8` (`D4=F`) | `amount <= 100.0` |
| `e12` | `N8 -> N13` | — | Return `false` to exit |
| `e13` | `N9 -> N10` | `B9` (`D5=T`) | `creditScore < 600` |
| `e14` | `N9 -> N12` | `B10` (`D5=F`) | `creditScore >= 600` *(short-circuit)* |
| `e15` | `N10 -> N11` | `B11` (`D6=T`) | `amount > 500.0` |
| `e16` | `N10 -> N12` | `B12` (`D6=F`) | `amount <= 500.0` |
| `e17` | `N11 -> N13` | — | Return `false` to exit |
| `e18` | `N12 -> N13` | — | Return `true` to exit |

---

## 2. Control Flow Graph (CFG)

Diagram sources and exports: [`cfg.dot`](../results/whitebox/cfg.dot), [`cfg.mmd`](../results/whitebox/cfg.mmd), [`cfg.svg`](../results/whitebox/cfg.svg), [`cfg.png`](../results/whitebox/cfg.png).

![Control Flow Graph for validateTransactionMetrics](../results/whitebox/cfg.png)

```mermaid
flowchart TD
    N1(["N1: ENTRY — validateTransactionMetrics(amount, balance, status, creditScore)"])
    N2{"N2 (D1, L181): status.equals('Closed')?"}
    N3["N3 (L182): return false"]
    N4{"N4 (D2, L184): amount <= 0?"}
    N5["N5 (L185): return false"]
    N6{"N6 (D3, L187a): status.equals('Suspended')?"}
    N7{"N7 (D4, L187b): amount > 100.0?"}
    N8["N8 (L188): return false"]
    N9{"N9 (D5, L190a): creditScore < 600?"}
    N10{"N10 (D6, L190b): amount > 500.0?"}
    N11["N11 (L191): return false"]
    N12["N12 (L193): return true"]
    N13((("N13: EXIT")))

    N1 -->|"e1"| N2
    N2 -->|"e2 [True / B1]"| N3
    N2 -->|"e3 [False / B2]"| N4
    N3 -->|"e4"| N13

    N4 -->|"e5 [True / B3]"| N5
    N4 -->|"e6 [False / B4]"| N6
    N5 -->|"e7"| N13

    N6 -->|"e8 [True / B5]"| N7
    N6 -->|"e9 [False / B6] (short-circuit)"| N9

    N7 -->|"e10 [True / B7]"| N8
    N7 -->|"e11 [False / B8]"| N9
    N8 -->|"e12"| N13

    N9 -->|"e13 [True / B9]"| N10
    N9 -->|"e14 [False / B10] (short-circuit)"| N12

    N10 -->|"e15 [True / B11]"| N11
    N10 -->|"e16 [False / B12]"| N12
    N11 -->|"e17"| N13

    N12 -->|"e18"| N13
```

---

## 3. Cyclomatic Complexity $V(G)$ Derivation

Java's short-circuit `&&` operator on lines 187 and 190 compiles each operand into an independent conditional jump (12 bytecode branches across 6 binary predicates):

1. **Edges & Nodes ($P = 1$ connected component):**
   $$V(G) = E - N + 2P = 18 - 13 + 2(1) = 7$$
2. **Decision Predicates ($D = 6$ atomic binary predicates: `D1`–`D6`):**
   $$V(G) = D + 1 = 6 + 1 = 7$$
   *(Note: Collapsing compound `&&` expressions without short-circuit decomposition would count 4 `if` statements and yield $4 + 1 = 5$, under-counting short-circuit branches; decomposing `&&` matches both McCabe's predicate rule and JaCoCo's bytecode complexity counter of `7`.)*
3. **Planar Regions ($R$ faces in the zero-crossing planar embedding [`cfg.png`](../results/whitebox/cfg.png)):**
   - $R_1$: Bounded by `N6 -> N7 -> N9` (`e8, e11`) and short-circuit `N6 -> N9` (`e9`).
   - $R_2$: Bounded by `N9 -> N10 -> N12` (`e13, e16`) and short-circuit `N9 -> N12` (`e14`).
   - $R_3$: Bounded by `N10 -> N12 -> N13` (`e16, e18`) and `N10 -> N11 -> N13` (`e15, e17`).
   - $R_4$: Bounded by `N7 -> N9 -> N10 -> N11 -> N13` (`e11, e13, e15, e17`) and `N7 -> N8 -> N13` (`e10, e12`).
   - $R_5$: Bounded by `N4 -> N6 -> N7 -> N8 -> N13` (`e6, e8, e10, e12`) and `N4 -> N5 -> N13` (`e5, e7`).
   - $R_6$: Bounded by `N2 -> N4 -> N5 -> N13` (`e3, e5, e7`) and `N2 -> N3 -> N13` (`e2, e4`).
   - $R_7$: Unbounded exterior region.
   $$V(G) = R = 6 + 1 = 7$$

---

## 4. Basis Path Set & Traceability Matrix

Using McCabe's baseline-flipping method starting from nominal valid execution (`BP1`), each subsequent path introduces unique new edges (forming a full-rank $7 \times 18$ path-edge incidence matrix):

### 4.1 Basis Paths & Supplementary Path/Boundary Traceability

| Path / Case ID | Node Sequence | Unique / New Edges | Branches Exercised | Test Method (`TransactionProcessorWhiteBoxTest`) | Inputs `(amount, balance, status, creditScore)` | Expected |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BP1** *(Baseline)* | `N1->N2->N4->N6->N9->N12->N13` | `e1,e3,e6,e9,e14,e18` | `B2, B4, B6, B10` | `bp01_verifiedPositiveHighCreditScoreReturnsTrue` | `(250.0, 1000.0, "Verified", 700)` | `true` |
| **BP2** *(Flip D1)* | `N1->N2->N3->N13` | `e2, e4` | `B1` | `bp02_closedAccountReturnsFalseImmediately` | `(250.0, 1000.0, "Closed", 700)` | `false` |
| **BP3** *(Flip D2)* | `N1->N2->N4->N5->N13` | `e5, e7` | `B2, B3` | `bp03_nonPositiveAmountReturnsFalse` | `(0.0, 1000.0, "Verified", 700)` | `false` |
| **BP4** *(Flip D3)* | `N1->N2->N4->N6->N7->N9->N12->N13` | `e8, e11` | `B2, B4, B5, B8, B10` | `bp04_suspendedAccountWithinLimitAndHighScoreReturnsTrue` | `(100.0, 1000.0, "Suspended", 700)` | `true` |
| **BP5** *(Flip D4)* | `N1->N2->N4->N6->N7->N8->N13` | `e10, e12` | `B2, B4, B5, B7` | `bp05_suspendedAccountExceeding100ReturnsFalse` | `(150.0, 1000.0, "Suspended", 700)` | `false` |
| **BP6** *(Flip D5)* | `N1->N2->N4->N6->N9->N10->N12->N13` | `e13, e16` | `B2, B4, B6, B9, B12` | `bp06_lowCreditScoreWithin500LimitReturnsTrue` | `(500.0, 1000.0, "Verified", 550)` | `true` |
| **BP7** *(Flip D6)* | `N1->N2->N4->N6->N9->N10->N11->N13` | `e15, e17` | `B2, B4, B6, B9, B11` | `bp07_lowCreditScoreExceeding500LimitReturnsFalse` | `(600.0, 1000.0, "Verified", 550)` | `false` |
| **P8** *(`BP4+BP6-BP1`)* | `N1->N2->N4->N6->N7->N9->N10->N12->N13` | *(dependent feasible)* | `B2, B4, B5, B8, B9, B12` | `p08_suspendedWithinLimitWithLowCreditScoreReturnsTrue` | `(80.0, 1000.0, "Suspended", 550)` | `true` |
| **P9** *(`BP4+BP7-BP1`)* | `N1->N2->N4->N6->N7->N9->N10->N11->N13` | *(infeasible)* | `B8` (`<=100`) $\land$ `B11` (`>500`) | *Infeasible path (contradictory predicates on `amount`)* | — | — |
| **WB-BV-09** | Boundary sweep (9 rows) | All boundary edges | `B2..B12` at $\pm 0.01$ / $\pm 1$ | `bv09_decisionBoundaries` | `amount`: `-50,-0.01,0.01,100,100.01,500,500.01`; `score`: `599,600` | `true`/`false` |
| **WB-WB-10** | `BP1` (balance invariance) | — | `B2, B4, B6, B10` | `wb10_unusedBalanceParameterDoesNotAffectOutcome` | `(400.0, 0.0 / -250.0, "Verified", 700)` | `true` |
| **WB-WB-11** | Abnormal exit at `N2` | — | Dereference before `B1/B2` | `wb11_nullStatusThrowsNpeAndConstructorInstantiates` | `(100.0, 1000.0, null, 700)` | `NullPointerException` |

### 4.2 Branch Coverage Traceability (`12 / 12` Branches)

| Branch ID | Decision Predicate | Outcome | Edge | Covered By Basis Test(s) |
| :--- | :--- | :--- | :--- | :--- |
| `B1` | `D1`: `status.equals("Closed")` (L181) | `True` | `e2` | `WB-BP-02` |
| `B2` | `D1`: `status.equals("Closed")` (L181) | `False` | `e3` | `WB-BP-01`, `WB-BP-03`..`WB-BP-07` |
| `B3` | `D2`: `amount <= 0` (L184) | `True` | `e5` | `WB-BP-03` |
| `B4` | `D2`: `amount <= 0` (L184) | `False` | `e6` | `WB-BP-01`, `WB-BP-04`..`WB-BP-07` |
| `B5` | `D3`: `status.equals("Suspended")` (L187a) | `True` | `e8` | `WB-BP-04`, `WB-BP-05` |
| `B6` | `D3`: `status.equals("Suspended")` (L187a) | `False` | `e9` | `WB-BP-01`, `WB-BP-06`, `WB-BP-07` |
| `B7` | `D4`: `amount > 100.0` (L187b) | `True` | `e10` | `WB-BP-05` |
| `B8` | `D4`: `amount > 100.0` (L187b) | `False` | `e11` | `WB-BP-04` |
| `B9` | `D5`: `creditScore < 600` (L190a) | `True` | `e13` | `WB-BP-06`, `WB-BP-07` |
| `B10` | `D5`: `creditScore < 600` (L190a) | `False` | `e14` | `WB-BP-01`, `WB-BP-04` |
| `B11` | `D6`: `amount > 500.0` (L190b) | `True` | `e15` | `WB-BP-07` |
| `B12` | `D6`: `amount > 500.0` (L190b) | `False` | `e16` | `WB-BP-06` |

---

## 5. Execution & JaCoCo Coverage Summary

### Run Command

```bash
mvn clean test -Dtest=TransactionProcessorWhiteBoxTest
```

### Test Execution Result

- **Tests Run:** `19` (`7` basis-path tests + `12` feasible-path, boundary, and defensive tests)
- **Passed:** `19` | **Failed:** `0` | **Errors:** `0` | **Skipped:** `0`

### JaCoCo 0.8.12 Coverage Report ([`coverage/index.html`](../results/whitebox/coverage/index.html), [`coverage/jacoco.csv`](../results/whitebox/coverage/jacoco.csv), [`coverage/jacoco.xml`](../results/whitebox/coverage/jacoco.xml))

| Scope | Instructions | Branches | Lines | Cyclomatic Complexity | Methods |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`validateTransactionMetrics`** | `33 / 33` (**100%**) | `12 / 12` (**100%**) | `9 / 9` (**100%**) | `7 / 7` (**100%**) | `1 / 1` (**100%**) |
| **`TransactionProcessor` (Class Total)** | `36 / 36` (**100%**) | `12 / 12` (**100%**) | `10 / 10` (**100%**) | `8 / 8` (**100%**) | `2 / 2` (**100%**) |

### White-Box Inspection Observations
1. **Unused `balance` Parameter:** `balance` is never read in `validateTransactionMetrics`, so overdrafts (`amount > balance`) are not rejected by this method (`WB-WB-10`).
2. **Null Dereference on `status`:** `status.equals("Closed")` is evaluated before a null check, throwing `NullPointerException` when `status == null` (`WB-WB-11`).
3. **Infeasible Structural Path (`P9`):** Out of 9 structural DAG paths, 8 are feasible (`BP1`–`BP7` + `P8` = **100% feasible path coverage**); `P9` (`Suspended` with `amount <= 100.0` and `amount > 500.0`) is unreachable.
