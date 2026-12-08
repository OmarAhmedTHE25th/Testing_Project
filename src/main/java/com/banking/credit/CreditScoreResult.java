package com.banking.credit;

/**
 * Immutable result of evaluating a client's credit score and loan eligibility.
 */
public final class CreditScoreResult {
    private final int score;
    private final CreditRating rating;
    private final boolean eligibleForLoan;
    private final String message;

    public CreditScoreResult(int score, CreditRating rating, boolean eligibleForLoan, String message) {
        this.score = score;
        this.rating = rating;
        this.eligibleForLoan = eligibleForLoan;
        this.message = message;
    }

    public int getScore() {
        return score;
    }

    public CreditRating getRating() {
        return rating;
    }

    public boolean isEligibleForLoan() {
        return eligibleForLoan;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "CreditScoreResult{" +
                "score=" + score +
                ", rating=" + rating +
                ", eligibleForLoan=" + eligibleForLoan +
                ", message='" + message + '\'' +
                '}';
    }
}
