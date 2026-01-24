package com.issae.library.ui;

import com.issae.library.core.*;
import com.issae.library.media.*;
import com.issae.library.media.OnlineQuiz.DifficultyLevel;
import com.issae.library.command.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Administrator panel for managing media, students, and viewing statistics.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class AdminPanel extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    private MainWindow mainWindow;
    private LibraryData libraryData;
    private CommandInvoker commandInvoker;
    
    // UI Components
    private JTabbedPane tabbedPane;
    
    // Media Management
    private JTable mediaTable;
    private DefaultTableModel mediaTableModel;
    private JComboBox<String> mediaSpecialtyFilter;
    private JComboBox<String> mediaSubjectFilter;
    
    // Student Management
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    
    // Statistics
    private JTextArea statsArea;
    private JLabel totalMediaLabel;
    private JLabel totalStudentsLabel;
    private JLabel totalSpecialtiesLabel;
    private JLabel totalSubjectsLabel;
    
    // Current data
    private List<Media> displayedMedia;
    private List<Student> displayedStudents;
    
    public AdminPanel(MainWindow mainWindow, LibraryData libraryData) {
        this.mainWindow = mainWindow;
        this.libraryData = libraryData;
        this.commandInvoker = new CommandInvoker();
        this.displayedMedia = new ArrayList<>();
        this.displayedStudents = new ArrayList<>();
        
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        
        // Header
        add(createHeader(), BorderLayout.NORTH);
        
        // Tabbed pane for different sections
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        tabbedPane.addTab("Media Management", createMediaManagementPanel());
        tabbedPane.addTab("Students", createStudentManagementPanel());
        tabbedPane.addTab("Statistics", createStatisticsPanel());
        tabbedPane.addTab("Structure", createStructurePanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Load initial data
        refreshMediaTable();
        refreshStudentTable();
        refreshStatistics();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(155, 89, 182));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Administrator Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutButton.setForeground(Color.BLACK);
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> mainWindow.showLogin());
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);
        
        return header;
    }
    
    // ==================== MEDIA MANAGEMENT ====================
    
    private JPanel createMediaManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 245, 245));
        
        // Top - Filters and Actions
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        // Filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        filterPanel.add(new JLabel("Specialty:"));
        mediaSpecialtyFilter = new JComboBox<>();
        mediaSpecialtyFilter.addItem("All Specialties");
        for (Specialty s : libraryData.getSpecialties()) {
            mediaSpecialtyFilter.addItem(s.getCode() + " - " + s.getName());
        }
        mediaSpecialtyFilter.addActionListener(e -> updateSubjectFilter());
        filterPanel.add(mediaSpecialtyFilter);
        
        filterPanel.add(Box.createHorizontalStrut(15));
        filterPanel.add(new JLabel("Subject:"));
        mediaSubjectFilter = new JComboBox<>();
        mediaSubjectFilter.addItem("All Subjects");
        mediaSubjectFilter.addActionListener(e -> refreshMediaTable());
        filterPanel.add(mediaSubjectFilter);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshMediaTable());
        filterPanel.add(Box.createHorizontalStrut(15));
        filterPanel.add(refreshBtn);
        
        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actionPanel.setOpaque(false);
        
        JButton addDocBtn = createStyledButton("Add Document", new Color(46, 204, 113));
        addDocBtn.addActionListener(e -> showAddDocumentDialog());
        
        JButton addVideoBtn = createStyledButton("Add Video", new Color(52, 152, 219));
        addVideoBtn.addActionListener(e -> showAddVideoDialog());
        
        JButton addQuizBtn = createStyledButton("Add Quiz", new Color(155, 89, 182));
        addQuizBtn.addActionListener(e -> showAddQuizDialog());
        
        JButton editBtn = createStyledButton("Edit", new Color(241, 196, 15));
        editBtn.addActionListener(e -> editSelectedMedia());
        
        JButton deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        deleteBtn.addActionListener(e -> deleteSelectedMedia());
        
        actionPanel.add(addDocBtn);
        actionPanel.add(addVideoBtn);
        actionPanel.add(addQuizBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);
        
        topPanel.add(filterPanel, BorderLayout.CENTER);
        topPanel.add(actionPanel, BorderLayout.EAST);
        
        // Media table
        String[] columns = {"ID", "Type", "Title", "Author", "Subject", "Views", "Date Added"};
        mediaTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        mediaTable = new JTable(mediaTableModel);
        mediaTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mediaTable.setRowHeight(30);
        mediaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Custom header renderer to ensure visibility
        JTableHeader header = mediaTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setBackground(new Color(155, 89, 182));
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });
        
        // Hide ID column but keep it for reference
        mediaTable.getColumnModel().getColumn(0).setMinWidth(0);
        mediaTable.getColumnModel().getColumn(0).setMaxWidth(0);
        
        JScrollPane scrollPane = new JScrollPane(mediaTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateSubjectFilter() {
        mediaSubjectFilter.removeAllItems();
        mediaSubjectFilter.addItem("All Subjects");
        
        int specIndex = mediaSpecialtyFilter.getSelectedIndex();
        if (specIndex > 0) {
            Specialty spec = libraryData.getSpecialties().get(specIndex - 1);
            for (Subject s : spec.getSubjects()) {
                mediaSubjectFilter.addItem(s.getCode() + " - " + s.getName());
            }
        } else {
            for (Subject s : libraryData.getAllSubjects()) {
                mediaSubjectFilter.addItem(s.getCode() + " - " + s.getName());
            }
        }
        
        refreshMediaTable();
    }
    
    private void refreshMediaTable() {
        displayedMedia.clear();
        mediaTableModel.setRowCount(0);
        
        int specIndex = mediaSpecialtyFilter.getSelectedIndex();
        int subIndex = mediaSubjectFilter.getSelectedIndex();
        
        List<Specialty> specialties = specIndex > 0 ? 
            List.of(libraryData.getSpecialties().get(specIndex - 1)) : 
            libraryData.getSpecialties();
        
        for (Specialty spec : specialties) {
            for (Subject subject : spec.getSubjects()) {
                // Check subject filter
                if (subIndex > 0) {
                    String selectedSubject = (String) mediaSubjectFilter.getSelectedItem();
                    if (!selectedSubject.startsWith(subject.getCode())) continue;
                }
                
                for (Media media : subject.getMediaResources()) {
                    displayedMedia.add(media);
                    mediaTableModel.addRow(new Object[]{
                        media.getId(),
                        media.getMediaType(),
                        media.getTitle(),
                        media.getAuthor(),
                        subject.getCode(),
                        media.getAccessCount(),
                        media.getDateAdded().toLocalDate().toString()
                    });
                }
            }
        }
    }
    
    private void showAddDocumentDialog() {
        // Check if subjects exist first
        List<Subject> allSubjects = libraryData.getAllSubjects();
        if (allSubjects.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No subjects available. Please create specialties and subjects first.",
                "Cannot Add Document",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Add New Document", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Fields
        JTextField titleField = new JTextField(25);
        JTextField authorField = new JTextField(25);
        JTextArea descArea = new JTextArea(3, 25);
        descArea.setLineWrap(true);
        JSpinner pageSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        JComboBox<String> formatCombo = new JComboBox<>(new String[]{"PDF", "DOCX", "TXT", "PPTX"});
        JComboBox<String> subjectCombo = new JComboBox<>();
        for (Subject s : libraryData.getAllSubjects()) {
            subjectCombo.addItem(s.getCode() + " - " + s.getName());
        }
        
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        panel.add(authorField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Pages:"), gbc);
        gbc.gridx = 1;
        panel.add(pageSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Format:"), gbc);
        gbc.gridx = 1;
        panel.add(formatCombo, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectCombo, gbc);
        
        // Buttons
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.BLACK);
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Author are required!");
                return;
            }
            
            DocumentFactory factory = new DocumentFactory();
            Document doc = factory.createDocument(title, author, descArea.getText().trim(),
                (Integer) pageSpinner.getValue(), (String) formatCombo.getSelectedItem());
            
            int selectedIdx = subjectCombo.getSelectedIndex();
            if (selectedIdx < 0 || selectedIdx >= libraryData.getAllSubjects().size()) {
                JOptionPane.showMessageDialog(dialog, "Please select a valid subject!");
                return;
            }
            Subject subject = libraryData.getAllSubjects().get(selectedIdx);
            
            // Use Command pattern
            Command addCmd = new AddMediaCommand(doc, subject);
            commandInvoker.execute(addCmd);
            libraryData.addMedia(doc);
            
            refreshMediaTable();
            refreshStatistics();
            dialog.dispose();
            
            JOptionPane.showMessageDialog(this, "Document added successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddVideoDialog() {
        // Check if subjects exist first
        List<Subject> allSubjects = libraryData.getAllSubjects();
        if (allSubjects.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No subjects available. Please create specialties and subjects first.",
                "Cannot Add Video",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Add New Video Lesson", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField titleField = new JTextField(25);
        JTextField authorField = new JTextField(25);
        JTextArea descArea = new JTextArea(3, 25);
        descArea.setLineWrap(true);
        JSpinner durationSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 600, 5));
        JComboBox<String> resCombo = new JComboBox<>(new String[]{"720p", "1080p", "4K"});
        JCheckBox subtitlesCheck = new JCheckBox("Has Subtitles");
        JComboBox<String> subjectCombo = new JComboBox<>();
        for (Subject s : libraryData.getAllSubjects()) {
            subjectCombo.addItem(s.getCode() + " - " + s.getName());
        }
        
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Instructor:"), gbc);
        gbc.gridx = 1;
        panel.add(authorField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Duration (min):"), gbc);
        gbc.gridx = 1;
        panel.add(durationSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Resolution:"), gbc);
        gbc.gridx = 1;
        panel.add(resCombo, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Options:"), gbc);
        gbc.gridx = 1;
        panel.add(subtitlesCheck, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectCombo, gbc);
        
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.BLACK);
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Instructor are required!");
                return;
            }
            
            VideoLessonFactory factory = new VideoLessonFactory();
            VideoLesson video = factory.createVideoLesson(title, author, descArea.getText().trim(),
                (Integer) durationSpinner.getValue() * 60, (String) resCombo.getSelectedItem());
            video.setHasSubtitles(subtitlesCheck.isSelected());
            
            int selectedIdx = subjectCombo.getSelectedIndex();
            if (selectedIdx < 0 || selectedIdx >= libraryData.getAllSubjects().size()) {
                JOptionPane.showMessageDialog(dialog, "Please select a valid subject!");
                return;
            }
            Subject subject = libraryData.getAllSubjects().get(selectedIdx);
            
            Command addCmd = new AddMediaCommand(video, subject);
            commandInvoker.execute(addCmd);
            libraryData.addMedia(video);
            
            refreshMediaTable();
            refreshStatistics();
            dialog.dispose();
            
            JOptionPane.showMessageDialog(this, "Video lesson added successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddQuizDialog() {
        // Check if subjects exist first
        List<Subject> allSubjects = libraryData.getAllSubjects();
        if (allSubjects.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No subjects available. Please create specialties and subjects first.",
                "Cannot Add Quiz",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Add New Online Quiz", true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField titleField = new JTextField(25);
        JTextField authorField = new JTextField(25);
        JTextArea descArea = new JTextArea(3, 25);
        descArea.setLineWrap(true);
        JSpinner questionSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100, 5));
        JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(30, 0, 180, 10));
        JSpinner passSpinner = new JSpinner(new SpinnerNumberModel(60, 0, 100, 5));
        JComboBox<DifficultyLevel> diffCombo = new JComboBox<>(DifficultyLevel.values());
        JComboBox<String> subjectCombo = new JComboBox<>();
        for (Subject s : libraryData.getAllSubjects()) {
            subjectCombo.addItem(s.getCode() + " - " + s.getName());
        }
        
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Creator:"), gbc);
        gbc.gridx = 1;
        panel.add(authorField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Questions:"), gbc);
        gbc.gridx = 1;
        panel.add(questionSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Time Limit (min):"), gbc);
        gbc.gridx = 1;
        panel.add(timeSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Passing Score (%):"), gbc);
        gbc.gridx = 1;
        panel.add(passSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Difficulty:"), gbc);
        gbc.gridx = 1;
        panel.add(diffCombo, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectCombo, gbc);
        
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.BLACK);
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Creator are required!");
                return;
            }
            
            OnlineQuizFactory factory = new OnlineQuizFactory();
            OnlineQuiz quiz = factory.createQuiz(title, author, descArea.getText().trim(),
                (Integer) questionSpinner.getValue(), (Integer) timeSpinner.getValue());
            quiz.setPassingScore((Integer) passSpinner.getValue());
            quiz.setDifficulty((DifficultyLevel) diffCombo.getSelectedItem());
            
            int selectedIdx = subjectCombo.getSelectedIndex();
            if (selectedIdx < 0 || selectedIdx >= libraryData.getAllSubjects().size()) {
                JOptionPane.showMessageDialog(dialog, "Please select a valid subject!");
                return;
            }
            Subject subject = libraryData.getAllSubjects().get(selectedIdx);
            
            Command addCmd = new AddMediaCommand(quiz, subject);
            commandInvoker.execute(addCmd);
            libraryData.addMedia(quiz);
            
            refreshMediaTable();
            refreshStatistics();
            dialog.dispose();
            
            JOptionPane.showMessageDialog(this, "Quiz added successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedMedia() {
        int row = mediaTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a media to delete.");
            return;
        }
        
        Media media = displayedMedia.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete:\n" + media.getTitle() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Subject subject = media.getSubject();
            if (subject != null) {
                Command removeCmd = new RemoveMediaCommand(media, subject);
                commandInvoker.execute(removeCmd);
            }
            libraryData.removeMedia(media);
            refreshMediaTable();
            refreshStatistics();
            JOptionPane.showMessageDialog(this, "Media deleted successfully!");
        }
    }
    
    private void editSelectedMedia() {
        int row = mediaTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a media to edit.");
            return;
        }
        
        Media media = displayedMedia.get(row);
        
        if (media instanceof Document) {
            showEditDocumentDialog((Document) media);
        } else if (media instanceof VideoLesson) {
            showEditVideoDialog((VideoLesson) media);
        } else if (media instanceof OnlineQuiz) {
            showEditQuizDialog((OnlineQuiz) media);
        } else {
            JOptionPane.showMessageDialog(this, "Unknown media type. Cannot edit.");
        }
    }
    
    private void showEditDocumentDialog(Document doc) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Edit Document", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Fields pre-filled with existing data
        JTextField titleField = new JTextField(doc.getTitle(), 25);
        JTextField authorField = new JTextField(doc.getAuthor(), 25);
        JTextArea descArea = new JTextArea(doc.getDescription(), 3, 25);
        descArea.setLineWrap(true);
        JSpinner pageSpinner = new JSpinner(new SpinnerNumberModel(doc.getPageCount(), 1, 9999, 1));
        JComboBox<String> formatCombo = new JComboBox<>(new String[]{"PDF", "DOCX", "TXT", "PPTX"});
        formatCombo.setSelectedItem(doc.getFormat());
        
        // Subject combo - select current subject
        JComboBox<String> subjectCombo = new JComboBox<>();
        int currentSubjectIdx = 0;
        List<Subject> allSubjects = libraryData.getAllSubjects();
        for (int i = 0; i < allSubjects.size(); i++) {
            Subject s = allSubjects.get(i);
            subjectCombo.addItem(s.getCode() + " - " + s.getName());
            if (doc.getSubject() != null && s.getCode().equals(doc.getSubject().getCode())) {
                currentSubjectIdx = i;
            }
        }
        subjectCombo.setSelectedIndex(currentSubjectIdx);
        
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        panel.add(authorField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Pages:"), gbc);
        gbc.gridx = 1;
        panel.add(pageSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Format:"), gbc);
        gbc.gridx = 1;
        panel.add(formatCombo, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectCombo, gbc);
        
        // Buttons
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.BLACK);
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Author are required!");
                return;
            }
            
            // Update document properties
            doc.setTitle(title);
            doc.setAuthor(author);
            doc.setDescription(descArea.getText().trim());
            doc.setPageCount((Integer) pageSpinner.getValue());
            doc.setFormat((String) formatCombo.getSelectedItem());
            
            // Handle subject change
            int selectedIdx = subjectCombo.getSelectedIndex();
            Subject newSubject = allSubjects.get(selectedIdx);
            Subject oldSubject = doc.getSubject();
            
            if (oldSubject != null && !oldSubject.getCode().equals(newSubject.getCode())) {
                oldSubject.removeMedia(doc);
                newSubject.addMedia(doc);
                doc.setSubject(newSubject);
            }
            
            refreshMediaTable();
            refreshStatistics();
            dialog.dispose();
            
            JOptionPane.showMessageDialog(this, "Document updated successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditVideoDialog(VideoLesson video) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Edit Video Lesson", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Fields pre-filled with existing data
        JTextField titleField = new JTextField(video.getTitle(), 25);
        JTextField authorField = new JTextField(video.getAuthor(), 25);
        JTextArea descArea = new JTextArea(video.getDescription(), 3, 25);
        descArea.setLineWrap(true);
        JSpinner durationSpinner = new JSpinner(new SpinnerNumberModel(video.getDurationSeconds() / 60, 1, 600, 5));
        JComboBox<String> resCombo = new JComboBox<>(new String[]{"720p", "1080p", "4K"});
        resCombo.setSelectedItem(video.getResolution());
        JCheckBox subtitlesCheck = new JCheckBox("Has Subtitles", video.hasSubtitles());
        
        // Subject combo - select current subject
        JComboBox<String> subjectCombo = new JComboBox<>();
        int currentSubjectIdx = 0;
        List<Subject> allSubjects = libraryData.getAllSubjects();
        for (int i = 0; i < allSubjects.size(); i++) {
            Subject s = allSubjects.get(i);
            subjectCombo.addItem(s.getCode() + " - " + s.getName());
            if (video.getSubject() != null && s.getCode().equals(video.getSubject().getCode())) {
                currentSubjectIdx = i;
            }
        }
        subjectCombo.setSelectedIndex(currentSubjectIdx);
        
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Instructor:"), gbc);
        gbc.gridx = 1;
        panel.add(authorField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Duration (min):"), gbc);
        gbc.gridx = 1;
        panel.add(durationSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Resolution:"), gbc);
        gbc.gridx = 1;
        panel.add(resCombo, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Options:"), gbc);
        gbc.gridx = 1;
        panel.add(subtitlesCheck, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectCombo, gbc);
        
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.BLACK);
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Instructor are required!");
                return;
            }
            
            // Update video properties
            video.setTitle(title);
            video.setAuthor(author);
            video.setDescription(descArea.getText().trim());
            video.setDurationSeconds((Integer) durationSpinner.getValue() * 60);
            video.setResolution((String) resCombo.getSelectedItem());
            video.setHasSubtitles(subtitlesCheck.isSelected());
            
            // Handle subject change
            int selectedIdx = subjectCombo.getSelectedIndex();
            Subject newSubject = allSubjects.get(selectedIdx);
            Subject oldSubject = video.getSubject();
            
            if (oldSubject != null && !oldSubject.getCode().equals(newSubject.getCode())) {
                oldSubject.removeMedia(video);
                newSubject.addMedia(video);
                video.setSubject(newSubject);
            }
            
            refreshMediaTable();
            refreshStatistics();
            dialog.dispose();
            
            JOptionPane.showMessageDialog(this, "Video lesson updated successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditQuizDialog(OnlineQuiz quiz) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Edit Online Quiz", true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Fields pre-filled with existing data
        JTextField titleField = new JTextField(quiz.getTitle(), 25);
        JTextField authorField = new JTextField(quiz.getAuthor(), 25);
        JTextArea descArea = new JTextArea(quiz.getDescription(), 3, 25);
        descArea.setLineWrap(true);
        JSpinner questionSpinner = new JSpinner(new SpinnerNumberModel(quiz.getQuestionCount(), 1, 100, 5));
        JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(quiz.getTimeLimitMinutes(), 0, 180, 10));
        JSpinner passSpinner = new JSpinner(new SpinnerNumberModel(quiz.getPassingScore(), 0, 100, 5));
        JComboBox<DifficultyLevel> diffCombo = new JComboBox<>(DifficultyLevel.values());
        diffCombo.setSelectedItem(quiz.getDifficulty());
        
        // Subject combo - select current subject
        JComboBox<String> subjectCombo = new JComboBox<>();
        int currentSubjectIdx = 0;
        List<Subject> allSubjects = libraryData.getAllSubjects();
        for (int i = 0; i < allSubjects.size(); i++) {
            Subject s = allSubjects.get(i);
            subjectCombo.addItem(s.getCode() + " - " + s.getName());
            if (quiz.getSubject() != null && s.getCode().equals(quiz.getSubject().getCode())) {
                currentSubjectIdx = i;
            }
        }
        subjectCombo.setSelectedIndex(currentSubjectIdx);
        
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Creator:"), gbc);
        gbc.gridx = 1;
        panel.add(authorField, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Questions:"), gbc);
        gbc.gridx = 1;
        panel.add(questionSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Time Limit (min):"), gbc);
        gbc.gridx = 1;
        panel.add(timeSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Passing Score (%):"), gbc);
        gbc.gridx = 1;
        panel.add(passSpinner, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Difficulty:"), gbc);
        gbc.gridx = 1;
        panel.add(diffCombo, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectCombo, gbc);
        
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.BLACK);
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Creator are required!");
                return;
            }
            
            // Update quiz properties
            quiz.setTitle(title);
            quiz.setAuthor(author);
            quiz.setDescription(descArea.getText().trim());
            quiz.setQuestionCount((Integer) questionSpinner.getValue());
            quiz.setTimeLimitMinutes((Integer) timeSpinner.getValue());
            quiz.setPassingScore((Integer) passSpinner.getValue());
            quiz.setDifficulty((DifficultyLevel) diffCombo.getSelectedItem());
            
            // Handle subject change
            int selectedIdx = subjectCombo.getSelectedIndex();
            Subject newSubject = allSubjects.get(selectedIdx);
            Subject oldSubject = quiz.getSubject();
            
            if (oldSubject != null && !oldSubject.getCode().equals(newSubject.getCode())) {
                oldSubject.removeMedia(quiz);
                newSubject.addMedia(quiz);
                quiz.setSubject(newSubject);
            }
            
            refreshMediaTable();
            refreshStatistics();
            dialog.dispose();
            
            JOptionPane.showMessageDialog(this, "Quiz updated successfully!");
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    // ==================== STUDENT MANAGEMENT ====================

    private JPanel createStudentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 245, 245));
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Registered Students");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshStudentTable());
        
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createHorizontalStrut(20));
        headerPanel.add(refreshBtn);
        
        // Student table
        String[] columns = {"ID", "Name", "Email", "Specialty", "Enrolled Subjects", "Year"};
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        studentTable = new JTable(studentTableModel);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        studentTable.setRowHeight(30);
        
        // Custom header renderer for student table
        JTableHeader studentHeader = studentTable.getTableHeader();
        studentHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        studentHeader.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setBackground(new Color(155, 89, 182));
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void refreshStudentTable() {
        displayedStudents.clear();
        studentTableModel.setRowCount(0);
        
        for (Student student : libraryData.getStudents()) {
            displayedStudents.add(student);
            studentTableModel.addRow(new Object[]{
                student.getId(),
                student.getFullName(),
                student.getEmail(),
                student.getSpecialty() != null ? student.getSpecialty().getCode() : "N/A",
                student.getEnrolledSubjects().size(),
                student.getRegistrationYear()
            });
        }
    }
    
    // ==================== STATISTICS ====================
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 245, 245));
        
        // Stats cards at top
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsPanel.setOpaque(false);
        
        totalMediaLabel = new JLabel("0");
        totalStudentsLabel = new JLabel("0");
        totalSpecialtiesLabel = new JLabel("0");
        totalSubjectsLabel = new JLabel("0");
        
        cardsPanel.add(createStatCard("Total Media", totalMediaLabel, new Color(52, 152, 219)));
        cardsPanel.add(createStatCard("Students", totalStudentsLabel, new Color(46, 204, 113)));
        cardsPanel.add(createStatCard("Specialties", totalSpecialtiesLabel, new Color(155, 89, 182)));
        cardsPanel.add(createStatCard("Subjects", totalSubjectsLabel, new Color(230, 126, 34)));
        
        // Detailed stats
        statsArea = new JTextArea();
        statsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        statsArea.setEditable(false);
        statsArea.setBackground(Color.WHITE);
        statsArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Detailed Statistics"),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        JButton refreshBtn = new JButton("Refresh Statistics");
        refreshBtn.addActionListener(e -> refreshStatistics());
        
        JButton saveDataBtn = createStyledButton("Save Data", new Color(46, 204, 113));
        saveDataBtn.addActionListener(e -> saveLibraryData());
        
        JButton exportDataBtn = createStyledButton("Export Data", new Color(52, 152, 219));
        exportDataBtn.addActionListener(e -> showExportDialog());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottomPanel.setOpaque(false);
        bottomPanel.add(saveDataBtn);
        bottomPanel.add(exportDataBtn);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(refreshBtn);
        
        panel.add(cardsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.WHITE);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(Color.WHITE);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void refreshStatistics() {
        // Get current counts
        int totalMedia = libraryData.getAllMedia().size();
        int totalStudents = libraryData.getStudents().size();
        int totalSpecialties = libraryData.getSpecialties().size();
        int totalSubjects = libraryData.getAllSubjects().size();
        
        // Update stat cards
        totalMediaLabel.setText(String.valueOf(totalMedia));
        totalStudentsLabel.setText(String.valueOf(totalStudents));
        totalSpecialtiesLabel.setText(String.valueOf(totalSpecialties));
        totalSubjectsLabel.setText(String.valueOf(totalSubjects));
        
        // Build detailed stats
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════\n");
        sb.append("              LIBRARY STATISTICS REPORT                \n");
        sb.append("═══════════════════════════════════════════════════════\n\n");
        
        // Overview
        sb.append("OVERVIEW\n");
        sb.append("───────────────────────────────────────────────────────\n");
        sb.append(String.format("  Total Media Resources: %d\n", totalMedia));
        sb.append(String.format("  Total Students: %d\n", totalStudents));
        sb.append(String.format("  Total Specialties: %d\n", totalSpecialties));
        sb.append(String.format("  Total Subjects: %d\n\n", totalSubjects));
        
        // Media by type
        int docs = 0, videos = 0, quizzes = 0;
        int totalViews = 0;
        Media mostViewed = null;
        
        for (Media m : libraryData.getAllMedia()) {
            if (m instanceof Document) docs++;
            else if (m instanceof VideoLesson) videos++;
            else if (m instanceof OnlineQuiz) quizzes++;
            
            totalViews += m.getAccessCount();
            if (mostViewed == null || m.getAccessCount() > mostViewed.getAccessCount()) {
                mostViewed = m;
            }
        }
        
        sb.append("MEDIA BY TYPE\n");
        sb.append("───────────────────────────────────────────────────────\n");
        sb.append(String.format("  [DOC] Documents: %d\n", docs));
        sb.append(String.format("  [VID] Video Lessons: %d\n", videos));
        sb.append(String.format("  [QUIZ] Online Quizzes: %d\n\n", quizzes));
        
        // Access statistics
        sb.append("ACCESS STATISTICS\n");
        sb.append("───────────────────────────────────────────────────────\n");
        sb.append(String.format("  Total Views: %d\n", totalViews));
        if (mostViewed != null) {
            sb.append(String.format("  Most Viewed: %s (%d views)\n\n", 
                mostViewed.getTitle(), mostViewed.getAccessCount()));
        }
        
        // By specialty
        sb.append("RESOURCES BY SPECIALTY\n");
        sb.append("───────────────────────────────────────────────────────\n");
        for (Specialty spec : libraryData.getSpecialties()) {
            sb.append(String.format("  %s (%s):\n", spec.getName(), spec.getCode()));
            sb.append(String.format("    - Subjects: %d\n", spec.getSubjects().size()));
            sb.append(String.format("    - Media: %d\n", spec.getMediaCount()));
            sb.append(String.format("    - Students: %d\n", spec.getStudentCount()));
        }
        
        sb.append("\n═══════════════════════════════════════════════════════\n");
        
        statsArea.setText(sb.toString());
        statsArea.setCaretPosition(0);
    }
    
    // ==================== STRUCTURE VIEW ====================
    
    private JPanel createStructurePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 245, 245));
        
        JLabel titleLabel = new JLabel("Academic Structure (Composite Pattern)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JTextArea structureArea = new JTextArea();
        structureArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        structureArea.setEditable(false);
        structureArea.setBackground(Color.WHITE);
        
        StringBuilder sb = new StringBuilder();
        sb.append("ISSAE-Cnam University\n");
        sb.append("|\n");
        
        for (int i = 0; i < libraryData.getSpecialties().size(); i++) {
            Specialty spec = libraryData.getSpecialties().get(i);
            boolean isLastSpec = (i == libraryData.getSpecialties().size() - 1);
            String specPrefix = isLastSpec ? "+-- " : "+-- ";
            String childPrefix = isLastSpec ? "    " : "|   ";
            
            sb.append(specPrefix).append("[SPEC] ").append(spec.getName())
              .append(" [").append(spec.getCode()).append("]\n");
            
            List<Subject> subjects = spec.getSubjects();
            for (int j = 0; j < subjects.size(); j++) {
                Subject subj = subjects.get(j);
                boolean isLastSubj = (j == subjects.size() - 1);
                String subjPrefix = isLastSubj ? "+-- " : "+-- ";
                
                sb.append(childPrefix).append(subjPrefix).append("[SUBJ] ")
                  .append(subj.getName()).append(" [").append(subj.getCode()).append("]")
                  .append(" - ").append(subj.getMediaCount()).append(" media\n");
            }
            
            if (!isLastSpec) sb.append("|\n");
        }
        
        structureArea.setText(sb.toString());
        
        JScrollPane scrollPane = new JScrollPane(structureArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== HELPER METHODS ====================
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    // ==================== DATA PERSISTENCE ====================
    
    private void saveLibraryData() {
        try {
            libraryData.saveData();
            JOptionPane.showMessageDialog(this,
                "Data saved successfully!",
                "Save Complete",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error saving data: " + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showExportDialog() {
        // Create export format selection dialog
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel messageLabel = new JLabel("Select export format:");
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JPanel optionsPanel = new JPanel(new GridLayout(2, 1, 5, 10));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JRadioButton xmlOption = new JRadioButton("XML Format (.xml)");
        xmlOption.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        xmlOption.setSelected(true);
        
        JRadioButton csvOption = new JRadioButton("CSV Format (.csv)");
        csvOption.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        ButtonGroup formatGroup = new ButtonGroup();
        formatGroup.add(xmlOption);
        formatGroup.add(csvOption);
        
        optionsPanel.add(xmlOption);
        optionsPanel.add(csvOption);
        
        panel.add(messageLabel, BorderLayout.NORTH);
        panel.add(optionsPanel, BorderLayout.CENTER);
        
        int result = JOptionPane.showConfirmDialog(
            this, 
            panel, 
            "Export Data", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            if (xmlOption.isSelected()) {
                exportToXML();
            } else {
                exportToCSV();
            }
        }
    }
    
    private void exportToXML() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to XML");
        chooser.setSelectedFile(new java.io.File("library_export.xml"));
        
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                libraryData.exportToXML(chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                    "Data exported to XML successfully!",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error exporting to XML: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportToCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to CSV");
        chooser.setSelectedFile(new java.io.File("library_export.csv"));
        
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                libraryData.exportToCSV(chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                    "Data exported to CSV successfully!\n(Multiple files created with _media, _students, _specialties suffixes)",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error exporting to CSV: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
