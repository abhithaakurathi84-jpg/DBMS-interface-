package gui;

import database.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class BookingDialog extends JDialog {
    
    private int customerId;
    private int packageId;
    private String packageName;
    private double price;
    
    private JTextField travelDateField;
    private JSpinner peopleSpinner;
    private JLabel totalAmountLabel;
    private JButton confirmButton, cancelButton;
    
    public BookingDialog(Frame parent, int customerId, int packageId, 
                         String packageName, double price) {
        super(parent, "Book Package", true);
        this.customerId = customerId;
        this.packageId = packageId;
        this.packageName = packageName;
        this.price = price;
        
        setSize(450, 350);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel titleLabel = new JLabel("Book: " + packageName);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        gbc.gridwidth = 1;
        
        // Travel date
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Travel Date (YYYY-MM-DD):"), gbc);
        
        travelDateField = new JTextField();
        travelDateField.setText(getDefaultTravelDate());
        gbc.gridx = 1;
        mainPanel.add(travelDateField, gbc);
        
        // People count
        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Number of People:"), gbc);
        
        peopleSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        peopleSpinner.addChangeListener(e -> updateTotalAmount());
        gbc.gridx = 1;
        mainPanel.add(peopleSpinner, gbc);
        
        // Price per person
        gbc.gridy = 3;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Price per Person:"), gbc);
        
        JLabel priceLabel = new JLabel("₹" + price);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 1;
        mainPanel.add(priceLabel, gbc);
        
        // Total amount
        gbc.gridy = 4;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Total Amount:"), gbc);
        
        totalAmountLabel = new JLabel("₹" + price);
        totalAmountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 1;
        mainPanel.add(totalAmountLabel, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        confirmButton = new JButton("Confirm Booking");
        confirmButton.addActionListener(e -> confirmBooking());
        
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private String getDefaultTravelDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, 7);
        return new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
    }
    
    private void updateTotalAmount() {
        int people = (int) peopleSpinner.getValue();
        double total = price * people;
        totalAmountLabel.setText("₹" + total);
    }
    
    private void confirmBooking() {
        String travelDate = travelDateField.getText().trim();
        
        if (travelDate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a travel date!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!travelDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Please enter date in YYYY-MM-DD format!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int numberOfPeople = (int) peopleSpinner.getValue();
        double totalAmount = price * numberOfPeople;
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            String sql = "INSERT INTO BOOKING (customer_id, package_id, travel_date, number_of_people, total_amount, status) " +
                         "VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, customerId);
            pst.setInt(2, packageId);
            pst.setString(3, travelDate);
            pst.setInt(4, numberOfPeople);
            pst.setDouble(5, totalAmount);
            pst.setString(6, "Pending");
            
            int result = pst.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                        "Booking successful!\nTotal Amount: ₹" + totalAmount,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
            
            pst.close();
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error creating booking: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
