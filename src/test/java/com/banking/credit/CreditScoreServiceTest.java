package com.banking.credit;

import com.banking.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section E (TDD): Unit test suite for the "Client Credit Score Check" feature.
 * Written BEFORE the full implementation of CreditScoreService (Red -> Green -> Refactor).
 */
@DisplayName("Section E - TDD: Client Credit Score Check Tests")
class CreditScoreServiceTest {

    private CreditScoreChecker creditScoreService;

    @BeforeEach
    void setUp() {
        creditScoreService = new CreditScoreService();
    }

    @Nested
    @DisplayName("1. Credit Score Calculation")
    class ScoreCalculationTests {

        @Test
        @DisplayName("TDD-01: Verified client with high balance, strong payment history, and zero debt reaches max score 850")
        void excellentVerifiedClientReachesMaxScore() {
            Account account = new Account(12000.0, "Verified");
            // Base 600 + Balance >=10000 (+100) + 15 on-time (+150 cap) + 0 missed + 0 debt = 850
            int score = creditScoreService.calculateCreditScore(account, 15, 0, 0.0);
            assertEquals(850, score);
        }

        @Test
        @DisplayName("TDD-02: Score is clamped at upper bound 850 even with excess on-time payments")
        void scoreIsClampedAtUpperBound850() {
            Account account = new Account(50000.0, "Verified");
            int score = creditScoreService.calculateCreditScore(account, 30, 0, 0.0);
            assertEquals(850, score);
        }

        @Test
        @DisplayName("TDD-03: Score is clamped at lower bound 300 with severe missed payments and closed status")
        void scoreIsClampedAtLowerBound300() {
            Account account = new Account(0.0, "Closed");
            // Base 600 - 150 (Closed) - 500 (10 missed) - 80 (debt with 0 balance) -> clamped to 300
            int score = creditScoreService.calculateCreditScore(account, 0, 10, 5000.0);
            assertEquals(300, score);
        }

        @Test
        @DisplayName("TDD-04: Verified client with mid balance ($5000), moderate debt ratio (30%), and 5 on-time payments")
        void verifiedClientWithMidBalanceAndModerateDebt() {
            Account account = new Account(5000.0, "Verified");
            // Base 600 + 60 (>=5000) + 50 (5 on-time) - 40 (debt/balance = 0.30 > 0.25) = 670
            int score = creditScoreService.calculateCreditScore(account, 5, 0, 1500.0);
            assertEquals(670, score);
        }

        @Test
        @DisplayName("TDD-05: Verified client with low debt ratio (<=25%) receives small debt penalty (-10)")
        void verifiedClientWithLowDebtRatio() {
            Account account = new Account(4000.0, "Verified");
            // Base 600 + 30 (>=1000) + 40 (4 on-time) - 10 (debt/balance = 0.20 <= 0.25) = 660
            int score = creditScoreService.calculateCreditScore(account, 4, 0, 800.0);
            assertEquals(660, score);
        }

        @Test
        @DisplayName("TDD-06: High debt ratio (>50%) applies severe debt penalty (-80)")
        void highDebtRatioAppliesSeverePenalty() {
            Account account = new Account(2000.0, "Verified");
            // Base 600 + 30 (>=1000) + 20 (2 on-time) - 80 (debt/balance = 0.75 > 0.50) = 570
            int score = creditScoreService.calculateCreditScore(account, 2, 0, 1500.0);
            assertEquals(570, score);
        }

        @Test
        @DisplayName("TDD-07: Suspended account receives -100 status penalty")
        void suspendedAccountReceivesPenalty() {
            Account account = new Account(5000.0, "Suspended");
            // Base 600 + 60 (>=5000) + 50 (5 on-time) - 100 (Suspended) = 610
            int score = creditScoreService.calculateCreditScore(account, 5, 0, 0.0);
            assertEquals(610, score);
        }

        @Test
        @DisplayName("TDD-08: Unverified account receives -20 status penalty")
        void unverifiedAccountReceivesPenalty() {
            Account account = new Account(1000.0, "Unverified");
            // Base 600 + 30 (>=1000) + 0 - 20 (Unverified) = 610
            int score = creditScoreService.calculateCreditScore(account, 0, 0, 0.0);
            assertEquals(610, score);
        }

