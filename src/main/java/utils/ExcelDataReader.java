package utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import models.DeptIndentTestData;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads multi-row Department Indent test scenarios from Excel (.xlsx/.xls) or CSV.
 *
 * Expected columns:
 * User id | Password | Indent Store | Supply Store | Priority | items | isReturnRequired | returnItems | returnReason
 * Continuation rows with blank User id append additional items / returnItems to the active scenario.
 */
public final class ExcelDataReader {

    private ExcelDataReader() {
    }

    public static Object[][] loadDeptIndentData(String filePathOrResource, String sheetName) {
        List<List<String>> rows = filePathOrResource.toLowerCase().endsWith(".csv")
                ? readCsvRows(filePathOrResource)
                : readExcelRows(filePathOrResource, sheetName);

        if (rows.isEmpty()) {
            throw new IllegalStateException("No rows found in test data file: " + filePathOrResource);
        }

        Map<String, Integer> headerIndex = mapHeaders(rows.get(0));
        List<DeptIndentTestData> scenarios = new ArrayList<>();
        DeptIndentTestData current = null;

        for (int r = 1; r < rows.size(); r++) {
            List<String> row = rows.get(r);
            String userId = getCell(row, headerIndex, "User id", 0);

            if (!userId.isEmpty()) {
                current = new DeptIndentTestData();
                current.setUsername(userId);
                current.setPassword(decodePasswordIfBase64(getCell(row, headerIndex, "Password", 1)));
                current.setIndentStore(getCell(row, headerIndex, "Indent Store", 2));
                current.setSupplyStore(getCell(row, headerIndex, "Supply Store", 3));
                current.setPriority(getCell(row, headerIndex, "Priority", 4));
                current.setPerformReturn(Boolean.parseBoolean(getCell(row, headerIndex, "isReturnRequired", 6)));
                current.setReturnReason(getCell(row, headerIndex, "returnReason", 8));
                scenarios.add(current);
            }

            if (current == null) {
                continue;
            }

            parseItemCell(getCell(row, headerIndex, "items", 5), current, false);
            parseItemCell(getCell(row, headerIndex, "returnItems", 7), current, true);
        }

        Object[][] matrix = new Object[scenarios.size()][1];
        for (int i = 0; i < scenarios.size(); i++) {
            matrix[i][0] = scenarios.get(i);
        }
        return matrix;
    }

    private static List<List<String>> readExcelRows(String filePathOrResource, String sheetName) {
        List<List<String>> result = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (InputStream is = openStream(filePathOrResource);
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = (sheetName != null && !sheetName.isBlank())
                    ? workbook.getSheet(sheetName)
                    : workbook.getSheetAt(0);
            if (sheet == null) {
                sheet = workbook.getSheetAt(0);
            }

            int maxCols = 0;
            for (Row row : sheet) {
                if (row.getLastCellNum() > maxCols) {
                    maxCols = row.getLastCellNum();
                }
            }

            for (Row row : sheet) {
                List<String> cells = new ArrayList<>();
                boolean hasValue = false;
                for (int c = 0; c < maxCols; c++) {
                    Cell cell = row.getCell(c, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    String val = cell == null ? "" : formatter.formatCellValue(cell).trim();
                    if (!val.isEmpty()) {
                        hasValue = true;
                    }
                    cells.add(val);
                }
                if (hasValue) {
                    result.add(cells);
                }
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read Excel file: " + filePathOrResource, e);
        }
    }

    private static List<List<String>> readCsvRows(String filePathOrResource) {
        List<List<String>> result = new ArrayList<>();
        try (InputStream is = openStream(filePathOrResource);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                result.add(splitCsvLine(line));
            }
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read CSV file: " + filePathOrResource, e);
        }
    }

    private static List<String> splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }

    private static InputStream openStream(String filePathOrResource) throws IOException {
        Path directPath = Paths.get(filePathOrResource);
        if (Files.exists(directPath)) {
            return Files.newInputStream(directPath);
        }
        InputStream cp = ExcelDataReader.class.getClassLoader().getResourceAsStream(filePathOrResource);
        if (cp != null) {
            return cp;
        }
        throw new IllegalArgumentException("Test data file not found on filesystem or classpath: " + filePathOrResource);
    }

    private static Map<String, Integer> mapHeaders(List<String> headerRow) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < headerRow.size(); i++) {
            map.put(headerRow.get(i).trim().toLowerCase(), i);
        }
        return map;
    }

    private static String getCell(List<String> row, Map<String, Integer> headers, String headerName, int fallbackIdx) {
        Integer idx = headers.get(headerName.toLowerCase());
        int col = idx != null ? idx : fallbackIdx;
        if (col < 0 || col >= row.size()) {
            return "";
        }
        return row.get(col).trim();
    }

    private static void parseItemCell(String rawCell, DeptIndentTestData target, boolean isReturn) {
        if (rawCell == null || rawCell.isBlank()) {
            return;
        }
        for (String entry : rawCell.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split(":");
            String code = parts[0].trim();
            int qty = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 1;
            int issueQty = parts.length > 2 ? Integer.parseInt(parts[2].trim()) : qty;
            if (isReturn) {
                target.applyReturnQty(code, qty);
            } else {
                target.addOrUpdateItem(code, qty, issueQty);
            }
        }
    }

    /**
     * Decodes Base64 passwords (such as MjAwMQ== or QWthc2hAMTExMQ==) while leaving plain passwords untouched.
     */
    static String decodePasswordIfBase64(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.length() % 4 != 0 || !trimmed.matches("^[A-Za-z0-9+/]+={0,2}$")) {
            return trimmed;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(trimmed);
            for (byte b : decoded) {
                if (b < 32 || b > 126) {
                    return trimmed;
                }
            }
            return new String(decoded, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return trimmed;
        }
    }
}
