package com.issae.library.core;

import com.issae.library.composite.AcademicComponent;
import com.issae.library.notification.MediaObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents an academic subject (course) in the library system.
 * 
 * Subject is a LEAF in the Composite pattern - it cannot have children
 * but contains media resources and students.
 * 
 * Subject is also an OBSERVABLE in the Observer pattern - it notifies
 * enrolled students when media is added, removed, or updated.
 * 
 * Design Patterns:
 * - Composite: Leaf element in the academic hierarchy
 * - Observer: Observable that notifies students of changes
 * - Serializable: For persistence support (via AcademicComponent)
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class Subject implements AcademicComponent {
    
    private static final long serialVersionUID = 1L;
    
    /** Unique identifier for this subject */
    private final String id;
    
    /** Subject name (e.g., "Object-Oriented Programming") */
    private String name;
    
    /** Subject code (e.g., "CS101") */
    private String code;
    
    /** Description of the subject */
    private String description;
    
    /** Credits/ECTS for this subject */
    private int credits;
    
    /** The specialty this subject belongs to */
    private Specialty specialty;
    
    /** Media resources associated with this subject */
    private List<Media> mediaResources;
    
    /** Observers (students) subscribed to this subject */
    private transient List<MediaObserver> observers;
    
    /**
     * Creates a new Subject with the specified details.
     * 
     * @param name Subject name
     * @param code Subject code
     * @param description Subject description
     */
    public Subject(String name, String code, String description) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.code = code;
        this.description = description;
        this.credits = 3;
        this.mediaResources = new ArrayList<>();
        this.observers = new ArrayList<>();
    }
    
    /**
     * Creates a Subject with explicit ID (for import/deserialization).
     * 
     * @param id Existing unique identifier
     * @param name Subject name
     * @param code Subject code
     * @param description Subject description
     */
    public Subject(String id, String name, String code, String description) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.credits = 3;
        this.mediaResources = new ArrayList<>();
        this.observers = new ArrayList<>();
    }
    
    // ==================== Media Management ====================
    
    /**
     * Adds a media resource to this subject.
     * Notifies all subscribed observers.
     * 
     * @param media The media to add
     */
    public void addMedia(Media media) {
        if (!mediaResources.contains(media)) {
            mediaResources.add(media);
            media.setSubject(this);
            notifyMediaAdded(media);
        }
    }
    
    /**
     * Removes a media resource from this subject.
     * Notifies all subscribed observers.
     * 
     * @param media The media to remove
     * @return true if the media was removed
     */
    public boolean removeMedia(Media media) {
        if (mediaResources.remove(media)) {
            media.setSubject(null);
            notifyMediaRemoved(media);
            return true;
        }
        return false;
    }
    
    /**
     * Notifies observers that a media has been updated.
     * Call this after modifying a media's properties.
     * 
     * @param media The media that was updated
     */
    public void notifyMediaUpdate(Media media) {
        notifyMediaUpdated(media);
    }
    
    /**
     * Gets all media resources in this subject.
     * 
     * @return Unmodifiable list of media
     */
    public List<Media> getMediaResources() {
        return Collections.unmodifiableList(mediaResources);
    }
    
    /**
     * Gets a media by its ID.
     * 
     * @param mediaId The ID to search for
     * @return The media, or null if not found
     */
    public Media getMediaById(String mediaId) {
        for (Media media : mediaResources) {
            if (media.getId().equals(mediaId)) {
                return media;
            }
        }
        return null;
    }
    
    // ==================== Observer Pattern ====================
    
    /**
     * Adds an observer to be notified of media changes.
     * 
     * @param observer The observer to add
     */
    public void addObserver(MediaObserver observer) {
        ensureObserversList();
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    /**
     * Removes an observer from notifications.
     * 
     * @param observer The observer to remove
     */
    public void removeObserver(MediaObserver observer) {
        ensureObserversList();
        observers.remove(observer);
    }
    
    /**
     * Notifies all observers that a media was added.
     */
    private void notifyMediaAdded(Media media) {
        ensureObserversList();
        for (MediaObserver observer : observers) {
            observer.onMediaAdded(media, this);
        }
    }
    
    /**
     * Notifies all observers that a media was removed.
     */
    private void notifyMediaRemoved(Media media) {
        ensureObserversList();
        for (MediaObserver observer : observers) {
            observer.onMediaRemoved(media, this);
        }
    }
    
    /**
     * Notifies all observers that a media was updated.
     */
    private void notifyMediaUpdated(Media media) {
        ensureObserversList();
        for (MediaObserver observer : observers) {
            observer.onMediaUpdated(media, this);
        }
    }
    
    /**
     * Ensures the observers list is initialized (for deserialization).
     */
    private void ensureObserversList() {
        if (observers == null) {
            observers = new ArrayList<>();
        }
    }
    
    /**
     * Gets the count of subscribed observers.
     * 
     * @return Number of observers
     */
    public int getObserverCount() {
        ensureObserversList();
        return observers.size();
    }
    
    // ==================== Composite Pattern Implementation ====================
    
    @Override
    public String getId() {
        return id;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public int getMediaCount() {
        return mediaResources.size();
    }
    
    @Override
    public int getStudentCount() {
        ensureObserversList();
        return observers.size();
    }
    
    @Override
    public void display(int indent) {
        String indentation = "  ".repeat(indent);
        System.out.println(indentation + "└─ Subject: " + code + " - " + name + 
            " [" + mediaResources.size() + " media, " + getStudentCount() + " students]");
    }
    
    @Override
    public boolean isComposite() {
        return false; // Subject is a leaf
    }
    
    @Override
    public List<AcademicComponent> getChildren() {
        return Collections.emptyList(); // Leaf has no children
    }
    
    @Override
    public void add(AcademicComponent component) {
        throw new UnsupportedOperationException("Cannot add children to a Subject (leaf node)");
    }
    
    @Override
    public void remove(AcademicComponent component) {
        throw new UnsupportedOperationException("Cannot remove children from a Subject (leaf node)");
    }
    
    @Override
    public AcademicComponent getChild(int index) {
        throw new UnsupportedOperationException("Subject has no children (leaf node)");
    }
    
    // ==================== Getters and Setters ====================
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getCredits() {
        return credits;
    }
    
    public void setCredits(int credits) {
        this.credits = credits;
    }
    
    public Specialty getSpecialty() {
        return specialty;
    }
    
    public void setSpecialty(Specialty specialty) {
        this.specialty = specialty;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Subject subject = (Subject) obj;
        return id.equals(subject.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Subject[%s] %s - %s", code, name, description);
    }
}
