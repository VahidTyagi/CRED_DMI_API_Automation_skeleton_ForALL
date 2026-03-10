package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 4 — KYC Data Update API
 * CRED pushes its KYC decision (Approved/Rejected) + selfie URL to DMI.
 */
public class Step04_KYCDataUpdateTest extends BaseTest {

    @Test(priority = 1,
          description = "TC401 - KYC data update with CRED Approved decision and selfie URL")
    public void tc401_kycDataUpdateApproved() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("LeadId",                  leadId);
        bodyContent.put("contactid",               contactId);
        bodyContent.put("LeadSource",              APIConstants.LEAD_SOURCE);
        bodyContent.put("type",                    "update");
        bodyContent.put("partnerkycdecision",      APIConstants.STATUS_APPROVED);
        bodyContent.put("partnerborrowerimageurl", "https://s3.cred.in/kyc/selfie_12345.jpg");
        bodyContent.put("partnerreasonforrejection", "");
        body.put("body", bodyContent);

        logRequest("KYC Data Update - Approved", body);
        Response response = APIUtils.post(APIConstants.KYC_DATA_UPDATE, body);
        logResponse("KYC Data Update - Approved", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        extentTest.pass("KYC approved decision successfully pushed to DMI");
    }

    @Test(priority = 2,
          description = "TC402 - KYC data update with Rejected decision and rejection reason")
    public void tc402_kycDataUpdateRejected() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("LeadId",                  leadId);
        bodyContent.put("contactid",               contactId);
        bodyContent.put("LeadSource",              APIConstants.LEAD_SOURCE);
        bodyContent.put("type",                    "update");
        bodyContent.put("partnerkycdecision",      APIConstants.STATUS_REJECTED);
        bodyContent.put("partnerborrowerimageurl", "https://s3.cred.in/kyc/selfie_rejected.jpg");
        bodyContent.put("partnerreasonforrejection", "Hyperverge liveness check failed");
        body.put("body", bodyContent);

        logRequest("KYC Data Update - Rejected", body);
        Response response = APIUtils.post(APIConstants.KYC_DATA_UPDATE, body);
        logResponse("KYC Data Update - Rejected", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        extentTest.pass("KYC rejection + reason correctly sent to DMI");
    }

    @Test(priority = 3,
          description = "TC403 - KYC update fails when selfie URL is missing")
    public void tc403_kycDataUpdateMissingSelfieUrl() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = new HashMap<>();
        bodyContent.put("LeadId",             leadId);
        bodyContent.put("contactid",          contactId);
        bodyContent.put("LeadSource",         APIConstants.LEAD_SOURCE);
        bodyContent.put("type",               "update");
        bodyContent.put("partnerkycdecision", APIConstants.STATUS_APPROVED);
        // partnerborrowerimageurl intentionally omitted
        body.put("body", bodyContent);

        logRequest("KYC Update - Missing Selfie URL", body);
        Response response = APIUtils.post(APIConstants.KYC_DATA_UPDATE, body);
        logResponse("KYC Update - Missing Selfie URL", response);

        assert response.getStatusCode() != APIConstants.HTTP_OK
                || !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statuscode"))
                : "KYC update must fail without selfie URL";
        extentTest.pass("Correctly rejected KYC update missing selfie URL");
    }
}
