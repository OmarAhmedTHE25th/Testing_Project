package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("State-Based Testing: BankingSystemCodePackage operations")
class AccountOperationStateMatrixTest {

    private Account sourceAccount;
    private Account targetAccount;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        AccountService accountService = new AccountService();
        sourceAccount = new Account("SRC", 1000.00, "Verified");
        targetAccount = new Account("TGT", 500.00, "Verified");
        accountService.addAccount(sourceAccount);
        accountService.addAccount(targetAccount);
        controller = new ClientController(accountService);
    }

    @Test
    @DisplayName("D-01: Unverified account cannot deposit")
    void unverifiedAccountCannotDeposit() {
        sourceAccount.setStatus("Unverified");
        String result = controller.handleDeposit("SRC", 100.00);

        assertOperationOutcome("Deposit failed: Invalid amount or account closed", result,
                "Unverified", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-02: Unverified account cannot withdraw")
    void unverifiedAccountCannotWithdraw() {
        sourceAccount.setStatus("Unverified");
        String result = controller.handleWithdrawal("SRC", 100.00);

        assertOperationOutcome("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount", result,
                "Unverified", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-03: Unverified account cannot transfer")
    void unverifiedAccountCannotTransfer() {
        sourceAccount.setStatus("Unverified");
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer failed: Check status, balance, or transfer limit ($1000.0)", result,
                "Unverified", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-04: Unverified account can be viewed without changing either balance")
    void unverifiedAccountCanBeViewed() {
        sourceAccount.setStatus("Unverified");

        assertViewOutcome("Unverified", 1000.00, "Unverified", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-05: Verified account can deposit")
    void verifiedAccountCanDeposit() {
        String result = controller.handleDeposit("SRC", 100.00);

        assertOperationOutcome("Deposit successful", result, "Verified", 1100.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-06: Verified account can withdraw")
    void verifiedAccountCanWithdraw() {
        String result = controller.handleWithdrawal("SRC", 100.00);

        assertOperationOutcome("Withdrawal successful", result, "Verified", 900.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-07: Verified account can transfer")
    void verifiedAccountCanTransfer() {
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer successful", result, "Verified", 900.00, "Verified", 600.00);
    }

    @Test
    @DisplayName("D-08: Verified account can be viewed without changing either balance")
    void verifiedAccountCanBeViewed() {
        assertViewOutcome("Verified", 1000.00, "Verified", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-09: Suspended account cannot deposit")
    void suspendedAccountCannotDeposit() {
        sourceAccount.setStatus("Suspended");
        String result = controller.handleDeposit("SRC", 100.00);

        assertOperationOutcome("Deposit failed: Invalid amount or account closed", result,
                "Suspended", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-10: Suspended account cannot withdraw")
    void suspendedAccountCannotWithdraw() {
        sourceAccount.setStatus("Suspended");
        String result = controller.handleWithdrawal("SRC", 100.00);

        assertOperationOutcome("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount", result,
                "Suspended", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-11: Suspended account cannot transfer")
    void suspendedAccountCannotTransfer() {
        sourceAccount.setStatus("Suspended");
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer failed: Check status, balance, or transfer limit ($1000.0)", result,
                "Suspended", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-12: Suspended account can be viewed without changing either balance")
    void suspendedAccountCanBeViewed() {
        sourceAccount.setStatus("Suspended");

        assertViewOutcome("Suspended", 1000.00, "Suspended", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-13: Closed account cannot deposit")
    void closedAccountCannotDeposit() {
        sourceAccount.setStatus("Closed");
        String result = controller.handleDeposit("SRC", 100.00);

        assertOperationOutcome("Deposit failed: Invalid amount or account closed", result,
                "Closed", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-14: Closed account cannot withdraw")
    void closedAccountCannotWithdraw() {
        sourceAccount.setStatus("Closed");
        String result = controller.handleWithdrawal("SRC", 100.00);

        assertOperationOutcome("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount", result,
                "Closed", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-15: Closed account cannot transfer")
    void closedAccountCannotTransfer() {
        sourceAccount.setStatus("Closed");
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer failed: Check status, balance, or transfer limit ($1000.0)", result,
                "Closed", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-16: Closed account can be viewed without changing either balance")
    void closedAccountCanBeViewed() {
        sourceAccount.setStatus("Closed");

        assertViewOutcome("Closed", 1000.00, "Closed", 1000.00, "Verified", 500.00);
    }

    @Test
    @DisplayName("D-17: Transfer to an Unverified target is recorded as an open-policy observation")
    void transferToUnverifiedTargetIsRecordedAsOpenPolicy() {
        targetAccount.setStatus("Unverified");
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer successful", result, "Verified", 900.00, "Unverified", 600.00);
    }

    @Test
    @DisplayName("D-18: Transfer to a Suspended target is recorded as an open-policy observation")
    void transferToSuspendedTargetIsRecordedAsOpenPolicy() {
        targetAccount.setStatus("Suspended");
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer successful", result, "Verified", 900.00, "Suspended", 600.00);
    }

    @Test
    @DisplayName("D-19: Transfer to a Closed target is rejected without changing either balance")
    void transferToClosedTargetIsRejectedWithoutChangingBalances() {
        targetAccount.setStatus("Closed");
        String result = controller.handleTransfer("SRC", "TGT", 100.00);

        assertOperationOutcome("Transfer failed: Check status, balance, or transfer limit ($1000.0)", result,
                "Verified", 1000.00, "Closed", 500.00);
    }

    private void assertOperationOutcome(
            String expectedResult,
            String actualResult,
            String expectedSourceStatus,
            double expectedSourceBalance,
            String expectedTargetStatus,
            double expectedTargetBalance) {
        assertAll(
                () -> assertEquals(expectedResult, actualResult),
                () -> assertAccountStateAndBalances(
                        expectedSourceStatus,
                        expectedSourceBalance,
                        expectedTargetStatus,
                        expectedTargetBalance));
    }

    private void assertAccountStateAndBalances(
            String expectedSourceStatus,
            double expectedSourceBalance,
            String expectedTargetStatus,
            double expectedTargetBalance) {
        assertAll(
                () -> assertEquals(expectedSourceStatus, sourceAccount.getStatus()),
                () -> assertEquals(expectedSourceBalance, sourceAccount.getBalance()),
                () -> assertEquals(expectedTargetStatus, targetAccount.getStatus()),
                () -> assertEquals(expectedTargetBalance, targetAccount.getBalance()));
    }

    private void assertViewOutcome(
            String viewedStatus,
            double viewedBalance,
            String expectedSourceStatus,
            double expectedSourceBalance,
            String expectedTargetStatus,
            double expectedTargetBalance) {
        assertAll(
                () -> assertEquals(expectedSourceStatus, viewedStatus),
                () -> assertEquals(expectedSourceBalance, viewedBalance),
                () -> assertAccountStateAndBalances(
                        expectedSourceStatus,
                        expectedSourceBalance,
                        expectedTargetStatus,
                        expectedTargetBalance));
    }
}
