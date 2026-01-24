package com.issae.library.decorator;

import com.issae.library.core.Media;
import com.issae.library.statistics.MediaVisitor;

/**
 * Abstract decorator for Media objects.
 * 
 * DECORATOR PATTERN (GoF):
 * - Allows adding new responsibilities to objects dynamically
 * - Alternative to subclassing for extending functionality
 * - Decorators can be stacked
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public abstract class MediaDecorator extends Media {
    
    private static final long serialVersionUID = 1L;
    
    protected final Media decoratedMedia;
    
    protected MediaDecorator(Media media) {
        super(media.getId(), media.getTitle(), media.getAuthor(), media.getDescription());
        this.decoratedMedia = media;
    }
    
    @Override
    public String getMediaType() {
        return decoratedMedia.getMediaType();
    }
    
    @Override
    public String getTypeSpecificInfo() {
        return decoratedMedia.getTypeSpecificInfo();
    }
    
    @Override
    public void open() {
        decoratedMedia.open();
    }
    
    @Override
    public void accept(MediaVisitor visitor) {
        decoratedMedia.accept(visitor);
    }
    
    @Override
    public int getAccessCount() {
        return decoratedMedia.getAccessCount();
    }
    
    @Override
    public void incrementAccessCount() {
        decoratedMedia.incrementAccessCount();
    }
    
    /**
     * Gets the wrapped media object.
     * 
     * @return The decorated media
     */
    public Media getDecoratedMedia() {
        return decoratedMedia;
    }
}
