package com.banking.credit;

import com.banking.model.Account;

/**
 * TDD RED-Phase stub for CreditScoreService.
 * All methods throw UnsupportedOperationException until the GREEN phase.
 */
public class CreditScoreService implements CreditScoreChecker {

    @Override
    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public CreditCheckResult evaluateTransaction(int creditScore, double amount, String accountStatus) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public boolean checkCreditScore(int creditScore, double amount, Account account) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public CreditCheckResult evaluateTransaction(int creditScore, double amount, Account account) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
