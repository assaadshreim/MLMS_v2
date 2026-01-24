package com.issae.library.filter;

import com.issae.library.core.Media;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters media by author/creator name.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class AuthorFilter implements MediaFilter {
    
    private final String authorName;
    private final boolean exactMatch;
    
    /**
     * Creates an author filter.
     * 
     * @param authorName The author name to search for
     * @param exactMatch If true, requires exact match; if false, uses contains
     */
    public AuthorFilter(String authorName, boolean exactMatch) {
        this.authorName = authorName.toLowerCase();
        this.exactMatch = exactMatch;
    }
    
    /**
     * Creates an author filter with partial matching.
     * 
     * @param authorName The author name to search for
     */
    public AuthorFilter(String authorName) {
        this(authorName, false);
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        return mediaList.stream()
            .filter(media -> {
                String author = media.getAuthor().toLowerCase();
                return exactMatch ? author.equals(authorName) : author.contains(authorName);
            })
            .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "Author: " + authorName + (exactMatch ? " (exact)" : "");
    }
}
