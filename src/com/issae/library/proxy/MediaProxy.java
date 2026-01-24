package com.issae.library.proxy;

import com.issae.library.core.Media;
import com.issae.library.core.Student;
import com.issae.library.statistics.MediaVisitor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Proxy for Media that adds access control and logging functionality.
 * 
 * PROXY PATTERN (GoF):
 * - Controls access to the real media object
 * - Logs all access attempts
 * - Increments access count for statistics
 * - Can add permission checking
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class MediaProxy extends Media {
    
    private static final long serialVersionUID = 1L;
    
    /** The real media object being proxied */
    private final Media realMedia;
    
    /** Log of all access attempts */
    private final List<AccessLogEntry> accessLog;
    
    /**
     * Creates a proxy for the given media.
     * 
     * @param realMedia The media to proxy
     */
    public MediaProxy(Media realMedia) {
        super(realMedia.getId(), realMedia.getTitle(), realMedia.getAuthor(), realMedia.getDescription());
        this.realMedia = realMedia;
        this.accessLog = new ArrayList<>();
    }
    
    /**
     * Accesses the media content with logging.
     * 
     * @param student The student accessing the media
     * @return The media description (content)
     */
    public String accessContent(Student student) {
        // Log the access
        AccessLogEntry entry = new AccessLogEntry(
            student != null ? student.getId() : "anonymous",
            student != null ? student.getFullName() : "Anonymous",
            LocalDateTime.now()
        );
        accessLog.add(entry);
        
        // Increment access count on the real media
        realMedia.incrementAccessCount();
        
        // Simulate email notification for access logging
        logAccess(entry);
        
        // Return the content (description)
        return realMedia.getDescription();
    }
    
    /**
     * Checks if a student has permission to access this media.
     * 
     * @param student The student requesting access
     * @return true if access is allowed
     */
    public boolean canAccess(Student student) {
        if (student == null) {
            return false;
        }
        
        // Check if student is enrolled in a subject that has this media
        return student.getEnrolledSubjects().stream()
            .anyMatch(subject -> subject.getMediaResources().contains(realMedia));
    }
    
    /**
     * Gets the access log for this media.
     * 
     * @return List of access log entries
     */
    public List<AccessLogEntry> getAccessLog() {
        return new ArrayList<>(accessLog);
    }
    
    /**
     * Gets the total access count.
     * 
     * @return Number of times this media has been accessed
     */
    public int getTotalAccessCount() {
        return realMedia.getAccessCount();
    }
    
    /**
     * Gets the underlying real media object.
     * 
     * @return The proxied media
     */
    public Media getRealMedia() {
        return realMedia;
    }
    
    @Override
    public String getMediaType() {
        return realMedia.getMediaType();
    }
    
    @Override
    public String getTypeSpecificInfo() {
        return realMedia.getTypeSpecificInfo();
    }
    
    @Override
    public void open() {
        realMedia.open();
    }
    
    @Override
    public void accept(MediaVisitor visitor) {
        realMedia.accept(visitor);
    }
    
    /**
     * Logs the access (could be extended to write to file or send notifications).
     */
    private void logAccess(AccessLogEntry entry) {
        System.out.println("[ACCESS LOG] " + entry.getTimestamp() + " - " + 
            entry.getStudentName() + " accessed: " + realMedia.getTitle());
    }
    
    /**
     * Inner class representing an access log entry.
     */
    public static class AccessLogEntry implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        
        private final String studentId;
        private final String studentName;
        private final LocalDateTime timestamp;
        
        public AccessLogEntry(String studentId, String studentName, LocalDateTime timestamp) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.timestamp = timestamp;
        }
        
        public String getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public LocalDateTime getTimestamp() { return timestamp; }
        
        @Override
        public String toString() {
            return String.format("[%s] %s (ID: %s)", timestamp, studentName, studentId);
        }
    }
}
