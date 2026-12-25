package com.banking.integration;

import com.banking.controller.AccountService;
import com.banking.controller.ClientController;
import com.banking.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Integration Testing: ClientController -> AccountService -> Account")
class BankingIntegrationTest {

    private Account sourceAccount;
    private Account targetAccount;
    private AccountService accountService;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        sourceAccount = new Account(1000.00, "Verified");
        targetAccount = new Account(500.00, "Verified");
        accountService = new AccountService();
        controller = new ClientController(accountService);
    }

    @Test
    @DisplayName("INT-01: Valid deposit updates balance and returns success message")
    void testValidDepositFlow() {
        String msg = controller.handleDeposit(sourceAccount, 250.00);
        assertEquals("Deposit successful", msg);
        assertEquals(1250.00, sourceAccount.getBalance());
    }

    @Test
    @DisplayName("INT-02: Valid withdrawal updates balance and returns success message")
    void testValidWithdrawFlow() {
        String msg = controller.handleWithdraw(sourceAccount, 300.00);
        assertEquals("Withdrawal successful", msg);
        assertEquals(700.00, sourceAccount.getBalance());
    }

    @Test
    @DisplayName("INT-03: Overdraft withdrawal fails and balance remains unchanged")
    void testOverdraftWithdrawFlow() {
        String msg = controller.handleWithdraw(sourceAccount, 1200.00);
        assertEquals("Withdrawal failed", msg);
        assertEquals(1000.00, sourceAccount.getBalance());
    }

    @Test
    @DisplayName("INT-04: Valid transfer moves funds between accounts within daily limit")
    void testValidTransferFlow() {
        String msg = controller.handleTransfer(sourceAccount, targetAccount, 400.00);
        assertEquals("Transfer successful", msg);
        assertEquals(600.00, sourceAccount.getBalance());
        assertEquals(900.00, targetAccount.getBalance());
    }

    @Test
    @DisplayName("INT-05: Transfer exceeding $1,000.00 limit fails with exact error message")
    void testTransferExceedsDailyLimit() {
        sourceAccount.deposit(500.00);
        String msg = controller.handleTransfer(sourceAccount, targetAccount, 1000.01);
        assertEquals(ClientController.TRANSFER_FAILED_MSG, msg);
        assertEquals(1500.00, sourceAccount.getBalance());
        assertEquals(500.00, targetAccount.getBalance());
    }

    @Test
    @DisplayName("INT-06: Cumulative transfers exceeding $1,000.00 per day fail")
    void testCumulativeDailyTransferLimit() {
        sourceAccount.deposit(500.00);
        assertEquals("Transfer successful", controller.handleTransfer(sourceAccount, targetAccount, 600.00));
        String secondMsg = controller.handleTransfer(sourceAccount, targetAccount, 500.00);
        assertEquals(ClientController.TRANSFER_FAILED_MSG, secondMsg);
        assertEquals(900.00, sourceAccount.getBalance());
    }

    @Test
    @DisplayName("INT-07: Suspended account blocks withdraw and transfer")
    void testSuspendedAccountBlocksOperations() {
        sourceAccount.setStatus("Suspended");
        assertEquals("Withdrawal failed", controller.handleWithdraw(sourceAccount, 100.00));
        assertEquals(ClientController.TRANSFER_FAILED_MSG, controller.handleTransfer(sourceAccount, targetAccount, 100.00));
        assertEquals(1000.00, sourceAccount.getBalance());
    }

    @Test
    @DisplayName("INT-08: Closed account blocks deposit, withdraw, and transfer")
    void testClosedAccountBlocksAllOperations() {
        sourceAccount.setStatus("Closed");
        assertEquals("Deposit failed", controller.handleDeposit(sourceAccount, 100.00));
        assertEquals("Withdrawal failed", controller.handleWithdraw(sourceAccount, 100.00));
        assertEquals(ClientController.TRANSFER_FAILED_MSG, controller.handleTransfer(sourceAccount, targetAccount, 100.00));
        assertEquals(1000.00, sourceAccount.getBalance());
    }
}
