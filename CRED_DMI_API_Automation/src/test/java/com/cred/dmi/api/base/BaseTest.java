package com.cred.dmi.api.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.cred.dmi.api.config.ConfigManager;
import com.cred.dmi.api.utils.ExtentReportManager;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest — all test classes extend this.
 * Handles RestAssured base URI, report setup, and shared state
 * (leadId, applicationId, opportunityId) across the test chain.
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected static final ConfigManager config = ConfigManager.getInstance();

    // Shared state — populated as the loan journey progresses
    protected static String leadId;
    protected static String applicationId;
    protected static String opportunityId;
    protected static String contactId;
    protected static String otpRequestId;

    protected ExtentTest extentTest;

    // ── Suite Lifecycle ────────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ExtentReportManager.setup();
        log.info("=== CRED DMI API Automation Suite Started ===");
        log.info("Environment : {}", config.get("env").toUpperCase());
        log.info("Base URL    : {}", config.getBaseUrl());
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentReportManager.flush();
        log.info("=== Suite Completed — Report flushed ===");
    }

    // ── Test Lifecycle ─────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod(java.lang.reflect.Method method) {
        String testName = method.getName();
        String desc = method.isAnnotationPresent(Test.class)
                ? method.getAnnotation(Test.class).description()
                : "";
        extentTest = ExtentReportManager.createTest(testName, desc);
        log.info("▶ Test started: {}", testName);
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (result.getStatus() == ITestResult.SUCCESS) {
            test.log(Status.PASS, "Test PASSED");
        } else if (result.getStatus() == ITestResult.FAILURE) {
            test.log(Status.FAIL, "Test FAILED: " + result.getThrowable());
        } else {
            test.log(Status.SKIP, "Test SKIPPED");
        }
        log.info("◼ Test ended: {} — {}", result.getName(),
                result.getStatus() == ITestResult.SUCCESS ? "PASS" : "FAIL/SKIP");
    }

    // ── Assertion Helpers ──────────────────────────────────────────

    protected void assertStatusCode(Response response, int expected) {
        int actual = response.getStatusCode();
        if (actual != expected) {
            String msg = String.format("Expected HTTP %d but got %d. Body: %s",
                    expected, actual, response.getBody().asString());
            extentTest.fail(msg);
            throw new AssertionError(msg);
        }
        extentTest.pass("HTTP status code: " + actual);
    }

    protected void assertFieldNotNull(Response response, String jsonPath) {
        String value = response.jsonPath().getString(jsonPath);
        if (value == null || value.isEmpty()) {
            String msg = "Expected field [" + jsonPath + "] to be present but was null/empty";
            extentTest.fail(msg);
            throw new AssertionError(msg);
        }
        extentTest.pass("Field [" + jsonPath + "] = " + value);
    }

    protected void assertFieldEquals(Response response, String jsonPath, String expected) {
        String actual = response.jsonPath().getString(jsonPath);
        if (!expected.equals(actual)) {
            String msg = String.format("Field [%s]: expected '%s' but was '%s'", jsonPath, expected, actual);
            extentTest.fail(msg);
            throw new AssertionError(msg);
        }
        extentTest.pass("Field [" + jsonPath + "] matches: " + actual);
    }

    protected void logRequest(String apiName, Object body) {
        log.info("[{}] Request body: {}", apiName, body);
        extentTest.info("[" + apiName + "] Request: " + body.toString());
    }

    protected void logResponse(String apiName, Response response) {
        log.info("[{}] Response ({} ms): {}", apiName,
                response.getTimeIn(java.util.concurrent.TimeUnit.MILLISECONDS),
                response.getBody().asString());
        extentTest.info("[" + apiName + "] Response (" +
                response.getTimeIn(java.util.concurrent.TimeUnit.MILLISECONDS) + "ms): " +
                response.getBody().asString());
    }
}
