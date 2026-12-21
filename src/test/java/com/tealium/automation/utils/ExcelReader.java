package com.tealium.automation.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ExcelReader {

    private static final DataFormatter FORMATTER = new DataFormatter();

    private ExcelReader() {
    }

    public static Map<String, String> readRowByKey(String resourcePath, String sheetName, String dataKey) {
        try (InputStream input = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Test data file was not found: " + resourcePath);
            }
            try (Workbook workbook = new XSSFWorkbook(input)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalStateException("Sheet was not found: " + sheetName);
                }
                Row headerRow = sheet.getRow(0);
                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null) {
                        continue;
                    }
                    if (dataKey.equals(cellValue(row.getCell(0)))) {
                        return toMap(headerRow, row);
                    }
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read test data from " + resourcePath, exception);
        }
        throw new IllegalStateException("No test data row found for key: " + dataKey);
    }

    private static Map<String, String> toMap(Row headerRow, Row row) {
        Map<String, String> values = new LinkedHashMap<>();
        for (int column = 0; column < headerRow.getLastCellNum(); column++) {
            values.put(cellValue(headerRow.getCell(column)), cellValue(row.getCell(column)));
        }
        return values;
    }

    private static String cellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        return FORMATTER.formatCellValue(cell).trim();
    }
}
