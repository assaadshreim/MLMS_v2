package com.issae.library.statistics;

import com.issae.library.core.*;
import com.issae.library.media.*;

import java.util.*;

/**
 * Concrete visitor implementation for generating statistics reports.
 * 
 * VISITOR PATTERN (GoF):
 * - Separates statistics algorithm from media structure
 * - New statistics can be added without modifying Media classes
 * - Enables type-specific processing via double dispatch
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class StatisticsVisitor implements MediaVisitor {
    
    // Counters by type
    private int documentCount = 0;
    private int videoCount = 0;
    private int quizCount = 0;
    
    // Access counts by type
    private int documentAccessTotal = 0;
    private int videoAccessTotal = 0;
    private int quizAccessTotal = 0;
    
    // Total pages and duration
    private int totalPages = 0;
    private long totalVideoDuration = 0;
    private int totalQuizQuestions = 0;
    
    // Track most accessed media
    private final Map<String, MediaStats> mediaStatsMap = new LinkedHashMap<>();
    
    @Override
    public void visit(Document document) {
        documentCount++;
        documentAccessTotal += document.getAccessCount();
        totalPages += document.getPageCount();
        
        recordMedia(document);
    }
    
    @Override
    public void visit(VideoLesson videoLesson) {
        videoCount++;
        videoAccessTotal += videoLesson.getAccessCount();
        totalVideoDuration += videoLesson.getDurationSeconds();
        
        recordMedia(videoLesson);
    }
    
    @Override
    public void visit(OnlineQuiz quiz) {
        quizCount++;
        quizAccessTotal += quiz.getAccessCount();
        totalQuizQuestions += quiz.getQuestionCount();
        
        recordMedia(quiz);
    }
    
    private void recordMedia(Media media) {
        mediaStatsMap.put(media.getId(), new MediaStats(
            media.getId(),
            media.getTitle(),
            media.getMediaType(),
            media.getAccessCount()
        ));
    }
    
    /**
     * Resets all counters.
     */
    public void reset() {
        documentCount = 0;
        videoCount = 0;
        quizCount = 0;
        documentAccessTotal = 0;
        videoAccessTotal = 0;
        quizAccessTotal = 0;
        totalPages = 0;
        totalVideoDuration = 0;
        totalQuizQuestions = 0;
        mediaStatsMap.clear();
    }
    
    // ============ Getters for statistics ============
    
    public int getDocumentCount() { return documentCount; }
    public int getVideoCount() { return videoCount; }
    public int getQuizCount() { return quizCount; }
    public int getTotalMediaCount() { return documentCount + videoCount + quizCount; }
    
    public int getDocumentAccessTotal() { return documentAccessTotal; }
    public int getVideoAccessTotal() { return videoAccessTotal; }
    public int getQuizAccessTotal() { return quizAccessTotal; }
    public int getTotalAccessCount() { return documentAccessTotal + videoAccessTotal + quizAccessTotal; }
    
    public int getTotalPages() { return totalPages; }
    public long getTotalVideoDuration() { return totalVideoDuration; }
    public int getTotalQuizQuestions() { return totalQuizQuestions; }
    
    /**
     * Gets the N most accessed media items.
     * 
     * @param n Number of items to return
     * @return List of media stats sorted by access count descending
     */
    public List<MediaStats> getMostAccessedMedia(int n) {
        List<MediaStats> sorted = new ArrayList<>(mediaStatsMap.values());
        sorted.sort((a, b) -> Integer.compare(b.getAccessCount(), a.getAccessCount()));
        return sorted.subList(0, Math.min(n, sorted.size()));
    }
    
    /**
     * Generates a text report of the statistics.
     * 
     * @return Formatted statistics report
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("========================================\n");
        report.append("       LIBRARY STATISTICS REPORT        \n");
        report.append("========================================\n\n");
        
        report.append("MEDIA COUNTS:\n");
        report.append("  Documents:     ").append(documentCount).append("\n");
        report.append("  Video Lessons: ").append(videoCount).append("\n");
        report.append("  Online Quizzes:").append(quizCount).append("\n");
        report.append("  Total:         ").append(getTotalMediaCount()).append("\n\n");
        
        report.append("ACCESS STATISTICS:\n");
        report.append("  Document accesses:  ").append(documentAccessTotal).append("\n");
        report.append("  Video accesses:     ").append(videoAccessTotal).append("\n");
        report.append("  Quiz accesses:      ").append(quizAccessTotal).append("\n");
        report.append("  Total accesses:     ").append(getTotalAccessCount()).append("\n\n");
        
        report.append("CONTENT METRICS:\n");
        report.append("  Total pages:        ").append(totalPages).append("\n");
        report.append("  Total video time:   ").append(formatDuration(totalVideoDuration)).append("\n");
        report.append("  Total quiz questions: ").append(totalQuizQuestions).append("\n\n");
        
        report.append("TOP 5 MOST ACCESSED MEDIA:\n");
        List<MediaStats> top5 = getMostAccessedMedia(5);
        int rank = 1;
        for (MediaStats stats : top5) {
            report.append(String.format("  %d. [%s] %s - %d accesses\n", 
                rank++, stats.getType(), stats.getTitle(), stats.getAccessCount()));
        }
        
        report.append("\n========================================\n");
        return report.toString();
    }
    
    /**
     * Formats duration in seconds to HH:MM:SS.
     */
    private String formatDuration(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, secs);
    }
    
    /**
     * Data class for media statistics.
     */
    public static class MediaStats {
        private final String id;
        private final String title;
        private final String type;
        private final int accessCount;
        
        public MediaStats(String id, String title, String type, int accessCount) {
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
