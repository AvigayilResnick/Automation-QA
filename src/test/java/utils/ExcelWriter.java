package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;


public class ExcelWriter {

    public static void writeCartResult(List<CartItem> items, double expectedTotal, double actualTotal, String filePath) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Cart Result");

        int rowIndex = 0;

        // שורה ראשונה – כותרות
        Row header = sheet.createRow(rowIndex++);
        header.createCell(0).setCellValue("Product Name");
        header.createCell(1).setCellValue("Unit Price");
        header.createCell(2).setCellValue("Quantity");
        header.createCell(3).setCellValue("Line Total");

        // שורות המוצרים
        for (CartItem item : items) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(item.getName());
            row.createCell(1).setCellValue(item.getUnitPrice());
            row.createCell(2).setCellValue(item.getQuantity());
            //.createCell(3).setCellValue(item.getLineTotal());
        }

        // שורת סכומים
        Row totalRow = sheet.createRow(rowIndex++);
        totalRow.createCell(0).setCellValue("Expected Total");
        totalRow.createCell(1).setCellValue(expectedTotal);

        Row actualRow = sheet.createRow(rowIndex++);
        actualRow.createCell(0).setCellValue("Actual Total (from site)");
        actualRow.createCell(1).setCellValue(actualTotal);

        Row resultRow = sheet.createRow(rowIndex++);
        resultRow.createCell(0).setCellValue("Result");
        resultRow.createCell(1).setCellValue(
                Math.abs(expectedTotal - actualTotal) < 0.01 ? "PASS" : "FAIL"
        );

        // כתיבה לקובץ
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write Excel file", e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                // מתעלמים
            }
        }
    }
}