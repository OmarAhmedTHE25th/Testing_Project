package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("State-Based Testing: BankingSystemCodePackage transitions")
class BankingSystemStateTransitionTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account("ACC-1", 1000.00, "Unverified");
    }

    @Test
    @DisplayName("ST-01: Unverified + Verify transitions to Verified")
    void unverifiedVerify() {
        assertTransition("Unverified", "Verify", "Verified");
    }

    @Test
    @DisplayName("ST-02: Unverified + AdminReject transitions to Closed")
    void unverifiedAdminReject() {
        assertTransition("Unverified", "AdminReject", "Closed");
    }

    @Test
    @DisplayName("ST-03: Unverified + Violation is illegal")
    void unverifiedViolation() {
        assertTransition("Unverified", "Violation", "Unverified");
    }

    @Test
    @DisplayName("ST-04: Unverified + AdminClose is illegal")
    void unverifiedAdminClose() {
        assertTransition("Unverified", "AdminAction", "Unverified");
    }

    @Test
    @DisplayName("ST-05: Unverified + Appeal is illegal")
    void unverifiedAppeal() {
        assertTransition("Unverified", "Appeal", "Unverified");
    }

    @Test
    @DisplayName("ST-06: Verified + Verify is illegal")
    void verifiedVerify() {
        assertTransition("Verified", "Verify", "Verified");
    }

    @Test
    @DisplayName("ST-07: Verified + AdminReject is illegal")
    void verifiedAdminReject() {
        assertTransition("Verified", "AdminReject", "Verified");
    }

    @Test
    @DisplayName("ST-08: Verified + Violation transitions to Suspended")
    void verifiedViolation() {
        assertTransition("Verified", "Violation", "Suspended");
    }

    @Test
    @DisplayName("ST-09: Verified + AdminClose transitions to Closed")
    void verifiedAdminClose() {
        assertTransition("Verified", "AdminAction", "Closed");
    }

    @Test
    @DisplayName("ST-10: Verified + Appeal is illegal")
    void verifiedAppeal() {
        assertTransition("Verified", "Appeal", "Verified");
    }

    @Test
    @DisplayName("ST-11: Suspended + Verify is illegal")
    void suspendedVerify() {
        assertTransition("Suspended", "Verify", "Suspended");
    }

    @Test
    @DisplayName("ST-12: Suspended + AdminReject is illegal")
    void suspendedAdminReject() {
        assertTransition("Suspended", "AdminReject", "Suspended");
    }

    @Test
    @DisplayName("ST-13: Suspended + Violation is illegal")
    void suspendedViolation() {
        assertTransition("Suspended", "Violation", "Suspended");
    }

    @Test
    @DisplayName("ST-14: Suspended + AdminClose transitions to Closed")
    void suspendedAdminClose() {
        assertTransition("Suspended", "AdminAction", "Closed");
    }

    @Test
    @DisplayName("ST-15: Suspended + Appeal transitions to Verified")
    void suspendedAppeal() {
        assertTransition("Suspended", "Appeal", "Verified");
    }

    @Test
    @DisplayName("ST-16: Closed + Verify is illegal")
    void closedVerify() {
        assertTransition("Closed", "Verify", "Closed");
    }

    @Test
    @DisplayName("ST-17: Closed + AdminReject is illegal")
    void closedAdminReject() {
        assertTransition("Closed", "AdminReject", "Closed");
    }

    @Test
    @DisplayName("ST-18: Closed + Violation is illegal")
    void closedViolation() {
        assertTransition("Closed", "Violation", "Closed");
    }

    @Test
    @DisplayName("ST-19: Closed + AdminClose is illegal")
    void closedAdminClose() {
        assertTransition("Closed", "AdminAction", "Closed");
    }

    @Test
    @DisplayName("ST-20: Closed + Appeal is illegal")
    void closedAppeal() {
        assertTransition("Closed", "Appeal", "Closed");
    }

    @Test
    @DisplayName("ST-21: Lifecycle sequence Unverified -> Verified -> Suspended -> Verified -> Closed")
    void lifecycleSequence() {
        account.updateStatus("Verify");
        assertAccountState("Verified", 1000.00);

        account.updateStatus("Violation");
        assertAccountState("Suspended", 1000.00);

        account.updateStatus("Appeal");
        assertAccountState("Verified", 1000.00);

        account.updateStatus("AdminAction");
        assertAccountState("Closed", 1000.00);
    }

    private void assertTransition(String startStatus, String trigger, String expectedStatus) {
        account.setStatus(startStatus);
        account.updateStatus(trigger);
        assertAccountState(expectedStatus, 1000.00);
    }

    private void assertAccountState(String expectedStatus, double expectedBalance) {
        assertAll(
                () -> assertEquals(expectedStatus, account.getStatus()),
                () -> assertEquals(expectedBalance, account.getBalance()));
    }
}
