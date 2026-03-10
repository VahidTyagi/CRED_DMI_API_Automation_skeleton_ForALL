package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import com.cred.dmi.api.utils.TestDataUtil;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 1 — Application Creation API
 * Creates a lead + contact in DMI system for a new customer.
 */
public class Step01_ApplicationCreationTest extends BaseTest {

    @Test(priority = 1,
          description = "TC001 - Successful lead creation with all mandatory fields")
    public void tc001_createApplicationSuccess() {
        String appId = TestDataUtil.generateApplicationId();
        applicationId = appId;

        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("applicationid",          appId);
        bodyContent.put("businesstype",           APIConstants.BUSINESS_TYPE);
        bodyContent.put("dob",                    "1995-06-15");
        bodyContent.put("email",                  "testuser@credtest.in");
        bodyContent.put("salutation",             "Mr");
        bodyContent.put("firstname",              "Rajesh");
        bodyContent.put("lastname",               "Kumar");
        bodyContent.put("leadsource",             APIConstants.LEAD_SOURCE);
        bodyContent.put("loantype",               APIConstants.LOAN_TYPE);
        bodyContent.put("mobilephone",            TestDataUtil.generateMobile());
        bodyContent.put("pan",                    "BKZPK9514L");
        bodyContent.put("applicanttype",          APIConstants.APPLICANT_TYPE);
        bodyContent.put("borrowertype",           APIConstants.BORROWER_TYPE);
        bodyContent.put("programtype",            APIConstants.PROGRAM_TYPE);
        bodyContent.put("loanPurpose",            APIConstants.LOAN_PURPOSE_DEFAULT);
        bodyContent.put("offerrank",              "1");
        bodyContent.put("producttype",            APIConstants.BUSINESS_TYPE);
        bodyContent.put("ApplicationCreationDate", TestDataUtil.currentTimestamp());
        body.put("body", bodyContent);

        logRequest("Application Creation", body);
        Response response = APIUtils.post(APIConstants.APPLICATION_CREATION, body);
        logResponse("Application Creation", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statusCode", APIConstants.STATUS_SUCCESS);
        assertFieldNotNull(response, "body.leadid");
        assertFieldNotNull(response, "body.applicationid");

        // Store leadId for downstream tests
        leadId = response.jsonPath().getString("body.leadid");
        log.info("Lead created successfully. leadId={}, applicationId={}", leadId, applicationId);
    }

    @Test(priority = 2,
          description = "TC002 - Application creation fails with missing PAN")
    public void tc002_createApplicationMissingPan() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("applicationid", TestDataUtil.generateApplicationId());
        bodyContent.put("businesstype",  APIConstants.BUSINESS_TYPE);
        bodyContent.put("firstname",     "Test");
        bodyContent.put("lastname",      "User");
        bodyContent.put("leadsource",    APIConstants.LEAD_SOURCE);
        bodyContent.put("mobilephone",   TestDataUtil.generateMobile());
        // PAN intentionally omitted
        body.put("body", bodyContent);

        logRequest("Application Creation - Missing PAN", body);
        Response response = APIUtils.post(APIConstants.APPLICATION_CREATION, body);
        logResponse("Application Creation - Missing PAN", response);

        int statusCode = response.getStatusCode();
        // Expect 400 Bad Request or a non-success DMI status
        assert statusCode == APIConstants.HTTP_BAD_REQUEST
                || !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statusCode"))
                : "Expected failure for missing PAN, got HTTP " + statusCode;

        extentTest.pass("Correctly rejected when PAN is missing");
    }

    @Test(priority = 3,
          description = "TC003 - Application creation with invalid PAN format")
    public void tc003_createApplicationInvalidPan() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("applicationid", TestDataUtil.generateApplicationId());
        bodyContent.put("businesstype",  APIConstants.BUSINESS_TYPE);
        bodyContent.put("firstname",     "Test");
        bodyContent.put("lastname",      "User");
        bodyContent.put("leadsource",    APIConstants.LEAD_SOURCE);
        bodyContent.put("mobilephone",   TestDataUtil.generateMobile());
        bodyContent.put("pan",           "INVALID123");   // bad PAN
        bodyContent.put("dob",           "1990-01-01");
        body.put("body", bodyContent);

        logRequest("Application Creation - Invalid PAN", body);
        Response response = APIUtils.post(APIConstants.APPLICATION_CREATION, body);
        logResponse("Application Creation - Invalid PAN", response);

        assert response.getStatusCode() != APIConstants.HTTP_OK
                || !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statusCode"))
                : "Invalid PAN should not return success";

        extentTest.pass("Correctly rejected invalid PAN format");
    }

    @Test(priority = 4,
          description = "TC004 - Duplicate application creation (same PAN) triggers dedupe")
    public void tc004_duplicateApplicationDedupe() {
        // Send same PAN twice — second should trigger dedupe rejection callback
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("applicationid", TestDataUtil.generateApplicationId());
        bodyContent.put("businesstype",  APIConstants.BUSINESS_TYPE);
        bodyContent.put("pan",           "BKZPK9514L");   // same PAN as TC001
        bodyContent.put("firstname",     "Rajesh");
        bodyContent.put("lastname",      "Kumar");
        bodyContent.put("leadsource",    APIConstants.LEAD_SOURCE);
        bodyContent.put("mobilephone",   TestDataUtil.generateMobile());
        bodyContent.put("dob",           "1995-06-15");
        bodyContent.put("loanPurpose",   APIConstants.LOAN_PURPOSE_DEFAULT);
        bodyContent.put("ApplicationCreationDate", TestDataUtil.currentTimestamp());
        body.put("body", bodyContent);

        logRequest("Duplicate Application", body);
        Response response = APIUtils.post(APIConstants.APPLICATION_CREATION, body);
        logResponse("Duplicate Application", response);

        // API may accept but dedupe callback will mark as Rejected
        // Here we just verify the API response is received without server error
        assert response.getStatusCode() < 500 : "Server error on duplicate application";
        extentTest.pass("Duplicate application handled without server error — dedupe callback expected");
    }

    @Test(priority = 5,
          description = "TC005 - Lead creation with offer rank parameter passed by CRED")
    public void tc005_createApplicationWithOfferRank() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("applicationid", TestDataUtil.generateApplicationId());
        bodyContent.put("businesstype",  APIConstants.BUSINESS_TYPE);
        bodyContent.put("pan",           "ABCDE1234F");
        bodyContent.put("firstname",     "Priya");
        bodyContent.put("lastname",      "Sharma");
        bodyContent.put("leadsource",    APIConstants.LEAD_SOURCE);
        bodyContent.put("mobilephone",   TestDataUtil.generateMobile());
        bodyContent.put("dob",           "1992-03-20");
        bodyContent.put("offerrank",     "2");
        bodyContent.put("loanPurpose",   APIConstants.LOAN_PURPOSE_DEFAULT);
        bodyContent.put("ApplicationCreationDate", TestDataUtil.currentTimestamp());
        body.put("body", bodyContent);

        logRequest("Application with OfferRank", body);
        Response response = APIUtils.post(APIConstants.APPLICATION_CREATION, body);
        logResponse("Application with OfferRank", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        extentTest.pass("OfferRank parameter accepted correctly");
    }
}
