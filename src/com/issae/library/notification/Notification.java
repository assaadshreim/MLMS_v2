package com.issae.library.notification;

import com.issae.library.core.Media;
import com.issae.library.core.Subject;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a notification sent to observers.
 * 
 * Contains information about media changes and can be displayed
 * in the UI or sent via email.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class Notification implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** Unique identifier for this notification */
    private final String id;
    
    /** The notification message */
    private final String message;
    
    /** The media this notification is about (can be null) */
    private final Media media;
    
    /** The subject this notification relates to (can be null) */
    private final Subject subject;
    
    /** When the notification was created */
    private final LocalDateTime timestamp;
    
    /** Whether the notification has been read */
    private boolean read;
    
    /** Type of notification */
    private NotificationType type;
    
    /**
     * Types of notifications.
     */
    public enum NotificationType {
        MEDIA_ADDED("New Media Added"),
        MEDIA_REMOVED("Media Removed"),
        MEDIA_UPDATED("Media Updated"),
        GENERAL("General Notification");
        
        private final String displayName;
        
        NotificationType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Creates a new notification with the specified details.
     * 
     * @param message The notification message
     * @param media The related media (can be null)
     * @param subject The related subject (can be null)
     */
    public Notification(String message, Media media, Subject subject) {
        this.id = UUID.randomUUID().toString();
        this.message = message;
        this.media = media;
        this.subject = subject;
        this.timestamp = LocalDateTime.now();
        this.read = false;
        this.type = determineType(message);
    }
    
    /**
     * Creates a simple notification with just a message.
     * 
     * @param message The notification message
     */
    public Notification(String message) {
        this(message, null, null);
    }
    
    /**
     * Determines the notification type based on the message content.
     */
    private NotificationType determineType(String message) {
        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("added") || lowerMessage.contains("new")) {
            return NotificationType.MEDIA_ADDED;
        } else if (lowerMessage.contains("removed") || lowerMessage.contains("deleted")) {
            return NotificationType.MEDIA_REMOVED;
        } else if (lowerMessage.contains("updated") || lowerMessage.contains("modified")) {
            return NotificationType.MEDIA_UPDATED;
        }
        return NotificationType.GENERAL;
    }
    
    /**
     * Marks this notification as read.
     */
    public void markAsRead() {
        this.read = true;
    }
    
    /**
     * Marks this notification as unread.
     */
    public void markAsUnread() {
        this.read = false;
    }
    
    // ==================== Getters ====================
    
    public String getId() {
        return id;
    }
    
    public String getMessage() {
        return message;
    }
    
    public Media getMedia() {
        return media;
    }
    
    public Subject getSubject() {
        return subject;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public boolean isRead() {
        return read;
    }
    
    public NotificationType getType() {
        return type;
    }
    
    public void setType(NotificationType type) {
        this.type = type;
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s - %s", 
            read ? "READ" : "UNREAD", 
            timestamp.toLocalTime().toString().substring(0, 5),
            message);
    }
}
