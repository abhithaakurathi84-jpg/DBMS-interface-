package gui;

import database.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegistrationFrame extends JFrame {
    
    private JTextField nameField, emailField, phoneField, addressField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> dayCombo, monthCombo, yearCombo;
    private JButton registerButton, backButton;
    
    public RegistrationFrame() {
        setTitle("Customer Registration");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true); 
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel titleLabel = new JLabel("Register New Customer");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // Full Name
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(nameField, gbc);
        
        // Email
        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);
        
        // Phone
        gbc.gridy = 3;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Phone:"), gbc);
        phoneField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(phoneField, gbc);
        
        // Password
        gbc.gridy = 4;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);
        
        // Confirm Password
        gbc.gridy = 5;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Confirm Password:"), gbc);
        confirmPasswordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(confirmPasswordField, gbc);
        
        // Address
        gbc.gridy = 6;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Address:"), gbc);
        addressField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(addressField, gbc);
        
        // Date of Birth
        gbc.gridy = 7;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Date of Birth:"), gbc);
        
        JPanel dobPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        
        String[] days = new String[31];
        for (int i = 0; i < 31; i++) days[i] = String.valueOf(i + 1);
        dayCombo = new JComboBox<>(days);
        
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        monthCombo = new JComboBox<>(months);
        
        String[] years = new String[80];
        for (int i = 0; i < 80; i++) years[i] = String.valueOf(2024 - i);
        yearCombo = new JComboBox<>(years);
        
        dobPanel.add(dayCombo);
        dobPanel.add(monthCombo);
        dobPanel.add(yearCombo);
        
        gbc.gridx = 1;
        mainPanel.add(dobPanel, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        registerButton = new JButton("Register");
        registerButton.addActionListener(e -> performRegistration());
        
        backButton = new JButton("Back to Login");
        backButton.addActionListener(e -> backToLogin());
        
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        
        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        add(scrollPane);
    }
    
    private void performRegistration() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String address = addressField.getText().trim();
        
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String dob = yearCombo.getSelectedItem() + "-" + 
                    String.format("%02d", monthCombo.getSelectedIndex() + 1) + "-" +
                    String.format("%02d", Integer.parseInt((String)dayCombo.getSelectedItem()));
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            String sql = "INSERT INTO CUSTOMER (name, email, phone, password, address, date_of_birth) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, phone);
            pst.setString(4, password);
            pst.setString(5, address);
            pst.setString(6, dob);
            
            int result = pst.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                backToLogin();
            }
            
            pst.close();
                    } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "Email already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void backToLogin() {
        this.dispose();
        new LoginFrame().setVisible(true);
    }
}
