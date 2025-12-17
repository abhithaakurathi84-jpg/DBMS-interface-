package gui;

import database.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ProfileFrame extends JFrame {

    private final int customerId;
    private JTextField nameField, emailField, phoneField, addressField;
    private JLabel dobLabel, registrationLabel;
    private JButton updateButton, refreshButton;

    public ProfileFrame(int customerId) {
        this.customerId = customerId;

        setTitle("My Profile");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(true);

        initComponents();
        loadProfile();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2;
        mainPanel.add(titleLabel, gbc);
        gbc.gridwidth=1;

        gbc.gridy=1; gbc.gridx=0; mainPanel.add(new JLabel("Name:"), gbc);
        nameField = new JTextField(20); gbc.gridx=1; mainPanel.add(nameField, gbc);

        gbc.gridy=2; gbc.gridx=0; mainPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(20); emailField.setEditable(false); gbc.gridx=1; mainPanel.add(emailField, gbc);

        gbc.gridy=3; gbc.gridx=0; mainPanel.add(new JLabel("Phone:"), gbc);
        phoneField = new JTextField(20); gbc.gridx=1; mainPanel.add(phoneField, gbc);

        gbc.gridy=4; gbc.gridx=0; mainPanel.add(new JLabel("Address:"), gbc);
        addressField = new JTextField(20); gbc.gridx=1; mainPanel.add(addressField, gbc);

        gbc.gridy=5; gbc.gridx=0; mainPanel.add(new JLabel("Date of Birth:"), gbc);
        dobLabel = new JLabel(); gbc.gridx=1; mainPanel.add(dobLabel, gbc);

        gbc.gridy=6; gbc.gridx=0; mainPanel.add(new JLabel("Registration Date:"), gbc);
        registrationLabel = new JLabel(); gbc.gridx=1; mainPanel.add(registrationLabel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        updateButton = new JButton("Update Profile");
        updateButton.addActionListener(e -> updateProfile());

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadProfile());

        buttonPanel.add(updateButton);
        buttonPanel.add(refreshButton);

        gbc.gridy=7; gbc.gridx=0; gbc.gridwidth=2;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void loadProfile() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM CUSTOMER WHERE customer_id=?")) {
            pst.setInt(1, customerId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    nameField.setText(rs.getString("name"));
                    emailField.setText(rs.getString("email"));
                    phoneField.setText(rs.getString("phone"));
                    addressField.setText(rs.getString("address"));
                    dobLabel.setText(String.valueOf(rs.getDate("date_of_birth")));
                    registrationLabel.setText(String.valueOf(rs.getTimestamp("registration_date")));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProfile() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("UPDATE CUSTOMER SET name=?, phone=?, address=? WHERE customer_id=?")) {
            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, address);
            pst.setInt(4, customerId);
            if (pst.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
