package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import com.contactlist.models.ContactData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dynamic test data reader supporting both JSON and Excel ({@code .xlsx}) contact datasets,
 * selectable via {@code test.data.format=json|excel}.
 */
public final class TestDataReader {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

    private TestDataReader() {
    }

    /**
     * Loads all contact datasets using the configured format ({@code json} or {@code excel}).
     *
     * @return non-empty list of {@link ContactData} records
     */
    public static List<ContactData> loadContactDatasets() {
        String format = ConfigReader.getTestDataFormat().toLowerCase(Locale.ROOT);
        switch (format) {
            case "json":
                return readFromJson(ConfigReader.getTestDataJsonPath());
            case "excel":
            case "xlsx":
                return readFromExcel(ConfigReader.getTestDataExcelPath());
            default:
                throw new FrameworkException("Unsupported test.data.format: " + format);
        }
    }

    /**
     * Retrieves a single contact dataset by zero-based index.
     *
     * @param index zero-based dataset index
     * @return matching {@link ContactData}
     */
    public static ContactData getContactDataset(int index) {
        List<ContactData> datasets = loadContactDatasets();
        if (index < 0 || index >= datasets.size()) {
            throw new FrameworkException("Contact dataset index " + index + " out of bounds (size=" + datasets.size() + ")");
        }
        return datasets.get(index);
    }

    private static List<ContactData> readFromJson(String jsonPath) {
        Path path = Paths.get(jsonPath);
        if (!Files.exists(path)) {
            throw new FrameworkException("JSON test data file not found: " + path.toAbsolutePath());
        }
        try (InputStream in = Files.newInputStream(path)) {
            List<ContactData> data = OBJECT_MAPPER.readValue(in, new TypeReference<>() {
            });
            if (data == null || data.isEmpty()) {
                throw new FrameworkException("JSON test data file contains no records: " + path);
            }
            return data;
        } catch (IOException e) {
            throw new FrameworkException("Failed reading JSON test data from " + path, e);
        }
    }

    private static List<ContactData> readFromExcel(String excelPath) {
        Path path = Paths.get(excelPath);
        if (!Files.exists(path)) {
            throw new FrameworkException("Excel test data file not found: " + path.toAbsolutePath());
        }
        try (InputStream in = Files.newInputStream(path); Workbook workbook = new XSSFWorkbook(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new FrameworkException("Excel test data sheet has no header row: " + path);
            }

            Map<String, Integer> headers = new HashMap<>();
            for (int c = 0; c < headerRow.getLastCellNum(); c++) {
                String name = DATA_FORMATTER.formatCellValue(headerRow.getCell(c)).trim();
                if (!name.isEmpty()) {
                    headers.put(name, c);
                }
            }

            List<ContactData> records = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || cell(row, headers, "firstName").isEmpty()) {
                    continue;
                }
                ContactData item = new ContactData();
                item.setDatasetKey(cell(row, headers, "datasetKey"));
                item.setFirstName(cell(row, headers, "firstName"));
                item.setLastName(cell(row, headers, "lastName"));
                item.setBirthdate(cell(row, headers, "birthdate"));
                item.setEmail(cell(row, headers, "email"));
                item.setPhone(cell(row, headers, "phone"));
                item.setStreet1(cell(row, headers, "street1"));
                item.setStreet2(cell(row, headers, "street2"));
                item.setCity(cell(row, headers, "city"));
                item.setStateProvince(cell(row, headers, "stateProvince"));
                item.setPostalCode(cell(row, headers, "postalCode"));
                item.setCountry(cell(row, headers, "country"));
                item.setUpdFirstName(cell(row, headers, "updFirstName"));
                item.setUpdLastName(cell(row, headers, "updLastName"));
                item.setUpdBirthdate(cell(row, headers, "updBirthdate"));
                item.setUpdEmail(cell(row, headers, "updEmail"));
                item.setUpdPhone(cell(row, headers, "updPhone"));
                item.setUpdStreet1(cell(row, headers, "updStreet1"));
                item.setUpdStreet2(cell(row, headers, "updStreet2"));
                item.setUpdCity(cell(row, headers, "updCity"));
                item.setUpdStateProvince(cell(row, headers, "updStateProvince"));
                item.setUpdPostalCode(cell(row, headers, "updPostalCode"));
                item.setUpdCountry(cell(row, headers, "updCountry"));
                records.add(item);
            }

            if (records.isEmpty()) {
                throw new FrameworkException("Excel test data sheet contains no rows: " + path);
            }
            return records;
        } catch (IOException e) {
            throw new FrameworkException("Failed reading Excel test data from " + path, e);
        }
    }

    private static String cell(Row row, Map<String, Integer> headers, String columnName) {
        Integer idx = headers.get(columnName);
        if (idx == null) {
            return "";
        }
        return DATA_FORMATTER.formatCellValue(row.getCell(idx)).trim();
    }
}
