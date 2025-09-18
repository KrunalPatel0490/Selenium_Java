package com.automation.testdata;

import com.automation.utils.ExcelUtils;
import java.util.List;
import java.util.Map;
import org.testng.annotations.DataProvider;

public class TestDataProvider {
    
    private static final String TEST_DATA_FILE = "TestData.xlsx";
    
    @DataProvider(name = "loginTestData")
    public static Object[][] getLoginTestData() {
        try {
            List<Map<String, String>> testData = ExcelUtils.getTestData(TEST_DATA_FILE, "LoginTestData");
            if (testData == null || testData.isEmpty()) {
                throw new RuntimeException("No test data found in Excel file");
            }
            return convertToDataProviderFormat(testData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load test data from Excel file: " + e.getMessage(), e);
        }
    }
    
    private static Object[][] convertToDataProviderFormat(List<Map<String, String>> testData) {
        Object[][] data = new Object[testData.size()][1];
        for (int i = 0; i < testData.size(); i++) {
            data[i][0] = testData.get(i);
        }
        return data;
    }
}
