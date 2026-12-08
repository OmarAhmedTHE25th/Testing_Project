package com.banking.credit;

import com.banking.model.Account;

/**
 * Full implementation of the "Client Credit Score Check" feature (Section E - TDD GREEN/REFACTOR phase).
 *
 * Scoring model (clamped to [300, 850]):
 *   - Base score: 600
 *   - Balance bonus: >= 10,000 (+100), >= 5,000 (+60), >= 1,000 (+30), < 1,000 (+0)
 *   - Payment history: +10 per on-time payment (capped at +150), -50 per missed payment
 *   - Existing debt penalty (when debt > 0):
 *       balance == 0 or debt/balance > 0.50 -> -80
 *       debt/balance > 0.25                 -> -40
 *       otherwise                           -> -10
 *   - Account status adjustment:
 *       "Verified"   ->   0
 *       "Unverified" -> -20
 *       "Suspended"  -> -100
 *       "Closed"     -> -150
 */
public class CreditScoreService implements CreditScoreChecker {

    public static final int MIN_SCORE = 300;
    public static final int MAX_SCORE = 850;
    public static final int BASE_SCORE = 600;
    public static final int MIN_ELIGIBLE_SCORE = 650;

    private static final int EXCELLENT_THRESHOLD = 750;
    private static final int GOOD_THRESHOLD = 700;
    private static final int FAIR_THRESHOLD = 650;

    private static final int ON_TIME_PAYMENT_BONUS = 10;
    private static final int MAX_ON_TIME_BONUS = 150;
    private static final int MISSED_PAYMENT_PENALTY = 50;

    private static final double EXCELLENT_MAX_LOAN = 50_000.0;
    private static final double GOOD_MAX_LOAN = 25_000.0;
    private static final double FAIR_MAX_LOAN = 10_000.0;

    @Override
    public int calculateCreditScore(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        validateEvaluationInputs(account, onTimePayments, missedPayments, existingDebt);

        int score = BASE_SCORE;
        score += computeBalanceBonus(account.getBalance());
        score += computePaymentHistoryDelta(onTimePayments, missedPayments);
        score -= computeDebtPenalty(account.getBalance(), existingDebt);
        score += computeStatusAdjustment(account.getStatus());

        return clampScore(score);
    }

    @Override
    public CreditRating classifyScore(int score) {
        validateScoreRange(score);
        if (score >= EXCELLENT_THRESHOLD) {
            return CreditRating.EXCELLENT;
        }
        if (score >= GOOD_THRESHOLD) {
            return CreditRating.GOOD;
        }
        if (score >= FAIR_THRESHOLD) {
            return CreditRating.FAIR;
        }
        return CreditRating.POOR;
    }

    @Override
    public CreditScoreResult evaluateClient(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        int score = calculateCreditScore(account, onTimePayments, missedPayments, existingDebt);
        CreditRating rating = classifyScore(score);
        String status = account.getStatus();

        if (!"Verified".equals(status)) {
            return new CreditScoreResult(
                    score,
                    rating,
                    false,
                    "Denied: Account is " + status + " and must be Verified for credit eligibility."
            );
        }

        if (score < MIN_ELIGIBLE_SCORE) {
            return new CreditScoreResult(
                    score,
                    rating,
                    false,
                    "Denied: Credit score (" + score + ") is below the minimum threshold (" + MIN_ELIGIBLE_SCORE + ")."
            );
        }

        return new CreditScoreResult(
                score,
                rating,
                true,
                "Approved: Client has " + rating + " credit standing (score " + score + ")."
        );
    }

    @Override
    public boolean isEligibleForLoan(Account account, int creditScore, double requestedAmount) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        validateScoreRange(creditScore);
        if (requestedAmount <= 0) {
            throw new IllegalArgumentException("Requested loan amount must be greater than zero");
        }
        if (!"Verified".equals(account.getStatus())) {
            return false;
        }

        double maxAllowed = maxLoanAmountFor(classifyScore(creditScore));
        return maxAllowed > 0.0 && requestedAmount <= maxAllowed;
    }

    private void validateEvaluationInputs(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        if (onTimePayments < 0 || missedPayments < 0) {
            throw new IllegalArgumentException("Payment counts cannot be negative");
        }
        if (existingDebt < 0) {
            throw new IllegalArgumentException("Existing debt cannot be negative");
        }
    }

    private void validateScoreRange(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException("Credit score must be between " + MIN_SCORE + " and " + MAX_SCORE);
        }
    }

    private int computeBalanceBonus(double balance) {
        if (balance >= 10_000.0) {
            return 100;
        }
        if (balance >= 5_000.0) {
            return 60;
        }
        if (balance >= 1_000.0) {
            return 30;
        }
        return 0;
    }

    private int computePaymentHistoryDelta(int onTimePayments, int missedPayments) {
        int onTimeBonus = Math.min(onTimePayments * ON_TIME_PAYMENT_BONUS, MAX_ON_TIME_BONUS);
        int missedPenalty = missedPayments * MISSED_PAYMENT_PENALTY;
        return onTimeBonus - missedPenalty;
    }

    private int computeDebtPenalty(double balance, double existingDebt) {
        if (existingDebt <= 0.0) {
            return 0;
        }
        if (balance <= 0.0) {
            return 80;
        }
        double debtRatio = existingDebt / balance;
        if (debtRatio > 0.50) {
            return 80;
        }
        if (debtRatio > 0.25) {
            return 40;
        }
        return 10;
    }

    private int computeStatusAdjustment(String status) {
        if (status == null) {
            return -20;
        }
        return switch (status) {
            case "Verified" -> 0;
            case "Unverified" -> -20;
            case "Suspended" -> -100;
            case "Closed" -> -150;
            default -> -20;
        };
    }

    private int clampScore(int rawScore) {
        return Math.max(MIN_SCORE, Math.min(MAX_SCORE, rawScore));
    }

    private double maxLoanAmountFor(CreditRating rating) {
        return switch (rating) {
            case EXCELLENT -> EXCELLENT_MAX_LOAN;
            case GOOD -> GOOD_MAX_LOAN;
            case FAIR -> FAIR_MAX_LOAN;
            case POOR -> 0.0;
        };
    }
}
