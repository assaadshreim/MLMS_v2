package com.issae.library.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.issae.library.notification.MediaObserver;
import com.issae.library.notification.Notification;

/**
 * Represents a student user in the library system.
 * 
 * Students can:
 * - Browse and access media resources
 * - Subscribe to subjects for notifications (Observer pattern)
 * - Have access controlled by the Proxy pattern
 * 
 * Design Patterns:
 * - Observer: Implements MediaObserver to receive notifications
 * - Serializable: For persistence support
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class Student implements MediaObserver, Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** Unique identifier for this student */
    private final String id;
    
    /** Student's first name */
    private String firstName;
    
    /** Student's last name */
    private String lastName;
    
    /** Email address for notifications */
    private String email;
    
    /** Student's specialty */
    private Specialty specialty;
    
    /** List of subjects the student is enrolled in */
    private List<Subject> enrolledSubjects;
    
    /** List of pending notifications */
    private List<Notification> notifications;
    
    /** Indicates if email notifications are enabled */
    private boolean emailNotificationsEnabled;
    
    /** Student's registration year */
    private int registrationYear;
    
    /**
     * Creates a new Student with the specified details.
     * 
     * @param firstName Student's first name
     * @param lastName Student's last name
     * @param email Student's email address
     */
    public Student(String firstName, String lastName, String email) {
        this.id = UUID.randomUUID().toString();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.enrolledSubjects = new ArrayList<>();
        this.notifications = new ArrayList<>();
        this.emailNotificationsEnabled = true;
        this.registrationYear = java.time.Year.now().getValue();
    }
    
    /**
     * Creates a Student with explicit ID (for import/deserialization).
     * 
     * @param id Existing unique identifier
     * @param firstName Student's first name
     * @param lastName Student's last name
     * @param email Student's email address
     */
    public Student(String id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.enrolledSubjects = new ArrayList<>();
        this.notifications = new ArrayList<>();
        this.emailNotificationsEnabled = true;
        this.registrationYear = java.time.Year.now().getValue();
    }
    
    /**
     * Gets the student's full name.
     * 
     * @return First name and last name combined
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Enrolls the student in a subject.
     * Automatically subscribes for notifications.
     * 
     * @param subject The subject to enroll in
     */
    public void enrollInSubject(Subject subject) {
        if (!enrolledSubjects.contains(subject)) {
            enrolledSubjects.add(subject);
            subject.addObserver(this);
        }
    }
    
    /**
     * Unenrolls the student from a subject.
     * Automatically unsubscribes from notifications.
     * 
     * @param subject The subject to unenroll from
     */
    public void unenrollFromSubject(Subject subject) {
        if (enrolledSubjects.remove(subject)) {
            subject.removeObserver(this);
        }
    }
    
    /**
     * Checks if the student is enrolled in a subject.
     * 
     * @param subject The subject to check
     * @return true if enrolled
     */
    public boolean isEnrolledIn(Subject subject) {
        return enrolledSubjects.contains(subject);
    }
    
    /**
     * Checks if the student has access to a specific media.
     * Students can access media from their enrolled subjects.
     * 
     * @param media The media to check access for
     * @return true if the student can access the media
     */
    public boolean hasAccessTo(Media media) {
        Subject mediaSubject = media.getSubject();
        if (mediaSubject == null) {
            return true; // Media without subject is accessible to all
        }
        return enrolledSubjects.contains(mediaSubject);
    }
    
    // ==================== Observer Pattern Implementation ====================
    
    @Override
    public void onMediaAdded(Media media, Subject subject) {
        String message = String.format("New %s added to %s: %s", 
            media.getMediaType(), subject.getName(), media.getTitle());
        Notification notification = new Notification(message, media, subject);
        notifications.add(notification);
        
        // Simulate email notification
        if (emailNotificationsEnabled) {
            sendEmailNotification(notification);
        }
        
        System.out.println("[Student: " + getFullName() + "] " + message);
    }
    
    @Override
    public void onMediaRemoved(Media media, Subject subject) {
        String message = String.format("%s removed from %s: %s", 
            media.getMediaType(), subject.getName(), media.getTitle());
        Notification notification = new Notification(message, media, subject);
        notifications.add(notification);
        
        System.out.println("[Student: " + getFullName() + "] " + message);
    }
    
    @Override
    public void onMediaUpdated(Media media, Subject subject) {
        String message = String.format("%s updated in %s: %s", 
            media.getMediaType(), subject.getName(), media.getTitle());
        Notification notification = new Notification(message, media, subject);
        notifications.add(notification);
        
        System.out.println("[Student: " + getFullName() + "] " + message);
    }
    
    @Override
    public String getObserverId() {
        return id;
    }
    
    @Override
    public String getObserverName() {
        return getFullName();
    }
    
    /**
     * Simulates sending an email notification.
     * In a real system, this would use an email service.
     * 
     * @param notification The notification to send
     */
    private void sendEmailNotification(Notification notification) {
        System.out.println("[EMAIL to " + email + "] " + notification.getMessage());
    }
    
    /**
     * Gets unread notifications count.
     * 
     * @return Number of unread notifications
     */
    public int getUnreadNotificationCount() {
        return (int) notifications.stream().filter(n -> !n.isRead()).count();
    }
    
    /**
     * Marks all notifications as read.
     */
    public void markAllNotificationsAsRead() {
        notifications.forEach(Notification::markAsRead);
    }
    
    /**
     * Clears all notifications.
     */
    public void clearNotifications() {
        notifications.clear();
    }
    
    // ==================== Getters and Setters ====================
    
    public String getId() {
        return id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Specialty getSpecialty() {
        return specialty;
    }
    
    public void setSpecialty(Specialty specialty) {
        this.specialty = specialty;
    }
    
    public List<Subject> getEnrolledSubjects() {
        return Collections.unmodifiableList(enrolledSubjects);
    }
    
    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
    
    public boolean isEmailNotificationsEnabled() {
        return emailNotificationsEnabled;
    }
    
    public void setEmailNotificationsEnabled(boolean emailNotificationsEnabled) {
        this.emailNotificationsEnabled = emailNotificationsEnabled;
    }
    
    public int getRegistrationYear() {
        return registrationYear;
    }
    
    public void setRegistrationYear(int registrationYear) {
        this.registrationYear = registrationYear;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student student = (Student) obj;
        return id.equals(student.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Student[%s] %s <%s>", id.substring(0, 8), getFullName(), email);
    }
}
