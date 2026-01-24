package com.issae.library.iterator;

import com.issae.library.core.Media;
import java.util.List;

/**
 * Factory for creating media iterators.
 * Aggregate interface for the Iterator pattern.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class MediaCollection {
    
    private final List<Media> mediaList;
    
    public MediaCollection(List<Media> mediaList) {
        this.mediaList = mediaList;
    }
    
    /**
     * Creates a sequential iterator.
     * 
     * @return Sequential iterator
     */
    public MediaIterator createIterator() {
        return new SequentialMediaIterator(mediaList);
    }
    
    /**
     * Creates a type-filtered iterator.
     * 
     * @param type The media type to filter by
     * @return Filtered iterator
     */
    public MediaIterator createTypeIterator(String type) {
        return new TypeFilteredIterator(mediaList, type);
    }
    
    /**
     * Gets the underlying list.
     * 
     * @return The media list
     */
    public List<Media> getMediaList() {
        return mediaList;
    }
    
    /**
     * Gets the size of the collection.
     * 
     * @return Number of media items
     */
    public int size() {
        return mediaList.size();
    }
}
