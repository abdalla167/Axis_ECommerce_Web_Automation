package com.tealium.automation.utils;

import java.util.Map;
import java.util.UUID;

public final class TestData {

    private final Map<String, String> values;

    private TestData(Map<String, String> values) {
        this.values = values;
    }

    public static TestData forKey(String dataKey) {
        Map<String, String> row = ExcelReader.readRowByKey(
                ConfigReader.get("testDataFile"),
                ConfigReader.get("automationDataSheet"),
                dataKey
        );
        return new TestData(row);
    }

    public String get(String column) {
        return values.getOrDefault(column, "");
    }

    public String email() {
        String email = get("email");
        if ("UNIQUE".equalsIgnoreCase(email)) {
            return "qa.user." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        }
        return email;
    }
}
