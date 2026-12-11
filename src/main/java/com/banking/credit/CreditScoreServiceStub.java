package com.banking.credit;

import com.banking.model.Account;

/**
 * Preserved TDD RED-Phase Stub for "Client Credit Score Check" (Section E).
 *
 * Intentionally unimplemented so that all TDD unit tests fail before the
 * full implementation is written in CreditScoreService.
 */
public class CreditScoreServiceStub implements CreditScoreChecker {

    @Override
    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        throw new UnsupportedOperationException("TDD Stub: checkCreditScore not yet implemented");
    }

    @Override
    public CreditCheckResult evaluateTransaction(int creditScore, double amount, String accountStatus) {
        throw new UnsupportedOperationException("TDD Stub: evaluateTransaction not yet implemented");
    }

    @Override
    public boolean checkCreditScore(int creditScore, double amount, Account account) {
        throw new UnsupportedOperationException("TDD Stub: checkCreditScore(Account) not yet implemented");
    }

    @Override
    public CreditCheckResult evaluateTransaction(int creditScore, double amount, Account account) {
        throw new UnsupportedOperationException("TDD Stub: evaluateTransaction(Account) not yet implemented");
    }
}
