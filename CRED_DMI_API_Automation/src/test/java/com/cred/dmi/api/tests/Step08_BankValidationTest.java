package com.cred.dmi.api.tests;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.cred.dmi.api.utils.APIUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * STEP 8 — Bank Validation API
 * CRED pushes penny-drop + name-match results to DMI.
 */
public class Step08_BankValidationTest extends BaseTest {

    @Test(priority = 1,
          description = "TC801 - Successful bank validation with name match score >= 80")
    public void tc801_bankValidationSuccess() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = new HashMap<>();
        b.put("Bank_Account_Number__c",  "20341286877");
        b.put("Type_of_Account__c",      "savings");
        b.put("Mode_of_Payment__c",      "IMPS");
        b.put("Bank_IFSC_Code__c",       "SBIN0030185");
        b.put("Name_Match_Flag__c",      "1");
        b.put("Count_Of_Try__c",         "1");
        b.put("Final_Result__c",         "Success");
        b.put("partnernamematchscore",   "90");
        b.put("Borrower_Name__c",        "Rajesh Kumar");
        b.put("Type__c",                 "PennyDrop Name Match");
        b.put("Origination_Point__c",    "Partner Frontend");
        b.put("Penny_Drop_Name__c",      "Rajesh Kumar");
        b.put("Bank_Name__c",            "SBIN");
        body.put("body", b);

        logRequest("Bank Validation - Success", body);
        Response response = APIUtils.post(APIConstants.BANK_VALIDATION, body);
        logResponse("Bank Validation - Success", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        assertFieldNotNull(response, "id");
        assertFieldEquals(response, "success", "true");
        extentTest.pass("Bank validated. id=" + response.jsonPath().getString("id"));
    }

    @Test(priority = 2,
          description = "TC802 - Bank validation with name match failure (score < 50)")
    public void tc802_bankValidationNameMatchFail() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = new HashMap<>();
        b.put("Bank_Account_Number__c",  "98765432100");
        b.put("Type_of_Account__c",      "savings");
        b.put("Mode_of_Payment__c",      "IMPS");
        b.put("Bank_IFSC_Code__c",       "HDFC0001234");
        b.put("Name_Match_Flag__c",      "0");
        b.put("Count_Of_Try__c",         "1");
        b.put("Final_Result__c",         "Failure");
        b.put("partnernamematchscore",   "30");
        b.put("Borrower_Name__c",        "Rajesh Kumar");
        b.put("Type__c",                 "PennyDrop Name Match");
        b.put("Origination_Point__c",    "Partner Frontend");
        b.put("Penny_Drop_Name__c",      "Ramesh Gupta");   // name mismatch
        b.put("Bank_Name__c",            "HDFC");
        body.put("body", b);

        logRequest("Bank Validation - Name Mismatch", body);
        Response response = APIUtils.post(APIConstants.BANK_VALIDATION, body);
        logResponse("Bank Validation - Name Mismatch", response);

        // System should accept the push but flag as failed validation
        assertStatusCode(response, APIConstants.HTTP_OK);
        extentTest.pass("Name mismatch data correctly received by DMI");
    }

    @Test(priority = 3,
          description = "TC803 - Third bank account attempt (Count_Of_Try = 3 — max retries)")
    public void tc803_bankValidationMaxRetry() {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> b = new HashMap<>();
        b.put("Bank_Account_Number__c",  "11122233344");
        b.put("Type_of_Account__c",      "savings");
        b.put("Mode_of_Payment__c",      "IMPS");
        b.put("Bank_IFSC_Code__c",       "ICIC0005678");
        b.put("Name_Match_Flag__c",      "1");
        b.put("Count_Of_Try__c",         "3");    // max allowed by CRED
        b.put("Final_Result__c",         "Success");
        b.put("partnernamematchscore",   "85");
        b.put("Borrower_Name__c",        "Rajesh Kumar");
        b.put("Type__c",                 "PennyDrop Name Match");
        b.put("Origination_Point__c",    "Partner Frontend");
        b.put("Penny_Drop_Name__c",      "Rajesh Kumar");
        b.put("Bank_Name__c",            "ICICI");
        body.put("body", b);

        logRequest("Bank Validation - Max Retry (3rd attempt)", body);
        Response response = APIUtils.post(APIConstants.BANK_VALIDATION, body);
        logResponse("Bank Validation - Max Retry", response);

        assertStatusCode(response, APIConstants.HTTP_OK);
        extentTest.pass("3rd attempt bank validation accepted");
    }
}
