package com.issae.library.decorator;

import com.issae.library.core.Media;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Decorator that adds access logging functionality to media.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class AccessLoggedMediaDecorator extends MediaDecorator {
    
    private static final long serialVersionUID = 1L;
    
    private final List<String> accessLog;
    
    public AccessLoggedMediaDecorator(Media media) {
        super(media);
        this.accessLog = new ArrayList<>();
    }
    
    @Override
    public void incrementAccessCount() {
        String logEntry = LocalDateTime.now() + " - Access recorded";
        accessLog.add(logEntry);
        decoratedMedia.incrementAccessCount();
    }
    
    /**
     * Logs an access with user information.
     * 
     * @param userId The user ID
     * @param userName The user name
     */
    public void logAccess(String userId, String userName) {
        String logEntry = String.format("%s - User: %s (ID: %s)", 
            LocalDateTime.now(), userName, userId);
        accessLog.add(logEntry);
        decoratedMedia.incrementAccessCount();
    }
    
    /**
     * Gets the access log.
     * 
     * @return List of access log entries
     */
    public List<String> getAccessLog() {
        return new ArrayList<>(accessLog);
    }
    
    /**
     * Gets the most recent access entries.
     * 
     * @param count Number of entries to return
     * @return List of recent entries
     */
    public List<String> getRecentAccesses(int count) {
        int start = Math.max(0, accessLog.size() - count);
        return new ArrayList<>(accessLog.subList(start, accessLog.size()));
    }
    
    @Override
    public String getTypeSpecificInfo() {
        return decoratedMedia.getTypeSpecificInfo() + " | Logged Accesses: " + accessLog.size();
    }
}
