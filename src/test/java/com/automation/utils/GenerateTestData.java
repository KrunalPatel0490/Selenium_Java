package com.automation.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class GenerateTestData {
    
    public static void main(String[] args) {
        String filePath = "src/test/resources/testdata/TestData.xlsx";
        String sheetName = "LoginTestData";
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "TestCaseID", "Description", "Username", "Password", 
                "ExpectedErrorMessage", "ValidCredentials"
            };
            
            // Set header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // Create headers
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Test data rows
            Object[][] testData = {
                // Test Case ID, Description, Username, Password, Expected Error Message, Valid Credentials
                {"TC001", "Valid login with correct credentials", "student", "Password123", "", true},
                {"TC002", "Invalid username with valid password", "invalidUser", "Password123", "Your username is invalid", false},
                {"TC003", "Valid username with invalid password", "student", "wrongPassword", "Your password is invalid", false},
                {"TC004", "Empty username", "", "Password123", "Your username is invalid", false},
                {"TC005", "Empty password", "student", "", "Your password is invalid", false},
                {"TC006", "Empty username and password", "", "", "Your username is invalid", false}
            };
            
            // Fill data
            int rowNum = 1;
            for (Object[] data : testData) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < data.length; i++) {
                    if (data[i] instanceof String) {
                        row.createCell(i).setCellValue((String) data[i]);
                    } else if (data[i] instanceof Boolean) {
                        row.createCell(i).setCellValue((Boolean) data[i]);
                    }
                }
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Write the output to a file
            File file = new File(filePath);
            file.getParentFile().mkdirs();
            try (FileOutputStream fileOut = new FileOutputStream(file)) {
                workbook.write(fileOut);
                System.out.println("Test data Excel file has been generated at: " + file.getAbsolutePath());
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
