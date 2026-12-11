package com.banking.credit;

/**
 * Immutable result of a Client Credit Score Check (Section E - TDD).
 */
public final class CreditCheckResult {
    private final boolean approved;
    private final String message;

    public CreditCheckResult(boolean approved, String message) {
        this.approved = approved;
        this.message = message;
    }

    public boolean isApproved() {
        return approved;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "CreditCheckResult{approved=" + approved + ", message='" + message + "'}";
    }
}
