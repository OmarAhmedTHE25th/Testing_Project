package com.banking.credit;

import com.banking.model.Account;

/**
 * Contract for the "Client Credit Score Check" feature (Section E - TDD).
 *
 * Parameters per specification (Section 7):
 *   - creditScore (int): Client's credit bureau score (valid range: 300 to 850 inclusive)
 *   - amount (double): Monetary value of the requested transaction
 *   - accountStatus (String): Current account status ("Verified", "Suspended", "Closed", "Unverified")
 */
public interface CreditScoreChecker {

    boolean checkCreditScore(int creditScore, double amount, String accountStatus);

    CreditCheckResult evaluateTransaction(int creditScore, double amount, String accountStatus);

    boolean checkCreditScore(int creditScore, double amount, Account account);

    CreditCheckResult evaluateTransaction(int creditScore, double amount, Account account);
}
