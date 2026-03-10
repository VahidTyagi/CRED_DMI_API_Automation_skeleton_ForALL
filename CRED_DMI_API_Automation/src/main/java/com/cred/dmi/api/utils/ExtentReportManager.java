package com.cred.dmi.api.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.cred.dmi.api.config.ConfigManager;

/**
 * Manages ExtentReports lifecycle — call setup() once in @BeforeSuite
 * and flush() in @AfterSuite.
 */
public class ExtentReportManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    public static void setup() {
        String reportPath = ConfigManager.getInstance().get("report.output.path");
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle(ConfigManager.getInstance().get("report.title"));
        spark.config().setReportName(ConfigManager.getInstance().get("report.name"));
        spark.config().setEncoding("UTF-8");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Project", "CRED–DMI API Automation");
        extent.setSystemInfo("Framework", "RestAssured + TestNG");
        extent.setSystemInfo("Environment",
                ConfigManager.getInstance().get("env").toUpperCase());
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        testThread.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return testThread.get();
    }

    public static void flush() {
        if (extent != null) extent.flush();
    }
}
