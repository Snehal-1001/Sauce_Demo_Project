package com.saucedemo.utilities;


import java.io.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;

public class ExcelUtiles {

    public static Object[][] getData(String excelPath, String sheetName) throws IOException {
        File file = new File(excelPath);
        FileInputStream fs = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fs);
        XSSFSheet sheet = workbook.getSheet(sheetName);

        int rowCount = sheet.getPhysicalNumberOfRows() - 1; // exclude header
        int colCount = sheet.getRow(0).getPhysicalNumberOfCells();

        Object[][] data = new Object[rowCount][colCount];

        for (int i = 1; i <= rowCount; i++) { // start from row 1
            Row row = sheet.getRow(i);
            for (int j = 0; j < colCount; j++) {
                Cell cell = row.getCell(j);

                if (cell == null) {
                    data[i-1][j] = "";
                } else {
                    switch (cell.getCellType()) {
                        case STRING:
                            data[i-1][j] = cell.getStringCellValue();
                            break;
                        case NUMERIC:
                            data[i-1][j] = String.valueOf((int)cell.getNumericCellValue());
                            break;
                        case BOOLEAN:
                            data[i-1][j] = String.valueOf(cell.getBooleanCellValue());
                            break;
                        default:
                            data[i-1][j] = "";
                            break;
                    }
                }
            }
        }

        workbook.close();
        return data;
    }
}


/*import java.io.*;
import org.apache.poi.xssf.usermodel.*;

public class ExcelUtiles {
    public static Object[][] getData(String excelPath, String sheetName) throws IOException {
        File file = new File(excelPath);
        FileInputStream fs = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fs);
        XSSFSheet sheet = workbook.getSheet(sheetName);

        int colCount = sheet.getRow(0).getPhysicalNumberOfCells();
        Object[][] data = new Object[1][colCount];  // Only one data row

        // Skip header (row index 0), so start from row index 1
        for (int j = 0; j < colCount; j++) {
            data[0][j] = sheet.getRow(1).getCell(j).getStringCellValue();
        }

        workbook.close();
        return data;
    }
}
*/