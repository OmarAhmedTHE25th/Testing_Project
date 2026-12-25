package com.banking.controller;

import com.banking.model.Account;

public class AccountService {
    public static final double DAILY_TRANSFER_LIMIT = 1000.00;
    private double dailyTransferred = 0.0;

    public boolean deposit(Account account, double amount) {
        if (account == null) return false;
        return account.deposit(amount);
    }

    public boolean withdraw(Account account, double amount) {
        if (account == null || amount <= 0) return false;
        return account.withdraw(amount);
    }

    public boolean transfer(Account source, Account target, double amount) {
        if (source == null || target == null) return false;
        if (!"Verified".equals(source.getStatus())) return false;
        if (amount <= 0 || amount > source.getBalance()) return false;
        if (amount > DAILY_TRANSFER_LIMIT || (dailyTransferred + amount) > DAILY_TRANSFER_LIMIT) {
            return false;
        }
        boolean withdrawn = source.withdraw(amount);
        if (!withdrawn) return false;
        target.deposit(amount);
        dailyTransferred += amount;
        return true;
    }

    public double getDailyTransferred() {
        return dailyTransferred;
    }
}
