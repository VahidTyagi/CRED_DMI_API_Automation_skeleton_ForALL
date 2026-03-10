package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 6 — RFD (Ready For Decision) API
 * CRED triggers BRE at DMI with customer financial + address details.
 */
public class Step06_RFDTest extends BaseTest {

    @Test(priority = 1,
          description = "TC601 - Trigger RFD with complete customer profile (Salaried)")
    public void tc601_rfdTriggerSalaried() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = buildRFDBody();
        bodyContent.put("Sector", APIConstants.SECTOR_SALARIED);
        bodyContent.put("netsalary",        "45000");
        bodyContent.put("predictedincome",  "40000");
        body.put("body", bodyContent);

        logRequest("RFD - Salaried", body);
        Response response = APIUtils.post(APIConstants.RFD_API, body);
        logResponse("RFD - Salaried", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        extentTest.pass("RFD triggered successfully for Salaried customer");
    }

    @Test(priority = 2,
          description = "TC602 - Trigger RFD for Self-Employed sector")
    public void tc602_rfdTriggerSelfEmployed() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = buildRFDBody();
        bodyContent.put("Sector",           APIConstants.SECTOR_SELF_EMPLOYED);
        bodyContent.put("netsalary",        "80000");
        bodyContent.put("predictedincome",  "75000");
        bodyContent.put("companyname",      "Sharma Enterprises");
        body.put("body", bodyContent);

        logRequest("RFD - Self Employed", body);
        Response response = APIUtils.post(APIConstants.RFD_API, body);
        logResponse("RFD - Self Employed", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "statuscode", APIConstants.STATUS_SUCCESS);
        extentTest.pass("RFD triggered successfully for Self-Employed customer");
    }

    @Test(priority = 3,
          description = "TC603 - RFD fails when LeadId is missing")
    public void tc603_rfdMissingLeadId() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = buildRFDBody();
        bodyContent.remove("LeadId");
        body.put("body", bodyContent);

        logRequest("RFD - Missing LeadId", body);
        Response response = APIUtils.post(APIConstants.RFD_API, body);
        logResponse("RFD - Missing LeadId", response);

        assert !APIConstants.STATUS_SUCCESS.equals(response.jsonPath().getString("statuscode"))
                : "RFD must fail without LeadId";
        extentTest.pass("Correctly failed RFD when LeadId missing");
    }

    @Test(priority = 4,
          description = "TC604 - RFD with boundary loan amount (minimum ₹10,000)")
    public void tc604_rfdMinimumLoanAmount() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> bodyContent = buildRFDBody();
        bodyContent.put("initialamount", "10000");
        bodyContent.put("initialtenor",  "6");
        body.put("body", bodyContent);

        logRequest("RFD - Min Loan Amount", body);
        Response response = APIUtils.post(APIConstants.RFD_API, body);
        logResponse("RFD - Min Loan Amount", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        extentTest.pass("RFD accepted minimum loan amount correctly");
    }

    // ── Helper ──────────────────────────────────────────────────────

    private Map<String, Object> buildRFDBody() {
        Map<String, Object> b = new HashMap<>();
        b.put("ReadyForDecision",       "Yes");
        b.put("LeadId",                 leadId);
        b.put("LeadSource",             APIConstants.LEAD_SOURCE);
        b.put("mailingcity",            "Mumbai");
        b.put("mailingcountry",         "India");
        b.put("mailingpostalcode",      "400001");
        b.put("mailingstate",           "Maharashtra");
        b.put("mailingstreet",          "MG Road");
        b.put("othercity",              "Pune");
        b.put("othercountry",           "India");
        b.put("otherpincode",           "411001");
        b.put("otherstate",             "Maharashtra");
        b.put("otherstreet",            "FC Road");
        b.put("initialtenor",           "24");
        b.put("initialloanrate",        "15");
        b.put("initialamount",          "270000");
        b.put("bounce3months",          "0");
        b.put("averagebankbalance3m",   "50000");
        b.put("existingemi",            "0");
        b.put("maxpermissibleemi",      "20000");
        b.put("abbtoemi",               "2.5");
        b.put("gender",                 "Male");
        b.put("netsalary",              "45000");
        b.put("predictedincome",        "40000");
        b.put("latitude",               "19.0760");
        b.put("longitude",              "72.8777");
        b.put("partnersegmentscore",    "750");
        b.put("appscore",               "85");
        b.put("partnerscore",           "80");
        b.put("riskband",               "A");
        b.put("Sector",                 APIConstants.SECTOR_SALARIED);
        b.put("type",                   "update");
        return b;
    }
}
