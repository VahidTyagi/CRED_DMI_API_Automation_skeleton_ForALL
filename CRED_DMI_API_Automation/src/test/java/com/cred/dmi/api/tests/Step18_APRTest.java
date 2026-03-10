package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 18 — APR Calculation API
 * Called every time user changes loan amount; validates APR response.
 */
public class Step18_APRTest extends BaseTest {

    @Test(priority = 1,
          description = "TC1801 - APR calculation for 24-month tenor ₹2,70,000")
    public void tc1801_aprCalculation270000() {
        Map<String, Object> body = buildAPRBody("24", "270000", "15", "8910", "0");

        logRequest("APR - ₹2,70,000 / 24m", body);
        Response response = APIUtils.post(APIConstants.APR_API, body);
        logResponse("APR - ₹2,70,000 / 24m", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "status", "Success");
        assertFieldNotNull(response, "APR");

        double apr = response.jsonPath().getDouble("APR");
        assert apr > 0 : "APR must be positive, got: " + apr;
        extentTest.pass("APR calculated: " + apr + "% for ₹2,70,000 / 24 months");
    }

    @Test(priority = 2,
          description = "TC1802 - APR calculation with insurance included")
    public void tc1802_aprWithInsurance() {
        Map<String, Object> body = buildAPRBody("36", "500000", "15", "19625", "5000");

        logRequest("APR - With Insurance", body);
        Response response = APIUtils.post(APIConstants.APR_API, body);
        logResponse("APR - With Insurance", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "status", "Success");

        double apr = response.jsonPath().getDouble("APR");
        assert apr > 0 : "APR with insurance must be positive, got: " + apr;
        extentTest.pass("APR with insurance: " + apr + "%");
    }

    @Test(priority = 3,
          description = "TC1803 - APR calculation returns error for invalid loan amount")
    public void tc1803_aprInvalidAmount() {
        Map<String, Object> body = buildAPRBody("24", "-1000", "15", "0", "0");

        logRequest("APR - Invalid Amount", body);
        Response response = APIUtils.post(APIConstants.APR_API, body);
        logResponse("APR - Invalid Amount", response);

        // Expect error status or APR = -1
        String status = response.jsonPath().getString("status");
        double apr    = response.jsonPath().getDouble("APR");
        assert "Error".equals(status) || apr == -1
                : "Invalid loan amount should return Error status or APR=-1";
        extentTest.pass("APR correctly returned Error for invalid amount. APR=" + apr);
    }

    @Test(priority = 4,
          description = "TC1804 - APR called on every loan amount slider change (6-month tenor)")
    public void tc1804_aprSixMonthTenor() {
        Map<String, Object> body = buildAPRBody("6", "100000", "15", "3250", "0");

        logRequest("APR - 6-month tenor", body);
        Response response = APIUtils.post(APIConstants.APR_API, body);
        logResponse("APR - 6-month tenor", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "status", "Success");
        extentTest.pass("APR calculated for 6-month tenor");
    }

    @Test(priority = 5,
          description = "TC1805 - Verify APR is higher when insurance is included vs excluded")
    public void tc1805_aprHigherWithInsurance() {
        Response withoutIns = APIUtils.post(APIConstants.APR_API,
                buildAPRBody("24", "300000", "15", "9750", "0"));
        Response withIns    = APIUtils.post(APIConstants.APR_API,
                buildAPRBody("24", "300000", "15", "9750", "3000"));

        double aprWithout = withoutIns.jsonPath().getDouble("APR");
        double aprWith    = withIns.jsonPath().getDouble("APR");

        assert aprWith > aprWithout
                : "APR with insurance (" + aprWith + "%) must exceed without (" + aprWithout + "%)";
        extentTest.pass("APR with insurance (" + aprWith + "%) > without (" + aprWithout + "%) ✓");
    }

    // ── Helper ──────────────────────────────────────────────────────

    private Map<String, Object> buildAPRBody(String tenor, String amount,
                                              String roi, String pf, String insurance) {
        Map<String, Object> body = new HashMap<>();
        body.put("loan_tenor",           tenor);
        body.put("loan_amount",          amount);
        body.put("roi",                  roi);
        body.put("pf_with_gst",          pf);
        body.put("OpportunityId",        opportunityId != null ? opportunityId : "006OW00000TEST");
        body.put("insurance_with_gst",   insurance);
        body.put("warranty_with_gst",    "0");
        body.put("fees1_with_gst",       "0");
        body.put("fees2_with_gst",       "0");
        body.put("fees3_with_gst",       "0");
        body.put("fees4_with_gst",       "0");
        body.put("disbursal_date",       "2026-04-01");
        return body;
    }
}
