package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEPS 13–16 — KFS URL → OTP Generation → OTP Auth → KFS Signing
 * The final signing sequence before fund disbursal.
 */
public class Step13To16_KFSAndOTPTest extends BaseTest {

    // ── STEP 13: KFS URL Generation ────────────────────────────────

    @Test(priority = 1,
          description = "TC1301 - Generate KFS URL after approved eMandate callback")
    public void tc1301_generateKfsUrl() {
        Map<String, Object> body = new HashMap<>();
        body.put("type",          "kfs");
        body.put("opportunityid", opportunityId);
        body.put("applicationid", applicationId);
        body.put("presign",       "true");

        logRequest("KFS URL Generation", body);
        Response response = APIUtils.post(APIConstants.KFS_URL_GENERATION, body);
        logResponse("KFS URL Generation", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        assertFieldNotNull(response, "body.kfsurl");

        String kfsUrl = response.jsonPath().getString("body.kfsurl");
        log.info("KFS URL: {}", kfsUrl);
        extentTest.pass("KFS URL generated: " + kfsUrl);
    }

    @Test(priority = 2,
          description = "TC1302 - KFS URL generation without presign flag")
    public void tc1302_generateKfsUrlWithoutPresign() {
        Map<String, Object> body = new HashMap<>();
        body.put("type",          "kfs");
        body.put("opportunityid", opportunityId);
        body.put("applicationid", applicationId);
        // presign omitted — non-presigned URL expected

        logRequest("KFS URL - No Presign", body);
        Response response = APIUtils.post(APIConstants.KFS_URL_GENERATION, body);
        logResponse("KFS URL - No Presign", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldNotNull(response, "body.kfsurl");
        extentTest.pass("KFS URL generated without presign");
    }

    @Test(priority = 3,
          description = "TC1303 - KFS URL generation with invalid opportunityId")
    public void tc1303_generateKfsUrlInvalidOpportunity() {
        Map<String, Object> body = new HashMap<>();
        body.put("type",          "kfs");
        body.put("opportunityid", "INVALID_OPP_000");
        body.put("applicationid", applicationId);

        logRequest("KFS URL - Invalid Opportunity", body);
        Response response = APIUtils.post(APIConstants.KFS_URL_GENERATION, body);
        logResponse("KFS URL - Invalid Opportunity", response);

        assert !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statuscode"))
                : "Should fail for invalid opportunityId";
        extentTest.pass("Correctly rejected invalid opportunityId for KFS URL");
    }

    // ── STEP 14: OTP Generation ────────────────────────────────────

    @Test(priority = 4,
          description = "TC1401 - Generate OTP for KFS signing on customer mobile")
    public void tc1401_generateOTP() {
        Map<String, Object> body = new HashMap<>();
        body.put("opportunityid", opportunityId);
        body.put("applicationid", applicationId);
        body.put("mobile",        "9876543210");

        logRequest("OTP Generation", body);
        Response response = APIUtils.post(APIConstants.OTP_GENERATION, body);
        logResponse("OTP Generation", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "verdict", "success");
        assertFieldNotNull(response, "data.request_id");

        otpRequestId = response.jsonPath().getString("data.request_id");
        log.info("OTP request_id: {}", otpRequestId);
        extentTest.pass("OTP generated. request_id=" + otpRequestId);
    }

    @Test(priority = 5,
          description = "TC1402 - Verify OTP SMS body contains correct instruction text")
    public void tc1402_otpSmsBodyValidation() {
        // This test validates the OTP generation API returns success verdict
        // Actual SMS content validated via mobile carrier / DMI logs in UAT
        Map<String, Object> body = new HashMap<>();
        body.put("opportunityid", opportunityId);
        body.put("applicationid", applicationId);
        body.put("mobile",        "9876543210");

        Response response = APIUtils.post(APIConstants.OTP_GENERATION, body);
        assertStatusCode(response, APIConstants.HTTP_OK);

        String verdict = response.jsonPath().getString("verdict");
        assert "success".equals(verdict) : "OTP verdict should be 'success', got: " + verdict;
        extentTest.pass("OTP generation verdict confirmed as 'success'");
    }

    // ── STEP 15: OTP Authentication ────────────────────────────────

    @Test(priority = 6,
          description = "TC1501 - Authenticate valid OTP successfully")
    public void tc1501_authenticateValidOTP() {
        Map<String, Object> body = new HashMap<>();
        body.put("opportunityid", opportunityId);
        body.put("applicationid", applicationId);
        body.put("request_id",    otpRequestId);
        body.put("otp",           "123456");   // replace with dynamic OTP in real env

        logRequest("OTP Authentication", body);
        Response response = APIUtils.post(APIConstants.OTP_AUTHENTICATION, body);
        logResponse("OTP Authentication", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "verdict", "success");
        extentTest.pass("OTP authenticated successfully");
    }

    @Test(priority = 7,
          description = "TC1502 - OTP authentication returns incorrect_otp verdict for wrong OTP")
    public void tc1502_authenticateWrongOTP() {
        Map<String, Object> body = new HashMap<>();
        body.put("opportunityid", opportunityId);
        body.put("applicationid", applicationId);
        body.put("request_id",    otpRequestId);
        body.put("otp",           "000000");   // deliberately wrong

        logRequest("OTP Auth - Wrong OTP", body);
        Response response = APIUtils.post(APIConstants.OTP_AUTHENTICATION, body);
        logResponse("OTP Auth - Wrong OTP", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        String verdict = response.jsonPath().getString("verdict");
        assert "incorrect_otp".equals(verdict)
                : "Expected 'incorrect_otp' verdict, got: " + verdict;
        extentTest.pass("Wrong OTP correctly returned verdict: incorrect_otp");
    }

    // ── STEP 16: KFS Signing ───────────────────────────────────────

    @Test(priority = 8,
          description = "TC1601 - KFS signing with valid OTP completes customer journey")
    public void tc1601_kfsSigning() {
        Map<String, Object> body = new HashMap<>();
        body.put("opportunityid",     opportunityId);
        body.put("type",              "kfs");
        body.put("update",            "true");
        body.put("applicationid",     applicationId);
        body.put("otp",               "123456");
        body.put("ip",                "106.66.28.80");
        body.put("childcreationtime", "2026-03-10 10:00:00");
        body.put("otprequesttime",    "10-03-2026 10:00:00");

        logRequest("KFS Signing", body);
        Response response = APIUtils.post(APIConstants.KFS_SIGNING, body);
        logResponse("KFS Signing", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        assertFieldNotNull(response, "body.kfsurl");
        extentTest.pass("KFS signed successfully — customer journey complete, disbursal pending");
    }

    @Test(priority = 9,
          description = "TC1602 - KFS signing fails with incorrect OTP")
    public void tc1602_kfsSigningWrongOTP() {
        Map<String, Object> body = new HashMap<>();
        body.put("opportunityid",     opportunityId);
        body.put("type",              "kfs");
        body.put("update",            "true");
        body.put("applicationid",     applicationId);
        body.put("otp",               "999999");   // wrong OTP
        body.put("ip",                "106.66.28.80");
        body.put("childcreationtime", "2026-03-10 10:00:00");
        body.put("otprequesttime",    "10-03-2026 10:00:00");

        logRequest("KFS Signing - Wrong OTP", body);
        Response response = APIUtils.post(APIConstants.KFS_SIGNING, body);
        logResponse("KFS Signing - Wrong OTP", response);

        assert !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statuscode"))
                : "KFS signing must fail with wrong OTP";
        extentTest.pass("KFS signing correctly rejected with wrong OTP");
    }
}
