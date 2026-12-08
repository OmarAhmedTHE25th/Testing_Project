package com.banking.credit;

import com.banking.model.Account;

/**
 * TDD RED-Phase Stub Implementation for "Client Credit Score Check".
 *
 * Preserved alongside the full implementation (CreditScoreService) to demonstrate
 * the initial stub code written before implementing the real business logic.
 */
public class CreditScoreServiceStub implements CreditScoreChecker {

    @Override
    public int calculateCreditScore(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        throw new UnsupportedOperationException("TDD Stub: calculateCreditScore not yet implemented");
    }

    @Override
    public CreditRating classifyScore(int score) {
        throw new UnsupportedOperationException("TDD Stub: classifyScore not yet implemented");
    }

    @Override
    public CreditScoreResult evaluateClient(Account account, int onTimePayments, int missedPayments, double existingDebt) {
        throw new UnsupportedOperationException("TDD Stub: evaluateClient not yet implemented");
    }

    @Override
    public boolean isEligibleForLoan(Account account, int creditScore, double requestedAmount) {
        throw new UnsupportedOperationException("TDD Stub: isEligibleForLoan not yet implemented");
    }
}
