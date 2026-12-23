package utilities;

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
                sheetFor(dataKey),
                dataKey
        );
        return new TestData(row);
    }

    private static String sheetFor(String dataKey) {
        if (dataKey.startsWith("REG_")) {
            return ConfigReader.get("registerDataSheet");
        }
        if (dataKey.startsWith("LOGIN_")) {
            return ConfigReader.get("loginDataSheet");
        }
        if (dataKey.startsWith("CART_")) {
            return ConfigReader.get("cartDataSheet");
        }
        throw new IllegalStateException("No data sheet is mapped for key: " + dataKey);
    }

    public String get(String column) {
        return values.getOrDefault(column, "");
    }

    public String expectedMessage() {
        String message = get("expectedMessage");
        if (message.isBlank()) {
            throw new AssertionError("expectedMessage is empty in the test data.");
        }
        return message;
    }

    public String email() {
        String email = get("email");
        if ("UNIQUE".equalsIgnoreCase(email)) {
            return "qa.user." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        }
        return email;
    }
}
