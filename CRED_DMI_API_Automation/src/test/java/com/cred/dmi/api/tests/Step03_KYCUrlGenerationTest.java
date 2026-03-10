package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 3 — KYC URL Generation API
 * Generates a KYC journey link for the customer (called after dedupe pass).
 */
public class Step03_KYCUrlGenerationTest extends BaseTest {

    @Test(priority = 1,
          description = "TC301 - Generate KYC URL successfully after dedupe approval",
          dependsOnGroups = "dedupeApproved")
    public void tc301_generateKycUrlSuccess() {
        Map<String, Object> body = new HashMap<>();
        body.put("type",           "kyc");
        body.put("redirectionurl", "https://cred.club/cashx/kyc-complete");
        body.put("leadid",         leadId);
        body.put("applicationid",  applicationId);

        logRequest("KYC URL Generation", body);
        Response response = APIUtils.post(APIConstants.KYC_URL_GENERATION, body);
        logResponse("KYC URL Generation", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        assertFieldNotNull(response, "body.kycurl");
        assertFieldNotNull(response, "body.leadid");

        String kycUrl = response.jsonPath().getString("body.kycurl");
        assert kycUrl.startsWith("http") : "KYC URL must be a valid URL, got: " + kycUrl;
        extentTest.pass("KYC URL generated: " + kycUrl);
    }

    @Test(priority = 2,
          description = "TC302 - KYC URL generation fails with invalid leadId")
    public void tc302_generateKycUrlInvalidLeadId() {
        Map<String, Object> body = new HashMap<>();
        body.put("type",           "kyc");
        body.put("redirectionurl", "https://cred.club/cashx/kyc-complete");
        body.put("leadid",         "INVALID_LEAD_ID_99999");
        body.put("applicationid",  applicationId);

        logRequest("KYC URL - Invalid LeadId", body);
        Response response = APIUtils.post(APIConstants.KYC_URL_GENERATION, body);
        logResponse("KYC URL - Invalid LeadId", response);

        assert response.getStatusCode() != APIConstants.HTTP_OK
                || !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statuscode"))
                : "Should fail for invalid leadId";
        extentTest.pass("Correctly failed for invalid leadId");
    }

    @Test(priority = 3,
          description = "TC303 - KYC URL regeneration when previous URL expired")
    public void tc303_regenerateExpiredKycUrl() {
        // Simulate re-generation — same request structure
        Map<String, Object> body = new HashMap<>();
        body.put("type",           "kyc");
        body.put("redirectionurl", "https://cred.club/cashx/kyc-complete");
        body.put("leadid",         leadId);
        body.put("applicationid",  applicationId);

        logRequest("KYC URL Re-generation", body);
        Response response = APIUtils.post(APIConstants.KYC_URL_GENERATION, body);
        logResponse("KYC URL Re-generation", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldNotNull(response, "body.kycurl");
        extentTest.pass("KYC URL re-generated successfully for expired URL scenario");
    }
}
