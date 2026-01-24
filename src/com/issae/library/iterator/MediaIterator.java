package com.issae.library.iterator;

import com.issae.library.core.Media;

/**
 * Iterator interface for traversing media collections.
 * 
 * ITERATOR PATTERN (GoF):
 * - Provides a way to access elements sequentially
 * - Without exposing the underlying representation
 * - Supports different traversal algorithms
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface MediaIterator {
    
    /**
     * Checks if there are more elements.
     * 
     * @return true if more elements exist
     */
    boolean hasNext();
    
    /**
     * Returns the next element.
     * 
     * @return The next Media element
     */
    Media next();
    
    /**
     * Resets the iterator to the beginning.
     */
    void reset();
    
    /**
     * Returns the current position.
     * 
     * @return Current index
     */
    int getCurrentPosition();
    
    /**
     * Returns the total number of elements.
     * 
     * @return Total count
     */
    int getTotal();
}
