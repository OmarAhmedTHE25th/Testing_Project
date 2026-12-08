package com.banking.credit;

import com.banking.model.Account;

/**
 * Initial TDD RED-Phase stub for CreditScoreService.
 * All methods intentionally throw UnsupportedOperationException until the GREEN phase.
 */
public class CreditScoreService implements CreditScoreChecker {

    @Override
    public int calculateCreditScore(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public CreditRating classifyScore(int score) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public CreditScoreResult evaluateClient(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public boolean isEligibleForLoan(Account account, int creditScore, double requestedAmount) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
