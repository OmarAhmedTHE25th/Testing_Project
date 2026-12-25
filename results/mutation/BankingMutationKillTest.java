package com.banking.mutation;

import com.banking.controller.AccountService;
import com.banking.controller.ClientController;
import com.banking.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted JUnit 5 tests added during Task 5 (Mutation Testing) to close boundary
 * and state-assertion gaps exposed by surviving baseline mutants M01, M05, M07, M09, M10, M11, and M14.
 */
@DisplayName("Mutation Testing: Targeted Boundary & Guard Tests")
class BankingMutationKillTest {

    private AccountService accountService;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        controller = new ClientController(accountService);
    }

    @Test
    @DisplayName("MUT-01 (kills M01): Deposit of $0.00 and negative amount is rejected without altering balance")
    void zeroAndNegativeDepositRejectedWithoutChangingBalance() {
        Account account = new Account(500.00, "Verified");
        assertFalse(account.deposit(0.00));
        assertFalse(account.deposit(-50.00));
        assertEquals(500.00, account.getBalance());
    }

    @Test
    @DisplayName("MUT-02 (kills M05): Withdrawal equal to exact available balance succeeds and zeroes balance")
    void exactBalanceWithdrawalSucceedsAndZeroesBalance() {
        Account account = new Account(500.00, "Verified");
        assertTrue(account.withdraw(500.00));
        assertEquals(0.00, account.getBalance());
    }

    @Test
    @DisplayName("MUT-03 (kills M07): Service and controller reject $0.00 withdrawal")
    void zeroAmountServiceWithdrawalRejected() {
        Account account = new Account(500.00, "Verified");
        assertFalse(accountService.withdraw(account, 0.00));
        assertEquals("Withdrawal failed", controller.handleWithdraw(account, 0.00));
        assertEquals(500.00, account.getBalance());
    }

    @Test
    @DisplayName("MUT-04 (kills M09): Transfer equal to full source balance within daily limit succeeds")
    void exactFullBalanceTransferWithinDailyLimitSucceeds() {
        Account source = new Account(500.00, "Verified");
        Account target = new Account(200.00, "Verified");
        assertTrue(accountService.transfer(source, target, 500.00));
        assertEquals(0.00, source.getBalance());
        assertEquals(700.00, target.getBalance());
    }

    @Test
    @DisplayName("MUT-05 (kills M10): Single transfer at exact $1,000.00 daily limit succeeds")
    void singleTransferAtExact1000DailyLimitSucceeds() {
        Account source = new Account(1500.00, "Verified");
        Account target = new Account(200.00, "Verified");
        assertEquals("Transfer successful", controller.handleTransfer(source, target, 1000.00));
        assertEquals(500.00, source.getBalance());
        assertEquals(1200.00, target.getBalance());
    }

    @Test
    @DisplayName("MUT-06 (kills M11): Cumulative transfers totaling exact $1,000.00 daily limit succeed")
    void cumulativeTransfersAtExact1000DailyLimitSucceed() {
        Account source = new Account(1500.00, "Verified");
        Account target = new Account(200.00, "Verified");
        assertEquals("Transfer successful", controller.handleTransfer(source, target, 600.00));
        assertEquals("Transfer successful", controller.handleTransfer(source, target, 400.00));
        assertEquals(ClientController.TRANSFER_FAILED_MSG, controller.handleTransfer(source, target, 0.01));
        assertEquals(500.00, source.getBalance());
        assertEquals(1200.00, target.getBalance());
    }

    @Test
    @DisplayName("MUT-07 (kills M14): getDailyTransferred returns exact accumulated transfer amount")
    void getDailyTransferredTracksAccumulatedTransferTotal() {
        Account source = new Account(1500.00, "Verified");
        Account target = new Account(200.00, "Verified");
        assertEquals(0.00, accountService.getDailyTransferred());
        assertTrue(accountService.transfer(source, target, 350.00));
        assertEquals(350.00, accountService.getDailyTransferred());
        assertTrue(accountService.transfer(source, target, 250.00));
        assertEquals(600.00, accountService.getDailyTransferred());
    }
}
