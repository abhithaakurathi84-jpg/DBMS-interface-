package gui;

import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentFrame extends JFrame {
    
    private int customerId;
    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JButton makePaymentButton, refreshButton, backButton, closeButton;
    
    public PaymentFrame(int customerId) {
        this.customerId = customerId;
        
        setTitle("Payment Status");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        
        initComponents();
        loadPayments();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Title
        JLabel titleLabel = new JLabel("Payment Status", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"Payment ID", "Booking ID", "Package Name", "Payment Date", "Amount (₹)", "Payment Method", "Transaction ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        paymentTable = new JTable(tableModel);
        paymentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        paymentTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(paymentTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        makePaymentButton = new JButton("Make Payment");
        makePaymentButton.addActionListener(e -> openPaymentDialog());
        
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadPayments());
        
        backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> backToDashboard());
        
        closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(makePaymentButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadPayments() {
        tableModel.setRowCount(0);
        
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String sql = "SELECT pay.payment_id, pay.booking_id, pkg.package_name, pay.payment_date, pay.amount, pay.payment_method, pay.transaction_id " +
                        "FROM PAYMENT pay " +
                        "JOIN BOOKING b ON pay.booking_id = b.booking_id " +
                        "JOIN PACKAGE pkg ON b.package_id = pkg.package_id " +
                        "WHERE b.customer_id = ? " +
                        "ORDER BY pay.payment_date DESC";
            
            pst = conn.prepareStatement(sql);
            pst.setInt(1, customerId);
            rs = pst.executeQuery();
            
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                Object[] row = {
                    rs.getInt("payment_id"),
                    rs.getInt("booking_id"),
                    rs.getString("package_name"),
                    rs.getTimestamp("payment_date"),
                    "₹" + String.format("%.2f", rs.getDouble("amount")),
                    rs.getString("payment_method"),
                    rs.getString("transaction_id")
                };
                tableModel.addRow(row);
            }
            
            if (!hasRecords) {
                tableModel.addRow(new Object[]{"No payments", "found", "Please make", "a payment", "to see", "records here", ""});
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading payments: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                System.out.println("Error closing resources: " + ex.getMessage());
            }
        }
    }
    
    private void openPaymentDialog() {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String sql = "SELECT b.booking_id, p.package_name, b.total_amount, b.status " +
                        "FROM BOOKING b " +
                        "JOIN PACKAGE p ON b.package_id = p.package_id " +
                        "WHERE b.customer_id = ? AND b.status != 'Cancelled' " +
                        "AND b.booking_id NOT IN (SELECT booking_id FROM PAYMENT) " +
                        "ORDER BY b.booking_date DESC";
            
            pst = conn.prepareStatement(sql);
            pst.setInt(1, customerId);
            rs = pst.executeQuery();
            
            List<String> bookingList = new ArrayList<>();
            Map<String, Integer> bookingMap = new HashMap<>();
            Map<String, Double> amountMap = new HashMap<>();
            
            while (rs.next()) {
                int bookingId = rs.getInt("booking_id");
                String packageName = rs.getString("package_name");
                double amount = rs.getDouble("total_amount");
                String status = rs.getString("status");
                
                String display = "Booking #" + bookingId + " - " + packageName + " (₹" + String.format("%.2f", amount) + ") - Status: " + status;
                bookingList.add(display);
                bookingMap.put(display, bookingId);
                amountMap.put(display, amount);
            }
            
            if (bookingList.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No unpaid bookings found!\n\nYou can make payments for:\n• Bookings with 'Pending' or 'Confirmed' status\n• Bookings that don't have existing payments", 
                    "No Bookings Available", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            String selected = (String) JOptionPane.showInputDialog(this, 
                "Select booking to pay for:", "Make Payment", 
                JOptionPane.QUESTION_MESSAGE, null, 
                bookingList.toArray(), bookingList.get(0));
            
            if (selected != null && !selected.trim().isEmpty()) {
                int bookingId = bookingMap.get(selected);
                double amount = amountMap.get(selected);
                
                // Confirm payment
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Confirm Payment:\n\nBooking: " + selected + 
                    "\nAmount: ₹" + String.format("%.2f", amount) + 
                    "\n\nProceed with payment?", 
                    "Confirm Payment", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    String[] methods = {"Credit Card", "Debit Card", "UPI", "Net Banking", "Cash"};
                    String method = (String) JOptionPane.showInputDialog(this, 
                        "Select payment method:", "Payment Method", 
                        JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
                    
                    if (method != null && !method.trim().isEmpty()) {
                        makePayment(bookingId, amount, method);
                    } else {
                        JOptionPane.showMessageDialog(this, "Payment method not selected!", "Cancelled", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Database Error: " + ex.getMessage() + 
                "\n\nPlease try again later.", 
                "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                System.out.println("Error closing resources: " + ex.getMessage());
            }
        }
    }
    
    private void makePayment(int bookingId, double amount, String method) {
        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement updatePst = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Start transaction
            conn.setAutoCommit(false);
            
            String transactionId = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            // Insert payment record
            String sql = "INSERT INTO PAYMENT (booking_id, amount, payment_method, transaction_id) VALUES (?, ?, ?, ?)";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, bookingId);
            pst.setDouble(2, amount);
            pst.setString(3, method);
            pst.setString(4, transactionId);
            
            int result = pst.executeUpdate();
            
            if (result > 0) {
                // Update booking status to Confirmed
                String updateSql = "UPDATE BOOKING SET status = 'Confirmed' WHERE booking_id = ?";
                updatePst = conn.prepareStatement(updateSql);
                updatePst.setInt(1, bookingId);
                updatePst.executeUpdate();
                
                // Commit transaction
                conn.commit();
                
                JOptionPane.showMessageDialog(this, 
                    " Payment Successful!\n\n" +
                    " Amount: ₹" + String.format("%.2f", amount) + 
                    "\n Transaction ID: " + transactionId + 
                    "\n Method: " + method + 
                    "\n\n Your booking is now confirmed!", 
                    "Payment Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh the payments table
                loadPayments();
            } else {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Payment failed! Please try again.", "Payment Failed", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException ex) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException rollbackEx) {
                System.out.println("Rollback failed: " + rollbackEx.getMessage());
            }
            
            JOptionPane.showMessageDialog(this, 
                "Payment Processing Error: " + ex.getMessage() + 
                "\n\nPlease check:\n1. Database connection\n2. Sufficient funds\n3. Payment gateway availability", 
                "Payment Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (pst != null) pst.close();
                if (updatePst != null) updatePst.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException ex) {
                System.out.println("Error closing resources: " + ex.getMessage());
            }
        }
    }
    
    private void backToDashboard() {
        this.dispose();
    }
}