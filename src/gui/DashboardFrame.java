package gui;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    
    private int customerId;
    private String customerName;
    
    public DashboardFrame(int customerId, String customerName) {
        this.customerId = customerId;
        this.customerName = customerName;
        
        setTitle("Tourism Management - Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Header
        JLabel welcomeLabel = new JLabel("Welcome, " + customerName + "!", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);
        
        // Menu Panel
        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton packagesButton = new JButton("View Tour Packages");
        packagesButton.setFont(new Font("Arial", Font.BOLD, 14));
        packagesButton.addActionListener(e -> openPackages());
        
        JButton bookingsButton = new JButton("My Bookings");
        bookingsButton.setFont(new Font("Arial", Font.BOLD, 14));
        bookingsButton.addActionListener(e -> openBookings());
        
        JButton paymentButton = new JButton("Payment Status");
        paymentButton.setFont(new Font("Arial", Font.BOLD, 14));
        paymentButton.addActionListener(e -> openPayments());
        
        JButton auditButton = new JButton("Booking Audit");
        auditButton.setFont(new Font("Arial", Font.BOLD, 14));
        auditButton.addActionListener(e -> openAudit());
        
        JButton profileButton = new JButton("My Profile");
        profileButton.setFont(new Font("Arial", Font.BOLD, 14));
        profileButton.addActionListener(e -> openProfile());
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.addActionListener(e -> logout());
        
        menuPanel.add(packagesButton);
        menuPanel.add(bookingsButton);
        menuPanel.add(paymentButton);
        menuPanel.add(auditButton);
        menuPanel.add(profileButton);
        menuPanel.add(logoutButton);
        
        mainPanel.add(menuPanel, BorderLayout.CENTER);
        
        // Footer
        JLabel footerLabel = new JLabel("Customer ID: " + customerId, JLabel.CENTER);
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        footerLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        mainPanel.add(footerLabel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void openPackages() {
        new PackageFrame(customerId, customerName).setVisible(true);
    }
    
    private void openBookings() {
        new BookingFrame(customerId).setVisible(true);
    }
    
    private void openPayments() {
        new PaymentFrame(customerId).setVisible(true);
    }
    
    private void openAudit() {
        new AuditFrame(customerId).setVisible(true);
    }
    
    private void openProfile() {
        new ProfileFrame(customerId).setVisible(true);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
