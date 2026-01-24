package com.issae.library.statistics;

import com.issae.library.core.*;
import com.issae.library.media.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Visitor for generating specialty-specific statistics reports.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class SpecialtyStatisticsVisitor implements MediaVisitor {
    
    private final Specialty specialty;
    private final List<MediaRecord> mediaRecords = new ArrayList<>();
    
    public SpecialtyStatisticsVisitor(Specialty specialty) {
        this.specialty = specialty;
    }
    
    @Override
    public void visit(Document document) {
        recordIfBelongsToSpecialty(document);
    }
    
    @Override
    public void visit(VideoLesson videoLesson) {
        recordIfBelongsToSpecialty(videoLesson);
    }
    
    @Override
    public void visit(OnlineQuiz quiz) {
        recordIfBelongsToSpecialty(quiz);
    }
    
    private void recordIfBelongsToSpecialty(Media media) {
        // Check if this media belongs to any subject in the specialty
        if (specialty.getAllMedia().contains(media)) {
            mediaRecords.add(new MediaRecord(
                media.getId(),
                media.getTitle(),
                media.getMediaType(),
                media.getAccessCount()
            ));
        }
    }
    
    /**
     * Gets the most displayed resources for this specialty.
     * 
     * @return List of media records sorted by access count (descending)
     */
    public List<MediaRecord> getMostDisplayedResources() {
        return mediaRecords.stream()
            .sorted((a, b) -> Integer.compare(b.getAccessCount(), a.getAccessCount()))
            .collect(Collectors.toList());
    }
    
    /**
     * Generates a report of most accessed media for this specialty.
     * 
     * @return Formatted report string
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Most Displayed Resources for Specialty: ").append(specialty.getName()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        report.append(String.format("%-36s %-10s %-10s %s\n", "ID", "Type", "Accesses", "Title"));
        report.append("-".repeat(60)).append("\n");
        
        for (MediaRecord record : getMostDisplayedResources()) {
            report.append(String.format("%-36s %-10s %-10d %s\n",
                record.getId().substring(0, Math.min(36, record.getId().length())),
                record.getType(),
                record.getAccessCount(),
                record.getTitle()));
        }
        
        return report.toString();
    }
    
    public static class MediaRecord {
        private final String id;
        private final String title;
        private final String type;
        private final int accessCount;
        
        public MediaRecord(String id, String title, String type, int accessCount) {
            this.id = id;
            this.title = title;
            this.type = type;
            this.accessCount = accessCount;
        }
        
        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getType() { return type; }
        public int getAccessCount() { return accessCount; }
    }
}
