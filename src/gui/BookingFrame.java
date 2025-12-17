package gui;
import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class BookingFrame extends JFrame {

    private final int customerId;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private JButton cancelButton, refreshButton;

    public BookingFrame(int customerId) {
        this.customerId = customerId;

        setTitle("My Bookings");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(true);

        initComponents();
        autoCompletePastTrips(); 
        loadBookings();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel titleLabel = new JLabel("My Bookings", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] cols = {"Booking ID","Package Name","Booking Date","Travel Date","People","Total Amount (₹)","Status"};
        tableModel = new DefaultTableModel(cols, 0){ @Override public boolean isCellEditable(int r,int c){return false;} };

        bookingTable = new JTable(tableModel);
        bookingTable.setRowHeight(25);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mainPanel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        cancelButton = new JButton("Cancel Booking");
        cancelButton.addActionListener(e -> cancelBooking());

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> { autoCompletePastTrips(); loadBookings(); });

        buttonPanel.add(cancelButton);
        buttonPanel.add(refreshButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    // Automatically mark trips as Completed when travel_date has passed
    private void autoCompletePastTrips() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "UPDATE BOOKING SET status='Completed' " +
                 "WHERE customer_id=? AND status NOT IN ('Completed','Cancelled') AND travel_date < CURDATE()")) {
            pst.setInt(1, customerId);
            pst.executeUpdate(); // trigger will log audit
        } catch (SQLException ignored) { /* keep UI responsive */ }
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "SELECT b.booking_id,p.package_name,b.booking_date,b.travel_date,b.number_of_people,b.total_amount,b.status " +
                 "FROM BOOKING b JOIN PACKAGE p ON b.package_id=p.package_id " +
                 "WHERE b.customer_id=? ORDER BY b.booking_date DESC")) {
            pst.setInt(1, customerId);
            try (ResultSet rs = pst.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    tableModel.addRow(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getString("package_name"),
                        rs.getTimestamp("booking_date"),
                        rs.getDate("travel_date"),
                        rs.getInt("number_of_people"),
                        "₹" + String.format("%.2f", rs.getDouble("total_amount")),
                        rs.getString("status")
                    });
                }
                if (!any) {
                    tableModel.addRow(new Object[]{"No bookings","found","","","","",""});
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading bookings: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void cancelBooking() {
        int row = bookingTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a booking to cancel!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object first = tableModel.getValueAt(row, 0);
        if (!(first instanceof Integer)) {
            JOptionPane.showMessageDialog(this, "No cancellable booking in selection!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int bookingId = (int) first;
        String status = tableModel.getValueAt(row, 6).toString();
        LocalDate travelDate = LocalDate.parse(tableModel.getValueAt(row, 3).toString());

        if (!status.equalsIgnoreCase("Pending") && !status.equalsIgnoreCase("Confirmed")) {
            JOptionPane.showMessageDialog(this, "Only Pending/Confirmed bookings can be cancelled.", "Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (travelDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Past trips cannot be cancelled.", "Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this, "Cancel this booking?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement chk = conn.prepareStatement("SELECT COUNT(*) FROM PAYMENT WHERE booking_id=?")) {
                chk.setInt(1, bookingId);
                try (ResultSet crs = chk.executeQuery()) {
                    crs.next();
                    if (crs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "This booking has a payment and cannot be cancelled here.\nContact support for refund.", "Blocked", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try (PreparedStatement pst = conn.prepareStatement("UPDATE BOOKING SET status='Cancelled' WHERE booking_id=?")) {
                pst.setInt(1, bookingId);
                int res = pst.executeUpdate();
                if (res > 0) {
                    JOptionPane.showMessageDialog(this, "Booking cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    loadBookings(); 
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error cancelling: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
