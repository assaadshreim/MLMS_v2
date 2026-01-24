package com.issae.library.filter;

import com.issae.library.core.Media;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters media by ID (exact or partial match).
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class IdFilter implements MediaFilter {
    
    private final String searchId;
    private final boolean exactMatch;
    
    /**
     * Creates an ID filter.
     * 
     * @param searchId The ID to search for
     * @param exactMatch If true, requires exact match
     */
    public IdFilter(String searchId, boolean exactMatch) {
        this.searchId = searchId;
        this.exactMatch = exactMatch;
    }
    
    /**
     * Creates an ID filter with exact matching.
     * 
     * @param searchId The ID to search for
     */
    public IdFilter(String searchId) {
        this(searchId, true);
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        if (searchId == null || searchId.isEmpty()) {
            return mediaList;
        }
        
        return mediaList.stream()
            .filter(media -> {
                if (exactMatch) {
                    return media.getId().equals(searchId);
                } else {
                    return media.getId().toLowerCase().contains(searchId.toLowerCase());
                }
            })
            .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "ID: " + searchId + (exactMatch ? " (exact)" : "");
    }
}
