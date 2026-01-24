package com.issae.library.notification;

import com.issae.library.core.Media;
import com.issae.library.core.Subject;

/**
 * Observer interface for media change notifications.
 * 
 * Design Pattern: Observer
 * - Defines the interface for objects that should be notified of media changes
 * - Implemented by Student and other interested parties
 * - Decouples subjects from their observers
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface MediaObserver {
    
    /**
     * Called when a new media is added to a subject.
     * 
     * @param media The media that was added
     * @param subject The subject it was added to
     */
    void onMediaAdded(Media media, Subject subject);
    
    /**
     * Called when a media is removed from a subject.
     * 
     * @param media The media that was removed
     * @param subject The subject it was removed from
     */
    void onMediaRemoved(Media media, Subject subject);
    
    /**
     * Called when a media is updated in a subject.
     * 
     * @param media The media that was updated
     * @param subject The subject it belongs to
     */
    void onMediaUpdated(Media media, Subject subject);
    
    /**
     * Gets the unique identifier of this observer.
     * Used for managing observer collections.
     * 
     * @return The observer's unique ID
     */
    String getObserverId();
    
    /**
     * Gets a human-readable name for this observer.
     * Used for logging and display purposes.
     * 
     * @return The observer's name
     */
    String getObserverName();
}
