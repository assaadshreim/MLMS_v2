package com.issae.library.notification;

import com.issae.library.core.Media;
import com.issae.library.core.Student;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Simulates email notification sending.
 * 
 * Since the requirements state "Notification par email", this class
 * simulates the email sending by logging to console and optionally
 * to a file. In a real application, this would integrate with an
 * email service.
 * 
 * STRATEGY PATTERN:
 * - Can be extended with different notification strategies
 * - EmailNotifier, SMSNotifier, PushNotifier could share interface
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class EmailNotifier {
    
    private static final DateTimeFormatter FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final List<String> sentEmails;
    private final String logFilePath;
    private boolean consoleOutput;
    
    public EmailNotifier() {
        this(null);
    }
    
    public EmailNotifier(String logFilePath) {
        this.sentEmails = new ArrayList<>();
        this.logFilePath = logFilePath;
        this.consoleOutput = true;
    }
    
    /**
     * Sends a notification email about new media to a student.
     * (Simulated - logs the email content)
     * 
     * @param student The student to notify
     * @param media The new media resource
     */
    public void notifyNewMedia(Student student, Media media) {
        String emailContent = buildNewMediaEmail(student, media);
        sendEmail(student.getEmail(), "Nouvelle ressource disponible: " + media.getTitle(), emailContent);
    }
    
    /**
     * Sends a notification email to multiple students.
     * 
     * @param students List of students to notify
     * @param media The new media resource
     */
    public void notifyStudents(List<Student> students, Media media) {
        for (Student student : students) {
            notifyNewMedia(student, media);
        }
    }
    
    /**
     * Simulates sending an email.
     * 
     * @param to Recipient email address
     * @param subject Email subject
     * @param body Email body
     */
    public void sendEmail(String to, String subject, String body) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        
        StringBuilder emailLog = new StringBuilder();
        emailLog.append("\n").append("=".repeat(60)).append("\n");
        emailLog.append("[EMAIL NOTIFICATION - SIMULATED]\n");
        emailLog.append("Timestamp: ").append(timestamp).append("\n");
        emailLog.append("To: ").append(to).append("\n");
        emailLog.append("Subject: ").append(subject).append("\n");
        emailLog.append("-".repeat(60)).append("\n");
        emailLog.append(body).append("\n");
        emailLog.append("=".repeat(60)).append("\n");
        
        String logEntry = emailLog.toString();
        sentEmails.add(logEntry);
        
        if (consoleOutput) {
            System.out.println(logEntry);
        }
        
        if (logFilePath != null) {
            appendToLogFile(logEntry);
        }
    }
    
    /**
     * Builds the email content for a new media notification.
     */
    private String buildNewMediaEmail(Student student, Media media) {
        StringBuilder body = new StringBuilder();
        body.append("Cher(e) ").append(student.getFullName()).append(",\n\n");
        body.append("Une nouvelle ressource a ete ajoutee a la bibliotheque multimedia ISSAE-Cnam ");
        body.append("qui pourrait vous interesser:\n\n");
        body.append("  Titre: ").append(media.getTitle()).append("\n");
        body.append("  Type: ").append(media.getMediaType()).append("\n");
        body.append("  Auteur: ").append(media.getAuthor()).append("\n");
        body.append("  Description: ").append(media.getDescription()).append("\n\n");
        body.append("Connectez-vous a la bibliotheque pour y acceder.\n\n");
        body.append("Cordialement,\n");
        body.append("L'equipe ISSAE-Cnam\n");
        return body.toString();
    }
    
    /**
     * Appends log entry to file.
     */
    private void appendToLogFile(String content) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFilePath, true))) {
            writer.print(content);
        } catch (IOException e) {
            System.err.println("Failed to write to email log file: " + e.getMessage());
        }
    }
    
    /**
     * Gets all sent email logs.
     * 
     * @return List of email log entries
     */
    public List<String> getSentEmails() {
        return new ArrayList<>(sentEmails);
    }
    
    /**
     * Gets the count of sent emails.
     * 
     * @return Number of emails sent
     */
    public int getSentCount() {
        return sentEmails.size();
    }
    
    /**
     * Enables or disables console output.
     * 
     * @param enabled True to enable console output
     */
    public void setConsoleOutput(boolean enabled) {
        this.consoleOutput = enabled;
    }
    
    /**
     * Clears the sent emails log.
     */
    public void clearLog() {
        sentEmails.clear();
    }
}
