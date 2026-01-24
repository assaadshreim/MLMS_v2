package com.issae.library.media;

import com.issae.library.core.Media;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Registry and Manager for Media Factories.
 * 
 * This class serves as a central point for:
 * - Registering new media factories (enabling extensibility)
 * - Creating media objects by type name
 * - Managing available media types
 * 
 * Design Benefits:
 * - Open/Closed Principle: New media types are added by registering new factories
 * - Single point of access for media creation
 * - Avoids complex if/else or switch statements for type selection
 * 
 * Usage:
 * <pre>
 *   MediaFactoryRegistry registry = MediaFactoryRegistry.getInstance();
 *   registry.registerFactory("Document", new DocumentFactory());
 *   Media doc = registry.createMedia("Document", "Title", "Author", "Description");
 * </pre>
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class MediaFactoryRegistry {
    
    /** Singleton instance */
    private static MediaFactoryRegistry instance;
    
    /** Map of media type names to their factories */
    private final Map<String, MediaFactory> factories;
    
    /**
     * Private constructor for singleton pattern.
     * Initializes with default factories.
     */
    private MediaFactoryRegistry() {
        factories = new HashMap<>();
        registerDefaultFactories();
    }
    
    /**
     * Gets the singleton instance of the registry.
     * Thread-safe lazy initialization.
     * 
     * @return The MediaFactoryRegistry instance
     */
    public static synchronized MediaFactoryRegistry getInstance() {
        if (instance == null) {
            instance = new MediaFactoryRegistry();
        }
        return instance;
    }
    
    /**
     * Registers the default media factories.
     * Called during initialization.
     */
    private void registerDefaultFactories() {
        registerFactory("Document", new DocumentFactory());
        registerFactory("VideoLesson", new VideoLessonFactory());
        registerFactory("OnlineQuiz", new OnlineQuizFactory());
    }
    
    /**
     * Registers a new media factory.
     * Allows adding new media types without modifying existing code.
     * 
     * @param mediaType The type name for the media
     * @param factory The factory that creates this media type
     */
    public void registerFactory(String mediaType, MediaFactory factory) {
        factories.put(mediaType.toLowerCase(), factory);
        System.out.println("[Registry] Registered factory for: " + mediaType);
    }
    
    /**
     * Unregisters a media factory.
     * 
     * @param mediaType The type name to unregister
     * @return true if the factory was removed, false if not found
     */
    public boolean unregisterFactory(String mediaType) {
        return factories.remove(mediaType.toLowerCase()) != null;
    }
    
    /**
     * Gets a factory by media type name.
     * 
     * @param mediaType The type name
     * @return The corresponding factory, or null if not found
     */
    public MediaFactory getFactory(String mediaType) {
        return factories.get(mediaType.toLowerCase());
    }
    
    /**
     * Creates a media object using the registered factory.
     * 
     * @param mediaType The type of media to create
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     * @return A new Media instance
     * @throws IllegalArgumentException if the media type is not registered
     */
    public Media createMedia(String mediaType, String title, String author, String description) {
        MediaFactory factory = getFactory(mediaType);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown media type: " + mediaType + 
                ". Registered types: " + getRegisteredTypes());
        }
        return factory.createMedia(title, author, description);
    }
    
    /**
     * Creates a media object with additional type-specific parameters.
     * 
     * @param mediaType The type of media to create
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     * @param additionalParams Type-specific parameters
     * @return A new Media instance
     * @throws IllegalArgumentException if the media type is not registered
     */
    public Media createMedia(String mediaType, String title, String author, 
                             String description, Object... additionalParams) {
        MediaFactory factory = getFactory(mediaType);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown media type: " + mediaType + 
                ". Registered types: " + getRegisteredTypes());
        }
        return factory.createMedia(title, author, description, additionalParams);
    }
    
    /**
     * Creates a media object using the template method (with hooks).
     * 
     * @param mediaType The type of media to create
     * @param title The title of the media
     * @param author The author/creator
     * @param description Brief description
     * @return A fully configured Media instance
     * @throws IllegalArgumentException if the media type is not registered
     */
    public Media createAndConfigureMedia(String mediaType, String title, 
                                          String author, String description) {
        MediaFactory factory = getFactory(mediaType);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown media type: " + mediaType + 
                ". Registered types: " + getRegisteredTypes());
        }
        return factory.createAndConfigure(title, author, description);
    }
    
    /**
     * Gets all registered media type names.
     * 
     * @return Set of registered type names
     */
    public Set<String> getRegisteredTypes() {
        return factories.keySet();
    }
    
    /**
     * Checks if a media type is registered.
     * 
     * @param mediaType The type name to check
     * @return true if the type is registered
     */
    public boolean isTypeRegistered(String mediaType) {
        return factories.containsKey(mediaType.toLowerCase());
    }
    
    /**
     * Gets descriptions of all registered media types.
     * Useful for displaying available options in the UI.
     * 
     * @return Map of type names to descriptions
     */
    public Map<String, String> getTypeDescriptions() {
        Map<String, String> descriptions = new HashMap<>();
        for (Map.Entry<String, MediaFactory> entry : factories.entrySet()) {
            descriptions.put(entry.getKey(), entry.getValue().getMediaTypeDescription());
        }
        return descriptions;
    }
    
    /**
     * Resets the registry to its initial state.
     * Useful for testing.
     */
    public void reset() {
        factories.clear();
        registerDefaultFactories();
    }
}
