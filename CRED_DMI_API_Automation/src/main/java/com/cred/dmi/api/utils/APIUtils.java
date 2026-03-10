package com.cred.dmi.api.utils;

import com.cred.dmi.api.config.ConfigManager;
import com.cred.dmi.api.constants.APIConstants;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;

/**
 * Central utility for all REST API calls.
 * Builds base RequestSpec and provides POST / GET helpers with retry.
 */
public class APIUtils {

    private static final Logger log = LogManager.getLogger(APIUtils.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    // ── Spec builders ──────────────────────────────────────────────

    public static RequestSpecification buildBaseRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", config.getAuthToken())
                .addHeader("Accept", "application/json")
                .addHeader("x-partner-id", "CRED")
                .log(LogDetail.ALL)
                .build();
    }

    public static ResponseSpecification buildSuccessResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(APIConstants.HTTP_OK)
                .expectContentType(ContentType.JSON)
                .log(LogDetail.ALL)
                .build();
    }

    // ── HTTP Methods ───────────────────────────────────────────────

    /**
     * POST with body — retries on 5xx responses.
     */
    public static Response post(String endpoint, Object requestBody) {
        int attempts = 0;
        int maxRetries = config.getRetryCount();
        Response response = null;

        while (attempts <= maxRetries) {
            try {
                log.info("POST {} — attempt {}", endpoint, attempts + 1);
                response = given()
                        .spec(buildBaseRequestSpec())
                        .body(requestBody)
                        .when()
                        .post(endpoint)
                        .then()
                        .log().all()
                        .extract().response();

                if (response.getStatusCode() < 500) break;

                log.warn("Received {} — retrying...", response.getStatusCode());
                Thread.sleep(config.getRetryDelay());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            attempts++;
        }
        return response;
    }

    /**
     * GET with query params.
     */
    public static Response get(String endpoint, Map<String, Object> queryParams) {
        log.info("GET {}", endpoint);
        return given()
                .spec(buildBaseRequestSpec())
                .queryParams(queryParams)
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .extract().response();
    }

    /**
     * GET without params.
     */
    public static Response get(String endpoint) {
        log.info("GET {}", endpoint);
        return given()
                .spec(buildBaseRequestSpec())
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .extract().response();
    }

    // ── Response helpers ───────────────────────────────────────────

    public static String extractField(Response response, String jsonPath) {
        return response.jsonPath().getString("body." + jsonPath);
    }

    public static String extractRootField(Response response, String key) {
        return response.jsonPath().getString(key);
    }

    public static boolean isSuccess(Response response) {
        String code = response.jsonPath().getString(APIConstants.FIELD_STATUSCODE);
        if (code == null) code = response.jsonPath().getString(APIConstants.FIELD_STATUS_CODE);
        return APIConstants.STATUS_SUCCESS.equals(code);
    }

    public static void logResponseTime(Response response, String apiName) {
        long ms = response.getTimeIn(TimeUnit.MILLISECONDS);
        log.info("[{}] Response time: {} ms", apiName, ms);
    }
}