        @Test
        @DisplayName("TDD-09: Closed account receives -150 status penalty")
        void closedAccountReceivesPenalty() {
            Account account = new Account(10000.0, "Closed");
            // Base 600 + 100 (>=10000) + 50 (5 on-time) - 150 (Closed) = 600
            int score = creditScoreService.calculateCreditScore(account, 5, 0, 0.0);
            assertEquals(600, score);
        }
    }

    @Nested
    @DisplayName("2. Credit Rating Classification (Boundary Value Analysis)")
    class ScoreClassificationTests {

        @ParameterizedTest(name = "TDD-10: Score {0} should classify as {1}")
        @CsvSource({
                "850, EXCELLENT",
                "750, EXCELLENT",
                "749, GOOD",
                "700, GOOD",
                "699, FAIR",
                "650, FAIR",
                "649, POOR",
                "300, POOR"
        })
        void classifyScoreBoundaries(int score, CreditRating expectedRating) {
            assertEquals(expectedRating, creditScoreService.classifyScore(score));
        }

        @Test
        @DisplayName("TDD-11: Score below 300 throws IllegalArgumentException")
        void classifyScoreBelowMinThrows() {
            assertThrows(IllegalArgumentException.class, () -> creditScoreService.classifyScore(299));
        }

        @Test
        @DisplayName("TDD-12: Score above 850 throws IllegalArgumentException")
        void classifyScoreAboveMaxThrows() {
            assertThrows(IllegalArgumentException.class, () -> creditScoreService.classifyScore(851));
        }
    }

    @Nested
    @DisplayName("3. Full Client Credit Evaluation & State Enforcement")
    class ClientEvaluationTests {

        @Test
        @DisplayName("TDD-13: Verified client with GOOD score is approved for loan")
        void verifiedClientWithGoodScoreIsApproved() {
            Account account = new Account(6000.0, "Verified");
            // Base 600 + 60 + 60 (6 on-time) = 720 (GOOD)
            CreditScoreResult result = creditScoreService.evaluateClient(account, 6, 0, 0.0);

            assertEquals(720, result.getScore());
            assertEquals(CreditRating.GOOD, result.getRating());
            assertTrue(result.isEligibleForLoan());
            assertTrue(result.getMessage().contains("Approved"));
        }

        @Test
        @DisplayName("TDD-14: Verified client with POOR score (<650) is denied loan")
        void verifiedClientWithPoorScoreIsDenied() {
            Account account = new Account(500.0, "Verified");
            // Base 600 + 0 + 0 - 50 (1 missed) = 550 (POOR)
            CreditScoreResult result = creditScoreService.evaluateClient(account, 0, 1, 0.0);

            assertEquals(550, result.getScore());
            assertEquals(CreditRating.POOR, result.getRating());
            assertFalse(result.isEligibleForLoan());
            assertTrue(result.getMessage().contains("Denied"));
        }

        @Test
        @DisplayName("TDD-15: Suspended client is denied even if calculated score >= 650")
        void suspendedClientIsDeniedRegardlessOfScore() {
            Account account = new Account(15000.0, "Suspended");
            // Base 600 + 100 + 150 (15 on-time) - 100 (Suspended) = 750 (EXCELLENT), still denied!
            CreditScoreResult result = creditScoreService.evaluateClient(account, 15, 0, 0.0);

            assertEquals(750, result.getScore());
            assertEquals(CreditRating.EXCELLENT, result.getRating());
            assertFalse(result.isEligibleForLoan());
            assertTrue(result.getMessage().contains("Suspended"));
        }

        @Test
        @DisplayName("TDD-16: Closed client is denied regardless of balance or history")
        void closedClientIsDenied() {
            Account account = new Account(15000.0, "Closed");
            // Base 600 + 100 + 150 - 150 = 700 (GOOD), still denied!
            CreditScoreResult result = creditScoreService.evaluateClient(account, 15, 0, 0.0);

            assertEquals(700, result.getScore());
            assertFalse(result.isEligibleForLoan());
            assertTrue(result.getMessage().contains("Closed"));
        }

