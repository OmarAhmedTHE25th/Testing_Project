package com.banking.credit;

import com.banking.model.Account;

/**
 * Full implementation of the "Client Credit Score Check" feature (Section E - TDD GREEN phase).
 *
 * Implements the exact business rules and guard conditions from Sections 4 & 7:
 *  1. Account State Check:
 *     If accountStatus is "Closed" or "Suspended" (or any non-"Verified" state),
 *     reject immediately (return false), regardless of credit score.
 *  2. Credit Score Range Validation:
 *     Valid range is [300, 850] inclusive. Outside this range, throw IllegalArgumentException:
 *     "Invalid credit score. Score must be between 300 and 850."
 *  3. Threshold & Score Evaluation:
 *     - Low-to-Medium Value (<= $500.00): Permitted for any valid credit score if Verified (and amount > 0).
 *     - High-Value (> $500.00):
 *         * creditScore >= 600 -> approved (return true)
 *         * creditScore < 600  -> rejected (return false) with message:
 *           "Transaction denied: Credit score below 600 threshold for high-value requests."
 */
public class CreditScoreService implements CreditScoreChecker {

    public static final int MIN_CREDIT_SCORE = 300;
    public static final int MAX_CREDIT_SCORE = 850;
    public static final int HIGH_VALUE_MIN_SCORE = 600;
    public static final double HIGH_VALUE_THRESHOLD = 500.00;

    public static final String INVALID_SCORE_MESSAGE =
            "Invalid credit score. Score must be between 300 and 850.";
    public static final String LOW_SCORE_DENIAL_MESSAGE =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    @Override
    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        return evaluateTransaction(creditScore, amount, accountStatus).isApproved();
    }

    @Override
    public CreditCheckResult evaluateTransaction(int creditScore, double amount, String accountStatus) {
        // 1. Account State Check (immediate rejection for Closed, Suspended, Unverified, or null)
        if (!"Verified".equals(accountStatus)) {
            return new CreditCheckResult(
                    false,
                    "Transaction denied: Account status '" + accountStatus + "' is not Verified."
            );
        }

        // 2. Credit Score Range Validation (300 <= creditScore <= 850)
        validateCreditScore(creditScore);

        // Guard against non-positive transaction amounts
        if (amount <= 0.0) {
            return new CreditCheckResult(
                    false,
                    "Transaction denied: Transaction amount must be greater than $0.00."
            );
        }

        // 3. Threshold & Score Evaluation
        if (amount <= HIGH_VALUE_THRESHOLD) {
            return new CreditCheckResult(true, "Transaction approved.");
        }

        if (creditScore >= HIGH_VALUE_MIN_SCORE) {
            return new CreditCheckResult(true, "High-value transaction approved.");
        }

        return new CreditCheckResult(false, LOW_SCORE_DENIAL_MESSAGE);
    }

    @Override
    public boolean checkCreditScore(int creditScore, double amount, Account account) {
        return evaluateTransaction(creditScore, amount, account).isApproved();
    }

    @Override
    public CreditCheckResult evaluateTransaction(int creditScore, double amount, Account account) {
        if (account == null) {
            return new CreditCheckResult(false, "Transaction denied: Account is null.");
        }
        return evaluateTransaction(creditScore, amount, account.getStatus());
    }

    private void validateCreditScore(int creditScore) {
        if (creditScore < MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE) {
            throw new IllegalArgumentException(INVALID_SCORE_MESSAGE);
        }
    }
}
