package gui;
import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AuditFrame extends JFrame {
    
    private int customerId;
    private JTable auditTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    
    public AuditFrame(int customerId) {
        this.customerId = customerId;
        
        setTitle("Booking Audit Trail");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        
        initComponents();
        loadAudit();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Title
        JLabel titleLabel = new JLabel("Booking Audit Trail", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Table columns without "Changed By"
        String[] columns = {"Audit ID", "Booking ID", "Package Name", "Old Status", "New Status", "Changed Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override 
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        auditTable = new JTable(tableModel);
        auditTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        auditTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(auditTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadAudit());
        
        buttonPanel.add(refreshButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadAudit() {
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
            
            // SQL query without "changed_by" column
            String sql = "SELECT a.audit_id, a.booking_id, p.package_name, a.old_status, a.new_status, a.changed_date " +
                        "FROM BOOKING_AUDIT a " +
                        "JOIN BOOKING b ON a.booking_id = b.booking_id " +
                        "JOIN PACKAGE p ON b.package_id = p.package_id " +
                        "WHERE b.customer_id = ? " +
                        "ORDER BY a.changed_date DESC";
            
            pst = conn.prepareStatement(sql);
            pst.setInt(1, customerId);
            rs = pst.executeQuery();
            
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                Object[] row = {
                    rs.getInt("audit_id"),
                    rs.getInt("booking_id"),
                    rs.getString("package_name"),
                    rs.getString("old_status"),
                    rs.getString("new_status"),
                    rs.getTimestamp("changed_date")
                    // Removed: rs.getString("changed_by")
                };
                tableModel.addRow(row);
            }
            
            if (!hasRecords) {
                tableModel.addRow(new Object[]{"No audit", "records", "found", "Status changes", "will appear", "here"});
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading audit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
}