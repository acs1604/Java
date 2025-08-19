package FinanceManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import main.FilePath;

public class ReportGenerator extends JFrame {

    private JTextArea reportArea;

    public ReportGenerator () {
        setTitle ("Financial Report");
        setSize (500, 400);
        setLocationRelativeTo (null);
        setDefaultCloseOperation (JFrame.DISPOSE_ON_CLOSE);
        initComponents ();
        loadReport ();
    }

    private void initComponents () {
        reportArea = new JTextArea ();
        reportArea.setEditable (false);
        reportArea.setFont (new Font ("Monospaced", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane (reportArea);
        add (scrollPane);
    }

    private void loadReport () {
        List<String[]> allPOs = DataLoader.readCSV (FilePath.getPO ());
        if (allPOs.size () < 2) {
            reportArea.setText ("No PurchaseOrder data available.");
            return;
        }

        double totalApproved = 0;
        double totalPending = 0;
        double totalRejected = 0;

        for (int i = 1; i < allPOs.size (); i++) {
            String[] row = allPOs.get (i);
            try {
                int quantity = Integer.parseInt (row[4].trim ());
                double unitPrice = Double.parseDouble (row[5].trim ());
                double amount = quantity * unitPrice;
                String status = row[7].trim ();

                switch (status.toUpperCase ()) {
                    case "RECEIVED":
                        totalApproved += amount;
                        break;
                    case "PENDING":
                        totalPending += amount;
                        break;
                    case "REJECTED":
                        totalRejected += amount;
                        break;
                }
            } catch (Exception e) {
  
            }
        }

        StringBuilder report = new StringBuilder ();
        report.append ("==== Financial Report Summary ====\n");
        report.append (String.format ("Total Received Amount: RM %.2f\n", totalApproved));
        report.append (String.format ("Total Pending Amount : RM %.2f\n", totalPending));
        report.append (String.format ("Total Rejected Amount: RM %.2f\n", totalRejected));
        report.append ("==================================\n\n");

        List<String[]> salesRows = DataLoader.readCSV (FilePath.getSales ());
        if (salesRows.size () < 2) {
            report.append ("No sales data available.\n");
        } else {
            report.append ("====== Sales Summary by Salesman ======\n");
            java.util.Map<String, Double> salesByPerson = new java.util.HashMap<> ();

            for (int i = 1; i < salesRows.size (); i++) {
                String[] row = salesRows.get (i);
                if (row.length >= 5) {
                    try {
                        String salesman = row[1].trim ();
                        double sp = Double.parseDouble (row[3].trim ());
                        int qty = Integer.parseInt (row[4].trim ());
                        double amount = sp * qty;
                        salesByPerson.put (salesman, salesByPerson.getOrDefault (salesman, 0.0) + amount);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            for (Map.Entry<String, Double> entry : salesByPerson.entrySet ()) {
                report.append (String.format ("Salesman %s: RM %.2f\n", entry.getKey (), entry.getValue ()));
            }
            report.append ("=======================================\n");
        }

        reportArea.setText (report.toString ());
    }

    public static void main (String[] args) {
        SwingUtilities.invokeLater (() -> new ReportGenerator ().setVisible (true));
    }
}
