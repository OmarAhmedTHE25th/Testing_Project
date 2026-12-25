package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-Box Testing (Section B / Task 2): Control Flow, Branch, and Basis-Path suite
 * for {@link TransactionProcessor#validateTransactionMetrics(double, double, String, int)}.
 *
 * CFG Summary:
 *  - Nodes (N = 13): N1 (ENTRY), N2 (D1: status=="Closed"), N3 (return false),
 *    N4 (D2: amount<=0), N5 (return false), N6 (D3: status=="Suspended"),
 *    N7 (D4: amount>100.0), N8 (return false), N9 (D5: creditScore<600),
 *    N10 (D6: amount>500.0), N11 (return false), N12 (return true), N13 (EXIT).
 *  - Edges (E = 18), Atomic Binary Predicates (D = 6), Regions (R = 7), V(G) = 7.
 */
@DisplayName("White-Box Testing: TransactionProcessor.validateTransactionMetrics")
class TransactionProcessorWhiteBoxTest {

    @Nested
    @DisplayName("Basis Path Suite (V(G) = 7 Linearly Independent Paths)")
    class BasisPathTests {

        @Test
        @DisplayName("WB-BP-01 (BP1 Baseline): N1->N2(F)->N4(F)->N6(F)->N9(F)->N12->N13 => true")
        void bp01_verifiedPositiveHighCreditScoreReturnsTrue() {
            assertTrue(TransactionProcessor.validateTransactionMetrics(250.0, 1000.0, "Verified", 700));
        }

        @Test
        @DisplayName("WB-BP-02 (BP2 Flip D1=T): N1->N2(T)->N3->N13 => false (Closed account)")
        void bp02_closedAccountReturnsFalseImmediately() {
            assertFalse(TransactionProcessor.validateTransactionMetrics(250.0, 1000.0, "Closed", 700));
        }

        @Test
        @DisplayName("WB-BP-03 (BP3 Flip D2=T): N1->N2(F)->N4(T)->N5->N13 => false (amount <= 0)")
        void bp03_nonPositiveAmountReturnsFalse() {
            assertFalse(TransactionProcessor.validateTransactionMetrics(0.0, 1000.0, "Verified", 700));
        }

        @Test
        @DisplayName("WB-BP-04 (BP4 Flip D3=T, D4=F): N1->N2(F)->N4(F)->N6(T)->N7(F)->N9(F)->N12->N13 => true")
        void bp04_suspendedAccountWithinLimitAndHighScoreReturnsTrue() {
            assertTrue(TransactionProcessor.validateTransactionMetrics(100.0, 1000.0, "Suspended", 700));
        }

        @Test
        @DisplayName("WB-BP-05 (BP5 Flip D3=T, D4=T): N1->N2(F)->N4(F)->N6(T)->N7(T)->N8->N13 => false")
        void bp05_suspendedAccountExceeding100ReturnsFalse() {
            assertFalse(TransactionProcessor.validateTransactionMetrics(150.0, 1000.0, "Suspended", 700));
        }

        @Test
        @DisplayName("WB-BP-06 (BP6 Flip D5=T, D6=F): N1->N2(F)->N4(F)->N6(F)->N9(T)->N10(F)->N12->N13 => true")
        void bp06_lowCreditScoreWithin500LimitReturnsTrue() {
            assertTrue(TransactionProcessor.validateTransactionMetrics(500.0, 1000.0, "Verified", 550));
        }

        @Test
        @DisplayName("WB-BP-07 (BP7 Flip D5=T, D6=T): N1->N2(F)->N4(F)->N6(F)->N9(T)->N10(T)->N11->N13 => false")
        void bp07_lowCreditScoreExceeding500LimitReturnsFalse() {
            assertFalse(TransactionProcessor.validateTransactionMetrics(600.0, 1000.0, "Verified", 550));
        }
    }

    @Nested
    @DisplayName("Complete Feasible Path, Boundary & White-Box Edge Cases")
    class SupplementaryWhiteBoxTests {

        @Test
        @DisplayName("WB-EX-08 (P8 = BP4+BP6-BP1): Suspended, amount <= 100.0, creditScore < 600 => true")
        void p08_suspendedWithinLimitWithLowCreditScoreReturnsTrue() {
            assertTrue(TransactionProcessor.validateTransactionMetrics(80.0, 1000.0, "Suspended", 550));
        }

        @ParameterizedTest(name = "WB-BV-09: amount={0}, balance={1}, status={2}, score={3} => {4}")
        @CsvSource({
                "-50.00, 1000.0, Verified,   700, false",
                " -0.01, 1000.0, Verified,   700, false",
                "  0.01, 1000.0, Verified,   700, true",
                "100.00, 1000.0, Suspended,  600, true",
                "100.01, 1000.0, Suspended,  600, false",
                "500.00, 1000.0, Verified,   599, true",
                "500.01, 1000.0, Verified,   599, false",
                "500.01, 1000.0, Verified,   600, true",
                "750.00, 1000.0, Unverified, 650, true"
        })
        @DisplayName("WB-BV-09: Exact predicate boundaries across D2, D4, D5, and D6")
        void bv09_decisionBoundaries(double amount, double balance, String status, int creditScore, boolean expected) {
            assertEquals(expected, TransactionProcessor.validateTransactionMetrics(amount, balance, status, creditScore));
        }

        @Test
        @DisplayName("WB-WB-10: Unused balance parameter invariance (balance < amount does not alter path)")
        void wb10_unusedBalanceParameterDoesNotAffectOutcome() {
            assertTrue(TransactionProcessor.validateTransactionMetrics(400.0, 0.0, "Verified", 700));
            assertTrue(TransactionProcessor.validateTransactionMetrics(400.0, -250.0, "Verified", 700));
        }

        @Test
        @DisplayName("WB-WB-11: Null status throws NullPointerException at D1 and default constructor is instantiable")
        void wb11_nullStatusThrowsNpeAndConstructorInstantiates() {
            assertNotNull(new TransactionProcessor());
            assertThrows(NullPointerException.class,
                    () -> TransactionProcessor.validateTransactionMetrics(100.0, 1000.0, null, 700));
        }
    }
}
