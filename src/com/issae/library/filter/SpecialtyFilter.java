package com.issae.library.filter;

import com.issae.library.core.Media;
import com.issae.library.core.Specialty;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters media by specialty.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class SpecialtyFilter implements MediaFilter {
    
    private final Specialty specialty;
    
    /**
     * Creates a specialty filter.
     * 
     * @param specialty The specialty to filter by
     */
    public SpecialtyFilter(Specialty specialty) {
        this.specialty = specialty;
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        if (specialty == null) {
            return mediaList;
        }
        
        // Get all media from this specialty's subjects
        List<Media> specialtyMedia = specialty.getAllMedia();
        
        return mediaList.stream()
            .filter(specialtyMedia::contains)
            .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "Specialty: " + (specialty != null ? specialty.getName() : "All");
    }
}
