package com.cred.dmi.api.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * Utility to read JSON test-data files and generate dynamic test values.
 */
public class TestDataUtil {

    private static final Logger log = LogManager.getLogger(TestDataUtil.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String TEST_DATA_PATH = "src/test/resources/testdata/";

    @SuppressWarnings("unchecked")
    public static Map<String, Object> loadJson(String fileName) {
        try {
            File file = new File(TEST_DATA_PATH + fileName);
            log.info("Loading test data: {}", file.getAbsolutePath());
            return mapper.readValue(file, Map.class);
        } catch (IOException e) {
            log.error("Failed to load test data file {}: {}", fileName, e.getMessage());
            throw new RuntimeException("Test data file not found: " + fileName, e);
        }
    }

    /** Unique application ID per test run to avoid dedupe conflicts. */
    public static String generateApplicationId() {
        return "CRED-APP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /** Random 10-digit mobile number starting with 9. */
    public static String generateMobile() {
        return "9" + (long) (Math.random() * 900000000L + 100000000L);
    }

    /** Returns current timestamp in ISO format. */
    public static String currentTimestamp() {
        return java.time.ZonedDateTime.now(
                java.time.ZoneId.of("Asia/Kolkata"))
                .format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
}
