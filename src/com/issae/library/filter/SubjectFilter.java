package com.issae.library.filter;

import com.issae.library.core.Media;
import com.issae.library.core.Subject;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters media by subject (matiere).
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class SubjectFilter implements MediaFilter {
    
    private final Subject subject;
    
    /**
     * Creates a subject filter.
     * 
     * @param subject The subject to filter by
     */
    public SubjectFilter(Subject subject) {
        this.subject = subject;
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        if (subject == null) {
            return mediaList;
        }
        
        List<Media> subjectMedia = subject.getMediaResources();
        
        return mediaList.stream()
            .filter(subjectMedia::contains)
            .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "Subject: " + (subject != null ? subject.getCode() + " - " + subject.getName() : "All");
    }
}
