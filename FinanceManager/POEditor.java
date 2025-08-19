package FinanceManager;

import javax.swing.*;
import java.util.*;

public class POEditor {

    public static void editPO(JFrame parentFrame, JTable table, FinanceManager financeManager) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(parentFrame, "Please select a PO to edit.");
            return;
        }

        String poId = table.getValueAt(row, 0).toString();
        String itemId = table.getValueAt(row, 2).toString(); 
        String[] editableOptions = {"Supplier_ID", "Quantity"};
        String columnToEdit = (String) JOptionPane.showInputDialog(
                parentFrame,
                "Select the field you want to edit:",
                "Edit Field",
                JOptionPane.PLAIN_MESSAGE,
                null,
                editableOptions,
                editableOptions[0]);

        if (columnToEdit == null) return;

        int columnIndex = columnToEdit.equals("Supplier_ID") ? 3 : 4;
        String newValue = null;

        if (columnToEdit.equals("Supplier_ID")) {

            String itemType = DataLoader.getItemTypeByItemId(itemId);
            if (itemType.isEmpty()) {
                JOptionPane.showMessageDialog(parentFrame, "Item type not found for Item ID: " + itemId);
                return;
            }


            Map<String, String> supplierMap = DataLoader.getSuppliersByItemType(itemType);
            if (supplierMap.isEmpty()) {
                JOptionPane.showMessageDialog(parentFrame, "No suppliers found for Item ID: " + itemId);
                return;
            }


            String[] displayOptions = supplierMap.entrySet().stream()
                    .map(entry -> entry.getKey() + " - " + entry.getValue())
                    .toArray(String[]::new);

            String selected = (String) JOptionPane.showInputDialog(
                    parentFrame,
                    "Select new supplier for Item ID: " + itemId,
                    "Supplier Selection",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    displayOptions,
                    displayOptions[0]);

            if (selected != null) {
                newValue = selected.split(" - ")[0]; 


                financeManager.editPO(poId, columnIndex, newValue);


                double unitPrice = DataLoader.getUnitPrice(itemId, newValue);
                financeManager.editPO(poId, 5, String.format("%.2f", unitPrice));
            }

        } else {
            newValue = JOptionPane.showInputDialog(parentFrame, "Enter new value for Quantity:");
            if (newValue != null && !newValue.trim().isEmpty()) {
                financeManager.editPO(poId, columnIndex, newValue.trim());
            }
        }


        if (parentFrame instanceof PurchaseOrderFrame) {
            ((PurchaseOrderFrame) parentFrame).reloadTable();
        }

        JOptionPane.showMessageDialog(parentFrame, columnToEdit + " updated successfully.");
    }
}
