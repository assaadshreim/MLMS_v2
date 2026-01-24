package com.issae.library.filter;

import com.issae.library.core.Media;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters media by type (Document, VideoLesson, OnlineQuiz).
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class TypeFilter implements MediaFilter {
    
    private final String mediaType;
    
    /**
     * Creates a type filter.
     * 
     * @param mediaType The type to filter by (Document, VideoLesson, OnlineQuiz)
     */
    public TypeFilter(String mediaType) {
        this.mediaType = mediaType;
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        if (mediaType == null || mediaType.isEmpty() || mediaType.equals("All")) {
            return mediaList;
        }
        
        return mediaList.stream()
            .filter(media -> media.getMediaType().equalsIgnoreCase(mediaType))
            .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "Type: " + (mediaType != null ? mediaType : "All");
    }
}
