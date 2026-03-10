package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 9 — NACH / eMandate API
 * CRED pushes mandate setup details to DMI after Razorpay eMandate registration.
 */
public class Step09_NACHTest extends BaseTest {

    @Test(priority = 1,
          description = "TC901 - Create NACH with Debit Card mode (confirmed status)")
    public void tc901_nachCreateDebitCard() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = buildNACHBody();
        b.put("Mode_of_Emandate__c", APIConstants.MODE_DEBIT_CARD);
        b.put("Status__c",           "Confirmed");
        b.put("UMRN_Number__c",      "ICIC7020303262003195");
        body.put("body", b);
        body.put("cancelpreviousnach", false);

        logRequest("NACH - Debit Card", body);
        Response response = APIUtils.post(APIConstants.NACH_API, body);
        logResponse("NACH - Debit Card", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldNotNull(response, "id");
        assertFieldEquals(response, "success", "true");
        extentTest.pass("NACH created via Debit Card. id=" + response.jsonPath().getString("id"));
    }

    @Test(priority = 2,
          description = "TC902 - Create NACH with Net Banking mode")
    public void tc902_nachCreateNetBanking() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = buildNACHBody();
        b.put("Mode_of_Emandate__c", APIConstants.MODE_NET_BANKING);
        b.put("Status__c",           "Confirmed");
        b.put("UMRN_Number__c",      "SBIN2024000123456");
        body.put("body", b);
        body.put("cancelpreviousnach", false);

        logRequest("NACH - Net Banking", body);
        Response response = APIUtils.post(APIConstants.NACH_API, body);
        logResponse("NACH - Net Banking", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "success", "true");
        extentTest.pass("NACH created via Net Banking");
    }

    @Test(priority = 3,
          description = "TC903 - Cancel previous NACH and create new one on loan param change")
    public void tc903_nachCancelAndReplace() {
        String previousNachId = "001Emanae_PREV";
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = buildNACHBody();
        b.put("NACH_Amount__c",      50000);
        b.put("Mode_of_Emandate__c", APIConstants.MODE_DEBIT_CARD);
        b.put("Status__c",           "Confirmed");
        body.put("body", b);
        body.put("cancelpreviousnach", true);
        body.put("cancelID",           previousNachId);

        logRequest("NACH - Cancel Previous + Create New", body);
        Response response = APIUtils.post(APIConstants.NACH_API, body);
        logResponse("NACH - Cancel Previous", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldEquals(response, "success", "true");
        extentTest.pass("Previous NACH cancelled and new NACH created on loan param change");
    }

    @Test(priority = 4,
          description = "TC904 - NACH creation without UMRN (delayed UMRN scenario)")
    public void tc904_nachWithoutUMRN() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = buildNACHBody();
        b.put("Mode_of_Emandate__c", APIConstants.MODE_DEBIT_CARD);
        b.put("Status__c",           "Confirmed");
        // UMRN_Number__c intentionally omitted — Token_Id captured instead
        b.put("Transaction_Id__c",   "token_DelayedUMRN_ABC123");
        body.put("body", b);
        body.put("cancelpreviousnach", false);

        logRequest("NACH - Delayed UMRN (Token Only)", body);
        Response response = APIUtils.post(APIConstants.NACH_API, body);
        logResponse("NACH - Delayed UMRN", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        extentTest.pass("NACH accepted without UMRN using transaction token");
    }

    // ── Helper ──────────────────────────────────────────────────────

    private Map<String, Object> buildNACHBody() {
        Map<String, Object> b = new HashMap<>();
        b.put("Borrower_bank_IFSC_Number__c",  "ICIC0003871");
        b.put("Borrower_Name__c",               "Rajesh Kumar");
        b.put("Borrower_Email__c",              "rajesh.kumar@test.in");
        b.put("Borrower_Account_Number__c",     "387101000230");
        b.put("Borrower_Bank_Name__c",          "ICICI BANK LIMITED");
        b.put("Borrower_Phone__c",              "+919876543210");
        b.put("Debit_Type__c",                  APIConstants.DEBIT_TYPE_MAX_AMOUNT);
        b.put("Frequency__c",                   APIConstants.FREQUENCY_AS_PRESENTED);
        b.put("mandate_type__c",                APIConstants.MANDATE_TYPE_EMANDATE);
        b.put("Lead__c",                        leadId);
        b.put("NACH_Amount__c",                 40000);
        b.put("Period_From__c",                 "2026-04-01T00:00:00");
        b.put("Reference2__c",                  "DMINBFC");
        b.put("RZP_Merchant_ID__c",             "DvzWkiLnUOySZY");
        b.put("RZP_Payment_ID__c",              "pay_TestABC1234567");
        b.put("Sponsor_Bank_Code__c",           "KKBK0RTGSMI");
        b.put("Utility_Code__c",                "NACH00000000001104");
        b.put("Customer_Id__c",                 "cust_TestXYZ987654");
        b.put("Transaction_Id__c",              "token_TestTKN111222");
        return b;
    }
}
