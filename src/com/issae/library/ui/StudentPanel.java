package com.issae.library.ui;

import com.issae.library.core.*;
import com.issae.library.media.*;
import com.issae.library.command.*;
import com.issae.library.notification.Notification;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Student panel for browsing and accessing media resources.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class StudentPanel extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    private MainWindow mainWindow;
    private LibraryData libraryData;
    private Student currentStudent;
    private CommandInvoker commandInvoker;
    
    // UI Components
    private JLabel welcomeLabel;
    private JLabel notificationBadge;
    private JComboBox<String> subjectFilter;
    private JComboBox<String> typeFilter;
    private JTextField searchField;
    private JTable mediaTable;
    private DefaultTableModel tableModel;
    private JTextArea detailsArea;
    private JPanel notificationPanel;
    private DefaultListModel<String> notificationListModel;
    
    // Current view data
    private List<Media> displayedMedia;
    
    public StudentPanel(MainWindow mainWindow, LibraryData libraryData) {
        this.mainWindow = mainWindow;
        this.libraryData = libraryData;
        this.commandInvoker = new CommandInvoker();
        this.displayedMedia = new ArrayList<>();
        
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        
        // Top header
        add(createHeader(), BorderLayout.NORTH);
        
        // Main content - split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            createLeftPanel(), createRightPanel());
        splitPane.setDividerLocation(800);
        splitPane.setResizeWeight(0.7);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Left side - Welcome message
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);
        
        welcomeLabel = new JLabel("Welcome, Student");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        
        leftPanel.add(welcomeLabel);
        
        // Center - Title
        JLabel titleLabel = new JLabel("Multimedia Library", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        
        // Right side - Notifications and Logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);
        
        // Notification button
        JButton notifButton = new JButton("Notifications");
        notifButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        notifButton.setForeground(Color.BLACK);
        notifButton.setBackground(new Color(52, 152, 219));
        notifButton.setBorderPainted(false);
        notifButton.setFocusPainted(false);
        notifButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        notifButton.addActionListener(e -> showNotifications());
        
        notificationBadge = new JLabel("0");
        notificationBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        notificationBadge.setForeground(Color.WHITE);
        notificationBadge.setBackground(new Color(231, 76, 60));
        notificationBadge.setOpaque(true);
        notificationBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutButton.setForeground(Color.BLACK);
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> mainWindow.showLogin());
        
        rightPanel.add(notifButton);
        rightPanel.add(notificationBadge);
        rightPanel.add(Box.createHorizontalStrut(10));
        rightPanel.add(logoutButton);
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 5));
        
        // Filter panel
        panel.add(createFilterPanel(), BorderLayout.NORTH);
        
        // Media table
        panel.add(createMediaTable(), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel filterTitle = new JLabel("Search & Filter");
        filterTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        filterTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Search field
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.putClientProperty("JTextField.placeholderText", "Search by title or author...");
        
        JButton searchButton = new JButton("Search");
        searchButton.setBackground(new Color(41, 128, 185));
        searchButton.setForeground(Color.BLACK);
        searchButton.setBorderPainted(false);
        searchButton.addActionListener(e -> applyFilters());
        
        searchField.addActionListener(e -> applyFilters());
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        
        // Filter dropdowns
        JPanel dropdownPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dropdownPanel.setOpaque(false);
        dropdownPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        dropdownPanel.add(new JLabel("Subject:"));
        subjectFilter = new JComboBox<>();
        subjectFilter.addItem("All Subjects");
        subjectFilter.setPreferredSize(new Dimension(200, 28));
        subjectFilter.addActionListener(e -> applyFilters());
        dropdownPanel.add(subjectFilter);
        
        dropdownPanel.add(Box.createHorizontalStrut(20));
        dropdownPanel.add(new JLabel("Type:"));
        typeFilter = new JComboBox<>(new String[]{"All Types", "Document", "Video Lesson", "Online Quiz"});
        typeFilter.setPreferredSize(new Dimension(150, 28));
        typeFilter.addActionListener(e -> applyFilters());
        dropdownPanel.add(typeFilter);
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetFilters());
        dropdownPanel.add(Box.createHorizontalStrut(20));
        dropdownPanel.add(resetButton);
        
        panel.add(filterTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(searchPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(dropdownPanel);
        
        return panel;
    }
    
    private JScrollPane createMediaTable() {
        String[] columns = {"Type", "Title", "Author", "Subject", "Views"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        mediaTable = new JTable(tableModel);
        mediaTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mediaTable.setRowHeight(35);
        mediaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Custom header renderer to ensure visibility
        JTableHeader header = mediaTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(41, 128, 185));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setBackground(new Color(41, 128, 185));
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });
        
        // Column widths
        mediaTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        mediaTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        mediaTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        mediaTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        mediaTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        
        // Selection listener
        mediaTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedMediaDetails();
            }
        });
        
        // Double-click to open
        mediaTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedMedia();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(mediaTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        return scrollPane;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 15));
        
        // Details panel
        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel detailsTitle = new JLabel("Media Details");
        detailsTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        detailsArea = new JTextArea();
        detailsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setText("Select a media item to view details...");
        
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setPreferredSize(new Dimension(350, 300));
        
        // Open button
        JButton openButton = new JButton("Open Media");
        openButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        openButton.setBackground(new Color(46, 204, 113));
        openButton.setForeground(Color.BLACK);
        openButton.setBorderPainted(false);
        openButton.setFocusPainted(false);
        openButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        openButton.addActionListener(e -> openSelectedMedia());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(openButton);
        
        detailsPanel.add(detailsTitle, BorderLayout.NORTH);
        detailsPanel.add(detailsScroll, BorderLayout.CENTER);
        detailsPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Enrolled subjects panel
        JPanel enrolledPanel = new JPanel(new BorderLayout());
        enrolledPanel.setBackground(Color.WHITE);
        enrolledPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel enrolledTitle = new JLabel("My Enrolled Subjects");
        enrolledTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        notificationListModel = new DefaultListModel<>();
        JList<String> enrolledList = new JList<>(notificationListModel);
        enrolledList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane enrolledScroll = new JScrollPane(enrolledList);
        enrolledScroll.setPreferredSize(new Dimension(350, 200));
        
        enrolledPanel.add(enrolledTitle, BorderLayout.NORTH);
        enrolledPanel.add(enrolledScroll, BorderLayout.CENTER);
        
        panel.add(detailsPanel, BorderLayout.CENTER);
        panel.add(enrolledPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Sets the current student and updates the UI.
     */
    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
        refreshStudentView();
    }
    
    /**
     * Updates all UI components based on current student.
     */
    private void refreshStudentView() {
        if (currentStudent == null) return;
        
        // Update welcome message
        welcomeLabel.setText("Welcome, " + currentStudent.getFullName());
        
        // Update notification badge
        int unread = currentStudent.getUnreadNotificationCount();
        notificationBadge.setText(String.valueOf(unread));
        notificationBadge.setVisible(unread > 0);
        
        // Update subject filter
        subjectFilter.removeAllItems();
        subjectFilter.addItem("All My Subjects");
        for (Subject s : currentStudent.getEnrolledSubjects()) {
            subjectFilter.addItem(s.getCode() + " - " + s.getName());
        }
        
        // Update enrolled subjects list
        notificationListModel.clear();
        for (Subject s : currentStudent.getEnrolledSubjects()) {
            notificationListModel.addElement("• " + s.getCode() + " - " + s.getName() + 
                " (" + s.getMediaCount() + " resources)");
        }
        
        // Load media
        applyFilters();
    }
    
    /**
     * Applies current filters and updates the media table.
     */
    private void applyFilters() {
        if (currentStudent == null) return;
        
        displayedMedia.clear();
        tableModel.setRowCount(0);
        
        String searchText = searchField.getText().toLowerCase().trim();
        int subjectIndex = subjectFilter.getSelectedIndex();
        String typeSelection = (String) typeFilter.getSelectedItem();
        
        // Get media from enrolled subjects
        for (Subject subject : currentStudent.getEnrolledSubjects()) {
            // Check subject filter
            if (subjectIndex > 0) {
                Subject selected = currentStudent.getEnrolledSubjects().get(subjectIndex - 1);
                if (!subject.equals(selected)) continue;
            }
            
            for (Media media : subject.getMediaResources()) {
                // Check type filter
                if (!"All Types".equals(typeSelection) && 
                    !media.getMediaType().equals(typeSelection)) {
                    continue;
                }
                
                // Check search text
                if (!searchText.isEmpty()) {
                    if (!media.getTitle().toLowerCase().contains(searchText) &&
                        !media.getAuthor().toLowerCase().contains(searchText)) {
                        continue;
                    }
                }
                
                // Add to table
                displayedMedia.add(media);
                tableModel.addRow(new Object[]{
                    getTypeIcon(media) + " " + media.getMediaType(),
                    media.getTitle(),
                    media.getAuthor(),
                    subject.getCode(),
                    media.getAccessCount()
                });
            }
        }
    }
    
    /**
     * Gets an icon for the media type.
     */
    private String getTypeIcon(Media media) {
        if (media instanceof Document) return "[DOC]";
        if (media instanceof VideoLesson) return "[VID]";
        if (media instanceof OnlineQuiz) return "[QUIZ]";
        return "[FILE]";
    }
    
    /**
     * Resets all filters.
     */
    private void resetFilters() {
        searchField.setText("");
        subjectFilter.setSelectedIndex(0);
        typeFilter.setSelectedIndex(0);
        applyFilters();
    }
    
    /**
     * Shows details of the selected media.
     */
    private void showSelectedMediaDetails() {
        int row = mediaTable.getSelectedRow();
        if (row >= 0 && row < displayedMedia.size()) {
            Media media = displayedMedia.get(row);
            detailsArea.setText(media.getDisplayInfo());
        }
    }
    
    /**
     * Opens the selected media using Command pattern.
     */
    private void openSelectedMedia() {
        int row = mediaTable.getSelectedRow();
        if (row >= 0 && row < displayedMedia.size()) {
            Media media = displayedMedia.get(row);
            
            // Create and execute command
            Command openCommand = new OpenMediaCommand(media, currentStudent);
            commandInvoker.execute(openCommand);
            
            // Show confirmation
            JOptionPane.showMessageDialog(this,
                "Opening: " + media.getTitle() + "\n\n" +
                "Type: " + media.getMediaType() + "\n" +
                "Author: " + media.getAuthor() + "\n\n" +
                "(In a real application, this would open the actual content)",
                "Media Opened",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh table to show updated view count
            applyFilters();
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select a media item first.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    /**
     * Shows the notifications dialog.
     */
    private void showNotifications() {
        if (currentStudent == null) return;
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Notifications", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel title = new JLabel("Your Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        DefaultListModel<String> notifModel = new DefaultListModel<>();
        for (Notification n : currentStudent.getNotifications()) {
            notifModel.addElement(n.toString());
        }
        
        JList<String> notifList = new JList<>(notifModel);
        notifList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JButton markReadButton = new JButton("Mark All as Read");
        markReadButton.addActionListener(e -> {
            currentStudent.markAllNotificationsAsRead();
            notificationBadge.setText("0");
            notificationBadge.setVisible(false);
            dialog.dispose();
        });
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(markReadButton);
        buttonPanel.add(closeButton);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(notifList), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
}
