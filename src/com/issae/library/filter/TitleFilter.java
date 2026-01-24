package com.issae.library.filter;

import com.issae.library.core.Media;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters media by title (partial match).
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class TitleFilter implements MediaFilter {
    
    private final String searchTerm;
    
    /**
     * Creates a title filter.
     * 
     * @param searchTerm The term to search for in titles
     */
    public TitleFilter(String searchTerm) {
        this.searchTerm = searchTerm.toLowerCase();
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        if (searchTerm == null || searchTerm.isEmpty()) {
            return mediaList;
        }
        
        return mediaList.stream()
            .filter(media -> media.getTitle().toLowerCase().contains(searchTerm))
            .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "Title contains: " + searchTerm;
    }
}
