package com.banking.credit;

import com.banking.model.Account;

/**
 * Contract for the "Client Credit Score Check" feature (Section E - TDD).
 */
public interface CreditScoreChecker {
    int calculateCreditScore(Account account, int onTimePayments, int missedPayments, double existingDebt);

    CreditRating classifyScore(int score);

    CreditScoreResult evaluateClient(Account account, int onTimePayments, int missedPayments, double existingDebt);

    boolean isEligibleForLoan(Account account, int creditScore, double requestedAmount);
}
