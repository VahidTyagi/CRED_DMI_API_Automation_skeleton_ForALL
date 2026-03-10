# CRED–DMI API Automation Framework

RestAssured + TestNG + Java 11 | Maven project for Eclipse

---

## Project Structure

```
CRED_DMI_API_Automation/
├── pom.xml
├── src/
│   ├── main/java/com/cred/dmi/api/
│   │   ├── config/       ConfigManager.java
│   │   ├── constants/    APIConstants.java
│   │   └── utils/        APIUtils.java | TestDataUtil.java | ExtentReportManager.java
│   ├── test/java/com/cred/dmi/api/
│   │   ├── base/         BaseTest.java
│   │   ├── tests/        Step01 → Step18 test classes
│   │   └── callbacks/    CallbackValidationTest.java
│   └── test/resources/
│       ├── config.properties
│       ├── testng.xml
│       └── testdata/     JSON request payloads
```

---

## API Steps Covered

| Step | API | Test Class |
|------|-----|------------|
| 1 | Application Creation | Step01_ApplicationCreationTest |
| 2 | Dedupe Callback | CallbackValidationTest |
| 3 | KYC URL Generation | Step03_KYCUrlGenerationTest |
| 4 | KYC Data Update | Step04_KYCDataUpdateTest |
| 5 | KYC Callback | CallbackValidationTest |
| 6 | RFD API | Step06_RFDTest |
| 7 | Decision Callback | CallbackValidationTest |
| 8 | Bank Validation | Step08_BankValidationTest |
| 9 | NACH API | Step09_NACHTest |
| 10 | NACH Callback | CallbackValidationTest |
| 11 | RFC API | Step11_RFCTest |
| 12 | Opportunity Callback | CallbackValidationTest |
| 13 | KFS URL Generation | Step13To16_KFSAndOTPTest |
| 14 | OTP Generation | Step13To16_KFSAndOTPTest |
| 15 | OTP Authentication | Step13To16_KFSAndOTPTest |
| 16 | KFS Signing | Step13To16_KFSAndOTPTest |
| 17 | Disbursal Callback | CallbackValidationTest |
| 18 | APR API | Step18_APRTest |

---

## Setup in Eclipse

1. **Import project**: File → Import → Maven → Existing Maven Projects → select root folder
2. **Update Maven**: Right-click project → Maven → Update Project (Alt+F5)
3. **Configure environment**: Edit `src/test/resources/config.properties`
   - Set `env=staging` (or `uat`)
   - Add your `auth.token=Bearer <token>` provided by DMI
4. **Install Lombok plugin**: Help → Eclipse Marketplace → search "Lombok" → install

---

## Running Tests

### From Eclipse
- Right-click `testng.xml` → Run As → TestNG Suite
- Right-click any test class → Run As → TestNG Test

### From Maven (command line)
```bash
# Full suite
mvn clean test

# Specific test class
mvn clean test -Dtest=Step01_ApplicationCreationTest

# Smoke tests only
mvn clean test -Dgroups=smoke

# Override environment
mvn clean test -Denv=uat
```

---

## Reports

After test run, reports are generated at:
- **Extent HTML Report**: `test-output/ExtentReport.html`
- **Allure Results**: `target/allure-results/`
- **Log file**: `logs/cred_dmi_api_tests.log`

To view Allure report:
```bash
mvn allure:serve
```

---

## Key Design Decisions

- **Shared state** (`leadId`, `applicationId`, `opportunityId`) is stored in `BaseTest`
  and flows across test steps — simulating the real loan journey.
- **Callbacks** (Steps 2, 5, 7, 10, 12, 17) are validated structurally in
  `CallbackValidationTest` since they are DMI→CRED pushes, not outbound calls.
- **Retry logic** built into `APIUtils.post()` — retries up to `retry.count` times on 5xx.
- **Config-driven** — switch between staging/UAT/prod by changing one property.

---

## Dependencies

| Library | Purpose |
|---------|---------|
| RestAssured 5.4.0 | HTTP client + assertions |
| TestNG 7.9.0 | Test runner + grouping |
| Jackson 2.16.1 | JSON serialization |
| ExtentReports 5.1.1 | HTML reports |
| Allure TestNG 2.25.0 | Rich test reports |
| Log4j2 2.22.1 | Logging |
| Lombok 1.18.30 | Boilerplate reduction |
