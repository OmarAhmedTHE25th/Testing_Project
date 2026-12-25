package com.banking.blackbox;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Section A: validation rules and state behaviour of the three GUI pages.
 * Runs in headless Chrome with Selenium. Expected results come from the project
 * documents, not from the page scripts. A failing test means the page does not
 * match the documents (see SectionA_BlackBox_Report.md).
 */
@DisplayName("Section A: Black-box tests for the GUI pages")
class GuiBlackBoxTest {

    private static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    private static WebDriver driver;

    @BeforeAll
    static void openBrowser() {
        driver = new ChromeDriver(new ChromeOptions().addArguments("--headless=new"));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
    }

    @AfterAll
    static void closeBrowser() {
        if (driver != null) driver.quit();
    }

    private static void load(String page) {
        driver.get(Path.of("ui", page).toUri().toString());
    }

    /** Opens a page with nothing left over from the previous test. */
    private static void openFresh(String page) {
        load(page);
        js("localStorage.clear(); sessionStorage.clear();");
        driver.navigate().refresh();
    }

    private static Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    private static WebElement byId(String id) {
        return driver.findElement(By.id(id));
    }

    // ------------------------------------------------------------ login.html

    /** Submits the form and returns the page we were sent to, or the error shown. */
    private static String login(String clientId, String password, String role) {
        openFresh("login.html");
        byId("clientId").sendKeys(clientId);
        byId("password").sendKeys(password);
        new Select(byId("role")).selectByValue(role);
        byId("loginBtn").click();
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(2), Duration.ofMillis(50)).until(d -> {
                String page = d.getCurrentUrl().replaceAll("[?#].*", "").replaceAll(".*/", "");
                if (!page.equals("login.html")) return page;
                Object error = js("const e = document.getElementById('errorMsg'); return e ? e.innerText.trim() : '';");
                return "".equals(error) ? null : (String) error;
            });
        } catch (TimeoutException e) {
            return "(nothing shown)";
        }
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
            // id, scenario, client id, password, role, expected page or error
            "BB-LG-01, Valid client login,           ACC-1001,  1234,      Client,        dashboard.html",
            "BB-LG-02, Valid administrator login,    ACC-1001,  Abc123,    Administrator, admin.html",
            "BB-LG-03, Lowest ID ACC-0000,           ACC-0000,  1234,      Client,        dashboard.html",
            "BB-LG-04, Highest ID ACC-9999,          ACC-9999,  1234,      Client,        dashboard.html",
            "BB-LG-05, Blank ID,                     '',        1234,      Client,        Client ID cannot be blank.",
            "BB-LG-06, ID with 3 digits,             ACC-100,   1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "BB-LG-07, ID with 5 digits,             ACC-10011, 1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "BB-LG-08, Wrong prefix,                 ABC-1001,  1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "BB-LG-09, Lowercase prefix,             acc-1001,  1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "BB-LG-10, Missing dash,                 ACC1001,   1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "BB-LG-11, Letter among the digits,      ACC-10A1,  1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "BB-LG-12, Password 0 chars,             ACC-1001,  '',        Client,        Password must be at least 4 characters long.",
            "BB-LG-13, Password 3 chars,             ACC-1001,  123,       Client,        Password must be at least 4 characters long.",
            "BB-LG-14, Password 5 chars,             ACC-1001,  12345,     Client,        dashboard.html",
            "BB-LG-15, Password 7 chars,             ACC-1001,  Abcd123,   Client,        dashboard.html",
            "BB-LG-16, Password 8 chars,             ACC-1001,  Abcd1234,  Client,        dashboard.html",
            "BB-LG-17, Password 9 chars,             ACC-1001,  Abcd12345, Client,        Password cannot exceed 8 characters.",
            "BB-LG-18, Password with special char,   ACC-1001,  12@34,     Client,        Password must contain alphanumeric characters only.",
            "BB-LG-19, Password with a space,        ACC-1001,  12 34,     Client,        Password must contain alphanumeric characters only.",
            "BB-LG-20, No role selected,             ACC-1001,  1234,      '',            Please select a user role.",
    })
    void loginPage(String id, String scenario, String clientId, String password, String role, String expected) {
        assertEquals(expected, login(clientId, password, role));
    }

    // -------------------------------------------------------- dashboard.html

    private static void transact(String button, String amount) {
        byId("amount").clear();
        byId("amount").sendKeys(amount);
        byId(button + "Btn").click();
    }

    private static String balance() {
        return byId("balance").getText().replace(",", "");
    }

    /** What the user sees after a transaction: accepted, rejected or no message. */
    private static String outcome() {
        String text = byId("notification").getText().trim();
        if (text.isEmpty()) return "no message";
        return text.toLowerCase(Locale.ROOT).contains("success") ? "accepted" : "rejected";
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
            // id, scenario, steps (button:amount, only the last is checked), outcome, final balance
            "BB-DB-01, Deposit empty amount,              deposit:,                      rejected, 1000.00",
            "BB-DB-02, Deposit letters,                   deposit:abc,                   rejected, 1000.00",
            "BB-DB-03, Deposit negative,                  deposit:-50,                   rejected, 1000.00",
            "BB-DB-04, Deposit zero,                      deposit:0,                     rejected, 1000.00",
            "BB-DB-05, Deposit just below zero,           deposit:-0.01,                 rejected, 1000.00",
            "BB-DB-06, Deposit digits then letters,       deposit:10abc,                 rejected, 1000.00",
            "BB-DB-07, Withdraw empty amount,             withdraw:,                     rejected, 1000.00",
            "BB-DB-08, Withdraw letters,                  withdraw:abc,                  rejected, 1000.00",
            "BB-DB-09, Withdraw negative,                 withdraw:-50,                  rejected, 1000.00",
            "BB-DB-10, Withdraw zero,                     withdraw:0,                    rejected, 1000.00",
            "BB-DB-11, Withdraw just below zero,          withdraw:-0.01,                rejected, 1000.00",
            "BB-DB-12, Withdraw digits then letters,      withdraw:10abc,                rejected, 1000.00",
            "BB-DB-13, Transfer empty amount,             transfer:,                     rejected, 1000.00",
            "BB-DB-14, Transfer letters,                  transfer:abc,                  rejected, 1000.00",
            "BB-DB-15, Transfer negative,                 transfer:-50,                  rejected, 1000.00",
            "BB-DB-16, Transfer zero,                     transfer:0,                    rejected, 1000.00",
            "BB-DB-17, Transfer just below zero,          transfer:-0.01,                rejected, 1000.00",
            "BB-DB-18, Transfer digits then letters,      transfer:10abc,                rejected, 1000.00",
            "BB-DB-19, Deposit 0.01,                      deposit:0.01,                  accepted, 1000.01",
            "BB-DB-20, Deposit 200,                       deposit:200,                   accepted, 1200.00",
            "BB-DB-21, Withdraw 0.01,                     withdraw:0.01,                 accepted, 999.99",
            "BB-DB-22, Withdraw exactly the balance,      withdraw:1000,                 accepted, 0.00",
            "BB-DB-23, Withdraw balance + 0.01,           withdraw:1000.01,              rejected, 1000.00",
            "BB-DB-24, Transfer 0.01,                     transfer:0.01,                 accepted, 999.99",
            "BB-DB-25, Transfer 999.99 (below limit),     deposit:1000 transfer:999.99,  accepted, 1000.01",
            "BB-DB-26, Transfer 1000 (at limit),          deposit:1000 transfer:1000,    accepted, 1000.00",
            "BB-DB-27, Transfer 1000.01 (above limit),    deposit:1000 transfer:1000.01, rejected, 2000.00",
            "BB-DB-28, Transfer more than the balance,    withdraw:500 transfer:500.01,  rejected, 500.00",
            "BB-DB-29, Transfer 600 + 400 in one day,     deposit:1000 transfer:600 transfer:400,    accepted, 1000.00",
            "BB-DB-30, Transfer 600 + 400.01 in one day,  deposit:1000 transfer:600 transfer:400.01, rejected, 1400.00",
    })
    void dashboardAmounts(String id, String scenario, String steps, String expected, String finalBalance) {
        openFresh("dashboard.html");
        for (String step : steps.split(" ")) {
            String[] parts = step.split(":", 2);
            transact(parts[0], parts[1]);
        }
        assertEquals(expected + ", balance " + finalBalance, outcome() + ", balance " + balance());
        // The documents give an exact message for transfers over the balance or the limit
        if (steps.contains(" transfer:") && expected.equals("rejected")) {
            assertEquals(TRANSFER_FAILED, byId("notification").getText().trim());
        }
    }

    @Test
    @DisplayName("BB-DB-31: Target Account Number input exists")
    void targetAccountInput() {
        openFresh("dashboard.html");
        int inputs = driver.findElements(By.tagName("input")).size();
        assertTrue(inputs > 1, "expected an amount input and a target account input, but found " + inputs + " input");
    }

    /** Names the label's colour (its background if it has one, otherwise its text). */
    private static String colourOf(WebElement label) {
        for (String property : new String[]{"background-color", "color"}) {
            Color css = Color.fromString(label.getCssValue(property));
            java.awt.Color c = css.getColor();
            boolean transparent = css.asRgba().endsWith(", 0)");
            boolean grey = c.getRed() == c.getGreen() && c.getGreen() == c.getBlue();
            if (transparent || grey) continue;
            if (c.getGreen() > c.getRed()) return "Green";
            return c.getGreen() > 90 ? "Orange" : "Red";
        }
        return "no colour";
    }

    private static void openInState(String state) {
        openFresh("dashboard.html");
        new Select(byId("stateSelector")).selectByValue(state);
    }

    @ParameterizedTest(name = "{0}: {1} status label is {2}")
    @CsvSource({"BB-DB-32, Verified, Green", "BB-DB-33, Suspended, Orange", "BB-DB-34, Closed, Red"})
    void statusLabel(String id, String state, String colour) {
        openInState(state);
        assertEquals(state + " " + colour, byId("statusLabel").getText() + " " + colourOf(byId("statusLabel")));
    }

    // Deposit while Suspended is left out: the documents are not clear about it.
    @ParameterizedTest(name = "{0}: {1} account - {2} enabled = {3}")
    @CsvSource({
            "BB-DB-35, Verified,  deposit withdraw transfer, true",
            "BB-DB-36, Suspended, withdraw transfer,         false",
            "BB-DB-37, Closed,    deposit withdraw transfer, false",
    })
    void buttonsFollowState(String id, String state, String buttons, boolean enabled) {
        openInState(state);
        for (String button : buttons.split(" ")) {
            assertEquals(enabled, byId(button + "Btn").isEnabled(), button);
        }
    }

    @ParameterizedTest(name = "{0}: {1} account - {2} is refused even if the button is re-enabled")
    @CsvSource({
            "BB-DB-38, Suspended, withdraw",
            "BB-DB-39, Suspended, transfer",
            "BB-DB-40, Closed,    deposit",
            "BB-DB-41, Closed,    withdraw",
            "BB-DB-42, Closed,    transfer",
    })
    void lockedActionIsRefused(String id, String state, String button) {
        openInState(state);
        js("arguments[0].disabled = false;", byId(button + "Btn"));
        transact(button, "100");
        assertEquals("balance 1000.00", "balance " + balance());
    }

    // ------------------------------------------------------------ admin.html

    private static void press(String action) {
        driver.findElement(By.xpath("//button[normalize-space()='" + action + "']")).click();
    }

    /** Takes the new (Unverified) account to the given state with legal clicks. */
    private static void openAdminInState(String state) {
        openFresh("admin.html");
        if (!state.equals("Unverified")) press("Verify");
        if (state.equals("Suspended")) press("Suspend");
        if (state.equals("Closed")) press("Close");
        assertEquals(state, byId("status-1001").getText(), "starting state");
    }

    @ParameterizedTest(name = "{0}: {1} + {2} -> {3}")
    @CsvSource({
            // id, current state, button, expected state (the same state = blocked)
            "BB-AD-01, Unverified, Verify,  Verified",
            "BB-AD-02, Unverified, Suspend, Unverified",
            "BB-AD-03, Unverified, Appeal,  Unverified",
            "BB-AD-04, Unverified, Close,   Unverified",
            "BB-AD-05, Verified,   Verify,  Verified",
            "BB-AD-06, Verified,   Suspend, Suspended",
            "BB-AD-07, Verified,   Appeal,  Verified",
            "BB-AD-08, Verified,   Close,   Closed",
            "BB-AD-09, Suspended,  Verify,  Suspended",
            "BB-AD-10, Suspended,  Suspend, Suspended",
            "BB-AD-11, Suspended,  Appeal,  Verified",
            "BB-AD-12, Suspended,  Close,   Closed",
            "BB-AD-13, Closed,     Verify,  Closed",
            "BB-AD-14, Closed,     Suspend, Closed",
            "BB-AD-15, Closed,     Appeal,  Closed",
            "BB-AD-16, Closed,     Close,   Closed",
    })
    void adminTransitions(String id, String state, String action, String expected) {
        openAdminInState(state);
        String logBefore = byId("auditLog").getText();
        press(action);
        assertEquals(expected, byId("status-1001").getText());
        if (!expected.equals(state)) {
            assertNotEquals(logBefore, byId("auditLog").getText(), "the change must be written to the audit log");
        }
    }

    @ParameterizedTest(name = "{0}: {1} account in admin page locks the client dashboard")
    @CsvSource({"BB-AD-17, Suspended", "BB-AD-18, Closed"})
    void adminActionLocksDashboard(String id, String state) {
        openAdminInState(state);
        load("dashboard.html");
        assertEquals(state + ", withdraw enabled = false, transfer enabled = false",
                byId("statusLabel").getText()
                        + ", withdraw enabled = " + byId("withdrawBtn").isEnabled()
                        + ", transfer enabled = " + byId("transferBtn").isEnabled());
    }
}
