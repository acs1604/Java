package FinanceManager;

import java.util.List;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.LinkedHashMap;
import main.CSVUtils;
import main.FilePath;


public class DataLoader {

public static List<String[]> readCSV(String filePath) {
    try {
        return CSVUtils.readAll(filePath);
    } catch (IOException e) {
        e.printStackTrace();
        return new ArrayList<>();
    }
}

public static List<String[]> readPendingOnly(String filePath) {
    List<String[]> allRows = readCSV(filePath);
    List<String[]> filteredRows = new ArrayList<>();
    if (allRows.isEmpty()) return filteredRows;

    filteredRows.add(allRows.get(0)); 

    for (int i = 1; i < allRows.size(); i++) {
        String[] row = allRows.get(i);
        if (row.length > 7 && "PENDING".equalsIgnoreCase(row[7].trim())) {
            filteredRows.add(row);
        }
    }
    return filteredRows;
}

public static void writeCSV(String filePath, List<String[]> data) {
    try {
        CSVUtils.writeAll(filePath, data);
    } catch (IOException e) {
        e.printStackTrace();
    }
}
    
public static double getUnitPrice(String itemId, String supplierId) {
    List<String[]> priceRows = readCSV(FilePath.getItemPrice());
    for (int i = 1; i < priceRows.size(); i++) {
        String[] row = priceRows.get(i);
        if (row.length >= 4 && row[1].equals(itemId) && row[2].equals(supplierId)) {
            try {
                return Double.parseDouble(row[3]);
            } catch (NumberFormatException ignored) {}
        }
    }
    return 0.0;
}

public static String getItemTypeByItemId(String itemId) {
    List<String[]> itemPriceRows = readCSV(FilePath.getItemPrice());
    for (int i = 1; i < itemPriceRows.size(); i++) {
        String[] row = itemPriceRows.get(i);
        if (row.length >= 2 && row[1].equals(itemId)) {
           
            return getItemTypeFromSupplier(row[2]);
        }
    }
    return "";
}

public static String getItemTypeFromSupplier(String supplierId) {
    List<String[]> supplierRows = readCSV(FilePath.getSupplier());
    for (int i = 1; i < supplierRows.size(); i++) {
        String[] row = supplierRows.get(i);
        if (row.length >= 3 && row[0].equals(supplierId)) {
            return row[2]; 
        }
    }
    return "";
}
public static Map<String, String> getSuppliersByItemType(String itemType) {
    Map<String, String> suppliers = new LinkedHashMap<>();
    List<String[]> rows = readCSV(FilePath.getSupplier());
    for (int i = 1; i < rows.size(); i++) {
        String[] row = rows.get(i);
        if (row.length >= 3 && row[2].equalsIgnoreCase(itemType)) {
            suppliers.put(row[0], row[1]);
        }
    }
    return suppliers;
}

}
