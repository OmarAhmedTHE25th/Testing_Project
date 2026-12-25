package com.banking.controller;

import com.banking.model.Account;

public class ClientController {
    public static final String TRANSFER_FAILED_MSG =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    private final AccountService accountService;

    public ClientController(AccountService accountService) {
        this.accountService = accountService;
    }

    public String handleDeposit(Account account, double amount) {
        boolean success = accountService.deposit(account, amount);
        return success ? "Deposit successful" : "Deposit failed";
    }

    public String handleWithdraw(Account account, double amount) {
        boolean success = accountService.withdraw(account, amount);
        return success ? "Withdrawal successful" : "Withdrawal failed";
    }

    public String handleTransfer(Account source, Account target, double amount) {
        boolean success = accountService.transfer(source, target, amount);
        return success ? "Transfer successful" : TRANSFER_FAILED_MSG;
    }
}
