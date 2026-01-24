package com.issae.library.media;

import com.issae.library.core.Media;

/**
 * Abstract Factory for creating Media objects.
 * 
 * This is the Creator in the Factory Method pattern.
 * 
 * Design Pattern: Factory Method
 * - Defines the interface for creating media objects
 * - Delegates instantiation to concrete factory subclasses
 * - Allows adding new media types without modifying existing code
 * 
 * Benefits:
 * - Open/Closed Principle: New media types can be added via new factories
 * - Single Responsibility: Each factory handles one media type
 * - Encapsulation: Creation logic is encapsulated in factories
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public abstract class MediaFactory {
    
    /**
     * Factory Method to create a media object.
     * Concrete factories implement this to create specific media types.
     * 
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     * @return A new Media instance
     */
    public abstract Media createMedia(String title, String author, String description);
    
    /**
     * Factory Method with additional parameters passed as varargs.
     * Allows concrete factories to accept type-specific parameters.
     * 
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     * @param additionalParams Type-specific parameters
     * @return A new Media instance
     */
    public abstract Media createMedia(String title, String author, String description, 
                                       Object... additionalParams);
    
    /**
     * Returns the media type this factory creates.
     * Used for registration and display purposes.
     * 
     * @return The media type identifier
     */
    public abstract String getMediaType();
    
    /**
     * Returns a user-friendly description of the media type.
     * 
     * @return Description of what this factory creates
     */
    public abstract String getMediaTypeDescription();
    
    /**
     * Template method that creates and configures a media object.
     * Provides hooks for pre/post creation operations.
     * 
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     * @return A fully configured Media instance
     */
    public final Media createAndConfigure(String title, String author, String description) {
        // Pre-creation hook
        beforeCreation(title, author);
        
        // Create the media
        Media media = createMedia(title, author, description);
        
        // Post-creation hook
        afterCreation(media);
        
        return media;
    }
    
    /**
     * Hook method called before media creation.
     * Can be overridden for logging, validation, etc.
     * 
     * @param title The title being used
     * @param author The author being used
     */
    protected void beforeCreation(String title, String author) {
        // Default: no-op. Subclasses can override.
    }
    
    /**
     * Hook method called after media creation.
     * Can be overridden for additional configuration, logging, etc.
     * 
     * @param media The created media object
     */
    protected void afterCreation(Media media) {
        // Default: no-op. Subclasses can override.
    }
}