        @Test
        @DisplayName("TDD-17: Unverified client is denied until account is verified")
        void unverifiedClientIsDenied() {
            Account account = new Account(10000.0, "Unverified");
            // Base 600 + 100 + 100 - 20 = 780 (EXCELLENT), still denied!
            CreditScoreResult result = creditScoreService.evaluateClient(account, 10, 0, 0.0);

            assertEquals(780, result.getScore());
            assertFalse(result.isEligibleForLoan());
            assertTrue(result.getMessage().contains("Unverified"));
        }
    }

    @Nested
    @DisplayName("4. Loan Eligibility & Tier Limits")
    class LoanEligibilityTests {

        @Test
        @DisplayName("TDD-18: EXCELLENT score (750+) allows loan up to $50,000, rejects above $50,000")
        void excellentTierLoanLimits() {
            Account account = new Account(5000.0, "Verified");
            assertTrue(creditScoreService.isEligibleForLoan(account, 750, 50000.0));
            assertFalse(creditScoreService.isEligibleForLoan(account, 750, 50000.01));
        }

        @Test
        @DisplayName("TDD-19: GOOD score (700-749) allows loan up to $25,000, rejects above $25,000")
        void goodTierLoanLimits() {
            Account account = new Account(5000.0, "Verified");
            assertTrue(creditScoreService.isEligibleForLoan(account, 720, 25000.0));
            assertFalse(creditScoreService.isEligibleForLoan(account, 720, 25001.0));
        }

        @Test
        @DisplayName("TDD-20: FAIR score (650-699) allows loan up to $10,000, rejects above $10,000")
        void fairTierLoanLimits() {
            Account account = new Account(2000.0, "Verified");
            assertTrue(creditScoreService.isEligibleForLoan(account, 650, 10000.0));
            assertFalse(creditScoreService.isEligibleForLoan(account, 650, 10000.01));
        }

        @Test
        @DisplayName("TDD-21: POOR score (<650) is not eligible for any loan amount")
        void poorTierIsNotEligible() {
            Account account = new Account(2000.0, "Verified");
            assertFalse(creditScoreService.isEligibleForLoan(account, 649, 100.0));
        }

        @Test
        @DisplayName("TDD-22: Non-verified account is not eligible for loan even with 850 score")
        void nonVerifiedAccountNotEligibleForLoan() {
            Account suspended = new Account(10000.0, "Suspended");
            Account closed = new Account(10000.0, "Closed");
            Account unverified = new Account(10000.0, "Unverified");

            assertFalse(creditScoreService.isEligibleForLoan(suspended, 850, 1000.0));
            assertFalse(creditScoreService.isEligibleForLoan(closed, 850, 1000.0));
            assertFalse(creditScoreService.isEligibleForLoan(unverified, 850, 1000.0));
        }
    }

    @Nested
    @DisplayName("5. Input Validation & Defensive Error Handling")
    class InputValidationTests {

        @Test
        @DisplayName("TDD-23: Null account throws IllegalArgumentException")
        void nullAccountThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.calculateCreditScore(null, 5, 0, 0.0));
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.isEligibleForLoan(null, 750, 1000.0));
        }

        @Test
        @DisplayName("TDD-24: Negative on-time or missed payment counts throw IllegalArgumentException")
        void negativePaymentsThrow() {
            Account account = new Account(1000.0, "Verified");
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.calculateCreditScore(account, -1, 0, 0.0));
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.calculateCreditScore(account, 0, -1, 0.0));
        }

        @Test
        @DisplayName("TDD-25: Negative existing debt throws IllegalArgumentException")
        void negativeDebtThrows() {
            Account account = new Account(1000.0, "Verified");
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.calculateCreditScore(account, 2, 0, -100.0));
        }

        @Test
        @DisplayName("TDD-26: Non-positive requested loan amount throws IllegalArgumentException")
        void nonPositiveLoanAmountThrows() {
            Account account = new Account(1000.0, "Verified");
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.isEligibleForLoan(account, 750, 0.0));
            assertThrows(IllegalArgumentException.class,
                    () -> creditScoreService.isEligibleForLoan(account, 750, -500.0));
        }
    }
}
