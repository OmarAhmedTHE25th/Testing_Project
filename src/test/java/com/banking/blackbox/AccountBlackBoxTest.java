package com.banking.blackbox;

import com.banking.controller.AccountService;
import com.banking.controller.ClientController;
import com.banking.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Section A: deposit, withdrawal and transfer rules.
 * Expected results come from the project documents, not from the code.
 * A failing test means the code does not match the documents (see SectionA_BlackBox_Report.md).
 */
@DisplayName("Section A: Black-box tests for deposit, withdraw and transfer")
class AccountBlackBoxTest {

    private static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    private final ClientController controller = new ClientController(new AccountService());

    private static String result(boolean accepted, Account account) {
        return String.format(Locale.US, "%b, balance %.2f", accepted, account.getBalance());
    }

    @ParameterizedTest(name = "{0}: deposit({3}) - {1}")
    @CsvSource({
            // id, scenario, status, amount, expected result, expected balance (starts at 1000)
            "BB01, negative amount,       Verified,   -100,  false, 1000.00",
            "BB04, just below zero,       Verified,   -0.01, false, 1000.00",
            "BB05, zero,                  Verified,   0,     false, 1000.00",
            "BB06, just above zero,       Verified,   0.01,  true,  1000.01",
            "BB07, normal amount,         Verified,   500,   true,  1500.00",
            "BB08, Closed account,        Closed,     100,   false, 1000.00",
            "BB09, Unverified account,    Unverified, 100,   false, 1000.00",
    })
    void deposit(String id, String scenario, String status, double amount, String expected, String balance) {
        Account account = new Account(1000, status);
        boolean accepted = account.deposit(amount);
        assertEquals(expected + ", balance " + balance, result(accepted, account));
    }

    @ParameterizedTest(name = "{0}: withdraw({3}) - {1}")
    @CsvSource({
            // id, scenario, status, amount, expected result, expected balance (starts at 100)
            "BB02, normal amount,         Verified,   50,     true,  50.00",
            "BB03, more than the balance, Verified,   500,    false, 100.00",
            "BB10, just below balance,    Verified,   99.99,  true,  0.01",
            "BB11, equal to balance,      Verified,   100,    true,  0.00",
            "BB12, just above balance,    Verified,   100.01, false, 100.00",
            "BB13, just above zero,       Verified,   0.01,   true,  99.99",
            "BB14, zero,                  Verified,   0,      false, 100.00",
            "BB15, negative amount,       Verified,   -50,    false, 100.00",
            "BB16, Suspended account,     Suspended,  50,     false, 100.00",
            "BB17, Closed account,        Closed,     50,     false, 100.00",
            "BB18, Unverified account,    Unverified, 50,     false, 100.00",
    })
    void withdraw(String id, String scenario, String status, double amount, String expected, String balance) {
        Account account = new Account(100, status);
        boolean accepted = account.withdraw(amount);
        assertEquals(expected + ", balance " + balance, result(accepted, account));
    }

    @ParameterizedTest(name = "{0}: transfer({5}) - {1}")
    @CsvSource({
            // id, scenario, source status, target status, source balance, amount, accepted?
            "BB19, just above zero,       Verified,   Verified, 5000, 0.01,    true",
            "BB20, just below limit,      Verified,   Verified, 5000, 999.99,  true",
            "BB21, equal to limit,        Verified,   Verified, 5000, 1000,    true",
            "BB22, just above limit,      Verified,   Verified, 5000, 1000.01, false",
            "BB23, zero,                  Verified,   Verified, 5000, 0,       false",
            "BB24, negative amount,       Verified,   Verified, 5000, -50,     false",
            "BB25, equal to balance,      Verified,   Verified, 500,  500,     true",
            "BB26, just above balance,    Verified,   Verified, 500,  500.01,  false",
            "BB27, from Suspended,        Suspended,  Verified, 5000, 100,     false",
            "BB28, from Closed,           Closed,     Verified, 5000, 100,     false",
            "BB29, from Unverified,       Unverified, Verified, 5000, 100,     false",
            "BB30, to Closed,             Verified,   Closed,   5000, 100,     false",
    })
    void transfer(String id, String scenario, String sourceStatus, String targetStatus,
                  double sourceBalance, double amount, boolean accepted) {
        Account source = new Account(sourceBalance, sourceStatus);
        Account target = new Account(0, targetStatus);

        String message = controller.handleTransfer(source, target, amount);

        double moved = accepted ? amount : 0;
        String expected = String.format(Locale.US, "%s, source %.2f, target %.2f",
                accepted ? "Transfer successful" : TRANSFER_FAILED, sourceBalance - moved, moved);
        String actual = String.format(Locale.US, "%s, source %.2f, target %.2f",
                message, source.getBalance(), target.getBalance());
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{0}: transfer 600 then {2} - {1}")
    @CsvSource({
            "BB31, daily total equal to limit,   400,    Transfer successful, 4000.00",
            "BB32, daily total just above limit, 400.01, FAILED,              4400.00",
    })
    void dailyLimit(String id, String scenario, double second, String expected, String balance) {
        Account source = new Account(5000, "Verified");
        Account target = new Account(0, "Verified");

        controller.handleTransfer(source, target, 600);
        String message = controller.handleTransfer(source, target, second);

        assertEquals(expected.replace("FAILED", TRANSFER_FAILED) + ", balance " + balance,
                String.format(Locale.US, "%s, balance %.2f", message, source.getBalance()));
    }

    @Test
    @DisplayName("BB33: transfer 600 from each of two accounts - the daily limit is per account")
    void dailyLimitIsPerAccount() {
        Account first = new Account(5000, "Verified");
        Account second = new Account(5000, "Verified");
        Account target = new Account(0, "Verified");

        controller.handleTransfer(first, target, 600);

        assertEquals("Transfer successful", controller.handleTransfer(second, target, 600));
    }
}
