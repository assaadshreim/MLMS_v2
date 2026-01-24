package com.issae.library.filter;

import com.issae.library.core.Media;
import java.util.List;

/**
 * Strategy interface for filtering media resources.
 * 
 * STRATEGY PATTERN (GoF):
 * - Defines a family of algorithms (filtering criteria)
 * - Encapsulates each algorithm
 * - Makes them interchangeable
 * 
 * Benefits:
 * - New filter criteria can be added without modifying existing code
 * - Filters can be composed and combined
 * - Respects Open/Closed Principle
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface MediaFilter {
    
    /**
     * Filters the given list of media according to this strategy.
     * 
     * @param mediaList The list of media to filter
     * @return Filtered list containing only matching media
     */
    List<Media> filter(List<Media> mediaList);
    
    /**
     * Returns a description of this filter for UI display.
     * 
     * @return Human-readable description
     */
    String getDescription();
}
