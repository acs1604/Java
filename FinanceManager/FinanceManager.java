/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FinanceManager;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import main.Session;
import main.FilePath;

public class FinanceManager {

    private String userId = Session.getUserId ();
    private String username = Session.getName ();
    private String role = Session.getRole ();

    public FinanceManager (String userId, String username) {
        
    }

    public void approvePO (String poId, boolean approved) {
        List<String[]> allRows = DataLoader.readCSV (FilePath.getPO ());

        if (allRows.size () < 2) {
            return;
        }

        String[] header = allRows.get (0);
        List<String[]> updatedRows = new ArrayList<> ();
        updatedRows.add (header);

        for (int i = 1; i < allRows.size (); i++) {
            String[] row = allRows.get (i);
            if (row[0].equals (poId)) {
                row[7] = approved ? "APPROVED" : "REJECTED"; 

            }
            updatedRows.add (row);
        }

        DataLoader.writeCSV (FilePath.getPO (), updatedRows);
    }

    public void processPayment (String poId) {
        List<String[]> allPOs = DataLoader.readCSV (FilePath.getPO ());
        for (String[] row : allPOs) {
            if (row[0].equals (poId) && row[7].equals ("APPROVED") && row[8].equals ("RECEIVED")) {

                System.out.println ("Processing payment for PO " + poId);

            }
        }
    }

    public void generateFinancialReport () {
        List<String[]> allPOs = DataLoader.readCSV (FilePath.getPO ());
        Map<String, Integer> supplierTotals = new HashMap<> ();
        for (String[] row : allPOs) {
            String supplier = row[3];
            int quantity = Integer.parseInt (row[4]);
            supplierTotals.put (supplier, supplierTotals.getOrDefault (supplier, 0) + quantity);
        }

        System.out.println ("Financial Report:");
        supplierTotals.forEach ((supplier, total) -> System.out.println (supplier + ": " + total + " units"));
    }

    public void editPO (String poId, int columnIndex, String newValue) {
        List<String[]> allRows = DataLoader.readCSV (FilePath.getPO ());

        if (allRows.size () < 2) {
            return;
        }

        String[] header = allRows.get (0);
        List<String[]> updatedRows = new ArrayList<> ();
        updatedRows.add (header);

        for (int i = 1; i < allRows.size (); i++) {
            String[] row = allRows.get (i);
            if (row[0].equals (poId)) {
                if (columnIndex >= 0 && columnIndex < row.length) {
                    row[columnIndex] = newValue;
                    System.out.println ("Updated PO " + poId + ": Column " + columnIndex + " → " + newValue);
                }
            }
            updatedRows.add (row);
        }

        DataLoader.writeCSV (FilePath.getPO (), updatedRows);
    }

    public static void markAsPaid(String poId) {
        List<String[]> allRows = DataLoader.readCSV(FilePath.getPO ());
        if (allRows.size() < 2) return;
        String[] header = allRows.get(0);
        List<String[]> updatedRows = new ArrayList<>();
        updatedRows.add(header);
        for (int i = 1; i < allRows.size(); i++) {
        String[] row = allRows.get(i);
        if (row[0].equals(poId)) {
            if (row.length < 11) {
                String[] extended = new String[11];
                System.arraycopy(row, 0, extended, 0, row.length);
                row = extended;
            }
            row[10] = "PAID";
        }
        updatedRows.add(row);
     }

        DataLoader.writeCSV(FilePath.getPO (), updatedRows);
     }

}
