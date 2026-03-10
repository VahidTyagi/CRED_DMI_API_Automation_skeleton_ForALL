package com.cred.dmi.api.constants;

/**
 * Centralised constants — API endpoints, HTTP status codes,
 * decision values, and callback types used across all tests.
 */
public class APIConstants {

    private APIConstants() {}

    // ── API Endpoint Paths ──────────────────────────────────────────
    public static final String APPLICATION_CREATION    = "/api/v1/application/create";
    public static final String KYC_URL_GENERATION      = "/api/v1/kyc/generate-url";
    public static final String KYC_DATA_UPDATE         = "/api/v1/kyc/update";
    public static final String RFD_API                 = "/api/v1/lead/rfd";
    public static final String BANK_VALIDATION         = "/api/v1/bank/validate";
    public static final String NACH_API                = "/api/v1/nach/create";
    public static final String RFC_API                 = "/api/v1/lead/rfc";
    public static final String KFS_URL_GENERATION      = "/api/v1/kfs/generate-url";
    public static final String OTP_GENERATION          = "/api/v1/otp/generate";
    public static final String OTP_AUTHENTICATION      = "/api/v1/otp/authenticate";
    public static final String KFS_SIGNING             = "/api/v1/kfs/sign";
    public static final String APR_API                 = "/api/v1/apr/calculate";

    // ── HTTP Status Codes ───────────────────────────────────────────
    public static final int HTTP_OK                    = 200;
    public static final int HTTP_CREATED               = 201;
    public static final int HTTP_BAD_REQUEST           = 400;
    public static final int HTTP_UNAUTHORIZED          = 401;
    public static final int HTTP_NOT_FOUND             = 404;
    public static final int HTTP_INTERNAL_ERROR        = 500;

    // ── DMI Business Status Codes ───────────────────────────────────
    public static final String STATUS_SUCCESS          = "00";
    public static final String STATUS_APPROVED         = "Approved";
    public static final String STATUS_REJECTED         = "Rejected";
    public static final String STATUS_PRE_APPROVED     = "Pre Approved";
    public static final String STATUS_DISBURSED        = "Disbursed";

    // ── Callback Type Constants ─────────────────────────────────────
    public static final String TYPE_LEAD_DEDUPE        = "LeadDedupe";
    public static final String TYPE_EKYC               = "ekyc";
    public static final String TYPE_DECISION           = "Decision";
    public static final String TYPE_EMANDATE           = "eMandate";
    public static final String TYPE_OPPORTUNITY        = "opportunity";
    public static final String TYPE_DISBURSAL          = "Disbursal";

    // ── Lead / Loan Constants ───────────────────────────────────────
    public static final String LEAD_SOURCE             = "Cred";
    public static final String BUSINESS_TYPE           = "Personal Loan";
    public static final String LOAN_TYPE               = "Term Loan";
    public static final String APPLICANT_TYPE          = "Individual";
    public static final String BORROWER_TYPE           = "Borrower";
    public static final String PROGRAM_TYPE            = "Standard";
    public static final String LOAN_PURPOSE_DEFAULT    = "Other";
    public static final String SECTOR_SALARIED         = "Salaried";
    public static final String SECTOR_SELF_EMPLOYED    = "Self Employed";

    // ── Mandate Constants ───────────────────────────────────────────
    public static final String DEBIT_TYPE_MAX_AMOUNT   = "Maximum Amount";
    public static final String FREQUENCY_AS_PRESENTED  = "As & When Presented";
    public static final String MANDATE_TYPE_EMANDATE   = "Emandate";
    public static final String MODE_DEBIT_CARD         = "Debit Card";
    public static final String MODE_NET_BANKING        = "Net Banking";

    // ── JSON Fields ─────────────────────────────────────────────────
    public static final String FIELD_STATUS_CODE       = "statusCode";
    public static final String FIELD_STATUSCODE        = "statuscode";
    public static final String FIELD_LEAD_ID           = "leadid";
    public static final String FIELD_APPLICATION_ID    = "applicationid";
    public static final String FIELD_KYC_URL           = "kycurl";
    public static final String FIELD_KFS_URL           = "kfsurl";
    public static final String FIELD_OPPORTUNITY_ID    = "opportunityid";
    public static final String FIELD_DECISION          = "decision";
    public static final String FIELD_APR               = "APR";
    public static final String FIELD_VERDICT           = "verdict";
    public static final String FIELD_REQUEST_ID        = "request_id";
}
