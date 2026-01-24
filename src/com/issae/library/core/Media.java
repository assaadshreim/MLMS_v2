package com.issae.library.core;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

import com.issae.library.statistics.MediaVisitor;

/**
 * Abstract base class for all media resources in the library.
 * 
 * This class serves as the Product in the Factory Method pattern and
 * the Element in the Visitor pattern. It defines the common interface
 * and attributes for all media types (Document, VideoLesson, OnlineQuiz).
 * 
 * Design Decisions:
 * - Implements Serializable for binary persistence
 * - Uses UUID for unique identification across serialization cycles
 * - Maintains hit count for statistics (used by Proxy pattern)
 * - Supports Visitor pattern for report generation without polluting domain logic
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public abstract class Media implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** Unique identifier for this media resource */
    private final String id;
    
    /** Title of the media resource */
    private String title;
    
    /** Author or creator of the content */
    private String author;
    
    /** Brief description of the content */
    private String description;
    
    /** Date when the media was added to the library */
    private final LocalDateTime dateAdded;
    
    /** Date of last modification */
    private LocalDateTime lastModified;
    
    /** The subject this media belongs to */
    private Subject subject;
    
    /** Number of times this media has been accessed */
    private int accessCount;
    
    /** File path or URL to the actual content */
    private String resourcePath;
    
    /**
     * Protected constructor for use by subclasses and factories.
     * Generates a unique ID and sets the creation timestamp.
     * 
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     */
    protected Media(String title, String author, String description) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.author = author;
        this.description = description;
        this.dateAdded = LocalDateTime.now();
        this.lastModified = this.dateAdded;
        this.accessCount = 0;
    }
    
    /**
     * Protected constructor with explicit ID (for deserialization/import).
     * 
     * @param id Existing unique identifier
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     */
    protected Media(String id, String title, String author, String description) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.description = description;
        this.dateAdded = LocalDateTime.now();
        this.lastModified = this.dateAdded;
        this.accessCount = 0;
    }
    
    /**
     * Returns the type of this media for display and filtering purposes.
     * Implemented by each concrete subclass.
     * 
     * @return String representation of the media type
     */
    public abstract String getMediaType();
    
    /**
     * Returns detailed information specific to this media type.
     * Template method allowing subclasses to provide type-specific details.
     * 
     * @return Formatted string with type-specific information
     */
    public abstract String getTypeSpecificInfo();
    
    /**
     * Opens/accesses the media content.
     * Each subclass implements its specific access behavior.
     * Note: Actual access should go through MediaProxy for hit counting.
     */
    public abstract void open();
    
    /**
     * Accepts a visitor for the Visitor pattern.
     * Enables statistical operations without modifying this class.
     * 
     * @param visitor The visitor to accept
     */
    public abstract void accept(MediaVisitor visitor);
    
    /**
     * Increments the access count. Called by the Proxy.
     */
    public void incrementAccessCount() {
        this.accessCount++;
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Returns a formatted display string for UI presentation.
     * 
     * @return Formatted media information
     */
    public String getDisplayInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(getMediaType().toUpperCase()).append(" ===\n");
        sb.append("Title: ").append(title).append("\n");
        sb.append("Author: ").append(author).append("\n");
        sb.append("Description: ").append(description).append("\n");
        sb.append("Added: ").append(dateAdded).append("\n");
        sb.append("Views: ").append(accessCount).append("\n");
        sb.append(getTypeSpecificInfo());
        return sb.toString();
    }
    
    // ==================== Getters and Setters ====================
    
    public String getId() {
        return id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
        this.lastModified = LocalDateTime.now();
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
        this.lastModified = LocalDateTime.now();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
        this.lastModified = LocalDateTime.now();
    }
    
    public LocalDateTime getDateAdded() {
        return dateAdded;
    }
    
    public LocalDateTime getLastModified() {
        return lastModified;
    }
    
    public Subject getSubject() {
        return subject;
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
        this.lastModified = LocalDateTime.now();
    }
    
    public int getAccessCount() {
        return accessCount;
    }
    
    public String getResourcePath() {
        return resourcePath;
    }
    
    public void setResourcePath(String resourcePath) {
        this.resourcePath = resourcePath;
        this.lastModified = LocalDateTime.now();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Media media = (Media) obj;
        return id.equals(media.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("%s [%s] - %s by %s", 
            getMediaType(), id.substring(0, 8), title, author);
    }
}
