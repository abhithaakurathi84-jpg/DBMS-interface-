package gui;

import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PackageFrame extends JFrame {

    private final int customerId;
    private final String customerName;
    private JTable packageTable;
    private DefaultTableModel tableModel;
    private JButton bookButton, refreshButton, detailsButton;

    public PackageFrame(int customerId, String customerName) {
        this.customerId = customerId;
        this.customerName = customerName;

        setTitle("Available Tour Packages");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(true);

        initComponents();
        loadPackages();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Available Tour Packages", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Package ID","Package Name","Destination","Duration (Days)","Price (₹)","Type","Capacity"};
        tableModel = new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int r,int c){return false;} };

        packageTable = new JTable(tableModel);
        packageTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        packageTable.setRowHeight(25);
        mainPanel.add(new JScrollPane(packageTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        bookButton = new JButton("Book Selected Package");
        bookButton.addActionListener(e -> bookPackage());

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadPackages());

        detailsButton = new JButton("View Destination Details");
        detailsButton.addActionListener(e -> showDestinationDetails());

        buttonPanel.add(bookButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(detailsButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void loadPackages() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "SELECT p.package_id,p.package_name," +
                 "d.destination_name,d.country,d.description,d.best_season,d.average_rating," +
                 "p.duration_days,p.price,p.package_type,p.capacity " +
                 "FROM PACKAGE p JOIN DESTINATION d ON p.destination_id=d.destination_id " +
                 "ORDER BY p.package_id");
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("package_id"),
                    rs.getString("package_name"),
                    rs.getString("destination_name"),
                    rs.getInt("duration_days"),
                    "₹" + rs.getDouble("price"),
                    rs.getString("package_type"),
                    rs.getInt("capacity")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading packages: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDestinationDetails() {
        int row = packageTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a package!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int packageId = (int) tableModel.getValueAt(row, 0);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "SELECT d.* FROM DESTINATION d JOIN PACKAGE p ON d.destination_id=p.destination_id WHERE p.package_id=?")) {
            pst.setInt(1, packageId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    new DestinationDetailsDialog(
                        this,
                        rs.getString("destination_name"),
                        rs.getString("country"),
                        rs.getString("description"),
                        rs.getString("best_season"),
                        String.valueOf(rs.getBigDecimal("average_rating"))
                    ).setVisible(true);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bookPackage() {
        int row = packageTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a package!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int packageId = (int) tableModel.getValueAt(row, 0);
        String packageName = (String) tableModel.getValueAt(row, 1);
        double price = Double.parseDouble(tableModel.getValueAt(row, 4).toString().replace("₹", ""));
        new BookingDialog(this, customerId, packageId, packageName, price).setVisible(true);
    }
}
