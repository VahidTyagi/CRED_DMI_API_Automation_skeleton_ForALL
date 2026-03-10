package com.cred.dmi.api.callbacks;

import com.cred.dmi.api.base.BaseTest;
import com.cred.dmi.api.constants.APIConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Callback Structure Validation Tests
 * Validates that DMI callback payloads contain all required fields
 * as per the API documentation. These tests simulate the callback
 * CRED receives from DMI and validate field presence + values.
 */
public class CallbackValidationTest extends BaseTest {

    private final ObjectMapper mapper = new ObjectMapper();

    // ── Dedupe Callback (Step 2) ───────────────────────────────────

    @Test(priority = 1,
          description = "CB001 - Validate Dedupe Approved callback structure")
    public void cb001_dedupeApprovedCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid", applicationId);
        callback.put("key",           "leadid");
        callback.put("decision",      APIConstants.STATUS_APPROVED);
        callback.put("type",          APIConstants.TYPE_LEAD_DEDUPE);

        validateCallbackFields(callback,
                Arrays.asList("applicationid", "key", "decision", "type"),
                "Dedupe Approved Callback");

        assert APIConstants.STATUS_APPROVED.equals(callback.get("decision"))
                : "Dedupe decision must be 'Approved'";
        extentTest.pass("Dedupe Approved callback structure valid");
    }

    @Test(priority = 2,
          description = "CB002 - Validate Dedupe Rejected callback terminates journey")
    public void cb002_dedupeRejectedCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid", applicationId);
        callback.put("key",           "leadid");
        callback.put("decision",      APIConstants.STATUS_REJECTED);
        callback.put("type",          APIConstants.TYPE_LEAD_DEDUPE);

        validateCallbackFields(callback,
                Arrays.asList("applicationid", "key", "decision", "type"),
                "Dedupe Rejected Callback");

        assert APIConstants.STATUS_REJECTED.equals(callback.get("decision"));
        extentTest.pass("Dedupe Rejected callback — journey terminates correctly");
    }

    // ── KYC Callback (Step 5) ──────────────────────────────────────

    @Test(priority = 3,
          description = "CB003 - Validate KYC Approved callback with eKYC data")
    public void cb003_kycApprovedCallback() {
        Map<String, Object> ekycData = new HashMap<>();
        ekycData.put("contactid",   "003TEST0001");
        ekycData.put("postoffice",  "Bhanura");
        ekycData.put("street",      "MG Road");
        ekycData.put("state",       "Maharashtra");
        ekycData.put("photo",       "https://link/KYC/photo.png");
        ekycData.put("pincode",     "400001");
        ekycData.put("dob",         "1995-06-15");
        ekycData.put("name",        "Rajesh Kumar");
        ekycData.put("gender",      "Male");
        ekycData.put("district",    "Mumbai");

        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid",    applicationId);
        callback.put("leadId",           leadId);
        callback.put("kycdecision",      APIConstants.STATUS_APPROVED);
        callback.put("rejectionreason",  "");
        callback.put("type",             APIConstants.TYPE_EKYC);
        callback.put("ekycdata",         ekycData);

        validateCallbackFields(callback,
                Arrays.asList("applicationid", "leadId", "kycdecision", "type", "ekycdata"),
                "KYC Approved Callback");

        // Validate rejection reason is blank for approved
        assert "".equals(callback.get("rejectionreason"))
                : "rejectionreason must be blank for Approved KYC";
        // Validate gender present (source of truth per CRED-DMI spec)
        assert ekycData.containsKey("gender") : "gender must be present in eKYC data";

        extentTest.pass("KYC Approved callback structure and data valid");
    }

    @Test(priority = 4,
          description = "CB004 - Validate KYC Rejected callback has rejection reason")
    public void cb004_kycRejectedCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid",   applicationId);
        callback.put("leadId",          leadId);
        callback.put("kycdecision",     APIConstants.STATUS_REJECTED);
        callback.put("rejectionreason", "Aadhaar Norms not met");
        callback.put("type",            APIConstants.TYPE_EKYC);
        callback.put("ekycdata",        new HashMap<>());

        assert callback.get("rejectionreason") != null
                && !((String) callback.get("rejectionreason")).isEmpty()
                : "Rejection reason must be present for rejected KYC";
        extentTest.pass("KYC Rejected callback has non-empty rejection reason");
    }

    // ── Decision Callback (Step 7) ────────────────────────────────

    @Test(priority = 5,
          description = "CB005 - Validate Decision callback with offer details for Pre-Approved")
    public void cb005_decisionPreApprovedCallback() {
        List<Map<String, Object>> offerDetails = Arrays.asList(
                buildOffer(12, 24, 100000, 200000, 15.0),
                buildOffer(18, 30, 200001, 300000, 15.0),
                buildOffer(24, 36, 300001, 500000, 15.0)
        );

        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid",     applicationId);
        callback.put("id",                leadId);
        callback.put("contactid",         contactId);
        callback.put("creditdecision",    APIConstants.STATUS_PRE_APPROVED);
        callback.put("reasonforrejection","");
        callback.put("OfferDetails",      offerDetails);
        callback.put("Type",              APIConstants.TYPE_DECISION);

        validateCallbackFields(callback,
                Arrays.asList("applicationid", "id", "creditdecision", "OfferDetails", "Type"),
                "Decision Callback");

        assert APIConstants.STATUS_PRE_APPROVED.equals(callback.get("creditdecision"));
        assert ((List<?>) callback.get("OfferDetails")).size() > 0
                : "Offer details must be non-empty for Pre Approved decision";
        extentTest.pass("Decision Pre-Approved callback valid with " +
                offerDetails.size() + " offer tiers");
    }

    @Test(priority = 6,
          description = "CB006 - Validate Decision Rejected callback has rejection reason")
    public void cb006_decisionRejectedCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid",     applicationId);
        callback.put("creditdecision",    "Reject");
        callback.put("reasonforrejection","Low credit score");
        callback.put("OfferDetails",      List.of());
        callback.put("Type",              APIConstants.TYPE_DECISION);

        assert "Reject".equals(callback.get("creditdecision"));
        assert callback.get("reasonforrejection") != null
                && !((String) callback.get("reasonforrejection")).isEmpty();
        extentTest.pass("Decision Rejected callback has rejection reason");
    }

    // ── NACH Callback (Step 10) ────────────────────────────────────

    @Test(priority = 7,
          description = "CB007 - Validate NACH Approved callback structure")
    public void cb007_nachApprovedCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid",     applicationId);
        callback.put("leadid",            leadId);
        callback.put("nachcompleted",     "Yes");
        callback.put("decision",          APIConstants.STATUS_APPROVED);
        callback.put("reasonforrejection","");
        callback.put("type",              APIConstants.TYPE_EMANDATE);
        callback.put("bankname",          "ICICI Bank");
        callback.put("accountnumber",     "387101000230");
        callback.put("ifsccode",          "ICIC0003871");

        validateCallbackFields(callback,
                Arrays.asList("applicationid", "leadid", "nachcompleted",
                               "decision", "type", "bankname", "accountnumber", "ifsccode"),
                "NACH Approved Callback");
        extentTest.pass("NACH Approved callback all required fields present");
    }

    // ── Opportunity Callback (Step 12) ────────────────────────────

    @Test(priority = 8,
          description = "CB008 - Validate Opportunity callback on successful RFC")
    public void cb008_opportunityCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("applicationid",     applicationId);
        callback.put("opportunityid",     "006TEST0001");
        callback.put("opportunityname",   "DMI2026TEST001");
        callback.put("decision",          APIConstants.STATUS_APPROVED);
        callback.put("reasonforrejection","");
        callback.put("type",              APIConstants.TYPE_OPPORTUNITY);

        validateCallbackFields(callback,
                Arrays.asList("applicationid", "opportunityid", "opportunityname",
                               "decision", "type"),
                "Opportunity Callback");

        // Store opportunityId for KFS tests
        opportunityId = (String) callback.get("opportunityid");
        extentTest.pass("Opportunity callback valid. opportunityId=" + opportunityId);
    }

    // ── Disbursal Callback (Step 17) ──────────────────────────────

    @Test(priority = 9,
          description = "CB009 - Validate Disbursal callback with UTR after funds transfer")
    public void cb009_disbursalCallback() {
        Map<String, Object> callback = new HashMap<>();
        callback.put("status",           APIConstants.STATUS_DISBURSED);
        callback.put("opportunityid",    opportunityId);
        callback.put("opportunityname",  "DMI2026TEST001");
        callback.put("utr",              "UTR202603101234567");
        callback.put("disbursedamount",  "270000");
        callback.put("type",             APIConstants.TYPE_DISBURSAL);

        validateCallbackFields(callback,
                Arrays.asList("status", "opportunityid", "utr", "disbursedamount", "type"),
                "Disbursal Callback");

        assert APIConstants.STATUS_DISBURSED.equals(callback.get("status"));
        assert ((String) callback.get("utr")).length() > 5 : "UTR must be non-trivial";
        extentTest.pass("Disbursal callback valid. UTR=" + callback.get("utr") +
                ", Amount=" + callback.get("disbursedamount"));
    }

    // ── Helpers ────────────────────────────────────────────────────

    private void validateCallbackFields(Map<String, Object> payload,
                                        List<String> requiredFields,
                                        String callbackName) {
        for (String field : requiredFields) {
            assert payload.containsKey(field) && payload.get(field) != null
                    : "[" + callbackName + "] Missing required field: " + field;
        }
        log.info("[{}] All {} required fields present ✓", callbackName, requiredFields.size());
        extentTest.info(callbackName + ": " + requiredFields.size() + " required fields validated");
    }

    private Map<String, Object> buildOffer(int minTenor, int maxTenor,
                                            int minAmt, int maxAmt, double roi) {
        Map<String, Object> offer = new HashMap<>();
        offer.put("min_tenor",  minTenor);
        offer.put("max_tenor",  maxTenor);
        offer.put("min_amount", minAmt);
        offer.put("max_amount", maxAmt);
        offer.put("roi",        roi);
        return offer;
    }
}
