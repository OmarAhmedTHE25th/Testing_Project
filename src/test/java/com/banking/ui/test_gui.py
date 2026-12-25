import os
from pathlib import Path
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select

BASE_DIR = Path(__file__).resolve().parents[5] / "ui"

def file_url(name):
    return (BASE_DIR / name).as_uri()

def run_tests():
    driver = webdriver.Chrome()
    try:
        # 1. Login Page Tests
        driver.get(file_url("login.html"))
        driver.find_element(By.ID, "loginBtn").click()
        assert "Client ID cannot be blank." in driver.find_element(By.ID, "errorMsg").text

        driver.find_element(By.ID, "clientId").send_keys("12345")
        driver.find_element(By.ID, "loginBtn").click()
        assert "Invalid format. Expected format: ACC-XXXX." in driver.find_element(By.ID, "errorMsg").text

        driver.find_element(By.ID, "clientId").clear()
        driver.find_element(By.ID, "clientId").send_keys("ACC-1001")
        driver.find_element(By.ID, "password").send_keys("12")
        driver.find_element(By.ID, "loginBtn").click()
        assert "Password must be at least 4 characters long." in driver.find_element(By.ID, "errorMsg").text

        driver.find_element(By.ID, "password").clear()
        driver.find_element(By.ID, "password").send_keys("1234")
        Select(driver.find_element(By.ID, "role")).select_by_value("Client")
        driver.find_element(By.ID, "loginBtn").click()
        assert "dashboard.html" in driver.current_url
        print("[PASS] Login page validation & routing")

        # 2. Dashboard Page Tests
        driver.get(file_url("dashboard.html"))
        driver.find_element(By.ID, "amount").send_keys("200")
        driver.find_element(By.ID, "depositBtn").click()
        assert driver.find_element(By.ID, "balance").text == "1200.00"

        Select(driver.find_element(By.ID, "stateSelector")).select_by_value("Suspended")
        assert not driver.find_element(By.ID, "withdrawBtn").is_enabled()
        assert not driver.find_element(By.ID, "transferBtn").is_enabled()

        Select(driver.find_element(By.ID, "stateSelector")).select_by_value("Closed")
        assert not driver.find_element(By.ID, "depositBtn").is_enabled()
        print("[PASS] Dashboard transactions & state-dependent buttons")

        # 3. Admin Page Tests
        driver.get(file_url("admin.html"))
        driver.find_element(By.XPATH, "//button[text()='Verify']").click()
        assert driver.find_element(By.ID, "status-1001").text == "Verified"

        driver.find_element(By.XPATH, "//button[text()='Close']").click()
        assert driver.find_element(By.ID, "status-1001").text == "Closed"

        driver.find_element(By.XPATH, "//button[text()='Appeal']").click()
        assert "BLOCKED" in driver.find_element(By.ID, "auditLog").text
        print("[PASS] Admin state transitions & illegal transition block")

    finally:
        driver.quit()

if __name__ == "__main__":
    run_tests()
