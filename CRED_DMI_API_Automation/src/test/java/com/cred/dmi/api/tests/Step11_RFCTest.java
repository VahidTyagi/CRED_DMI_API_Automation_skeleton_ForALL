package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 11 — RFC (Ready For Conversion) API
 * CRED triggers conversion with final loan attributes chosen by the customer.
 */
public class Step11_RFCTest extends BaseTest {

    @Test(priority = 1,
          description = "TC1101 - RFC with final loan amount, tenor, ROI and no insurance")
    public void tc1101_rfcWithoutInsurance() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = new HashMap<>();
        b.put("readyforconversion",     "Yes");
        b.put("leadsource",             APIConstants.LEAD_SOURCE);
        b.put("leadid",                 leadId);
        b.put("loantenor",              "24");
        b.put("roi",                    "15");
        b.put("finalloanamount",        "270000");
        b.put("insuranceapplicable",    "false");
        b.put("insurancepremiumamount", "0");
        b.put("type",                   "convert");
        body.put("body", b);

        logRequest("RFC - No Insurance", body);
        Response response = APIUtils.post(APIConstants.RFC_API, body);
        logResponse("RFC - No Insurance", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        extentTest.pass("RFC triggered without insurance");
    }

    @Test(priority = 2,
          description = "TC1102 - RFC with insurance opted by customer")
    public void tc1102_rfcWithInsurance() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = new HashMap<>();
        b.put("readyforconversion",     "Yes");
        b.put("leadsource",             APIConstants.LEAD_SOURCE);
        b.put("leadid",                 leadId);
        b.put("loantenor",              "36");
        b.put("roi",                    "15");
        b.put("finalloanamount",        "500000");
        b.put("insuranceapplicable",    "true");
        b.put("insurancepremiumamount", "5000");
        b.put("type",                   "convert");
        body.put("body", b);

        logRequest("RFC - With Insurance", body);
        Response response = APIUtils.post(APIConstants.RFC_API, body);
        logResponse("RFC - With Insurance", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        extentTest.pass("RFC triggered with insurance premium correctly passed");
    }

    @Test(priority = 3,
          description = "TC1103 - RFC fails when leadId is invalid or missing")
    public void tc1103_rfcInvalidLeadId() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = new HashMap<>();
        b.put("readyforconversion",  "Yes");
        b.put("leadsource",          APIConstants.LEAD_SOURCE);
        b.put("leadid",              "INVALID_00000");
        b.put("loantenor",           "12");
        b.put("roi",                 "15");
        b.put("finalloanamount",     "100000");
        b.put("insuranceapplicable", "false");
        b.put("type",                "convert");
        body.put("body", b);

        logRequest("RFC - Invalid LeadId", body);
        Response response = APIUtils.post(APIConstants.RFC_API, body);
        logResponse("RFC - Invalid LeadId", response);

        assert !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statuscode"))
                : "RFC must fail for invalid leadId";
        extentTest.pass("RFC correctly rejected with invalid leadId");
    }
}
