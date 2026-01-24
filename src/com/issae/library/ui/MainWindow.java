package com.issae.library.ui;

import com.issae.library.core.*;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window providing login and navigation.
 * Entry point for the GUI application.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class MainWindow extends JFrame {
    
    private static final long serialVersionUID = 1L;
    
    // Application data
    private LibraryData libraryData;
    private Student currentStudent;
    private boolean isAdmin;
    
    // UI Components
    private JPanel mainPanel;
    private CardLayout cardLayout;
    
    // Panels
    private JPanel loginPanel;
    private StudentPanel studentPanel;
    private AdminPanel adminPanel;
    
    /**
     * Creates the main application window.
     */
    public MainWindow() {
        initializeData();
        initializeUI();
    }
    
    /**
     * Initializes data from XML.
     */
    private void initializeData() {
        libraryData = new LibraryData();
        
        // Load students from universite.xml
        libraryData.loadFromUniversiteXML();
        
        // Load sample media data for subjects (required since XML only has students)
        libraryData.loadSampleData();
    }
    
    /**
     * Initializes the user interface.
     */
    private void initializeUI() {
        setTitle("ISSAE-Cnam Multimedia Library");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default
        }
        
        // Create card layout for switching between panels
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create panels
        loginPanel = createLoginPanel();
        studentPanel = new StudentPanel(this, libraryData);
        adminPanel = new AdminPanel(this, libraryData);
        
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(studentPanel, "STUDENT");
        mainPanel.add(adminPanel, "ADMIN");
        
        add(mainPanel);
        
        // Show login panel first
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    /**
     * Creates the login panel.
     */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(41, 128, 185));
        
        JPanel loginBox = new JPanel();
        loginBox.setLayout(new BoxLayout(loginBox, BoxLayout.Y_AXIS));
        loginBox.setBackground(Color.WHITE);
        loginBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        
        // Title
        JLabel titleLabel = new JLabel("ISSAE-Cnam Library");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(41, 128, 185));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Multimedia Resource Center");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // === Username/Password Login Section ===
        JLabel credentialsLabel = new JLabel("Login with Credentials:");
        credentialsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        credentialsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel credPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        credPanel.setBackground(Color.WHITE);
        credPanel.setMaximumSize(new Dimension(300, 70));
        
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JTextField usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        credPanel.add(userLabel);
        credPanel.add(usernameField);
        credPanel.add(passLabel);
        credPanel.add(passwordField);
        
        JButton credLoginBtn = new JButton("Login");
        credLoginBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        credLoginBtn.setBackground(new Color(46, 204, 113));
        credLoginBtn.setForeground(Color.BLACK);
        credLoginBtn.setFocusPainted(false);
        credLoginBtn.setBorderPainted(false);
        credLoginBtn.setMaximumSize(new Dimension(300, 35));
        credLoginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        credLoginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        credLoginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            Student student = libraryData.authenticate(username, password);
            if (student != null) {
                currentStudent = student;
                isAdmin = false;
                studentPanel.setCurrentStudent(currentStudent);
                cardLayout.show(mainPanel, "STUDENT");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Invalid username or password.",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // Admin button
        JButton adminButton = new JButton("Login as Administrator");
        adminButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminButton.setBackground(new Color(155, 89, 182));
        adminButton.setForeground(Color.BLACK);
        adminButton.setFocusPainted(false);
        adminButton.setBorderPainted(false);
        adminButton.setMaximumSize(new Dimension(300, 40));
        adminButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        adminButton.addActionListener(e -> {
            isAdmin = true;
            currentStudent = null;
            cardLayout.show(mainPanel, "ADMIN");
        });
        
        // Add components
        loginBox.add(titleLabel);
        loginBox.add(Box.createVerticalStrut(5));
        loginBox.add(subtitleLabel);
        loginBox.add(Box.createVerticalStrut(30));
        
        // Credentials section
        loginBox.add(credentialsLabel);
        loginBox.add(Box.createVerticalStrut(10));
        loginBox.add(credPanel);
        loginBox.add(Box.createVerticalStrut(10));
        loginBox.add(credLoginBtn);
        loginBox.add(Box.createVerticalStrut(20));
        
        // Separator
        loginBox.add(new JSeparator());
        loginBox.add(Box.createVerticalStrut(15));
        loginBox.add(adminButton);
        
        panel.add(loginBox);
        return panel;
    }
    
    /**
     * Shows the login panel.
     */
    public void showLogin() {
        currentStudent = null;
        isAdmin = false;
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    /**
     * Gets the library data.
     */
    public LibraryData getLibraryData() {
        return libraryData;
    }
    
    /**
     * Main entry point.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}
