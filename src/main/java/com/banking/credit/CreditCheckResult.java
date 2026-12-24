package com.banking.credit;

/**
 * Immutable result of a Client Credit Score Check (Section E - TDD).
 */
public record CreditCheckResult(boolean approved, String message) {

    @Override
    public String toString() {
        return "CreditCheckResult{approved=" + approved + ", message='" + message + "'}";
    }
}
