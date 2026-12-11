package com.banking.credit;

import com.banking.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section E (TDD): Unit test suite for "Client Credit Score Check".
 *
 * Written BEFORE implementation against the exact specification in Sections 4 & 7:
 *  1. Account State Check: Closed, Suspended, or Unverified -> reject immediately (return false), regardless of credit score.
 *  2. Credit Score Range Validation: Must be in [300, 850] inclusive; otherwise throw IllegalArgumentException
 *     with message: "Invalid credit score. Score must be between 300 and 850."
 *  3. Threshold & Score Evaluation:
 *     - Low-to-Medium Value (<= $500.00): Permitted for any valid credit score if Verified (and amount > 0).
 *     - High-Value (> $500.00):
 *         * creditScore >= 600 -> approved (return true)
 *         * creditScore < 600  -> rejected (return false) with message:
 *           "Transaction denied: Credit score below 600 threshold for high-value requests."
 */
@DisplayName("Section E - TDD: Client Credit Score Check (Official Spec)")
class CreditScoreServiceTest {

    private static final String EXPECTED_INVALID_SCORE_MSG =
            "Invalid credit score. Score must be between 300 and 850.";
    private static final String EXPECTED_LOW_SCORE_DENIAL_MSG =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private CreditScoreChecker service;

    @BeforeEach
    void setUp() {
        service = new CreditScoreService();
    }

    @Nested
    @DisplayName("Rule 1: Account State Check")
    class AccountStateCheckTests {

        @Test
        @DisplayName("TDD-01: Closed account is rejected immediately even with high credit score and low amount")
        void closedAccountRejectedRegardlessOfScore() {
            assertFalse(service.checkCreditScore(850, 100.00, "Closed"));
            assertFalse(service.checkCreditScore(850, 750.00, "Closed"));
        }

        @Test
        @DisplayName("TDD-02: Suspended account is rejected immediately even with high credit score")
        void suspendedAccountRejectedRegardlessOfScore() {
            assertFalse(service.checkCreditScore(800, 100.00, "Suspended"));
            assertFalse(service.checkCreditScore(800, 750.00, "Suspended"));
        }

        @Test
        @DisplayName("TDD-03: Closed or Suspended account rejects immediately regardless of out-of-range credit score")
        void closedAndSuspendedRejectImmediatelyBeforeScoreRangeCheck() {
            assertFalse(service.checkCreditScore(200, 100.00, "Closed"));
            assertFalse(service.checkCreditScore(900, 100.00, "Suspended"));
        }

        @Test
        @DisplayName("TDD-04: Unverified or null account status is rejected")
        void unverifiedOrNullStatusRejected() {
            assertFalse(service.checkCreditScore(750, 200.00, "Unverified"));
            assertFalse(service.checkCreditScore(750, 200.00, (String) null));
        }
    }

    @Nested
    @DisplayName("Rule 2: Credit Score Range Validation (300 to 850)")
    class CreditScoreRangeValidationTests {

        @ParameterizedTest(name = "TDD-05: Score {0} (< 300) throws IllegalArgumentException with exact message")
        @ValueSource(ints = {-100, 0, 299})
        void scoreBelow300ThrowsIllegalArgumentException(int invalidScore) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.checkCreditScore(invalidScore, 200.00, "Verified")
            );
            assertEquals(EXPECTED_INVALID_SCORE_MSG, ex.getMessage());
        }

        @ParameterizedTest(name = "TDD-06: Score {0} (> 850) throws IllegalArgumentException with exact message")
        @ValueSource(ints = {851, 900, 1000})
        void scoreAbove850ThrowsIllegalArgumentException(int invalidScore) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.checkCreditScore(invalidScore, 600.00, "Verified")
            );
            assertEquals(EXPECTED_INVALID_SCORE_MSG, ex.getMessage());
        }

        @Test
        @DisplayName("TDD-07: Boundary valid scores 300 and 850 do NOT throw IllegalArgumentException")
        void boundaryValidScoresDoNotThrow() {
            assertDoesNotThrow(() -> service.checkCreditScore(300, 100.00, "Verified"));
            assertDoesNotThrow(() -> service.checkCreditScore(850, 800.00, "Verified"));
        }
    }

    @Nested
    @DisplayName("Rule 3A: Low-to-Medium Value Transactions (<= $500.00)")
    class LowToMediumValueTests {

        @ParameterizedTest(name = "TDD-08: Verified account with score {0} and amount ${1} (<= $500) is approved")
        @CsvSource({
                "300, 1.00",
                "300, 500.00",
                "599, 500.00",
                "600, 250.00",
                "850, 500.00"
        })
        void lowToMediumTransactionsApprovedForAnyValidScore(int score, double amount) {
            CreditCheckResult result = service.evaluateTransaction(score, amount, "Verified");
            assertTrue(result.isApproved());
            assertTrue(service.checkCreditScore(score, amount, "Verified"));
        }

        @ParameterizedTest(name = "TDD-09: Non-positive amount ${0} is rejected")
        @ValueSource(doubles = {0.0, -0.01, -250.00})
        void nonPositiveAmountIsRejected(double invalidAmount) {
            assertFalse(service.checkCreditScore(750, invalidAmount, "Verified"));
        }
    }

    @Nested
    @DisplayName("Rule 3B: High-Value Transactions (> $500.00)")
    class HighValueTransactionTests {

        @ParameterizedTest(name = "TDD-10: Verified account with score {0} (>= 600) and amount ${1} (> $500) is approved")
        @CsvSource({
                "600, 500.01",
                "600, 1000.00",
                "750, 5000.00",
                "850, 10000.00"
        })
        void highValueApprovedWhenScoreAtLeast600(int score, double amount) {
            CreditCheckResult result = service.evaluateTransaction(score, amount, "Verified");
            assertTrue(result.isApproved());
            assertTrue(service.checkCreditScore(score, amount, "Verified"));
        }

        @ParameterizedTest(name = "TDD-11: Verified account with score {0} (< 600) and amount ${1} (> $500) is denied with exact message")
        @CsvSource({
                "300, 500.01",
                "500, 750.00",
                "599, 500.01",
                "599, 1000.00"
        })
        void highValueDeniedWhenScoreBelow600WithExactMessage(int score, double amount) {
            CreditCheckResult result = service.evaluateTransaction(score, amount, "Verified");
            assertFalse(result.isApproved());
            assertEquals(EXPECTED_LOW_SCORE_DENIAL_MSG, result.getMessage());
            assertFalse(service.checkCreditScore(score, amount, "Verified"));
        }
    }

    @Nested
    @DisplayName("Account Model Integration")
    class AccountIntegrationTests {

        @Test
        @DisplayName("TDD-12: Account overload delegates using account status for Verified, Suspended, and Closed")
        void accountOverloadUsesAccountStatus() {
            Account verified = new Account(2000.0, "Verified");
            Account suspended = new Account(2000.0, "Suspended");
            Account closed = new Account(2000.0, "Closed");

            assertTrue(service.checkCreditScore(650, 800.00, verified));
            assertFalse(service.checkCreditScore(550, 800.00, verified));
            assertFalse(service.checkCreditScore(800, 200.00, suspended));
            assertFalse(service.checkCreditScore(800, 200.00, closed));
        }

        @Test
        @DisplayName("TDD-13: Null Account is rejected cleanly")
        void nullAccountIsRejected() {
            assertFalse(service.checkCreditScore(750, 200.00, (Account) null));
            CreditCheckResult result = service.evaluateTransaction(750, 200.00, (Account) null);
            assertFalse(result.isApproved());
        }
    }
}
